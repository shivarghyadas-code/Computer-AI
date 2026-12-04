# Computer AI

A private computer science teacher for an Android phone (made for an Oppo F31 Pro), sister app of Computer AI, Physics AI
and Chemistry AI. It covers WBCHSE Class 11–12 Computer Science (COMS) — C, data structures, networks, Python,
e-commerce, DBMS / SQL and AI — plus coding / DSA practice, BSc and BTech computer science, and MSc / GATE CS / UGC-NET.
It answers with Claude, ChatGPT and Gemini (your own keys), and works without an account or login.

## What it does
- **Ask**: type, speak (🎤) or photograph (📷) any question, a program or an error. Code questions come back as
  *Idea → Algorithm → Program → Output → Explanation → Complexity*; output questions are traced line by line with a
  trace table, so the output is never guessed.
- **Code boxes**: every program is shown with colours (Python, C, C++, Java, JavaScript, SQL), a **Copy** button, and
  output in its own box.
- **▶ Run SQL**: SQL answers have a Run button. The query runs on a practice SQLite database inside the app (tables stay
  until you close the app; *Empty it* starts again) and shows the result table — perfect for the Class 12 MySQL
  practical. Common MySQL commands are translated (SHOW TABLES, DESC, AUTO_INCREMENT, UCASE, CONCAT, CURDATE…).
- **Teach me**: a one-to-one tuition class on any topic, one small part at a time, with a check question after each part.
- **🖼️ Picture lesson** and **⚡ Quick tricks**: diagrams (memory boxes, stacks, linked lists, ER diagrams, circuits,
  topologies) and memory hooks for weak parts.
- **Exam answer**: pick 1–10 marks and get the answer an examiner wants (WBCHSE board, or a university exam), with a
  list of where each mark comes from.
- **Quiz me**: MCQs, predict-the-output, find-the-error, fill in the blanks and assertion–reason, with a running score.
- **Check my work**: photograph or upload (PDF up to 1 GB) your answer script. It marks every answer like a WBCHSE
  examiner — red circles, corrections and marks on the pages themselves — including syntax errors in handwritten code,
  wrong outputs, wrong SQL and spelling (−½ each).
- **Revision sheet**: one topic on a few screens — definitions, syntax with examples, comparison tables, common mistakes.
- **Practice** and **📝 Question paper**: chapter-wise question banks or full papers in the real patterns —
  WBCHSE COMS Sem I (35 MCQ: Computer System & Organisation 15, Programming Fundamentals 10, C 10), Sem II (Data
  Structure 15, Networks 10, Ethics 10), Sem III (35 MCQ: Python 25, E-Commerce 10), Sem IV (official pattern: DBMS
  1×2 + 1×3 + 3×5, AI 1×2 + 1×3 + 2×5), a coding test, BSc / BTech (MAKAUT) / MSc semester papers, GATE CS and
  UGC-NET — saved as an A4 booklet PDF that *Check my work* can mark your script against.
- **Level**: Class 11–12, Coding, BSc / BTech or MSc. Topic lists follow the level.
- **বাংলা** answers (code and terms stay in English), light/dark mode, three text sizes.

## Private
- Chats and photos are stored only inside the app on the phone. *Delete all chats* in Settings wipes them.
- The only thing sent anywhere is the question you ask, to the AI you chose (Claude or Gemini), to get the answer.
- The app needs only the internet permission. Camera, gallery and voice typing are done by the phone's own apps.

## One-time setup
1. Install `Computer-AI.apk` from the **download** branch or the latest Release.
2. Open the app → Settings. Add a **Gemini** key (free, aistudio.google.com/apikey — the same key as your other apps
   works) and/or a **Claude** key (console.anthropic.com → API keys; the API needs prepaid credit, separate from a
   Claude.ai subscription). For each: **Paste** → **Test key** → **Save**.
3. Claude model: Haiku (cheapest), Sonnet (best value, default) or Opus (strongest).

**Both at once:** save both keys and choose **Both**. The AI you pick as first answers; if it can't (no credit, free
limit used up, server busy) the other one answers automatically. Each answer is labelled with the AI that wrote it and
has an **Ask Gemini too / Ask Claude too** button for a second opinion.

## Build
GitHub Actions builds the APK on every push to `main`. Add the repository secret `KEYSTORE_PASS` (any long password).
The first build makes a signing key, locks it with that password and saves it as `signing/release.jks.enc`,
so every later update installs over the old app.

Plain Android (Java) with no libraries. The screen is a local web page (`app/src/main/assets`) using bundled
KaTeX, marked and DOMPurify (MIT/Apache licences, see `assets/lib`). Graphs are drawn by `assets/plot.js`
(a small safe expression parser, no `eval`), code colours by `assets/code.js`, and the SQL practice database is
Android's own SQLite (`SqlBox.java`).

## Three AIs: Claude, ChatGPT and Gemini

Add any of the three keys in ⚙ Settings (Claude from console.anthropic.com, ChatGPT from platform.openai.com,
Gemini free from aistudio.google.com). With two or more keys the app uses **Auto**: it reads each question, decides
whether it is **easy** (explain, define, short doubts), **medium** (a normal problem, a lesson) or **hard** (long or
tricky problems, a photo of a question, checking answers), and gives it to **one AI** — by default easy → Gemini,
medium → ChatGPT, hard → Claude (change this in Settings). A lesson or quiz stays with the AI that started it; if an
AI fails, the next one answers. Each answer shows the level and which AI answered.

Optional: *Hardest problems → All AIs together* (all AIs solve it, the main AI compares their answers), or
*All together* for every question. You can also pick just one AI.

### Hardness level and teaching agents

Tap **🎯 Auto** (left of the modes) to say how hard your next question is — Easy, Medium or Hard — or let the app
decide. Each level has its own teaching agent:

- 🟢 **Quick tutor** (easy): short, simple explanation, one example, a check question.
- 🟡 **Step-by-step teacher** (medium): given/asked, method and why, every step with its reason, common mistake,
  one practice question.
- 🔴 **Expert solver** (hard): understand → plan → solve → verify independently → key insight. Uses the strongest
  model (Claude Opus / ChatGPT Best) unless turned off in Settings.

In Auto mode the level also chooses the AI (Easy/Medium/Hard rows in Settings).

### 📝 Question paper maker

Tap **📝 Question paper**: pick the WBCHSE pattern (Sem IV written paper with the official topic-wise marks, Sem III
MCQ paper, the full-syllabus paper, or any other full marks), optional chapters, all-compulsory or OR choices, and
answer key or paper only. The paper comes in board-booklet style (header, instructions, sections, right-aligned
marks, marks check) with new questions every time; **📄 Save as PDF** lays it out on A4 through Android's print screen.
You can also just type, e.g. "35 marks paper on DBMS and AI with answers".

**Booklet PDF:** every paper is saved as an A4 PDF booklet automatically — cover page with Q.B. Sl. No., Serial No.,
paper code and centre no., instructions and the examiner's marks cage; the numbers on every page; page x of y; answer
key on new pages. Write the Serial No. on your answer script (or tap *✍️ Check my answers*): in Check my work the app
finds that paper and marks your script against it, question by question.
