package com.shivarghya.computer;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The practice database behind the "▶ Run" button on SQL code blocks: an SQLite database kept in memory while the app
 * is open (Android's own SQLite, so nothing to download and nothing leaves the phone). The board exam uses MySQL, so a
 * few common MySQL-only commands are translated (SHOW TABLES, DESC, AUTO_INCREMENT, UCASE/LCASE, CURDATE/NOW …).
 */
final class SqlBox {
    private static SQLiteDatabase db;
    private static final int MAX_ROWS = 200;

    private SqlBox() {}

    private static synchronized SQLiteDatabase db() {
        if (db == null || !db.isOpen()) db = SQLiteDatabase.create(null);   // in-memory
        return db;
    }

    static synchronized void reset() {
        if (db != null && db.isOpen()) db.close();
        db = null;
    }

    /** Runs every statement in the block; returns {"results":[{sql, cols?, rows?, msg?, more?}], "error"?}. */
    static synchronized String run(String block) {
        JSONObject out = new JSONObject();
        JSONArray results = new JSONArray();
        try {
            out.put("results", results);
            for (String raw : split(block == null ? "" : block)) {
                String sql = raw.trim();
                if (sql.isEmpty()) continue;
                JSONObject r = new JSONObject();
                r.put("sql", sql.length() > 160 ? sql.substring(0, 157) + "…" : sql);
                try {
                    runOne(sql, r);
                } catch (Exception e) {
                    results.put(r);
                    out.put("error", explain(e.getMessage()));
                    return out.toString();   // stop at the first error, like a database console
                }
                results.put(r);
            }
        } catch (Exception e) {
            try { out.put("error", String.valueOf(e.getMessage())); } catch (Exception ignored) { }
        }
        return out.toString();
    }

    private static void runOne(String sql, JSONObject r) throws Exception {
        String low = sql.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        if (low.matches("^(create|drop) (database|schema) .*") || low.matches("^use \\S+$")) {
            r.put("msg", "Skipped: the app has one practice database, so CREATE DATABASE / USE are not needed.");
            return;
        }
        String q = mysqlToSqlite(sql, low);
        String ql = q.toLowerCase(Locale.ROOT).trim();
        boolean query = ql.startsWith("select") || ql.startsWith("with") || ql.startsWith("pragma")
                || ql.startsWith("values") || ql.startsWith("explain");
        SQLiteDatabase d = db();
        if (query) {
            try (Cursor c = d.rawQuery(q, null)) {
                JSONArray cols = new JSONArray();
                for (String n : c.getColumnNames()) cols.put(n);
                if (ql.startsWith("pragma table_info")) {
                    // DESC table: show it the way MySQL does
                    JSONArray rows = new JSONArray();
                    while (c.moveToNext()) {
                        JSONArray row = new JSONArray();
                        row.put(c.getString(c.getColumnIndexOrThrow("name")));
                        row.put(c.getString(c.getColumnIndexOrThrow("type")));
                        row.put(c.getInt(c.getColumnIndexOrThrow("notnull")) == 1 ? "NO" : "YES");
                        row.put(c.getInt(c.getColumnIndexOrThrow("pk")) > 0 ? "PRI" : "");
                        String def = c.getString(c.getColumnIndexOrThrow("dflt_value"));
                        row.put(def == null ? JSONObject.NULL : def);
                        rows.put(row);
                    }
                    r.put("cols", new JSONArray().put("Field").put("Type").put("Null").put("Key").put("Default"));
                    r.put("rows", rows);
                    return;
                }
                JSONArray rows = new JSONArray();
                int n = 0;
                while (c.moveToNext()) {
                    if (n++ >= MAX_ROWS) { r.put("more", true); break; }
                    JSONArray row = new JSONArray();
                    for (int i = 0; i < c.getColumnCount(); i++) {
                        switch (c.getType(i)) {
                            case Cursor.FIELD_TYPE_NULL: row.put(JSONObject.NULL); break;
                            case Cursor.FIELD_TYPE_INTEGER: row.put(c.getLong(i)); break;
                            case Cursor.FIELD_TYPE_FLOAT: row.put(trim(c.getDouble(i))); break;
                            case Cursor.FIELD_TYPE_BLOB: row.put("(blob)"); break;
                            default: row.put(c.getString(i));
                        }
                    }
                    rows.put(row);
                }
                r.put("cols", cols);
                r.put("rows", rows);
            }
        } else {
            d.execSQL(q);
            long changed = 0;
            if (ql.startsWith("insert") || ql.startsWith("update") || ql.startsWith("delete") || ql.startsWith("replace")) {
                try (Cursor c = d.rawQuery("SELECT changes()", null)) { if (c.moveToFirst()) changed = c.getLong(0); }
                r.put("msg", "Query OK, " + changed + (changed == 1 ? " row" : " rows") + " affected");
            } else {
                r.put("msg", "Query OK");
            }
        }
    }

    private static Object trim(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) return String.format(Locale.ROOT, "%.1f", v);
        return Double.parseDouble(String.format(Locale.ROOT, "%.6g", v));
    }

    private static final Pattern DESC = Pattern.compile("(?i)^\\s*(desc|describe|show\\s+columns\\s+from)\\s+`?(\\w+)`?\\s*$");

    /** the MySQL commands students meet in class, in SQLite form */
    static String mysqlToSqlite(String sql, String low) {
        if (low.matches("^show tables$")) return "SELECT name AS Tables FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name <> 'android_metadata' ORDER BY name";
        Matcher m = DESC.matcher(sql);
        if (m.matches()) return "PRAGMA table_info(" + m.group(2) + ")";
        String s = sql;
        s = s.replaceAll("(?i)\\bint\\s+(not\\s+null\\s+)?(primary\\s+key\\s+)?auto_increment(\\s+primary\\s+key)?", "INTEGER $1PRIMARY KEY AUTOINCREMENT");
        s = s.replaceAll("(?i)\\s+auto_increment\\b", "");
        s = s.replaceAll("(?i)\\)\\s*engine\\s*=\\s*\\w+.*$", ")");
        s = s.replaceAll("(?i)\\bucase\\s*\\(", "UPPER(");
        s = s.replaceAll("(?i)\\blcase\\s*\\(", "LOWER(");
        s = s.replaceAll("(?i)\\bcurdate\\s*\\(\\s*\\)", "DATE('now')");
        s = s.replaceAll("(?i)\\bnow\\s*\\(\\s*\\)", "DATETIME('now')");
        s = s.replaceAll("(?i)\\bmid\\s*\\(", "SUBSTR(");
        s = s.replaceAll("(?i)\\bsubstring\\s*\\(", "SUBSTR(");
        s = s.replaceAll("(?i)\\bchar_length\\s*\\(", "LENGTH(");
        s = s.replaceAll("(?i)\\bifnull\\s*\\(", "IFNULL(");
        s = s.replaceAll("(?i)\\btruncate\\s+table\\s+", "DELETE FROM ");
        s = concat(s);
        return s;
    }

    /** CONCAT(a, b, c) → (a || b || c), with nesting and quotes handled */
    private static String concat(String s) {
        Pattern p = Pattern.compile("(?i)\\bconcat\\s*\\(");
        for (int guard = 0; guard < 20; guard++) {
            Matcher m = p.matcher(s);
            if (!m.find()) return s;
            int start = m.start(), i = m.end(), depth = 1;
            List<String> args = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            char quote = 0;
            for (; i < s.length() && depth > 0; i++) {
                char c = s.charAt(i);
                if (quote != 0) { cur.append(c); if (c == quote) quote = 0; continue; }
                if (c == '\'' || c == '"') { quote = c; cur.append(c); continue; }
                if (c == '(') depth++;
                if (c == ')') { depth--; if (depth == 0) break; }
                if (c == ',' && depth == 1) { args.add(cur.toString().trim()); cur.setLength(0); continue; }
                cur.append(c);
            }
            if (depth != 0) return s;
            args.add(cur.toString().trim());
            s = s.substring(0, start) + "(" + String.join(" || ", args) + ")" + s.substring(i + 1);
        }
        return s;
    }

    /** split a block into statements on ';' (not inside quotes or comments) */
    static List<String> split(String block) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        char quote = 0;
        int n = block.length();
        for (int i = 0; i < n; i++) {
            char c = block.charAt(i);
            if (quote != 0) {
                cur.append(c);
                if (c == quote) quote = 0;
                continue;
            }
            if (c == '-' && i + 1 < n && block.charAt(i + 1) == '-') {          // -- comment to end of line
                int e = block.indexOf('\n', i);
                i = e < 0 ? n : e;
                cur.append('\n');
                continue;
            }
            if (c == '#') {                                                      // MySQL # comment
                int e = block.indexOf('\n', i);
                i = e < 0 ? n : e;
                cur.append('\n');
                continue;
            }
            if (c == '/' && i + 1 < n && block.charAt(i + 1) == '*') {
                int e = block.indexOf("*/", i + 2);
                i = e < 0 ? n : e + 1;
                cur.append(' ');
                continue;
            }
            if (c == '\'' || c == '"' || c == '`') { quote = c == '`' ? 0 : c; if (c != '`') cur.append(c); continue; }
            if (c == ';') { out.add(cur.toString()); cur.setLength(0); continue; }
            cur.append(c);
        }
        if (cur.toString().trim().length() > 0) out.add(cur.toString());
        // drop "mysql>" prompts a student may paste
        for (int k = 0; k < out.size(); k++) out.set(k, out.get(k).replaceAll("(?m)^\\s*mysql>\\s*", ""));
        return out;
    }

    private static String explain(String msg) {
        if (msg == null) return "Error";
        String m = msg.replaceAll("\\s*\\(code \\d+[^)]*\\)", "").replaceAll(",\\s*while compiling:.*$", "");
        if (m.contains("no such table")) m += " — run the CREATE TABLE block first (tables stay until you close the app).";
        else if (m.contains("already exists")) m += " — the table is already in the practice database; tap \"Empty it\" to start again.";
        else if (m.contains("MODIFY")) m = "ALTER TABLE … MODIFY is MySQL-only and cannot run here (it is still right for the exam).";
        return m;
    }
}
