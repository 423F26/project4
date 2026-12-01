# Burndown Chart — Sprint 4

X-axis: sprint day. Y-axis: in-scope work units remaining (from the Sprint 4 Sprint Backlog).

```mermaid
---
config:
  xyChart:
    width: 800
    height: 400
---
xychart-beta
    title "Sprint 4 Burndown (Ideal vs Actual)"
    x-axis ["D1 10/21", "D2 10/22", "D3 10/23", "D4 10/24", "D5 10/25", "D6 10/26", "D7 10/27", "D8 10/28", "D9 10/29", "D10 10/30"]
    y-axis "Work units remaining" 0 --> 10
    line [10.0, 8.9, 7.8, 6.7, 5.6, 4.4, 3.3, 2.2, 1.1, 0.0]
    line [9, 9, 6, 6, 6, 6, 6, 3, 2, 2]
```

*The first line is **Ideal** and the second is **Actual**.*

## How Remaining Work Is Calculated

- A work unit counts as remaining until its status on the Sprint Backlog is set to Complete.
- All 10 work units on the Sprint Backlog are in scope.
- Ideal is a straight line from the scope total (10) down to zero across the 10 sprint days.
- Actual is taken from the date each unit was completed (its commit to `main`).

## Daily Data

| Day | Date | Ideal Remaining | Actual Remaining | Completed That Day |
|:---:|:---:|:---:|:---:|---|
| 1 | 10/21/2026 | 10.0 | 9 | #1 |
| 2 | 10/22/2026 | 8.9 | 9 | — |
| 3 | 10/23/2026 | 7.8 | 6 | #2, #3, #4 |
| 4 | 10/24/2026 | 6.7 | 6 | — |
| 5 | 10/25/2026 | 5.6 | 6 | — |
| 6 | 10/26/2026 | 4.4 | 6 | — |
| 7 | 10/27/2026 | 3.3 | 6 | — |
| 8 | 10/28/2026 | 2.2 | 3 | #5, #6, #7 |
| 9 | 10/29/2026 | 1.1 | 2 | #8 |
| 10 | 10/30/2026 | 0.0 | 2 | — |

## Result

2 unit(s) were still open at the end of the sprint: #9 Google Play Console setup (finished 11/2); #10 Alpha update: teams with join codes, shared cloud roster, Firestore rules (finished 11/3).
