/* Computer AI — code blocks: colours (keywords, strings, comments, numbers), a Copy button, and ▶ Run for SQL
 * (runs on a practice SQLite database inside the app, see SqlBox.java). No libraries, no eval. */
window.CodeBox = (() => {
  const KW = {
    python: 'False None True and as assert async await break class continue def del elif else except finally for from global if import in is lambda nonlocal not or pass raise return try while with yield print input range len int float str list tuple dict set bool type open',
    c: 'auto break case char const continue default do double else enum extern float for goto if int long register return short signed sizeof static struct switch typedef union unsigned void volatile while include define printf scanf main NULL malloc free',
    cpp: 'auto bool break case catch char class const continue default delete do double else enum explicit false float for friend if inline int long namespace new nullptr operator private protected public return short signed sizeof static struct switch template this throw true try typedef typename union unsigned using virtual void while include define cout cin endl std vector string map',
    java: 'abstract boolean break byte case catch char class continue default do double else enum extends final finally float for if implements import instanceof int interface long new null package private protected public return short static super switch this throw throws true false try void while String System',
    js: 'async await break case catch class const continue default delete do else export false for function if import in instanceof let new null return switch this throw true try typeof undefined var void while of',
    sql: 'select from where and or not insert into values update set delete create table drop alter add column primary key foreign references unique default check null is in between like order by group having asc desc distinct as join inner left right outer full cross natural on union all count sum avg min max int integer varchar char text date decimal float real limit database use show tables describe desc view index exists case when then else end'
  };
  const ALIAS = { py: 'python', python3: 'python', h: 'c', 'c++': 'cpp', cc: 'cpp', javascript: 'js', mysql: 'sql', sqlite: 'sql', postgresql: 'sql' };
  const sets = {};
  Object.keys(KW).forEach((k) => { sets[k] = new Set(KW[k].split(' ')); });

  const esc = (t) => t.replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]));
  const unesc = (t) => t.replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&quot;/g, '"').replace(/&#39;/g, "'").replace(/&amp;/g, '&');

  function highlight(src, lang) {
    const kw = sets[lang];
    if (!kw) return esc(src);
    const hash = lang === 'python';
    const dash = lang === 'sql';
    const ci = lang === 'sql';
    let out = '', i = 0;
    const n = src.length;
    const span = (cls, t) => '<span class="tk-' + cls + '">' + esc(t) + '</span>';
    while (i < n) {
      const c = src[i], d = src[i + 1];
      // comments
      if ((hash && c === '#') || (dash && c === '-' && d === '-') || (!hash && !dash && c === '/' && d === '/')
          || (lang === 'c' && c === '#' && /^\s*$/.test(src.slice(src.lastIndexOf('\n', i - 1) + 1, i)))) {
        if (lang === 'c' && c === '#') { const e = src.indexOf('\n', i); const j = e < 0 ? n : e; out += span('pre', src.slice(i, j)); i = j; continue; }
        const e = src.indexOf('\n', i); const j = e < 0 ? n : e;
        out += span('com', src.slice(i, j)); i = j; continue;
      }
      if (!hash && c === '/' && d === '*') {
        const e = src.indexOf('*/', i + 2); const j = e < 0 ? n : e + 2;
        out += span('com', src.slice(i, j)); i = j; continue;
      }
      // strings (python triple quotes too)
      if (c === '"' || c === "'" || (c === '`' && lang === 'js')) {
        const triple = hash && src.substr(i, 3) === c + c + c;
        const q = triple ? c + c + c : c;
        let j = i + q.length;
        while (j < n && src.substr(j, q.length) !== q) { if (src[j] === '\\') j++; if (!triple && src[j] === '\n') break; j++; }
        j = Math.min(n, j + q.length);
        out += span('str', src.slice(i, j)); i = j; continue;
      }
      // numbers
      if (/[0-9]/.test(c) && !/[A-Za-z_0-9]/.test(src[i - 1] || '')) {
        const m = src.slice(i).match(/^(0x[0-9a-fA-F]+|\d+(\.\d+)?([eE][+-]?\d+)?)/);
        out += span('num', m[0]); i += m[0].length; continue;
      }
      // words
      if (/[A-Za-z_]/.test(c)) {
        const m = src.slice(i).match(/^[A-Za-z_][A-Za-z_0-9]*/);
        const w = m[0];
        const isKw = kw.has(ci ? w.toLowerCase() : w);
        const isFn = !isKw && src[i + w.length] === '(';
        out += isKw ? span('kw', w) : isFn ? span('fn', w) : esc(w);
        i += w.length; continue;
      }
      out += esc(c); i++;
    }
    return out;
  }

  /** turn marked's <pre><code class="language-x"> blocks into code boxes (called on sanitised HTML) */
  function decorate(html) {
    return html.replace(/<pre><code(?: class="language-([\w+#.-]+)")?>([\s\S]*?)<\/code><\/pre>/g, (_, lang, body) => {
      let l = (lang || '').toLowerCase();
      l = ALIAS[l] || l;
      const src = unesc(body).replace(/\n$/, '');
      const runnable = l === 'sql';
      const label = { python: 'Python', c: 'C', cpp: 'C++', java: 'Java', js: 'JavaScript', sql: 'SQL', output: 'Output', text: '', bash: 'Shell', sh: 'Shell' }[l];
      return '<div class="codebox' + (l === 'output' ? ' out' : '') + '"><div class="code-head"><span>' + esc(label == null ? l : label) + '</span>'
        + (runnable ? '<button class="code-run" type="button">▶ Run</button>' : '')
        + '<button class="code-copy" type="button">Copy</button></div>'
        + '<pre><code>' + highlight(src, l) + '</code></pre><div class="code-res" hidden></div></div>';
    });
  }

  function table(r) {
    if (!r.cols) return '<div class="sql-msg">' + esc(r.msg || 'Done') + '</div>';
    const head = '<tr>' + r.cols.map((c) => '<th>' + esc(String(c)) + '</th>').join('') + '</tr>';
    const rows = r.rows.map((row) => '<tr>' + row.map((v) => '<td>' + (v == null ? '<i>NULL</i>' : esc(String(v))) + '</td>').join('') + '</tr>').join('');
    return '<div class="sql-tab"><table>' + head + rows + '</table></div>'
      + '<div class="sql-msg">' + r.rows.length + (r.rows.length === 1 ? ' row' : ' rows') + (r.more ? ' (first 200 shown)' : '') + '</div>';
  }

  /** click handling for every code box in the page */
  function wire(bridge, toast) {
    document.addEventListener('click', (e) => {
      const b = e.target.closest && e.target.closest('.code-copy, .code-run, .code-reset');
      if (!b) return;
      const box = b.closest('.codebox');
      const code = box ? box.querySelector('code').textContent : '';
      if (b.classList.contains('code-copy')) { bridge('copy', code); toast('Code copied'); return; }
      const res = box.querySelector('.code-res');
      if (b.classList.contains('code-reset')) {
        bridge('sqlReset');
        res.innerHTML = '<div class="sql-msg">Practice database emptied. Run the CREATE TABLE block again.</div>';
        return;
      }
      let j;
      try { j = JSON.parse(bridge('runSql', code) || '{}'); } catch (x) { j = { error: 'Could not run: ' + x.message }; }
      res.hidden = false;
      res.innerHTML = (j.results || []).map((r) => '<div class="sql-stmt"><code>' + esc(r.sql) + '</code></div>' + table(r)).join('')
        + (j.error ? '<div class="sql-err">⚠️ ' + esc(j.error) + '</div>' : '')
        + '<div class="sql-foot">Practice database (SQLite, kept until you close the app) · <button class="code-reset" type="button">Empty it</button></div>';
    });
  }

  return { decorate, highlight, wire };
})();
