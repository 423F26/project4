# Sprint Goal — Sprint 5

Collected at Sprint Planning, at the start of the sprint.

| | |
|---|---|
| **Sprint** | Sprint 5 of 7 (16-week capstone, 2-week sprints) |
| **Sprint Dates** | 11/4/2026 – 11/13/2026 |
| **Status** | Complete |
| **Team** | Gaige Bache, Garrett Miller |
| **Scrum Master** | Garrett Miller |
| **Product Advisor** | Daniel DeFrance |
| **Product Advisor Approval** |  |

## Goal

> Make CatPack team-based: coaches run teams that share workouts, workouts can be sent inside the app, and the first build goes to Google Play.

## Why This Goal

- With rosters now in Firestore, teams can share one roster and one set of workouts across every phone.
- Sending by text or email works but leaves the app; in-app sending puts the workout where the athlete logs it.
- A Play Store build lets the client's athletes install the app without Android Studio.

## Changes During the Sprint

- **Coach accounts need approval.** Instead of anyone choosing "coach" at sign-up, a new user requests it and an admin approves it, so athletes can't give themselves coach powers.
- **Add athlete removed.** Athletes join with a team code and get their own profile, so coaches no longer type rosters in by hand (0.11.0).
