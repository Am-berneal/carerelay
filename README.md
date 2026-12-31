<a id="top"></a>

<p align="center">
  <img src="backend/src/main/resources/static/images/logo-full.png" alt="CareRelay logo" width="320">
</p>

<h1 align="center">CareRelay</h1>

<p align="center">
  <b>Every shift, every patient, safely handed over.</b><br>
  A nurse shift handoff and patient care system for hospital wards, built fully in Java.<br>
  It scores every set of vitals, tracks every dose and turns every shift change into a handoff the next nurse must accept.
</p>

<p align="center">
  <a href="#repository"><img src="https://img.shields.io/badge/release-v1.0.0-0F766E?style=flat" alt="release v1.0.0"></a>
  <a href="#results"><img src="https://img.shields.io/badge/tests-16%2F16%20passing-2EA44F?style=flat&logo=junit5&logoColor=white" alt="tests 16 of 16 passing"></a>
  <a href="https://openjdk.org/projects/jdk/17/"><img src="https://img.shields.io/badge/Java-17-E76F00?style=flat&logo=openjdk&logoColor=white" alt="Java 17"></a>
  <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?style=flat&logo=springboot&logoColor=white" alt="Spring Boot 3.3.5"></a>
  <a href="#licence"><img src="https://img.shields.io/badge/licence-all%20rights%20reserved-555555?style=flat" alt="licence: all rights reserved"></a>
  <a href="https://github.com/Am-berneal/carerelay/commits/main"><img src="https://img.shields.io/github/last-commit/Am-berneal/carerelay?style=flat&color=0F766E" alt="last commit"></a>
  <br>
  <a href="https://www.rcp.ac.uk/resources/national-early-warning-score-news-2/"><img src="https://img.shields.io/badge/NEWS2-RCP%202017-DC2626?style=flat" alt="NEWS2 RCP 2017"></a>
  <a href="#what-it-does"><img src="https://img.shields.io/badge/handoff-SBAR%20%2B%20acknowledge-F97316?style=flat" alt="SBAR handoff with acknowledgement"></a>
  <a href="#carechain-blockchain-for-the-handoff"><img src="https://img.shields.io/badge/CareChain-SHA--256%20sealed-0B4F4A?style=flat&logo=letsencrypt&logoColor=white" alt="CareChain SHA-256 sealed"></a>
  <a href="#every-page-every-role-every-screen-size"><img src="https://img.shields.io/badge/screens-laptop%20%7C%20tablet%20%7C%20phone-0F766E?style=flat" alt="works on laptop, tablet and phone"></a>
  <a href="#what-we-state-openly"><img src="https://img.shields.io/badge/status-prototype-F59E0B?style=flat" alt="status: prototype"></a>
  <a href="https://www.thapar.edu"><img src="https://img.shields.io/badge/course-UCS553%20%C2%B7%20TIET-8B1E3F?style=flat" alt="course UCS553 at TIET"></a>
</p>

<p align="center">
  <a href="https://render.com/deploy?repo=https://github.com/Am-berneal/carerelay"><img src="https://render.com/images/deploy-to-render-button.svg" alt="Deploy to Render" height="28"></a>
</p>

<p align="center">
  <a href="#the-problem">The problem</a> ·
  <a href="#the-idea">The idea</a> ·
  <a href="#what-it-does">What it does</a> ·
  <a href="#what-makes-it-different">Why CareRelay</a> ·
  <a href="#screens">Screens</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#backend">Backend</a> ·
  <a href="#carechain-blockchain-for-the-handoff">CareChain</a> ·
  <a href="#results">Results</a> ·
  <a href="#what-we-state-openly">What we state openly</a> ·
  <a href="#run-it-yourself">Run it yourself</a> ·
  <a href="#deploy-it">Deploy it</a> ·
  <a href="#research">Research</a> ·
  <a href="#tech-stack">Tech stack</a> ·
  <a href="#repository">Repository</a> ·
  <a href="#future-scope">Future scope</a> ·
  <a href="#references">References</a> ·
  <a href="#licence">Licence</a>
</p>

<p align="center">
  <img src="docs/screenshots/s03_ward_board.png" alt="CareRelay ward board: 12 beds coloured by NEWS2 risk, two critical beds in red" width="860">
</p>

Built for **UCS553 Enterprise Web Application** ([source on GitHub](https://github.com/Am-berneal/carerelay)) at [Thapar Institute of Engineering and Technology](https://www.thapar.edu), Patiala.
Team: **[Amberneal Singh](https://github.com/Am-berneal)** (1024030617) and **Ishaan Garg** (1024030604), subgroup 3C44. Guide: **Vikramjit Singh Bhathal**, Assistant Professor, CSED.

**Status, in one line.** The full application is built and runs with one command: login with four roles, ward board, patient chart with [NEWS2](https://www.rcp.ac.uk/resources/national-early-warning-score-news-2/), medicine round, [SBAR](https://en.wikipedia.org/wiki/SBAR) handoff with acknowledgement, alerts, dashboard, audit log and CareChain, a hash-chained record that catches any change made behind the app's back. It runs on demo ward data and has not been used in a real hospital. Everything below that is not built is marked so.

---

## The problem

In a hospital ward, nurses change shift two or three times a day. At every change, the outgoing nurse tells the next one about each patient, usually by talking at the nurses' station or from a paper register. When the ward is busy, three things keep happening:

| | |
| --- | --- |
| **Details get missed** | An allergy, a dose that was not given, a report that is still pending. Every nurse hands over in a different way. |
| **Warning signs are seen late** | Vitals sit on paper charts, so a patient who is slowly getting worse is noticed only when it is serious. |
| **Nothing is recorded** | If something goes wrong, nobody can check what was handed over, by whom and when. |

The Joint Commission found that communication failures were part of **30%** of malpractice claims, and receiving nurses judged **37%** of handoffs as unsuccessful ([Sentinel Event Alert 58, 2017](https://psnet.ahrq.gov/issue/inadequate-hand-communication)). The shift change is one of the riskiest moments in patient care.

<p align="right"><a href="#top">Back to top ↑</a></p>

## The idea

The name comes from a relay race. **Care is the baton.** A patient is handed over only when the next nurse actually takes it.

CareRelay gives every patient one live chart, scores every set of vitals with [NEWS2](https://www.rcp.ac.uk/resources/national-early-warning-score-news-2/), tracks every dose, and fills in the handoff from what was already recorded. The outgoing nurse only checks and submits. The incoming nurse reads, can ask a question, and must acknowledge each patient. If nobody does within 30 minutes, the head nurse is alerted.

<p align="right"><a href="#top">Back to top ↑</a></p>

## What it does

| Module | For | What it does | Status |
| --- | --- | --- | --- |
| **Ward board** | Nurses, doctors | All 12 beds as cards, coloured green, amber or red by NEWS2. Critical beds show a moving heart trace. | Built |
| **Patient chart** | Nurses, doctors | Vitals history, a NEWS2 gauge and trend line, allergies, notes. Add vitals with checks on every value. | Built |
| **NEWS2 score** | Everyone | Worked out in Java the moment vitals are saved. A high score raises an alert at once. | Built |
| **Medicine round** | Nurses | Doses grouped into Overdue, Due and Upcoming. Given or Skip, and a skip always needs a reason. | Built |
| **SBAR handoff** | Outgoing nurse | Situation, Background, Assessment and Recommendation filled in from the shift. One-click summary. PDF. | Built |
| **Acknowledgement** | Incoming nurse | Accept each patient or ask a question first. On accepting, she becomes the nurse in charge. | Built |
| **Alerts** | Nurses, head nurse | High score, overdue dose, late handoff. Raised on save and by a job every 60 seconds. | Built |
| **Dashboard** | Head nurse | Handoffs on time, missed doses by shift, patients by risk, today's handoffs with late ones in amber. | Built |
| **Admin and audit** | Admin | Staff, beds, and a log of every action: who did it, on which record, when. | Built |
| **CareChain** | Everyone | Every action and every handoff is chained with SHA-256 hashes. A handoff changed after it was handed over, or an audit entry edited in the database, is caught and shown. | Built |

### Four roles, one shared record

| Role | Sees and does |
| --- | --- |
| **Nurse** | Ward board, charts, vitals, medicine round, sends and receives handoffs |
| **Head Nurse** | Everything on the ward plus the dashboard, alerts and handoff PDFs |
| **Doctor** | Ward board, patient charts and high score alerts |
| **Admin** | Staff and beds, the dashboard and the full audit log |

Every page checks the role on the server. A nurse who types [`/admin`](backend/src/main/java/com/carerelay/web/AdminController.java) gets a 403, not just a hidden button.

<p align="right"><a href="#top">Back to top ↑</a></p>

## What makes it different

Most ward software treats the handoff as a note someone writes. CareRelay treats it as a **baton that has to be taken**.

| | Paper register or chat | Typical ward software | **CareRelay** |
| --- | --- | --- | --- |
| Handoff | Spoken, nothing kept | A free-text note | **SBAR filled in from the chart**, nurse only checks it |
| Who owns the patient | Unclear until someone asks | Whoever opens the note | **Nobody until the next nurse acknowledges**, then it is on record |
| Missed handoff | Found out later, if at all | Nothing happens | **Head nurse alerted after 30 minutes** |
| Getting worse | Seen on the next paper round | Numbers in a table | **NEWS2 worked out on save**, bed turns red, alert raised |
| Doses | Ticked on a sheet | Marked given | **Window checked, double dosing refused**, skip needs a reason |
| Proof later | None | An editable log | **CareChain**: any change after handover shows up in amber |
| Needs internet AI | - | Often | **Never**. [Gemini](https://ai.google.dev/gemini-api/docs) is optional, a built-in writer always works |

**Our three USPs, in one line each:**

1. **Acknowledged handoff.** A patient changes hands only when the next nurse signs for them, and the app chases it if nobody does.
2. **Zero-typing SBAR.** The handoff writes itself from vitals, doses and notes already saved during the shift.
3. **CareChain.** Every handoff is sealed with a SHA-256 fingerprint at handover and checked again when it is opened, so a quiet edit can't hide.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Screens

These are screenshots of the real app running at [`localhost:8080`](http://localhost:8080) with the demo ward. All names are made up.

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/s01_login.png" alt="Sign in page"><br><b>Sign in.</b> One page for all four roles. The role must match the account.</td>
    <td width="50%"><img src="docs/screenshots/s04_patient_chart.png" alt="Patient chart"><br><b>Patient chart.</b> Ramesh Kumar, Bed 7: score 7, high risk, with gauge and trend.</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/s06_medicine_round.png" alt="Medicine round"><br><b>Medicine round.</b> Overdue in amber with minutes late. Given or Skip on every row.</td>
    <td><img src="docs/screenshots/s07_skip_dose.png" alt="Skip a dose"><br><b>Skip a dose.</b> One of four reasons must be chosen before it saves.</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/s08_handoff_submit.png" alt="Outgoing handoff"><br><b>Outgoing handoff.</b> SBAR already filled in from the shift, marked critical, ready to send.</td>
    <td><img src="docs/screenshots/s09_handoff_incoming.png" alt="Incoming handoff"><br><b>Incoming handoff.</b> Critical first. 3 of 5 accepted, each with its time.</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/s11_dashboard.png" alt="Head nurse dashboard"><br><b>Head nurse dashboard.</b> Charts drawn as SVG from Java, no chart library.</td>
    <td><img src="docs/screenshots/s10_alerts.png" alt="Alerts"><br><b>Alerts.</b> High scores in red, overdue doses and late handoffs in amber.</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/s05_vitals_error.png" alt="Wrong vitals"><br><b>Wrong input caught.</b> SpO2 of 120 and 98.6 (Fahrenheit) are stopped. Nothing is saved.</td>
    <td><img src="docs/screenshots/s13_audit.png" alt="Audit log"><br><b>Audit log.</b> Every vitals entry, dose and handoff, with user and time.</td>
  </tr>
</table>

### Small things that make it feel alive

The patient's name glides from the bed card into the chart page (cross-document [View Transitions](https://developer.mozilla.org/en-US/docs/Web/API/View_Transition_API)). Cards rise in one after another, numbers count up, the gauge and trend line draw themselves, critical beds carry a live ECG trace, and accepting a handoff passes a small baton across the card. A heartbeat trace runs along the sidebar on every page, like a ward monitor. On the CareChain tab the chain links snap together, the latest hash types itself out and the rows slide in; if the chain is broken, a link snaps loose and turns amber. Everything except the sidebar heartbeat switches off for users who ask their system for reduced motion.

<p align="right"><a href="#top">Back to top ↑</a></p>

## How it works

```mermaid
flowchart LR
    A[Nurse saves vitals] --> B[NEWS2 worked out in Java]
    B --> C{Score 5 or more?}
    C -- yes --> D[Alert raised at once]
    C -- no --> E[Bed colour updated]
    D --> E
    E --> F[Doses given or skipped<br>during the shift]
    F --> G[30 min before shift end:<br>SBAR filled in]
    G --> H[Outgoing nurse checks<br>and submits]
    H --> I{Incoming nurse}
    I -- unclear --> J[Asks a question] --> H
    I -- clear --> K[Acknowledges:<br>now in charge]
    I -- no reply in 30 min --> L[Head nurse alerted]
```

### The rules, in plain Java

| Rule | How it works |
| --- | --- |
| **NEWS2 score** | Six readings each get 0 to 3 points, plus 2 if on oxygen. 0 to 4 low, a 3 in any one reading low to medium, 5 to 6 medium, 7 or more high. |
| **Dose window** | Due from 30 minutes before its time to 30 minutes after, then overdue. Not given after 4 hours, it is marked missed. |
| **Handoff timing** | Opens 30 minutes before shift end. Submitted after shift end is marked late. Not acknowledged 30 minutes into the next shift, the head nurse is alerted. |
| **Shifts** | Morning 08:00 to 14:00, Evening 14:00 to 20:00, Night 20:00 to 08:00. |
| **Safe doses** | The dose row is locked while it is marked ([`PESSIMISTIC_WRITE`](backend/src/main/java/com/carerelay/repository/DoseRepository.java)), so two nurses can never give the same dose twice. |
| **Safe logins** | BCrypt passwords. Five wrong tries lock the account for 15 minutes, and the page says how many tries are left. |

These rules live in the [`core`](backend/src/main/java/com/carerelay/core/) package with no Spring code at all, so they are easy to read and test.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Architecture

```mermaid
flowchart TB
    U[Browser: phone, tablet or ward PC] --> S[Spring Security<br>login, BCrypt, 4 roles]
    S --> C[8 controllers + Thymeleaf pages]
    C --> SV[Service layer<br>NEWS2 · doses · handoff · alerts · audit]
    SV --> CORE[core: plain Java rules]
    SV --> L[LedgerService<br>CareChain blocks]
    L --> R
    SV --> R[Spring Data JPA<br>8 repositories]
    R --> DB[(MySQL<br>H2 in memory for the demo)]
    J[AlertJobs<br>every 60 s] --> SV
    SV -. optional .-> G[Gemini API<br>shift summary]
    SV --> P[OpenPDF<br>handoff PDF]
```

| Layer | What it is |
| --- | --- |
| **Interface** | Thymeleaf pages rendered on the server, one CSS file and a small [`motion.js`](backend/src/main/resources/static/js/motion.js). Works in any browser, no build step. |
| **Security** | Spring Security with BCrypt, role checks on every URL, role match at login, account lock after 5 tries, remember me. |
| **Web** | 8 controllers and a [`@ControllerAdvice`](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-advice.html) that gives every page the shift, the clock and badge counts, and friendly error pages. |
| **Services** | Ward rules, the medicine round, the handoff workflow, alerts, audit log, PDF and summary. |
| **Core** | [`News2Calculator`](backend/src/main/java/com/carerelay/core/News2Calculator.java), [`Vitals`](backend/src/main/java/com/carerelay/core/Vitals.java), [`DoseWindow`](backend/src/main/java/com/carerelay/core/DoseWindow.java), [`HandoffRules`](backend/src/main/java/com/carerelay/core/HandoffRules.java), [`Shift`](backend/src/main/java/com/carerelay/core/Shift.java), [`SbarBuilder`](backend/src/main/java/com/carerelay/core/SbarBuilder.java), [`SummaryWriter`](backend/src/main/java/com/carerelay/core/SummaryWriter.java), [`ChartMath`](backend/src/main/java/com/carerelay/core/ChartMath.java), [`HashChain`](backend/src/main/java/com/carerelay/core/HashChain.java). Plain Java. |
| **Data** | 8 tables through Spring Data JPA: `users`, `patients`, `vitals`, `doses`, `handoffs`, `alerts`, [`audit_log`](backend/src/main/java/com/carerelay/model/AuditEntry.java), [`care_chain`](backend/src/main/java/com/carerelay/model/LedgerBlock.java). |
| **Jobs** | [`AlertJobs`](backend/src/main/java/com/carerelay/scheduler/AlertJobs.java) runs every 60 seconds: overdue doses, missed doses, late handoffs. |

### The summary is optional, never required

The Summary button calls the Gemini API if [`GEMINI_API_KEY`](https://aistudio.google.com/apikey) is set. If there is no key, or the call fails, [`SummaryWriter`](backend/src/main/java/com/carerelay/core/SummaryWriter.java) builds the summary in Java from the same records. The handoff never waits on an outside service.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Backend

All backend code lives in the [`backend/`](backend/) folder.

**Its role, in one line:** the backend is the part that decides. The browser only shows pages and sends forms. Every rule (the NEWS2 score, when a dose is due, when a handoff is late), every permission check, every save to the database and every alert happens on the server, in Java. A nurse can't skip a rule by changing something in the browser, because the browser never makes the decision.

### What the backend is responsible for

| Job | What it does | Where in the code |
| --- | --- | --- |
| **Who you are** | Checks email and password (BCrypt), checks the role chosen at login, locks an account after 5 wrong tries, keeps the session | [`config/SecurityConfig`](backend/src/main/java/com/carerelay/config/SecurityConfig.java), [`service/UserService`](backend/src/main/java/com/carerelay/service/UserService.java), [`service/LoginAttempts`](backend/src/main/java/com/carerelay/service/LoginAttempts.java) |
| **What you may open** | Checks every request: [`/admin`](backend/src/main/java/com/carerelay/web/AdminController.java) needs Admin, [`/dashboard`](backend/src/main/java/com/carerelay/web/DashboardController.java) needs Head Nurse or Admin, the handoff pages need Nurse, every other page needs a signed-in user. Only the nurse who gave a handoff can answer its question | [`config/SecurityConfig`](backend/src/main/java/com/carerelay/config/SecurityConfig.java), [`service/HandoffService`](backend/src/main/java/com/carerelay/service/HandoffService.java) |
| **Ward rules** | NEWS2 score and risk, dose window, handoff timing, shifts, SBAR text | [`core/`](backend/src/main/java/com/carerelay/core/) (plain Java, no Spring) |
| **Business steps** | Save vitals, give or skip a dose, prepare, submit, question and acknowledge a handoff, resolve an alert | [`service/`](backend/src/main/java/com/carerelay/service/) |
| **Safe saving** | Each step runs in one database transaction; a dose row is locked while it is marked so two nurses can't give it twice | [`service/DoseService`](backend/src/main/java/com/carerelay/service/DoseService.java), [`repository/DoseRepository`](backend/src/main/java/com/carerelay/repository/DoseRepository.java) |
| **Data** | 8 tables through Spring Data JPA: users, patients, vitals, doses, handoffs, alerts, audit_log, care_chain | [`model/`](backend/src/main/java/com/carerelay/model/), [`repository/`](backend/src/main/java/com/carerelay/repository/) |
| **Tamper evidence** | Chains every audit entry and every handoff seal into CareChain, and checks the whole chain on demand | [`core/HashChain`](backend/src/main/java/com/carerelay/core/HashChain.java), [`service/LedgerService`](backend/src/main/java/com/carerelay/service/LedgerService.java) |
| **Watching the clock** | A job every 60 seconds raises overdue-dose alerts, marks doses missed after 4 hours and flags handoffs not acknowledged in 30 minutes | [`scheduler/AlertJobs`](backend/src/main/java/com/carerelay/scheduler/AlertJobs.java) |
| **Records** | Writes every action to the audit log; builds the handoff PDF | [`service/AuditService`](backend/src/main/java/com/carerelay/service/AuditService.java), [`service/HandoffPdfService`](backend/src/main/java/com/carerelay/service/HandoffPdfService.java) |
| **Summary** | Calls the Gemini API if a key is set, otherwise writes the summary itself | [`service/AiSummaryService`](backend/src/main/java/com/carerelay/service/AiSummaryService.java), [`core/SummaryWriter`](backend/src/main/java/com/carerelay/core/SummaryWriter.java) |
| **Pages** | Fills Thymeleaf templates with data and sends finished HTML to the browser | [`web/`](backend/src/main/java/com/carerelay/web/) controllers, [`templates/`](backend/src/main/resources/templates/) |

### What happens when a nurse saves vitals

```mermaid
sequenceDiagram
    participant B as Browser
    participant S as Spring Security
    participant C as PatientController
    participant V as VitalService
    participant N as News2Calculator
    participant DB as Database
    participant A as AlertService
    B->>S: POST /patients/7/vitals
    S->>S: Signed in? Allowed role?
    S->>C: Request passes
    C->>C: Check every field (@Valid, Vitals.problems)
    alt A value is wrong
        C-->>B: Same page, amber message under the field, nothing saved
    else All values fine
        C->>V: record(patient, vitals, nurse)
        V->>N: score(vitals)
        N-->>V: 7, HIGH
        V->>DB: Save reading with score (one transaction)
        V->>A: Score is high, raise alert
        V->>DB: Audit log entry
        C-->>B: Redirect to chart with the new gauge and trend
    end
```

### Routes

All pages are server-rendered. Every form is a normal `POST` with a CSRF token, and after a `POST` the server redirects to a page (so refreshing never submits twice).

| Method | Path | What it does | Who |
| --- | --- | --- | --- |
| GET | [`/login`](backend/src/main/java/com/carerelay/web/LoginController.java) | Sign in page | Everyone |
| POST | [`/login`](backend/src/main/java/com/carerelay/web/LoginController.java) | Checks email, password and role | Everyone |
| POST | [`/logout`](backend/src/main/java/com/carerelay/web/LoginController.java) | Signs out | Signed in |
| GET | [`/`](/) | Ward board, 12 beds by risk | All roles |
| GET | [`/patients`](backend/src/main/java/com/carerelay/web/PatientController.java) | Patient list and search | All roles |
| GET | [`/patients/{id}`](backend/src/main/java/com/carerelay/web/PatientController.java) | Patient chart: gauge, trend, readings | All roles |
| POST | [`/patients/{id}/vitals`](backend/src/main/java/com/carerelay/web/PatientController.java) | Save a set of vitals, score it, raise alerts | All roles |
| GET | [`/medicines`](backend/src/main/java/com/carerelay/web/MedicineController.java) | Medicine round: overdue, due, upcoming | All roles |
| POST | [`/medicines/{id}/give`](backend/src/main/java/com/carerelay/web/MedicineController.java) | Mark a dose given (row locked) | All roles |
| POST | [`/medicines/{id}/skip`](backend/src/main/java/com/carerelay/web/MedicineController.java) | Skip a dose with a reason | All roles |
| GET | [`/handoff`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Outgoing nurse's handoffs, SBAR filled in | Nurse |
| POST | [`/handoff/{id}/save`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Save the SBAR; with `action` = `summary`, `rebuild` or `submit` | Nurse |
| POST | [`/handoff/{id}/answer`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Answer the next nurse's question | Nurse |
| GET | [`/handoff/incoming`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Incoming nurse's list, critical first | Nurse |
| POST | [`/handoff/{id}/ack`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Acknowledge a patient, become the nurse in charge | Nurse |
| POST | [`/handoff/{id}/ask`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Send a question back before accepting | Nurse |
| GET | [`/handoff/{id}/pdf`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Download the handoff as PDF, with its CareChain proof printed at the bottom | Signed in |
| GET | [`/alerts`](backend/src/main/java/com/carerelay/web/AlertController.java) | Open alerts | All roles |
| POST | [`/alerts/{id}/resolve`](backend/src/main/java/com/carerelay/web/AlertController.java) | Mark an alert resolved | All roles |
| GET | [`/dashboard`](backend/src/main/java/com/carerelay/web/DashboardController.java) | Head nurse dashboard with charts | Head Nurse, Admin |
| GET | [`/admin`](backend/src/main/java/com/carerelay/web/AdminController.java) | Staff, beds and audit log | Admin |
| GET | [`/admin?tab=chain`](backend/src/main/java/com/carerelay/web/AdminController.java) | CareChain: checks every block and every audit entry, shows the latest hash | Admin |

### Why the backend renders the pages

We chose server-rendered pages (Thymeleaf) over a separate front end with a JSON API. The whole app is one Java project, one build and one deploy, the role checks and the data sit on the same server, and pages load fast on old ward computers because there is no big JavaScript bundle. The small [`motion.js`](backend/src/main/resources/static/js/motion.js) only adds animations; nothing breaks if it doesn't load.

<p align="right"><a href="#top">Back to top ↑</a></p>

## CareChain: blockchain for the handoff

**The problem it solves.** The biggest fear with digital records is that something changes and nobody notices. In real systems, notes have disappeared, corrected vitals have been overwritten, and after an incident nobody can prove what was actually handed over (see [Research](#research)). A normal audit log doesn't fix this, because anyone with database access can edit the log too.

**The idea.** CareChain borrows the one part of blockchain that matters here: **every record is chained to the one before it by a SHA-256 hash.** Change any old record and every link after it breaks. There is no cryptocurrency, no mining and no outside network: one hospital server keeps the chain, so it is fast and free.

```mermaid
flowchart LR
    G["Genesis<br>000…000"] --> B1["Block #1<br>Handoff #7 sealed<br>prev: 000…<br>hash: ab52…"]
    B1 --> B2["Block #2<br>Handoff #8 sealed<br>prev: ab52…<br>hash: e4ef…"]
    B2 --> B3["Block #3<br>Vitals recorded<br>prev: e4ef…<br>hash: f290…"]
    B3 --> B4["Block #4<br>Handoff #7 received<br>prev: f290…<br>hash: 0fa3…"]
```

**What gets a block**

| When | Block | What its hash covers |
| --- | --- | --- |
| Any audited action (vitals, dose given or skipped, alert resolved, question, answer) | One block per audit entry | Every column of the audit row |
| Outgoing nurse submits a handoff | [`HANDOFF_SEALED`](backend/src/main/java/com/carerelay/service/LedgerService.java) | Patient, shift, both nurses, all four SBAR parts, summary, pending tasks, critical flag |
| Incoming nurse acknowledges | [`HANDOFF_RECEIVED`](backend/src/main/java/com/carerelay/service/LedgerService.java) | The same text again, so both nurses have signed for exactly the same handoff |

**What it catches** (tested on the running app by editing the database directly):

| Tampering | What CareRelay shows |
| --- | --- |
| A handoff's text is changed after it was handed over | The incoming nurse sees *"Changed after it was handed over. Ask the outgoing nurse before accepting."* instead of the green seal |
| An audit entry is edited or deleted | Admin → CareChain says *"Chain broken at block #8: audit entry #4 was edited after it was written"* |
| A block is edited, deleted or re-hashed | The chain check names the first broken block |
| A printed handoff is compared later | The PDF carries the block number and fingerprint, so the paper copy can be checked against the chain |

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/s15_seal_warning.png" alt="Incoming handoff with a CareChain warning"><br><b>Seal check.</b> Bed 3 was edited in the database after handover, so it shows a warning; Bed 4 shows its green seal.</td>
    <td width="50%"><img src="docs/screenshots/s14_carechain.png" alt="CareChain admin tab"><br><b>Chain check.</b> After an audit row was edited, the admin sees exactly which block broke.</td>
  </tr>
</table>

**Its honest limit.** Someone with full database access could rewrite the *whole* chain from the start. That is why the CareChain tab shows the latest hash: write it down or print it at the end of each day, and a rewritten chain will no longer end in it. Sending that hash to a public timestamping service each day would close the gap completely; that is future work.

The chain logic is plain Java in [`HashChain.java`](backend/src/main/java/com/carerelay/core/HashChain.java) with 6 JUnit tests; [`LedgerService.java`](backend/src/main/java/com/carerelay/service/LedgerService.java) connects it to the app.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Results

What we measured on the finished app:

| Check | Result |
| --- | --- |
| JUnit tests on the ward rules (NEWS2, dose window, handoff timing, shifts, wrong input, SBAR) | **10 of 10 pass** |
| JUnit tests on CareChain (linking, edits, re-hashing, deletion, fingerprints) | **6 of 6 pass** |
| Handoff text edited in the database after handover | Caught: warning shown to the incoming nurse |
| Audit entry edited in the database | Caught: chain check names the broken block |
| Wrong vitals (SpO2 120, temperature 98.6, empty fields) | Caught with a message under each field, nothing saved |
| Same dose marked by two nurses | Second one refused with the name of who gave it |
| Nurse opening [`/admin`](backend/src/main/java/com/carerelay/web/AdminController.java) or [`/dashboard`](backend/src/main/java/com/carerelay/web/DashboardController.java); doctor or admin opening [`/handoff`](backend/src/main/java/com/carerelay/web/HandoffController.java) | Blocked with a 403 |
| Gemini key removed | Summary still made by the built-in writer |
| Fresh start | Demo ward of 12 beds and 11 patients loaded every time |
| Printed handoff PDF | Opens for every signed-in role and carries the CareChain block and fingerprint |
| Skip a dose without a reason | Not allowed: a reason must be picked |

### Every page, every role, every screen size

We opened every page as each of the five demo users at three screen sizes and looked for anything spilling off the screen, cut-off buttons and server errors.

| Screen | Width | Pages checked | Result |
| --- | --- | --- | --- |
| Laptop | 1366 px | All pages × 5 users | Clean |
| Tablet | 768 px | All pages × 5 users | Clean, sidebar becomes an icon bar |
| Phone | 390 px | All pages × 5 users | Clean, panels stack, tables scroll on their own |

### Every action, clicked through

| Action | What we checked | Result |
| --- | --- | --- |
| Save vitals | Bad values rejected, good values saved, NEWS2 updated | Pass |
| Give a dose | Count of due doses drops, toast shown | Pass |
| Skip a dose | Reason required, logged | Pass |
| Build summary | SBAR filled in from the chart | Pass |
| Submit handoff | "Ramesh Kumar handed over to Priya Sharma" | Pass |
| Acknowledge | "You are now looking after Sunita Devi", signed on CareChain | Pass |
| Resolve alert | Alert closes, audit entry written | Pass |
| Search, logout, missing patient | Works, and a friendly 404 page | Pass |

### What we fixed after testing

| Found | Fixed |
| --- | --- |
| Pages spilled sideways on phones and tablets | Full small-screen layout |
| Handoff pages could be opened by non-nurses by typing the address | Handoff pages are nurse-only |
| "Recommendation" broke across two lines in the PDF | Wider label column |
| A skip reason was ticked by default | Nurse must pick one |
| Buttons cut off on small screens | They wrap instead |


Sample output of the SBAR builder, straight from the tests:

```
S: Ramesh Kumar, 64 M, Bed 7. NEWS2 rose from 3 to 7 (HIGH risk).
B: Admitted with pneumonia. Allergies: Penicillin.
A: Last vitals: RR 22, SpO2 94% on oxygen, BP 112, pulse 96, temp 38.2 C. Not given: Paracetamol 500 mg at 12:00.
R: Recheck SpO2 at 14:30.
```

<p align="right"><a href="#top">Back to top ↑</a></p>

## What we state openly

- **Not used in a real hospital.** All patients and staff are demo data. It has not been tested with nurses on a real shift.
- **Vitals are typed in.** Reading them from bedside monitors is future work.
- **Patients and medicine schedules come from the demo data.** Screens to admit a patient or for a doctor to add orders are not built yet.
- **One ward.** The demo has Ward 3B with 12 beds.
- **No speed or load numbers.** We have not load-tested it, so we don't quote any.
- **CareChain runs on one server.** It proves records weren't changed after the fact, but someone with full database access could rebuild the whole chain; comparing with a printed daily hash catches that.
- **The free hosting sleeps.** On [Render's free plan](https://render.com/docs/free) the first page after a quiet spell takes about a minute.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Run it yourself

Needs **Java 17 or newer** and **Maven**.

```bash
git clone https://github.com/Am-berneal/carerelay.git
cd carerelay/backend
mvn spring-boot:run
```

Open **http://localhost:8080**. Every account uses the password **care123**:

| Login | Role | Use it to |
| --- | --- | --- |
| `anjali@carerelay.in` | Nurse | Record vitals, give doses, send a handoff |
| `priya@carerelay.in` | Nurse | Receive and acknowledge the handoff |
| `kuldeep@carerelay.in` | Head Nurse | Dashboard and alerts |
| `mehta@carerelay.in` | Doctor | Charts and high score alerts |
| `admin@carerelay.in` | Admin | Staff, beds, audit log and CareChain |

Run the tests:

```bash
mvn test
```

Use MySQL instead of the built-in H2 database:

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

It reads [`DB_URL`](#run-it-yourself), [`DB_USER`](#run-it-yourself) and [`DB_PASSWORD`](#run-it-yourself), and creates the `carerelay` database if it is missing.

Optional Gemini summary:

```bash
export GEMINI_API_KEY=your-key        # Windows PowerShell: $env:GEMINI_API_KEY="your-key"
```

<p align="right"><a href="#top">Back to top ↑</a></p>

## Deploy it

The repository is ready to host on [Render](https://render.com): [`render.yaml`](render.yaml) points Render at [`backend/Dockerfile`](backend/Dockerfile).

1. Sign in to [render.com](https://render.com) with GitHub.
2. Choose **New → Blueprint**, pick this repository and click **Apply**.
3. Wait for the first build (about 5 to 8 minutes) until it shows **Live**, then open the link Render gives.
4. Optional: under **Environment**, add [`GEMINI_API_KEY`](https://aistudio.google.com/apikey) for Gemini summaries.

On the free plan the app sleeps after 15 minutes without visitors, so the first page after that takes about a minute. The demo data resets on every restart.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Research

Before and after building, we checked what nurses actually complain about and what similar open-source projects are working on. Full notes and sources: [`docs/RESEARCH.md`](docs/RESEARCH.md).

- **Top nurse complaints (last year):** charting the same thing twice, screens out of step with the shift, too many pop-up alerts, data silently dropped or overwritten, and no real handoff tool. CareRelay answers all but data from other hospitals ([FHIR](https://hl7.org/fhir/), future work).
- **Open-source issues:** of 7 open issues we found in similar projects, 4 were fixed during December 2026; checking a given dose against the order ([CARE](https://github.com/ohcnetwork/care)) is still open.
- **CARE's roadmap** plans a handover chart and a NEWS2 calculator but its recent code work is elsewhere; CareRelay already has both.

<p align="right"><a href="#top">Back to top ↑</a></p>

## Tech stack

| Part | Used |
| --- | --- |
| Language | [Java 17](https://openjdk.org/projects/jdk/17/) |
| Framework | [Spring Boot 3.3](https://spring.io/projects/spring-boot), [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html) |
| Security | [Spring Security](https://spring.io/projects/spring-security), [BCrypt](https://en.wikipedia.org/wiki/Bcrypt) |
| Data | [Spring Data JPA](https://spring.io/projects/spring-data-jpa), [Hibernate](https://hibernate.org/orm/), [MySQL 8](https://dev.mysql.com/doc/refman/8.0/en/), [H2](https://h2database.com) |
| Pages | [Thymeleaf](https://www.thymeleaf.org), [HTML](https://developer.mozilla.org/en-US/docs/Web/HTML), [CSS](https://developer.mozilla.org/en-US/docs/Web/CSS), a little [JavaScript](https://developer.mozilla.org/en-US/docs/Web/JavaScript); charts drawn as [SVG](https://developer.mozilla.org/en-US/docs/Web/SVG) from Java |
| Tamper evidence | [CareChain](#carechain-blockchain-for-the-handoff): [SHA-256](https://en.wikipedia.org/wiki/SHA-2) [hash chain](https://en.wikipedia.org/wiki/Hash_chain) in plain Java ([`java.security.MessageDigest`](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/security/MessageDigest.html)) |
| Other | [OpenPDF](https://github.com/LibrePDF/OpenPDF), [Gemini API](https://ai.google.dev/gemini-api/docs) (optional), Spring [`@Scheduled`](https://docs.spring.io/spring-framework/reference/integration/scheduling.html) |
| Testing | [JUnit 5](https://junit.org/junit5/) |
| Build and hosting | [Maven](https://maven.apache.org), [Docker](https://www.docker.com), [Render](https://render.com) |

<p align="right"><a href="#top">Back to top ↑</a></p>

## Repository

| Path | What's there |
| --- | --- |
| [`backend/`](backend/) | The Spring Boot app: all Java code, pages, [`pom.xml`](backend/pom.xml) and [`Dockerfile`](backend/Dockerfile). See [`backend/README.md`](backend/README.md) |
| [`backend/src/main/java/com/carerelay/core/`](backend/src/main/java/com/carerelay/core/) | Ward rules in plain Java, and [`HashChain`](backend/src/main/java/com/carerelay/core/HashChain.java) for CareChain |
| [`backend/src/main/java/com/carerelay/model/`](backend/src/main/java/com/carerelay/model/) | 8 entity classes (including [`LedgerBlock`](backend/src/main/java/com/carerelay/model/LedgerBlock.java)) and 5 enums |
| [`backend/src/main/java/com/carerelay/repository/`](backend/src/main/java/com/carerelay/repository/) | 8 Spring Data repositories, including the locked dose query |
| [`backend/src/main/java/com/carerelay/service/`](backend/src/main/java/com/carerelay/service/) | Business logic, alerts, audit, [`LedgerService`](backend/src/main/java/com/carerelay/service/LedgerService.java), PDF, summary, exceptions |
| [`backend/src/main/java/com/carerelay/web/`](backend/src/main/java/com/carerelay/web/) | 8 controllers and the global advice |
| [`backend/src/main/java/com/carerelay/scheduler/`](backend/src/main/java/com/carerelay/scheduler/) | [`AlertJobs`](backend/src/main/java/com/carerelay/scheduler/AlertJobs.java), every 60 seconds |
| [`backend/src/main/java/com/carerelay/config/`](backend/src/main/java/com/carerelay/config/) | Security, password encoder, demo ward data |
| [`backend/src/main/resources/`](backend/src/main/resources/) | Thymeleaf pages, [`app.css`](backend/src/main/resources/static/css/app.css), [`motion.js`](backend/src/main/resources/static/js/motion.js), logo, settings |
| [`backend/src/test/java/`](backend/src/test/java/) | [`CoreRulesTest`](backend/src/test/java/com/carerelay/core/CoreRulesTest.java), [`HashChainTest`](backend/src/test/java/com/carerelay/core/HashChainTest.java) |
| [`docs/RESEARCH.md`](docs/RESEARCH.md) | What nurses complain about, related open-source issues, CARE's roadmap |
| [`docs/screenshots/`](docs/screenshots/) | The screenshots used in this README |
| [`render.yaml`](render.yaml) | Render hosting, pointed at [`backend/`](backend/) |

<p align="right"><a href="#top">Back to top ↑</a></p>

## Future scope

- Read vitals straight from bedside monitors
- A mobile app with push alerts
- Voice notes at shift end turned into text
- Admission, transfer and doctor orders from screens
- Link with a hospital's main system using the [FHIR](https://hl7.org/fhir/) standard
- Handoffs between departments, for example ICU to ward
- Send the daily CareChain hash to a public timestamping service, so even a full rewrite of the chain is caught

<p align="right"><a href="#top">Back to top ↑</a></p>

## References

- The Joint Commission, [*Sentinel Event Alert 58: Inadequate hand-off communication*](https://psnet.ahrq.gov/issue/inadequate-hand-communication), 2017
- Royal College of Physicians, [*National Early Warning Score (NEWS) 2*](https://www.rcp.ac.uk/resources/national-early-warning-score-news-2/), 2017
- [Spring Boot](https://docs.spring.io/spring-boot/), [Spring Security](https://docs.spring.io/spring-security/reference/), [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/) and [Thymeleaf](https://www.thymeleaf.org/documentation.html) documentation

<p align="right"><a href="#top">Back to top ↑</a></p>

## Licence

Copyright (c) 2026 [Amberneal Singh](https://github.com/Am-berneal) and Ishaan Garg. All rights reserved.

CareRelay is a course project for UCS553 at [TIET](https://www.thapar.edu). The code is public so our teachers and evaluators can review it. It is **not open source**, and no licence to reuse it is granted.

**You may:**
- read the code and the documents in this repository
- clone it and run it on your own computer to review, test or grade it
- link to this repository or quote short parts of it, with credit to the authors

**Please don't, without our written permission:**
- copy the code, design, screenshots or report into another project, assignment or submission
- host it publicly as your own, or use it for any paid or commercial work
- remove or change the names of the authors

To ask for permission, contact [Amberneal Singh on GitHub](https://github.com/Am-berneal).

**Not for real patients.** CareRelay is a student prototype, not a certified medical device. Every patient, staff member and record in it is made-up demo data. Do not use it to make decisions about real patient care.

**Third-party parts keep their own licences:**

| Part | Licence |
| --- | --- |
| [Spring Boot](https://github.com/spring-projects/spring-boot), [Spring Security](https://github.com/spring-projects/spring-security), [Spring Data JPA](https://github.com/spring-projects/spring-data-jpa) | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| [Thymeleaf](https://github.com/thymeleaf/thymeleaf) and its Spring Security extras | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| [Hibernate ORM](https://hibernate.org/community/license/) (used through Spring Data JPA) | [LGPL 2.1](https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html) |
| [H2 Database](https://h2database.com/html/license.html) | [MPL 2.0](https://www.mozilla.org/en-US/MPL/2.0/) or [EPL 1.0](https://www.eclipse.org/legal/epl-v10.html) |
| [MySQL Connector/J](https://github.com/mysql/mysql-connector-j) | [GPL 2.0 with the Universal FOSS Exception](https://oss.oracle.com/licenses/universal-foss-exception/) |
| [OpenPDF](https://github.com/LibrePDF/OpenPDF) | [LGPL 2.1](https://www.gnu.org/licenses/old-licenses/lgpl-2.1.html) or [MPL 2.0](https://www.mozilla.org/en-US/MPL/2.0/) |
| [JUnit 5](https://github.com/junit-team/junit5) | [EPL 2.0](https://www.eclipse.org/legal/epl-2.0/) |
| [Inter](https://rsms.me/inter/) font | [SIL Open Font Licence 1.1](https://openfontlicense.org) |
| [Material Symbols](https://fonts.google.com/icons) icons | [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0) |
| [NEWS2](https://www.rcp.ac.uk/resources/national-early-warning-score-news-2/) scoring rules | © Royal College of Physicians 2017, used with acknowledgement as the RCP asks |
