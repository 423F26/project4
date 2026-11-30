# Burndown Chart — Sprint 3

X-axis: sprint day. Y-axis: in-scope work units remaining (from the Sprint 3 Sprint Backlog).

```mermaid
---
config:
  xyChart:
    width: 800
    height: 400
---
xychart-beta
    title "Sprint 3 Burndown (Ideal vs Actual)"
    x-axis ["D1 10/7", "D2 10/8", "D3 10/9", "D4 10/10", "D5 10/11", "D6 10/12", "D7 10/13", "D8 10/14", "D9 10/15", "D10 10/16"]
    y-axis "Work units remaining" 0 --> 8
    line [8.0, 7.1, 6.2, 5.3, 4.4, 3.6, 2.7, 1.8, 0.9, 0.0]
    line [5, 5, 5, 5, 5, 5, 5, 4, 4, 2]
```

*The first line is **Ideal** and the second is **Actual**.*

## How Remaining Work Is Calculated

- A work unit counts as remaining until its status on the Sprint Backlog is set to Complete.
- All 8 work units on the Sprint Backlog are in scope.
- Ideal is a straight line from the scope total (8) down to zero across the 10 sprint days.
- Actual is taken from the date each unit was completed (its commit to `main`).

## Daily Data

| Day | Date | Ideal Remaining | Actual Remaining | Completed That Day |
|:---:|:---:|:---:|:---:|---|
| 1 | 10/7/2026 | 8.0 | 5 | #1, #2, #3 |
| 2 | 10/8/2026 | 7.1 | 5 | — |
| 3 | 10/9/2026 | 6.2 | 5 | — |
| 4 | 10/10/2026 | 5.3 | 5 | — |
| 5 | 10/11/2026 | 4.4 | 5 | — |
| 6 | 10/12/2026 | 3.6 | 5 | — |
| 7 | 10/13/2026 | 2.7 | 5 | — |
| 8 | 10/14/2026 | 1.8 | 4 | #4 |
| 9 | 10/15/2026 | 0.9 | 4 | — |
| 10 | 10/16/2026 | 0.0 | 2 | #5, #6 |

## Result

2 unit(s) were still open at the end of the sprint: #7 Google sign-in (finished 10/19); #8 Beta developer and user documentation (finished 10/20).
