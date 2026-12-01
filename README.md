<div align="center">

<img src="docs/assets/catpack-logo.png" alt="CatPack logo" width="120">

# CatPack

**Free strength tracking for teams and lifters. No paywalls, no ads.**

![Version](https://img.shields.io/badge/version-0.15.0-1f2a44)
![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-in%20progress-lightgrey?logo=apple)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-FFCA28?logo=firebase&logoColor=black)
![Tests](https://img.shields.io/badge/unit%20tests-78-2ea44f)

[User Guide](https://423f26.github.io/project4/) · [Developer Guide](docs/developer.md) · [Capstone Portfolio](docs/PORTFOLIO.md) · [Sprint Records](agile/README.md) · [Report a Bug](https://github.com/423F26/project4/issues/new/choose)

</div>

---

## About

CatPack is a mobile app that lets coaches run their team's strength training and lets anyone track their own lifting, for free. Most lifting apps lock logs, progress or workouts behind a subscription or put ads in the middle of a workout. CatPack is built for teams and lifters who don't have that budget.

It's made for people who already know the basics of lifting: athletes on a coached team, and lifters who build their own workouts or copy them from the internet.

**Client:** MSU Football Strength & Conditioning staff · **Product Advisor:** Daniel DeFrance · **Course:** ESOF 423 Capstone, Fall 2026

## Features

| | |
|---|---|
| 🏋️ **Log lifts fast** | Exercise, weight and reps, plus cardio. Edit or delete with Undo. Works offline and syncs later. |
| 📈 **See progress** | Estimated one-rep max (Epley) for every set, charted over time, with a projected-best line. |
| 🏆 **Leaderboards** | Rank teammates by raw strength or pound-for-pound. A public board for General use, with search and follows. |
| 📋 **Workouts** | Build your own or start from premade plans, including 12-week football and basketball programs. |
| 📨 **Send workouts** | Send in the app to teammates and friends, or by text and email. Athletes check off sets and add notes. |
| 👥 **Teams** | Coaches create teams with a private join code. Switch between teams or train on your own in General use. |
| 🔒 **Privacy and safety** | Control who sees your progress and photo. Coach accounts need admin approval. Coaches can remove fake lifts. Every rule is enforced server-side. |

## Get the app

There's no store listing yet, so you build CatPack from source and install it on an emulator or an Android phone running Android 7.0 or newer. The iOS version is in progress.

1. **Install** Android Studio (with Android SDK Platform 37) and Git. Gradle downloads JDK 25 and every library on the first sync.
2. **Clone** this repo, then in Android Studio choose **File → Open** and select the **`App-0.15.0`** folder (not the repo root).
3. **Run:** pick the **app** configuration and a device, then click **Run**.

From the command line, inside `App-0.15.0`:

```bash
./gradlew installDebug        # macOS / Linux
.\gradlew.bat installDebug    # Windows
```

**What success looks like:** CatPack opens on a sign-in screen with Email and Password fields and **Continue with Google**. Create an account, choose Athlete or Coach, and you land on the **Log** tab.

> [!NOTE]
> Email/password sign-in works for anyone. Google sign-in on your own build needs your debug key's SHA-1 registered in Firebase first. See [Private access](docs/developer.md#private-access).

Full setup, and fixes for common problems, are in the [Developer Guide](docs/developer.md#set-up).

## Built with

| Layer | Technology |
|---|---|
| App | Kotlin, Android Views with ViewBinding, Material 3, MPAndroidChart |
| Data | Cloud Firestore (shared data, offline sync), Room/SQLite (on-device workout library) |
| Accounts | Firebase Authentication: email/password and Google |
| Security | [`firestore.rules`](firestore.rules), shared by the Android and iOS apps |
| Build | Android Gradle Plugin 9.4.1, Gradle 9.6.0, KSP |
| Testing | 78 JVM unit tests (JUnit) |

## Documentation

| Document | What's in it |
|---|---|
| [User Guide](https://423f26.github.io/project4/) | Getting started, logging lifts, leaderboards, workouts, fixing problems |
| [Developer Guide](docs/developer.md) | Setup, build and run, code tour, testing, troubleshooting |
| [Admin & Firebase Setup](docs/admin-setup.md) | Approving coaches, staff accounts, Google sign-in keys, publishing rules |
| [Codebase docs](docs/Documentation/Codebase/README.md) | Architecture, database, screens, setup and testing |
| [Code reviews](docs/Documentation/Reviews/) | Bug Check and Security Review reports for v0.5.0 |
| [User test reports](docs/user_tests/User%20Data%20Reports.md) | Feedback from beta testers |
| [Capstone Portfolio](docs/PORTFOLIO.md) | Final ESOF 423 portfolio |
| [Sprint Records](agile/README.md) | Goals, backlogs, burndown charts and timesheets for every sprint |
| [Privacy Policy](https://423f26.github.io/project4/privacy_policy.html) | What CatPack collects and how to delete it |

## Team

| Name | Role |
|---|---|
| **Gaige Bache** | Developer: back end, data and Firebase |
| **Garrett Miller** | Developer: front end, back end, documentation and releases; Scrum Master |

This is a 16-week, two-person capstone built with Scrum in two-week sprints. See the [sprint records](agile/README.md).

## Contributing

**Report a bug or suggest a feature:** [open an issue](https://github.com/423F26/project4/issues/new/choose) and pick the bug report or feature request template.

**Make a change:**

1. Branch from an up-to-date `main`, named `<your-name>/<issue-number>-<short-description>`, for example `garrett/12-fix-chart-color`.
2. Commit in small steps with messages that say what changed. Never commit `local.properties`, release keystores, passwords or build output.
3. Run the required checks from `App-0.15.0`. Both must end with `BUILD SUCCESSFUL`:
   ```bash
   ./gradlew assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```
4. Push and open a pull request into `main`. The PR template lists what to include.
5. The other teammate reviews every PR. After approval, the author clicks **Squash and merge** and deletes the branch.

Changes to the data layer go into both apps: `data/` (Kotlin) and `CatPack/Cloud/` (Swift). Update the docs the change affects in the same PR. There's no CI yet, so the author and reviewer both confirm the checks in the PR.

## Repository layout

```text
App-0.15.0/   Android project (open this folder in Android Studio)
docs/         user guide (GitHub Pages), developer guide, portfolio, reviews, privacy policy
agile/        sprint records: goals, backlogs, burndown charts, timesheets
Agents/       prompts for the team's AI review agents
keys/         shared debug signing key for Google sign-in (see keys/README.md)
firestore.rules  security rules for the Android and iOS apps
```
