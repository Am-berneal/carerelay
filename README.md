<p align="center">
  <img src="src/main/resources/static/images/logo-full.png" alt="CareRelay logo" width="320">
</p>

<h1 align="center">CareRelay</h1>

<p align="center">
  <b>Every shift, every patient, safely handed over.</b><br>
  A nurse shift handoff and patient care system for hospital wards, built fully in Java.<br>
  It scores every set of vitals, tracks every dose and turns every shift change into a handoff the next nurse must accept.
</p>

<p align="center">
  <a href="#live-demo">Live demo</a> ·
  <a href="#what-it-does">What it does</a> ·
  <a href="#screens">Screens</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#results">Results</a> ·
  <a href="#run-it-yourself">Run it</a>
</p>

<p align="center">
  <img src="docs/screenshots/s03_ward_board.png" alt="CareRelay ward board: 12 beds coloured by NEWS2 risk, two critical beds in red" width="860">
</p>

Built for **UCS553 Enterprise Web Application** at Thapar Institute of Engineering and Technology, Patiala.
Team: **Amberneal Singh** (1024030617) and **Ishaan Garg** (1024030604), subgroup 3C44. Guide: **Vikramjit Singh Bhathal**, Assistant Professor, CSED.

**Status, in one line.** The full application is built and runs with one command: login with four roles, ward board, patient chart with NEWS2, medicine round, SBAR handoff with acknowledgement, alerts, dashboard and audit log. It runs on demo ward data and has not been used in a real hospital. Everything below that is not built is marked so.

---

## The problem

In a hospital ward, nurses change shift two or three times a day. At every change, the outgoing nurse tells the next one about each patient, usually by talking at the nurses' station or from a paper register. When the ward is busy, three things keep happening:

| | |
| --- | --- |
| **Details get missed** | An allergy, a dose that was not given, a report that is still pending. Every nurse hands over in a different way. |
| **Warning signs are seen late** | Vitals sit on paper charts, so a patient who is slowly getting worse is noticed only when it is serious. |
| **Nothing is recorded** | If something goes wrong, nobody can check what was handed over, by whom and when. |

The Joint Commission found that communication failures were part of **30%** of malpractice claims, and receiving nurses judged **37%** of handoffs as unsuccessful (Sentinel Event Alert 58, 2017). The shift change is one of the riskiest moments in patient care.

## The idea

The name comes from a relay race. **Care is the baton.** A patient is handed over only when the next nurse actually takes it.

CareRelay gives every patient one live chart, scores every set of vitals with NEWS2, tracks every dose, and fills in the handoff from what was already recorded. The outgoing nurse only checks and submits. The incoming nurse reads, can ask a question, and must acknowledge each patient. If nobody does within 30 minutes, the head nurse is alerted.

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

### Four roles, one shared record

| Role | Sees and does |
| --- | --- |
| **Nurse** | Ward board, charts, vitals, medicine round, sends and receives handoffs |
| **Head Nurse** | Everything on the ward plus the dashboard, alerts and handoff PDFs |
| **Doctor** | Ward board, patient charts and high score alerts |
| **Admin** | Staff and beds, the dashboard and the full audit log |

Every page checks the role on the server. A nurse who types `/admin` gets a 403, not just a hidden button.

## Screens

These are screenshots of the real app running at `localhost:8080` with the demo ward. All names are made up.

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

The patient's name glides from the bed card into the chart page (cross-document View Transitions). Cards rise in one after another, numbers count up, the gauge and trend line draw themselves, critical beds carry a live ECG trace, and accepting a handoff passes a small baton across the card. All of it switches off for users who ask their system for reduced motion.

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
| **Safe doses** | The dose row is locked while it is marked (`PESSIMISTIC_WRITE`), so two nurses can never give the same dose twice. |
| **Safe logins** | BCrypt passwords. Five wrong tries lock the account for 15 minutes, and the page says how many tries are left. |

These rules live in the `core` package with no Spring code at all, so they are easy to read and test.

## Architecture

```mermaid
flowchart TB
    U[Browser: phone, tablet or ward PC] --> S[Spring Security<br>login, BCrypt, 4 roles]
    S --> C[8 controllers + Thymeleaf pages]
    C --> SV[Service layer<br>NEWS2 · doses · handoff · alerts · audit]
    SV --> CORE[core: plain Java rules]
    SV --> R[Spring Data JPA<br>7 repositories]
    R --> DB[(MySQL<br>H2 in memory for the demo)]
    J[AlertJobs<br>every 60 s] --> SV
    SV -. optional .-> G[Gemini API<br>shift summary]
    SV --> P[OpenPDF<br>handoff PDF]
```

| Layer | What it is |
| --- | --- |
| **Interface** | Thymeleaf pages rendered on the server, one CSS file and a small `motion.js`. Works in any browser, no build step. |
| **Security** | Spring Security with BCrypt, role checks on every URL, role match at login, account lock after 5 tries, remember me. |
| **Web** | 8 controllers and a `@ControllerAdvice` that gives every page the shift, the clock and badge counts, and friendly error pages. |
| **Services** | Ward rules, the medicine round, the handoff workflow, alerts, audit log, PDF and summary. |
| **Core** | `News2Calculator`, `Vitals`, `DoseWindow`, `HandoffRules`, `Shift`, `SbarBuilder`, `SummaryWriter`, `ChartMath`. Plain Java. |
| **Data** | 7 tables through Spring Data JPA: `users`, `patients`, `vitals`, `doses`, `handoffs`, `alerts`, `audit_log`. |
| **Jobs** | `AlertJobs` runs every 60 seconds: overdue doses, missed doses, late handoffs. |

### The summary is optional, never required

The Summary button calls the Gemini API if `GEMINI_API_KEY` is set. If there is no key, or the call fails, `SummaryWriter` builds the summary in Java from the same records. The handoff never waits on an outside service.

## Results

What we measured on the finished app:

| Check | Result |
| --- | --- |
| JUnit tests on the core rules (NEWS2, dose window, handoff timing, shifts, wrong input, SBAR) | **10 of 10 pass**, 29 checks |
| Wrong vitals (SpO2 120, temperature 98.6, empty fields) | Caught with a message under each field, nothing saved |
| Same dose marked by two nurses | Second one refused with the name of who gave it |
| Nurse opening `/admin` or `/dashboard` | Blocked with a 403 |
| Gemini key removed | Summary still made by the built-in writer |
| Fresh start | Demo ward of 12 beds and 11 patients loaded every time |

Sample output of the SBAR builder, straight from the tests:

```
S: Ramesh Kumar, 64 M, Bed 7. NEWS2 rose from 3 to 7 (HIGH risk).
B: Admitted with pneumonia. Allergies: Penicillin.
A: Last vitals: RR 22, SpO2 94% on oxygen, BP 112, pulse 96, temp 38.2 C. Not given: Paracetamol 500 mg at 12:00.
R: Recheck SpO2 at 14:30.
```

## What we state openly

- **Not used in a real hospital.** All patients and staff are demo data. It has not been tested with nurses on a real shift.
- **Vitals are typed in.** Reading them from bedside monitors is future work.
- **Patients and medicine schedules come from the demo data.** Screens to admit a patient or for a doctor to add orders are not built yet.
- **One ward.** The demo has Ward 3B with 12 beds.
- **No speed or load numbers.** We have not load-tested it, so we don't quote any.
- **The free hosting sleeps.** On Render's free plan the first page after a quiet spell takes about a minute.

## Run it yourself

Needs **Java 17 or newer** and **Maven**.

```bash
git clone https://github.com/YOUR-USERNAME/carerelay.git
cd carerelay
mvn spring-boot:run
```

Open **http://localhost:8080**. Every account uses the password **care123**:

| Login | Role | Use it to |
| --- | --- | --- |
| `anjali@carerelay.in` | Nurse | Record vitals, give doses, send a handoff |
| `priya@carerelay.in` | Nurse | Receive and acknowledge the handoff |
| `kuldeep@carerelay.in` | Head Nurse | Dashboard and alerts |
| `mehta@carerelay.in` | Doctor | Charts and high score alerts |
| `admin@carerelay.in` | Admin | Staff, beds and audit log |

Run the tests:

```bash
mvn test
```

Use MySQL instead of the built-in H2 database:

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

It reads `DB_URL`, `DB_USER` and `DB_PASSWORD`, and creates the `carerelay` database if it is missing.

Optional Gemini summary:

```bash
export GEMINI_API_KEY=your-key        # Windows PowerShell: $env:GEMINI_API_KEY="your-key"
```

## Live demo

Hosted on Render from this repository using the `Dockerfile` and `render.yaml`:

**https://YOUR-APP.onrender.com**

To host your own copy: sign in to [render.com](https://render.com) with GitHub, choose **New → Blueprint**, pick this repository and click **Apply**. The first build takes about 5 to 8 minutes.

## Tech stack

| Part | Used |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.3, Spring MVC |
| Security | Spring Security, BCrypt |
| Data | Spring Data JPA, Hibernate, MySQL 8, H2 |
| Pages | Thymeleaf, HTML, CSS, a little JavaScript; charts drawn as SVG from Java |
| Other | OpenPDF, Gemini API (optional), Spring `@Scheduled` |
| Testing | JUnit 5 |
| Build and hosting | Maven, Docker, Render |

## Repository

| Path | What's there |
| --- | --- |
| `src/main/java/com/carerelay/core/` | The ward rules in plain Java: NEWS2, dose window, handoff timing, shifts, SBAR |
| `src/main/java/com/carerelay/model/` | 7 entity classes and 5 enums |
| `src/main/java/com/carerelay/repository/` | 7 Spring Data repositories, including the locked dose query |
| `src/main/java/com/carerelay/service/` | Business logic, alerts, audit, PDF, summary, exceptions |
| `src/main/java/com/carerelay/web/` | 8 controllers and the global advice |
| `src/main/java/com/carerelay/scheduler/` | `AlertJobs`, every 60 seconds |
| `src/main/java/com/carerelay/config/` | Security, password encoder, demo ward data |
| `src/main/resources/templates/` | Thymeleaf pages |
| `src/main/resources/static/` | `app.css`, `motion.js`, logo |
| `src/test/java/` | `CoreRulesTest` |
| `docs/screenshots/` | The screenshots used in this README |
| `Dockerfile`, `render.yaml` | Hosting |

## Future scope

- Read vitals straight from bedside monitors
- A mobile app with push alerts
- Voice notes at shift end turned into text
- Admission, transfer and doctor orders from screens
- Link with a hospital's main system using the FHIR standard
- Handoffs between departments, for example ICU to ward

## References

- The Joint Commission, *Sentinel Event Alert 58: Inadequate hand-off communication*, 2017
- Royal College of Physicians, *National Early Warning Score (NEWS) 2*, 2017
- [Spring Boot](https://docs.spring.io/spring-boot/), [Spring Security](https://docs.spring.io/spring-security/reference/), [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/) and [Thymeleaf](https://www.thymeleaf.org/documentation.html) documentation

## Licence

Copyright (c) 2026 Amberneal Singh and Ishaan Garg. All rights reserved.

This code is public so our teachers and evaluators at TIET can review it. It is a course project, not open source, and no licence to reuse it is granted. Libraries it uses keep their own licences.(Hibernate), Spring Security (BCrypt),
Thymeleaf, H2 / MySQL, OpenPDF, JUnit 5, Maven, Docker.
