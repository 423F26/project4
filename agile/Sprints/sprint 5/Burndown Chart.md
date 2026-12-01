# Burndown Chart — Sprint 5

X-axis: sprint day. Y-axis: in-scope work units remaining (from the Sprint 5 Sprint Backlog).

```mermaid
---
config:
  xyChart:
    width: 800
    height: 400
---
xychart-beta
    title "Sprint 5 Burndown (Ideal vs Actual)"
    x-axis ["D1 11/4", "D2 11/5", "D3 11/6", "D4 11/7", "D5 11/8", "D6 11/9", "D7 11/10", "D8 11/11", "D9 11/12", "D10 11/13"]
    y-axis "Work units remaining" 0 --> 11
    line [11.0, 9.8, 8.6, 7.3, 6.1, 4.9, 3.7, 2.4, 1.2, 0.0]
    line [9, 8, 5, 5, 5, 4, 1, 1, 1, 0]
```

*The first line is **Ideal** and the second is **Actual**.*

## How Remaining Work Is Calculated

- A work unit counts as remaining until its status on the Sprint Backlog is set to Complete.
- All 11 work units on the Sprint Backlog are in scope.
- Ideal is a straight line from the scope total (11) down to zero across the 10 sprint days.
- Actual is taken from the date each unit was completed (its commit to `main`).

## Daily Data

| Day | Date | Ideal Remaining | Actual Remaining | Completed That Day |
|:---:|:---:|:---:|:---:|---|
| 1 | 11/4/2026 | 11.0 | 9 | #1, #2 |
| 2 | 11/5/2026 | 9.8 | 8 | #3 |
| 3 | 11/6/2026 | 8.6 | 5 | #4, #5, #6 |
| 4 | 11/7/2026 | 7.3 | 5 | — |
| 5 | 11/8/2026 | 6.1 | 5 | — |
| 6 | 11/9/2026 | 4.9 | 4 | #7 |
| 7 | 11/10/2026 | 3.7 | 1 | #8, #9, #10 |
| 8 | 11/11/2026 | 2.4 | 1 | — |
| 9 | 11/12/2026 | 1.2 | 1 | — |
| 10 | 11/13/2026 | 0.0 | 0 | #11 |

## Result

All in-scope work was completed by the end of the sprint.
