# Burndown Chart — Sprint 7

X-axis: sprint day. Y-axis: in-scope work units remaining (from the Sprint 7 Sprint Backlog).

```mermaid
---
config:
  xyChart:
    width: 800
    height: 400
---
xychart-beta
    title "Sprint 7 Burndown (Ideal vs Actual)"
    x-axis ["D1 12/2", "D2 12/3", "D3 12/4", "D4 12/5", "D5 12/6", "D6 12/7", "D7 12/8", "D8 12/9", "D9 12/10", "D10 12/11"]
    y-axis "Work units remaining" 0 --> 7
    line [7.0, 6.2, 5.4, 4.7, 3.9, 3.1, 2.3, 1.6, 0.8, 0.0]
```

*Only the **Ideal** line is drawn so far. Record **Actual** at the end of each work day and add it as a second `line`.*

## How Remaining Work Is Calculated

- A work unit counts as remaining until its status on the Sprint Backlog is set to Complete.
- All 7 work units on the Sprint Backlog are in scope.
- Ideal is a straight line from the scope total (7) down to zero across the 10 sprint days.

## Daily Data

| Day | Date | Ideal Remaining | Actual Remaining | Completed That Day |
|:---:|:---:|:---:|:---:|---|
| 1 | 12/2/2026 | 7.0 |  |  |
| 2 | 12/3/2026 | 6.2 |  |  |
| 3 | 12/4/2026 | 5.4 |  |  |
| 4 | 12/5/2026 | 4.7 |  |  |
| 5 | 12/6/2026 | 3.9 |  |  |
| 6 | 12/7/2026 | 3.1 |  |  |
| 7 | 12/8/2026 | 2.3 |  |  |
| 8 | 12/9/2026 | 1.6 |  |  |
| 9 | 12/10/2026 | 0.8 |  |  |
| 10 | 12/11/2026 | 0.0 |  |  |
