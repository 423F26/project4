# Sprint Goal — Sprint 3

Collected at Sprint Planning, at the start of the sprint.

| | |
|---|---|
| **Sprint** | Sprint 3 of 7 (16-week capstone, 2-week sprints) |
| **Sprint Dates** | 10/7/2026 – 10/16/2026 |
| **Status** | Complete |
| **Team** | Gaige Bache, Garrett Miller |
| **Scrum Master** | Garrett Miller |
| **Product Advisor** | Daniel DeFrance |
| **Product Advisor Approval** |  |

## Goal

> Put real accounts in the app with Firebase sign-in, and harden the v0.5.0 build with a bug check and a security review.

## Why This Goal

- Authentication and a shared backend were descoped from Sprints 1 and 2. Every coach-facing and multi-user feature on the backlog depends on knowing who is signed in, so this could not slip a third time.
- v0.5.0 was the first build other people would try, so the team wanted an independent check for bugs and security problems before the beta.

## Changes During the Sprint

- **Backend API replaced by Firebase.** Instead of writing and hosting our own server API (Product Backlog item 4), the team chose Firebase Authentication and Cloud Firestore. This removes the need to run a server and gives offline sync for free. Sign-in was built this sprint; moving lift data into Firestore was planned for a later sprint.
- **Two units ran past the sprint end.** Google sign-in and the beta documentation were finished on 10/19 and 10/20, in the gap before Sprint 4 planning (see the Burndown Chart).
