# MSU Lift Tracker

MSU Lift Tracker is an Android app that helps MSU sports teams track strength training.

- **Roster:** a coach or athlete signs in and builds a roster of athletes.
- **Logging:** they log each lift as exercise, weight and reps.
- **Progress:** a chart shows each athlete's estimated one-rep max over time.
- **Leaderboard:** teammates are ranked by raw strength or pound-for-pound.
- **Workouts:** coaches build workouts, or start from six premade ones, and send them to athletes by text or email.

The goal is to show who is strongest, who needs more work, and how each athlete is progressing.

**Status:** Version 0.15.0 (November 2026). An iOS version is in progress. The Android project lives in [`App-0.15.0/`](App-0.15.0/).

## Who it's for

- **Coaches and strength staff,** who log and compare their athletes' lifts
- **Athletes,** who track their own progress

## Team

| Name | Role |
|---|---|
| Garrett Miller | Developer, Scrum Master |
| Gaige Bache | Developer |

**Client:** MSU Football Strength & Conditioning staff
**Product Advisor:** Daniel DeFrance

This is a 16-week, two-person capstone project. Sprint records are in [`agile/`](agile/README.md).

## Documentation

| Guide | For | Link |
|---|---|---|
| **User Guide** | People using the app: getting started, logging lifts, fixing problems | [Published site](https://423f26.github.io/project4/) · [source](docs/Documentation/cat-pack-user-documentation.html) |
| **Developer Guide** | Developers: setup, build and run, code tour, testing, troubleshooting | [docs/developer.md](docs/developer.md) |
| Sprint records | Backlogs, burndown charts, timesheets | [agile/](agile/README.md) |
| Capstone portfolio | Final ESOF 423 portfolio | [docs/PORTFOLIO.md](docs/PORTFOLIO.md) |
| Code reviews | Bug Check and Security Review reports for v0.5.0 | [agile/Sprints/sprint 3/](agile/Sprints/sprint%203/) |

## Working build

There's **no packaged build** yet: no Play Store listing and no release APK. You build the app from source and install it on an emulator or an Android phone (Android 7.0 or newer).

1. **Install the tools:** Android Studio (a release that supports Android Gradle Plugin 9.4.1), Android SDK Platform 37, and Git. Gradle downloads JDK 25 and every library on the first sync.
2. **Clone and open:** clone this repo, then in Android Studio choose **File → Open** and select the **`App-0.15.0`** folder. Don't select the repo root.
3. **Run:** pick the **app** run configuration and a device, then click **Run**.

From the command line, run this inside `App-0.15.0`:

```powershell
.\gradlew.bat installDebug
```

Use `./gradlew installDebug` on macOS or Linux.

**What success looks like:** the app opens on a **LIFTING APP** sign-in screen with Email and Password fields and a **Continue with Google** button. After you create an account, you land on the **Log** tab, which says "No athletes yet. Add one to start logging."

**Access requirements:**

- **Internet:** needed for the first Gradle sync and for signing in. Sign-in uses the team's Firebase project, which is already configured in the repo.
- **Email/password sign-in:** works for anyone.
- **Google sign-in on your own build:** a teammate must first register your debug key's SHA-1 in Firebase. See [Private access](docs/developer.md#private-access).

Full instructions are in the [Developer Guide](docs/developer.md#set-up), and so are fixes for common problems such as the "run 'gradle init'" sync error ([Troubleshoot](docs/developer.md#troubleshoot)).

## Contributing

### Report a bug or propose work

[Open an issue](https://github.com/423F26/project4/issues/new) and include:

- **Bugs:** what you did, what you expected, what happened, and your device or emulator with its Android version. Add a screenshot if you can.
- **New work:** what it's for, and how we'll know it's done.

Label the issue `bug` or `enhancement`. Items we plan to do also go into the sprint's Product Backlog in `agile/Sprints/`.

### Make a change

1. **Branch from an up-to-date `main`.** Use the pattern `<your-name>/<issue-number>-<short-description>`:

   ```powershell
   git checkout main
   git pull
   git checkout -b garrett/12-fix-chart-color
   ```

2. **Commit in small steps** with messages that say what changed, for example `Fix chart line color in Daylight theme`. Never commit `local.properties`, keystores, passwords, or Gradle output folders (`build/`, `.gradle/`, `caches/`, `daemon/`).
3. **Run the required checks** from `App-0.15.0`:

   ```powershell
   .\gradlew.bat assembleDebug
   .\gradlew.bat :app:testDebugUnitTest
   ```

   Both must end with `BUILD SUCCESSFUL`. Also smoke-test the screens you changed ([checklist](docs/developer.md#manual-smoke-test)).
4. **Push and open a pull request into `main`:**

   ```powershell
   git push -u origin garrett/12-fix-chart-color
   ```

   In the PR description:
   - link the issue (`Closes #12`)
   - say what changed and how you tested it
   - confirm the checks passed
   - add before-and-after screenshots for UI changes

### Review and merge

- **The other teammate reviews every PR.** Nobody merges their own PR without an approving review.
- **What the reviewer does:** reads the diff, pulls the branch and runs the checks above, then tries the change on an emulator. They then **Approve** or **Request changes**.
- **Who merges:** after approval, the author clicks **Squash and merge** and deletes the branch.
- **Docs travel with the change.** Docs affected by a change (README, [Developer Guide](docs/developer.md), [User Guide](docs/user.html)) are updated in the same PR.
- **No automated checks yet.** There's no CI, so the checks above are run by hand. The author and the reviewer both confirm them in the PR.

## Repository layout

```text
App-0.15.0/       Android project (open this in Android Studio)
docs/            developer guide, user guide, portfolio, privacy policy
agile/           sprint records (goals, backlogs, burndown charts, timesheets)
Agents/          prompts for the team's AI review agents
index.html       GitHub Pages homepage
```

## Setup notes (Google sign-in, coaches, team workouts)

- **Google sign-in (Android):** debug builds are signed with the shared key `keys/catpack-debug.keystore`
  (password `android`), so everyone on the project has the same fingerprint. Its SHA-1,
  `9C:6E:77:0E:3E:42:2D:31:7E:0A:E4:9C:F6:D9:28:2E:68:5B:38:75`, must be added in the Firebase console →
  Project settings → Your apps → **com.CatPack.liftingapp** → Add fingerprint. Then download the new
  `google-services.json` into `App-x.y.z/app/`. The Play Store build also needs the upload key's and Google
  Play's app-signing SHA-1s added the same way.
- **Coaches:** at sign-up people pick Athlete or Coach (accounts made earlier, and Google/Apple sign-ins, are
  asked once). Coach is a request: their profile gets `requestedRole: "coach"` but `role` stays `"athlete"`.
  To approve, open Firestore → `users`, find them (filter `requestedRole == coach`), and set `role` to `coach`.
- **Team workouts and in-app sending** live in `teams/{teamId}/workouts` and `teams/{teamId}/sent` (rules in
  `firestore.rules`; publish them after pulling). Anyone on a team can make or send one; the maker or a coach
  can edit or delete it.
- **Admin and developer accounts:** in Firestore → `users/{uid}`, add a string field `staffRole` set to
  `admin` or `developer` (the app can't set it). Those accounts get an **Admin → Manage accounts** section in
  Account & settings to search all accounts and delete one. The deleting phone removes the person's data and
  writes `removedAccounts/{uid}`; the next time that person opens the app it removes their sign-in and signs
  them out (the app can't delete someone else's Firebase sign-in directly). Staff accounts can't be deleted
  there: remove `staffRole` first. Publish `firestore.rules` after pulling.
- **Following:** the Follow button on leaderboard rows. Each person sees only their own follower count
  (`followerCounts/{uid}`, readable by them alone); who follows whom is never shown.
- **Your workouts follow the account:** workouts you make are stored at `users/{uid}/workouts`, so they're
  on every team, in General use and on every phone until you delete them. Team workouts you make are copied
  there too (same id, badge "From a team"), so they come along to your other teams and stay after you leave.
  Workouts made on a phone before this move into the first account that opens the app there. Premade
  workouts stay on the phone.
- **Sending in CatPack:** the Send dialog's **Send in CatPack…** lists everyone on the team (athletes and
  coaches, from `teams/{teamId}/people`) plus the whole team, and your **friends**: people you follow on a
  leaderboard who follow you back. Friend sends go to `inbox/{uid}/items` and show under Team workouts on a
  team, or **Sent to you** in General use.
- **Projected best (Log tab chart):** a set appears on the chart only when its estimated max beats every
  earlier set of that exercise; the line steps up there. Logging such a set in a workout says so.
