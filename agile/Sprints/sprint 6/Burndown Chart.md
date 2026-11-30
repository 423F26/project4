# Burndown Chart — Sprint 6

X-axis: sprint day. Y-axis: in-scope work units remaining (from the Sprint 6 Sprint Backlog).

```mermaid
---
config:
  xyChart:
    width: 800
    height: 400
---
xychart-beta
    title "Sprint 6 Burndown (Ideal vs Actual)"
    x-axis ["D1 11/16", "D2 11/17", "D3 11/18", "D4 11/19", "D5 11/20", "D6 11/21", "D7 11/22", "D8 11/23", "D9 11/24", "D10 11/25"]
    y-axis "Work units remaining" 0 --> 9
    line [9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0, 0.0]
    line [5, 5, 5, 1, 1, 1, 1, 1, 1, 1]
```

*The first line is **Ideal** and the second is **Actual**.*

## How Remaining Work Is Calculated

- A work unit counts as remaining until its status on the Sprint Backlog is set to Complete.
- All 9 work units on the Sprint Backlog are in scope.
- Ideal is a straight line from the scope total (9) down to zero across the 10 sprint days.
- Actual is taken from the date each unit was completed (its commit to `main`).

## Daily Data

| Day | Date | Ideal Remaining | Actual Remaining | Completed That Day |
|:---:|:---:|:---:|:---:|---|
| 1 | 11/16/2026 | 9.0 | 5 | #1, #2, #3, #4 |
| 2 | 11/17/2026 | 8.0 | 5 | — |
| 3 | 11/18/2026 | 7.0 | 5 | — |
| 4 | 11/19/2026 | 6.0 | 1 | #5, #6, #7, #8 |
| 5 | 11/20/2026 | 5.0 | 1 | — |
| 6 | 11/21/2026 | 4.0 | 1 | — |
| 7 | 11/22/2026 | 3.0 | 1 | — |
| 8 | 11/23/2026 | 2.0 | 1 | — |
| 9 | 11/24/2026 | 1.0 | 1 | — |
| 10 | 11/25/2026 | 0.0 | 1 | — |

## Result

1 unit(s) were still open at the end of the sprint: #9 iOS version in SwiftUI (CatPack-iOS), same Firestore data (carried to the next sprint).
