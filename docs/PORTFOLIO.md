# Capstone Portfolio — CatPack

**Course:** ESOF 423 — Software Engineering Applications
**Semester:** Fall 2026
**Team (Group 4):** Gaige Bache, Garrett Miller
**Client:** MSU Football Strength & Conditioning staff
**Product Advisor:** Daniel DeFrance
**Repository:** <https://github.com/423F26/project4>

---

## Contents

- [Project Overview](#project-overview)
- [Section 1: Program](#section-1-program)
- [Section 2: Teamwork](#section-2-teamwork)
- [Section 3: Design Pattern](#section-3-design-pattern)
- [Section 4: Technical Writing](#section-4-technical-writing)
- [Section 5: UML](#section-5-uml)
- [Section 6: Design Trade-offs](#section-6-design-trade-offs)
- [Section 7: Software Development Life Cycle Model](#section-7-software-development-life-cycle-model)

---

## Project Overview

At the start of the semester, Garrett Miller, an avid lifter and sports fan, pointed out that no app met what he wanted for individual and team lifting. He thought it would be worthwhile to build an app for people and teams that don't have the funding bigger schools have. After talking with coaches and individual lifters, including an interview with MSU's Director of Football Strength & Conditioning, we found there was no free software that gave lifters a complete experience without paywalls or unskippable ads in the middle of a workout.

We set out to make the project accessible, usable in the real world, and free. Our feature goals changed as the project grew, and we settled on a mobile app that coaches can have their teams use and that individuals can use on their own, without their workouts, logs or progress being locked behind a paywall like the rest of the industry. Our audience is people who already know the basics of lifting, at least enough to build their own workouts or copy them from the internet. This is a choice we don't see in other apps. It gives up some support for brand-new lifters, but we feel it is the right trade for our users: experienced lifters and coached athletes want to log fast and get out of the way, not be walked through a tutorial every session. One of our beta testers summed it up as an app "for people who know what they want."

---

## Section 1: Program

### Source listing

The full source is in the repository. The current release is **version 0.15.0** (`versionCode 15`), in the [`App-0.15.0/`](../App-0.15.0/) folder.

| Part | Location | Size |
|---|---|---|
| Activities and ViewModels | [`App-0.15.0/app/src/main/java/com/CatPack/liftingapp/`](../App-0.15.0/app/src/main/java/com/CatPack/liftingapp/) | 11 files |
| Data layer (Firestore, Room, business logic) | [`.../liftingapp/data/`](../App-0.15.0/app/src/main/java/com/CatPack/liftingapp/data/) | 40 files |
| UI controllers and dialogs | [`.../liftingapp/ui/`](../App-0.15.0/app/src/main/java/com/CatPack/liftingapp/ui/) | 21 files |
| Layouts, themes, colors, fonts | [`App-0.15.0/app/src/main/res/`](../App-0.15.0/app/src/main/res/) | — |
| Unit tests | [`App-0.15.0/app/src/test/`](../App-0.15.0/app/src/test/) | 78 JUnit tests |
| Firestore security rules | [`firestore.rules`](../firestore.rules) | — |

In total the app is **72 Kotlin source files, about 10,400 lines**.

### Technology

- **Platform:** Android 7.0 (API 24) and newer; a SwiftUI iOS version shares the same backend
- **Language and UI:** Kotlin, Android Views with ViewBinding, Material 3
- **Backend:** Firebase Authentication (email/password and Google sign-in) and Cloud Firestore
- **On-device storage:** Room (SQLite) for the workout library and importing pre-cloud data
- **Charts:** MPAndroidChart
- **Build:** Android Gradle Plugin 9.4.1, Gradle 9.6.0, KSP

### Specifications

CatPack lets coaches and athletes record strength training, track progress and share workouts.

**Accounts and teams**

1. Users sign up with email and password (with email verification) or with Google.
2. A new user can request a coach account at sign-up. The request must be approved by an admin, so athletes can't make themselves coaches.
3. Coaches create teams. Each team gets a join code that only its creator can see; athletes join a team by entering the code.
4. Any user can also work in **General use**, a private space outside any team.
5. A user can belong to several teams and switch between them. The app remembers the last team picked on that phone, per account.

**Logging and progress**

6. Users log a set as exercise, weight and reps. Cardio entries are supported as well.
7. Each set's estimated one-rep max (e1RM) is calculated with the Epley formula, `weight × (1 + reps / 30)`. Reps are capped at 20, since the estimate becomes unreliable at high reps.
8. A line chart shows an athlete's best e1RM per day for an exercise over a selectable range.
9. Users can edit or delete a set, with Undo.
10. Writes work offline and sync when the phone reconnects.

**Leaderboard**

11. Teammates are ranked per exercise by raw e1RM or pound-for-pound (e1RM ÷ body weight).
12. General use has a public leaderboard of everyone who opts in. Users can search it and follow other lifters.
13. Coaches (on their team) and staff (on the General board) can remove fake lifts.

**Workouts**

14. Users build and edit their own workouts, or start from premade ones (including 12-week football and basketball plans with weekly progression).
15. Workouts can be sent in the app to teammates and mutual followers, or by text and email.
16. Athletes log a workout session with check-offs, results and notes.

**Privacy and safety**

17. Settings control whether teammates can see a user's progress and profile picture.
18. Users can delete their account and data. Admins can remove other accounts.
19. Every rule above is enforced server-side in `firestore.rules`, not just in the app.

---

## Section 2: Teamwork

We worked as a two-person Scrum team in two-week sprints. Team member 2 served as Scrum Master. We split the work by layer: team member 1 owned the back end and data, and team member 2 owned the front end, documentation and release work. Each of us still worked across the whole app when a feature needed it. We met with our product advisor at the end of each sprint for sprint review and kept product backlogs, sprint backlogs, burndown charts and timesheets for every sprint in [`agile/`](../agile/README.md).

All code went through GitHub. Larger features were built on branches and merged with pull requests (for example `Workouts-update`, `football-section` and `feature/admin-follow-projected-best`). We also set up AI review agents ([`Agents/`](../Agents/)) to run a bug check and a security review on version 0.5.0, and we fixed what they found.

### Team member 1

- Room database schema and data layer for the first local version (Athlete and LiftEntry entities, DAO, repository)
- Estimated 1RM (Epley) calculation and leaderboard ranking logic, with unit tests
- Log tab: athlete and exercise pickers, log-set dialog, progress chart
- Firebase setup: Authentication (email/password and Google sign-in) and Cloud Firestore
- Merging the alpha update into 0.10.0; workouts by team and "Your exercises" (0.11.0)
- Coach requests at sign-up, team workouts, and in-app workout sending
- iOS (SwiftUI) version of the app
- CatPack rename and application ID; football and basketball sections with 12-week plans
- Athlete profiles, fake-lift removal, Graphite theme and the 0.15.0 release

### Team member 2 (Scrum Master)

- Originated the project idea and gathered requirements from coaches and lifters
- Ran sprint planning and reviews, and kept the sprint records
- Gradle and repository setup; first build verified on an emulator
- History tab, then its replacement Workouts tab with send functionality (the Sprint 4 goal)
- Alpha update: teams with join codes, moving rosters and sets into Firestore, and the first security rules
- User interface and visual design updates
- User documentation, developer documentation and the published documentation site
- Bug-check and security-review AI agents
- Admin account deletion, followers, private follower counts, leaderboard search and the projected-best chart
- Cardio tracking
- Beta user testing, the privacy policy and the Google Play release (version 0.12.0)

### Estimated share of time

| Team member | Share of time |
|---|:---:|
| Team member 1 | 50% |
| Team member 2 | 50% |

The workload was close to even over the semester. The logged sprint hours lean slightly one way or the other depending on the sprint (for example, Sprint 2 was 7.0 hours vs. 5.0 hours), but over the full project the split evened out.

---

## Section 3: Design Pattern

### Pattern: Repository

**Where it is:** [`App-0.15.0/app/src/main/java/com/CatPack/liftingapp/data/LiftRepository.kt`](../App-0.15.0/app/src/main/java/com/CatPack/liftingapp/data/LiftRepository.kt), the class `LiftRepository` (starting at line 22). It is created and used by the ViewModel in [`LiftViewModel.kt`](../App-0.15.0/app/src/main/java/com/CatPack/liftingapp/LiftViewModel.kt), lines 101–105. The same pattern is repeated in `WorkoutRepository`, `ProfileRepository` and `TeamRepository`.

The highlighted code below is the pattern: the repository hides where data is stored behind ordinary Kotlin methods, and the ViewModel only ever talks to the repository.

**`data/LiftRepository.kt`**

<pre>
<mark>class LiftRepository(val scope: Scope, val uid: String) {</mark>

    // --- Reads ---

    /** The roster, A to Z. In General that's only this person's athletes. */
<mark>    fun athletes(): Flow&lt;List&lt;Athlete&gt;&gt; =
        CloudPaths.athletes(scope, uid).changes().map { snapshot -&gt;
            snapshot.documents.map { it.toAthlete() }.sortedBy { it.name.lowercase() }
        }</mark>

    /** One athlete's sets for one exercise, oldest first. */
<mark>    fun lifts(athleteId: String, exercise: String): Flow&lt;List&lt;LiftEntry&gt;&gt; =
        CloudPaths.lifts(scope, uid, athleteId).whereEqualTo("exercise", exercise).changes().map { snapshot -&gt;
            snapshot.documents.mapNotNull { it.toLift(athleteId) }.sortedBy { it.date }
        }</mark>

    // --- Athletes ---

<mark>    fun addAthlete(athlete: Athlete) {
        CloudPaths.athlete(scope, uid, athlete.id).set(athlete.toMap()).orReport("add ${athlete.name}")
        syncBoardEntry(athlete.id)
    }</mark>

    // --- Sets ---

<mark>    fun saveLift(entry: LiftEntry, previous: LiftEntry? = null): String {
        val lifts = CloudPaths.lifts(scope, uid, entry.athleteId)
        val ref = if (entry.id.isEmpty()) lifts.document() else lifts.document(entry.id)
        ref.set(entry.toMap(loggedBy = uid)).orReport("save the set")
        ...
    }

    fun deleteLift(entry: LiftEntry) { ... }</mark>
    ...
}
</pre>

**`LiftViewModel.kt`**

<pre>
class LiftViewModel(application: Application) : AndroidViewModel(application) {
    ...
    private val database = LiftDatabase.getDatabase(application)
<mark>    private val workoutRepository = WorkoutRepository(database.workoutDao())
    val repository = LiftRepository(scope, uid)
    val profileRepository = ProfileRepository(uid)
    val teamRepository = TeamRepository(uid)</mark>
    ...
<mark>    private val athleteState: StateFlow&lt;List&lt;Athlete&gt;?&gt; = repository.athletes()</mark>
        .catch { ... }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
</pre>

### Why we used it instead of coding directly

**Our storage changed under us, and the pattern kept that change contained.** In Sprints 1 and 2 every athlete and set lived in a Room (SQLite) database on the phone. In Sprints 4 and 5, we moved that data to Cloud Firestore so a whole team could share one roster. Because the screens and ViewModel only called `repository.athletes()`, `repository.saveLift()` and so on, we could replace the inside of the repository (Room DAO calls became Firestore document reads and writes) without rewriting the Log, Leaderboard and Workouts tabs. If the UI had called Room or Firestore directly, that switch would have meant touching almost every screen.

It also helped in other ways:

- **One place for the rules that go with every write.** Saving or deleting a set also has to update the athlete's stored best and the public leaderboard row. Since every write goes through `saveLift()` and `deleteLift()`, those side effects can't be forgotten by a screen.
- **Scope is decided once.** The repository is built with a `Scope` (a team or General use), so it always reads and writes the right Firestore path. Screens never build paths themselves.
- **Testing and the iOS port.** Plain-Kotlin logic such as `Strength` and `Leaderboard` sits behind the repository with no Android or Firebase code, so we could unit test it on the JVM. When we built the iOS version, the same method list was a clear contract for the Swift data layer to match.

---

## Section 4: Technical Writing

The technical documents for CatPack are in this `docs/` folder and are published at <https://423f26.github.io/project4/>.

| Document | Audience | Link |
|---|---|---|
| **Developer Guide** | Developers joining the project: setup, build and run, code tour, testing, troubleshooting | [docs/developer.md](developer.md) |
| **User Guide** | Coaches and athletes: getting started, logging lifts, leaderboards, workouts, fixing problems | [docs/Documentation/cat-pack-user-documentation.html](Documentation/cat-pack-user-documentation.html) |
| Admin & Firebase Setup | Admins and the team: approving coaches, staff accounts, signing keys, security rules, where data lives | [docs/admin-setup.md](admin-setup.md) |
| Architecture | Tech stack, packages, layers and data flow, theming | [Codebase/Architecture.md](Documentation/Codebase/Architecture.md) |
| Database | Schema, migrations and data rules | [Codebase/Database.md](Documentation/Codebase/Database.md) |
| User Experience | Each screen and how it behaves | [Codebase/User Experience.md](Documentation/Codebase/User%20Experience.md) |
| Setup and Testing | Build environment and the unit test suite | [Codebase/Setup and Testing.md](Documentation/Codebase/Setup%20and%20Testing.md) |
| Bug Check Report (v0.5.0) | Code review findings | [Reviews/Bug Check Report - v0.5.0.md](Documentation/Reviews/Bug%20Check%20Report%20-%20v0.5.0.md) |
| Security Review (v0.5.0) | Security review findings | [Reviews/Security Review - v0.5.0.md](Documentation/Reviews/Security%20Review%20-%20v0.5.0.md) |
| User test reports | Feedback from beta testers | [user_tests/User Data Reports.md](user_tests/User%20Data%20Reports.md) |
| Privacy Policy | Play Store users | [privacy_policy.html](privacy_policy.html) |
| README | Anyone opening the repository: what the app is, how to build it, how to contribute | [README.md](../README.md) |

Besides these, the data layout is documented at the top of [`CloudPaths.kt`](../App-0.15.0/app/src/main/java/com/CatPack/liftingapp/data/CloudPaths.kt), and [`firestore.rules`](../firestore.rules) opens with a plain-English list of every permission it enforces, so the code itself explains the backend.

---

## Section 5: UML

These diagrams show the design we planned at Sprint 1 planning, before we started coding: a single-Activity Android app with a local Room database, a repository and a ViewModel. Accounts and a shared backend were planned for later sprints.

### Class diagram (initial design)

```mermaid
classDiagram
    class MainActivity {
        -LiftViewModel viewModel
        +onCreate()
        +showLogTab()
        +showHistoryTab()
        +showLeaderboardTab()
    }
    class LiftViewModel {
        +LiveData~List~Athlete~~ athletes
        +LiveData~List~LiftEntry~~ lifts
        +LiveData~List~LeaderboardRow~~ leaderboard
        +selectAthlete(id)
        +selectExercise(name)
        +logSet(weight, reps)
        +addAthlete(name, position, bodyWeight)
    }
    class LiftRepository {
        -LiftDao dao
        +athletes() Flow~List~Athlete~~
        +lifts(athleteId, exercise) Flow~List~LiftEntry~~
        +addAthlete(athlete)
        +saveLift(entry)
        +deleteLift(entry)
    }
    class LiftDao {
        <<interface>>
        +getAthletes() Flow
        +getLifts(athleteId, exercise) Flow
        +insertAthlete(athlete)
        +insertLift(entry)
        +deleteLift(entry)
    }
    class LiftDatabase {
        <<singleton>>
        +getDatabase(context) LiftDatabase
        +liftDao() LiftDao
    }
    class Athlete {
        +Long id
        +String name
        +String positionGroup
        +Float bodyWeightLb
    }
    class LiftEntry {
        +Long id
        +Long athleteId
        +String exercise
        +Float weight
        +Int reps
        +Long date
    }
    class Strength {
        <<object>>
        +estimatedOneRepMax(weight, reps) Float
        +poundForPound(e1rm, bodyWeight) Float
    }
    class Leaderboard {
        +buildLeaderboard(athletes, lifts, rankBy) List~LeaderboardRow~
    }

    MainActivity --> LiftViewModel
    LiftViewModel --> LiftRepository
    LiftViewModel --> Leaderboard
    LiftRepository --> LiftDao
    LiftDatabase --> LiftDao
    LiftDao ..> Athlete
    LiftDao ..> LiftEntry
    Athlete "1" --> "*" LiftEntry : logs
    Leaderboard ..> Strength
```

### Use case diagram (initial design)

```mermaid
flowchart LR
    Coach([Coach])
    Athlete([Athlete])

    subgraph CatPack
        UC1(Add athlete to roster)
        UC2(Log a set)
        UC3(View lift history)
        UC4(View progress chart)
        UC5(View leaderboard)
        UC6(Build a workout)
        UC7(Send workout to athletes)
        UC8(Sign in)
    end

    Coach --- UC1
    Coach --- UC2
    Coach --- UC5
    Coach --- UC6
    Coach --- UC7
    Coach --- UC8
    Athlete --- UC2
    Athlete --- UC3
    Athlete --- UC4
    Athlete --- UC5
    Athlete --- UC8
```

### Sequence diagram: logging a set (initial design)

```mermaid
sequenceDiagram
    actor User
    participant UI as Log tab
    participant VM as LiftViewModel
    participant Repo as LiftRepository
    participant DB as Room (LiftDao)

    User->>UI: Enter weight and reps, tap Log set
    UI->>VM: logSet(weight, reps)
    VM->>Repo: saveLift(entry)
    Repo->>DB: insertLift(entry)
    DB-->>Repo: Flow emits updated sets
    Repo-->>VM: lifts(athleteId, exercise)
    VM-->>UI: LiveData update
    UI-->>User: Chart and history refresh
```

**How the design changed:** the layers held up. The Activity → ViewModel → Repository → storage structure in these diagrams is still how the app works in 0.15.0. What changed is the bottom layer: Room was replaced by Cloud Firestore for athletes, sets and workout logs, and accounts, teams, scopes and in-app sending were added on top.

---

## Section 6: Design Trade-offs

### Storing each athlete's best set: extra writes and storage vs. fast, cheap leaderboard reads

**The problem.** The leaderboard ranks every athlete on a team by their best estimated one-rep max for an exercise. The simple way to build it is to read every set every athlete has logged, compute each set's e1RM, and keep the highest. That's fine with a few sets on one phone, but once the data moved to Cloud Firestore it became a problem:

- **Time:** opening the leaderboard would download every set for the whole team, which grows every day and is slow on a weak gym signal.
- **Cost:** Firestore bills per document read. A team of 100 athletes with 200 sets each would cost about 20,000 reads every time someone opens the leaderboard, and on the free tier (50,000 reads a day) a couple of busy teams could use up the quota.

**The decision.** We denormalized: each athlete document stores a `bests` map with their best set for each exercise (weight, reps, e1RM and pound-for-pound). The leaderboard then needs **one read per athlete** instead of one per set. In the example above, that's 100 reads instead of 20,000.

**What it costs us.**

- **Extra writes and storage.** Each athlete document carries a copy of data that already exists in their sets.
- **Keeping the copy correct.** Every set that's saved, edited or deleted has to update `bests`, and changing body weight has to recalculate every pound-for-pound value. This logic is in `LiftRepository.kt` (`saveLift`, `deleteLift`, `raiseBest`, `refreshBest` and `updateAthlete`).
- **Concurrency.** Two sets logged quickly could both read the old best and overwrite each other, so best-set updates run one at a time behind a `Mutex` (`bestsLock`).

**Why we think it was the right call.** The leaderboard is read far more often than sets are written, and it's one of the features our client and testers cared about most. We also kept the extra work small: a new set can only *raise* a best, so `raiseBest` compares the new set against the stored best and never rereads the athlete's history. Only an edit or delete, which can *lower* a best, triggers the full recalculation in `refreshBest`. Putting all of this inside the repository (Section 3) means no screen can write a set without the best being kept up to date.

---

## Section 7: Software Development Life Cycle Model

### Model: Scrum (Agile)

We used Scrum with **two-week sprints**, seven sprints across the 16-week semester. Each sprint had a sprint goal set at sprint planning and approved by our product advisor. We kept an ordered product backlog, broke each sprint's work into units on a sprint backlog, tracked progress with a burndown chart, and logged hours on a timesheet. Each sprint ended with a sprint review where we demoed working software to our product advisor. Garrett Miller served as Scrum Master.

| Sprint | Goal |
|---|---|
| 1 | Prove the architecture end to end: log a lift, save it and see it displayed |
| 2 | Build the basic feature framework (roster, log, history, leaderboard) for a demo |
| 3 | Firebase sign-in; bug check and security review of v0.5.0 |
| 4 | Let coaches send workouts to their players |
| 5 | Team-based app, in-app sending, first Google Play build |
| 6 | Ready for real users: beta feedback, privacy policy, cardio, profiles; start iOS |
| 7 | App Store submission, documentation up to 0.15.0, final portfolio (in progress) |

Full records for every sprint (goal, product backlog, sprint backlog, burndown chart and timesheet) are in [`agile/`](../agile/README.md).

### How Scrum helped

- **Always having something that worked.** Sprint goals were small, demoable slices. When we saw in Sprint 1 that we couldn't build authentication and a backend API in two weeks, we descoped them and used on-device storage instead, documented the change, and still demoed a working log-save-display flow on time.
- **Responding to our client and users.** Because the backlog was reordered every sprint, feedback could change the plan. Our interview with the football strength staff shaped the coach-facing features, and the request for coaches to send workouts became the whole Sprint 4 goal. Beta testers' reports (in `docs/user_tests/`) gave us new backlog items, such as exercise instructions and a workouts-logged count.
- **Visible progress.** The burndown charts showed when a sprint was slipping (for example, Sprint 1's actual line rose above ideal on day 7), so we could adjust before the review.
- **Frequent releases.** Short iterations matched how we shipped: we released versions 0.5.0 through 0.15.0 over the semester, each a working build.

### How Scrum hindered us

- **Overhead for a two-person team.** Scrum is designed for teams of several developers. With two of us, the ceremonies and paperwork (backlogs, burndowns, timesheets) took time away from development, and we fell behind on updating the sprint records during the busiest feature sprints.
- **Descoped work kept slipping.** Authentication and the shared backend were pushed from Sprint 1 to Sprint 2 and again to Sprint 3. Focusing each sprint on a demo made it easy to keep postponing large foundation work that doesn't demo well on its own.
- **The original data-science goals didn't make it.** Our early backlog included weekly volume tracking and overtraining detection. As the client's needs pulled the backlog toward teams, workouts and sharing, those items kept getting reprioritized and weren't built. That was the right call for the client, but it shows that an adaptive backlog can quietly drop a product's original vision.
- **Estimation.** Two-week sprints alongside other classes made our available hours change a lot from sprint to sprint, so our estimates were often off.

Overall, Scrum fit the project well. Its main benefit was that we always had a working app to show and could change direction as we learned what our users actually wanted.
