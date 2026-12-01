# Product Backlog — CatPack Capstone (Sprint 6)

Ordered by priority: open work first, completed work at the bottom. Snapshot at the end of Sprint 6.

**34 items:** 22 complete, 5 in progress, 7 not started.

| # | Item | Type | Description | Target Sprint | Status | Notes / Value |
|---|------|------|-------------|---------------|--------|---------------|
| 9 | Coach roster dashboard (multi-athlete view) | Feature | One screen showing every athlete's training status. | Future | 🟡 In Progress | Team roster, charts and leaderboard cover part of this; a risk-sorted view is not built. |
| 10 | Position-group benchmarking | Feature | Compare an athlete's lifts against their position group. | Future | 🟡 In Progress | Position group stored; comparison view not built. |
| 14 | Testing pass and unit tests | Testing | Unit test core logic; test flows on devices. | Ongoing | 🟡 In Progress | 78 JVM unit tests; beta testers on real phones. |
| 15 | Setup documentation / README for reviewers | Documentation | Build/run instructions for instructors and the Product Advisor. | Sprint 7 | 🟡 In Progress | Docs describe 0.11.0 and need updating to 0.15.0. |
| 31 | iOS version on the App Store | Feature | SwiftUI app on the same Firebase backend. | Sprint 6–7 | 🟡 In Progress | Started in Sprint 6. |
| 7 | Weekly training volume aggregation per muscle group | Feature | Sets × reps × weight per muscle group per week. | Future | ⬜ Not Started | Deprioritized in favor of team workouts and sending. |
| 8 | Overtraining / undertraining detection logic | Feature | Compare volume trend against an athlete's own baseline. | Future | ⬜ Not Started | Deprioritized with item 7. |
| 11 | Return-to-baseline tracker | Feature | Flag athletes ramping volume too quickly after time off. | Future | ⬜ Not Started | Deprioritized; depends on item 7. |
| 12 | Exportable / printable coach reports | Feature | A printable summary for a coach. | Future | ⬜ Not Started | Not started. |
| 32 | Exercise instructions (video or diagram) | Feature | Show how to perform each exercise. | Sprint 7 | ⬜ Not Started | Beta tester request. |
| 33 | Workouts-logged count | Feature | Show how many workouts a person has recorded. | Sprint 7 | ⬜ Not Started | Beta tester request. |
| 34 | Final capstone portfolio | Documentation | `docs/PORTFOLIO.md`. | Sprint 7 | ⬜ Not Started |  |
| 1 | Coach & staff needs interview (Sean Herrin, Director of Football S&C) | Research | Validate roster-view, position-group benchmarking, return-to-baseline, and export/report concepts with the intended key user. | Sprint 1 | ✅ Complete | Findings shaped the coach-facing features. |
| 2 | Local vertical slice: log a set, save it, view history | Feature | Log exercise/weight/reps and see it saved and displayed. | Sprint 1–2 | ✅ Complete |  |
| 3 | User accounts / authentication | Feature | Sign-up and sign-in so data is tied to a person. | Sprint 3 | ✅ Complete | Firebase Authentication: email/password and Google sign-in. |
| 4 | Shared cloud database (multi-user) | Feature | Shared data so a team sees the same roster on every phone. | Sprint 4 | ✅ Complete | Alpha update (11/3) moved rosters and sets into Firestore, with security rules. |
| 5 | Workout history view & basic trend charts | Feature | Per-exercise history and a chart of weight over time. | Sprint 2 | ✅ Complete | History tab later replaced by the Workouts tab (Sprint 4). |
| 6 | Estimated 1RM calculation per set (Epley) | Feature | Normalizes strength across rep ranges. | Sprint 2 | ✅ Complete |  |
| 13 | Body-weight-to-lift ratio comparisons | Feature | Fair comparisons across body sizes. | Sprint 2 | ✅ Complete | Pound-for-pound ranking. |
| 16 | Teammate leaderboard | Feature | Rank athletes by best e1RM or pound-for-pound. | Sprint 2 | ✅ Complete |  |
| 17 | Code review agents and v0.5.0 reviews | Testing | Bug check and security review before the beta. | Sprint 3 | ✅ Complete |  |
| 18 | Workouts tab: build and edit workouts | Feature | Coaches build workouts or start from premade ones. | Sprint 4 | ✅ Complete |  |
| 19 | Send workouts to athletes | Feature | Send a workout by text or email. | Sprint 4 | ✅ Complete | Sprint 4 goal. |
| 20 | Sport-specific plans (football, basketball) | Feature | Premade plans by sport, season and week. | Sprint 4 | ✅ Complete | 12-week football progression added in Sprint 5. |
| 21 | Rename to CatPack and publish on Google Play | Release | Unique name, application ID, Play Console listing. | Sprint 5 | ✅ Complete | 0.12.0 Play release build. |
| 22 | Teams with join codes | Feature | Coaches create teams; athletes join with a code. | Sprint 4 | ✅ Complete | Alpha update (11/3). |
| 23 | Coach accounts approved by an admin | Feature | Coach role requested at sign-up, approved by an admin. | Sprint 5 | ✅ Complete |  |
| 24 | In-app workout sending | Feature | Send workouts to teammates and mutual friends inside the app. | Sprint 5 | ✅ Complete |  |
| 25 | Followers and General leaderboard | Feature | Follow other lifters; public leaderboard for General use. | Sprint 5 | ✅ Complete | Follower fixes and search in Sprint 6. |
| 26 | Moderation: account deletion and fake-lift removal | Feature | Admins remove accounts; coaches and staff remove fake lifts. | Sprint 6 | ✅ Complete | Fake-lift removal in 0.15.0. |
| 27 | Privacy policy | Release | Required for the Play Store listing. | Sprint 6 | ✅ Complete |  |
| 28 | Beta user testing | Testing | Collect reports from real users. | Sprint 6 | ✅ Complete | Reports in `docs/user_tests/`. |
| 29 | Cardio tracking | Feature | Log cardio alongside lifts. | Sprint 6 | ✅ Complete |  |
| 30 | Athlete profiles | Feature | Profile page per athlete. | Sprint 6 | ✅ Complete | 0.15.0. |
