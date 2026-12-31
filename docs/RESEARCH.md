# Research: what nurses and hospital software projects struggle with

Done on 31 December 2026 to check that CareRelay solves real problems, and to find where it could help other open-source projects. Sources are linked; figures are the sources' own.

## 1. What nurses complain about most (December 2025 to December 2026)

| Rank | Complaint | Evidence |
| --- | --- | --- |
| 1 | **Charting the same thing twice, and charting taking over the shift** | KLAS (Dec 2025): duplicate documentation is the top complaint, named by 60% of nurses, mostly about flowsheets. KLAS (Jun 2026): only 12% of organisations got an "elite" EHR score from their nurses, against 22% from physicians. |
| 2 | **Screens that don't follow the shift** | A 2026 survey of 1,154 nurses: 72% said the order of documentation screens doesn't match how a shift goes, and 68% fill in duplicate flowsheets or care plans every week. |
| 3 | **Too many pop-up alerts** | Valley Children's (May 2026) cut alert volume by 52% after finding staff closing pop-ups by reflex. |
| 4 | **Data silently dropped or overwritten** | OpenEMR issues #15868 (re-saving a questionnaire overwrote vitals a clinician had corrected) and #14944 (imports skipped vitals, allergies and procedures). |
| 5 | **Safety failures in big rollouts** | VA staff (Dec 2025) reported patient notes disappearing and wrong doses on the new Oracle Health system; a VA physicians' association asked Congress (Oct 2026) to pause further rollouts. |
| 6 | **No real handoff tool, and no say in the design** | Black Book (2025): nurses ask for integrated handoff tools, and few feel included in EHR design. |

Sources: [KLAS via HIT Consultant, Dec 2025](https://hitconsultant.net/2025/12/17/40-of-nurses-planning-to-quit-how-streamlined-ehr-workflows-can-save-the-profession/) · [KLAS Clinician EHR Experience 2026](https://klasresearch.com/archcollaborative/report/clinician-ehr-experience-2026/723) · [Becker's: invisible digital work](https://www.beckershospitalreview.com/digital-health/clinicians-lose-30-minutes-a-day-to-invisible-digital-work/) · [Children's Hospital Association, May 2026](https://www.childrenshospitals.org/news/childrens-hospitals-today/2026/05/how-one-hospital-reduced-emr-alerts-by-52) · [Spokesman-Review, Dec 2025](https://spokesman.com/stories/2025/dec/03/va-staff-flag-dangerous-errors-ahead-of-new-health) · [GovExec, Nov 2026](https://www.govexec.com/technology/2026/11/va-physicians-dentists-association-pause-new-health-record-system-rollouts/416975/) · [Black Book, 2025](https://www.accessnewswire.com/newsroom/en/healthcare-and-pharmaceutical/nurses-continue-to-name-ehrs-a-top-driver-of-burnout-and-resignation-1027609)

### How CareRelay answers them

| Complaint | CareRelay |
| --- | --- |
| Charting twice | The SBAR handoff is filled in from what was already charted |
| Screens out of step with the shift | Board, then medicine round, then handoff, in the order a shift runs |
| Too many alerts | Alerts only for a high NEWS2 score, an overdue dose or a late handoff |
| Data silently changed | **CareChain** (below): any change made outside the app is caught and shown |
| No handoff tool | SBAR handoff with acknowledgement and questions |
| Missing data from other hospitals | Not solved yet: FHIR is in Future scope |

## 2. Open issues in similar open-source projects

Checked against each project's git history on 31 December 2026 (GitHub's issue pages could not be read, so comment dates are not included).

| Issue | Problem | State |
| --- | --- | --- |
| [OpenEMR #15868](https://github.com/openemr/openemr/issues/15868) | Re-saving a questionnaire overwrote vitals a clinician corrected | Fixed, PR #15871 merged 6 Dec 2026 |
| [OpenEMR #14944](https://github.com/openemr/openemr/issues/14944) | Import skipped vitals, allergies and procedures | Fixed, PR #14945 merged 30 Oct 2026 |
| [CARE #16966](https://github.com/ohcnetwork/care_fe/issues/16966) | Vitals charts blank instead of "No data available" | Fixed, PR #16967 merged 23 Nov 2026 |
| [Dearly #9](https://github.com/RainyinSaiGon/Dearly/issues/9) | Missed doses never noticed | Fixed, merged 29 Dec 2026 |
| [CARE AI issues #4](https://github.com/ohcnetwork/care_ai_issues/issues/4) | A given dose is not checked against the order | **Open, not started**; repo active |
| [CARE #16940](https://github.com/ohcnetwork/care_fe/issues/16940) | Patient age a day off in timezones behind UTC | Probably open; no fix found |
| [CareConnect #330](https://github.com/Karthikkk-24/CareConnect/issues/330) | Nurse "Vitals" buttons go to the wrong place | Repo inactive since 18 Aug 2026 |

## 3. What CARE's roadmap says versus what it builds

CARE (Open Healthcare Network) has no roadmap file in its code. Its website sets these priorities: looking after the project through a foundation (release discipline, documentation, security, standards), a small stable core with add-ons, FHIR R5 and other health-data standards, and AI in three stages that are always reviewed by a person. Stage 1 includes a handover chart; stage 2 includes score calculators such as NEWS2 and drug safety alerts.

In the front-end code since 1 October 2026 (about 520 changes), most work went to tests (about 90), medicines (about 27), labs (about 24) and billing (about 20). Nursing, handover and NEWS2 had almost none.

**Takeaway:** a handover chart and a NEWS2 calculator are exactly what CARE plans and hasn't built in that code yet, and CareRelay already has both.

Sources: [OHC: why open healthcare needs a foundation](https://dependabot-npm-and-yarn-tar-nhf7.ohc-homepage.pages.dev/blog/why-open-healthcare-needs-a-foundation) · [CARE AI](https://dependabot-npm-and-yarn-tar-nhf7.ohc-homepage.pages.dev/product/care-ai) · [CARE Core](https://dependabot-npm-and-yarn-tar-nhf7.ohc-homepage.pages.dev/product/care-core). These pages were read from a preview copy of ohc.network, so they may change.
