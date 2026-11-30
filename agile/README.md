# Agile Records — CatPack

CatPack was built with **Scrum** in **two-week sprints**: seven sprints across the Fall 2026 semester. Each sprint folder holds the same five records:

| Record | What it shows |
|---|---|
| **Sprint Goal** | The goal set at sprint planning, why it was chosen, and changes made during the sprint |
| **Product Backlog** | Every backlog item and its status at the end of the sprint |
| **Sprint Backlog** | The work units pulled into the sprint, with owner and completion date |
| **Burndown Chart** | Ideal vs. actual work remaining for each day of the sprint |
| **Timesheet** | Each developer's work sessions |

**Team:** Gaige Bache, Garrett Miller (Scrum Master) · **Product Advisor:** Daniel DeFrance · **Client:** MSU Football Strength & Conditioning staff

## Sprints

| Sprint | Dates | Goal | Units done / in scope | Records |
|:---:|---|---|:---:|---|
| 1 | 9/9 – 9/18 | Prove the core architecture: log a lift, save it, see it displayed | 6 / 6 | [Goal](Sprints/sprint%201/Sprint%20Goal.md) · [Product](Sprints/sprint%201/Product%20Backlog.md) · [Sprint](Sprints/sprint%201/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%201/Burndown%20Chart.md) · [Time](Sprints/sprint%201/Timesheet.md) |
| 2 | 9/23 – 10/2 | Basic feature framework for demos, plus one working feature | 8 / 8 | [Goal](Sprints/sprint%202/Sprint%20Goal.md) · [Product](Sprints/sprint%202/Product%20Backlog.md) · [Sprint](Sprints/sprint%202/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%202/Burndown%20Chart.md) · [Time](Sprints/sprint%202/Timesheet.md) |
| 3 | 10/7 – 10/16 | Firebase sign-in; bug check and security review of v0.5.0 | 6 / 8 | [Goal](Sprints/sprint%203/Sprint%20Goal.md) · [Product](Sprints/sprint%203/Product%20Backlog.md) · [Sprint](Sprints/sprint%203/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%203/Burndown%20Chart.md) · [Time](Sprints/sprint%203/Timesheet.md) · [Bug Check](Sprints/sprint%203/Bug%20Check%20Report%20-%20v0.5.0.md) · [Security](Sprints/sprint%203/Security%20Review%20-%20v0.5.0.md) |
| 4 | 10/21 – 10/30 | Allow workouts to be sent to players from the coach | 8 / 10 | [Goal](Sprints/sprint%204/Sprint%20Goal.md) · [Product](Sprints/sprint%204/Product%20Backlog.md) · [Sprint](Sprints/sprint%204/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%204/Burndown%20Chart.md) · [Time](Sprints/sprint%204/Timesheet.md) |
| 5 | 11/4 – 11/13 | Team-based app, in-app sending, first Google Play build | 11 / 11 | [Goal](Sprints/sprint%205/Sprint%20Goal.md) · [Product](Sprints/sprint%205/Product%20Backlog.md) · [Sprint](Sprints/sprint%205/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%205/Burndown%20Chart.md) · [Time](Sprints/sprint%205/Timesheet.md) |
| 6 | 11/16 – 11/25 | Ready for real users: beta feedback, privacy policy, cardio, profiles; start iOS | 8 / 9 | [Goal](Sprints/sprint%206/Sprint%20Goal.md) · [Product](Sprints/sprint%206/Product%20Backlog.md) · [Sprint](Sprints/sprint%206/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%206/Burndown%20Chart.md) · [Time](Sprints/sprint%206/Timesheet.md) |
| 7 | 12/2 – 12/11 | App Store submission, docs up to 0.15.0, final portfolio *(planned)* | 0 / 7 | [Goal](Sprints/sprint%207/Sprint%20Goal.md) · [Product](Sprints/sprint%207/Product%20Backlog.md) · [Sprint](Sprints/sprint%207/Sprint%20Backlog.md) · [Burndown](Sprints/sprint%207/Burndown%20Chart.md) · [Time](Sprints/sprint%207/Timesheet.md) |

"Units done" counts work units finished by the sprint's last day. Units that ran a few days past the end are marked on that sprint's backlog and burndown.

## Velocity

```mermaid
---
config:
  xyChart:
    width: 700
    height: 350
---
xychart-beta
    title "Work units completed per sprint"
    x-axis ["Sprint 1", "Sprint 2", "Sprint 3", "Sprint 4", "Sprint 5", "Sprint 6"]
    y-axis "Work units" 0 --> 12
    bar [6, 8, 6, 8, 11, 8]
```

## Releases by sprint

| Sprint | Versions |
|:---:|---|
| 3 | 0.5.0 (reviewed) |
| 4 | 0.7.0, 0.8.0 |
| 5 | 0.10.0, 0.11.0, 0.12.0 (Google Play) |
| 6 | 0.15.0 |
