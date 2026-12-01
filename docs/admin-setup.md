# Admin & Firebase Setup

How to run CatPack's Firebase backend: approving coaches, making staff accounts, setting up Google sign-in, and publishing security rules. All of this is done in the [Firebase console](https://console.firebase.google.com/) for the project `liftingapp-9c495`.

**Contents:** [Google sign-in keys](#google-sign-in-keys) · [Approving coaches](#approving-coaches) · [Admin and developer accounts](#admin-and-developer-accounts) · [Security rules](#security-rules) · [Where data lives](#where-data-lives)

---

## Google sign-in keys

Google only accepts sign-ins from builds whose signing-key fingerprint is registered in Firebase.

**Debug builds** are signed with the shared key [`keys/catpack-debug.keystore`](../keys/) (password `android`), so everyone on the project has the same fingerprint:

```text
SHA-1  9C:6E:77:0E:3E:42:2D:31:7E:0A:E4:9C:F6:D9:28:2E:68:5B:38:75
```

To register a fingerprint:

1. Firebase console → **Project settings** → **Your apps** → **com.CatPack.liftingapp** → **Add fingerprint**.
2. Paste the SHA-1 and save.
3. Download the new `google-services.json` into `App-x.y.z/app/`.

**Play Store builds** also need the upload key's SHA-1 and Google Play's app-signing SHA-1, added the same way.

## Approving coaches

At sign-up, people pick **Athlete** or **Coach**. Accounts made before this existed, and Google or Apple sign-ins, are asked once. Coach is a *request*: the profile gets `requestedRole: "coach"`, but `role` stays `"athlete"` until someone approves it.

To approve a coach:

1. Firestore → `users`.
2. Filter on `requestedRole == coach`.
3. Open the person and set `role` to `coach`.

## Admin and developer accounts

In Firestore → `users/{uid}`, add a string field **`staffRole`** set to `admin` or `developer`. The app can't set this field itself.

Staff accounts get an **Admin → Manage accounts** section in **Account & settings**, where they can search all accounts and delete one.

- **How deletion works:** the deleting phone removes the person's data and writes `removedAccounts/{uid}`. The next time that person opens the app, it removes their sign-in and signs them out. (The app can't delete someone else's Firebase sign-in directly.)
- **Staff accounts can't be deleted there.** Remove `staffRole` first.
- **Fake lifts:** coaches can remove lifts on their team's leaderboard; staff can remove them on the General leaderboard.

## Security rules

The rules in [`firestore.rules`](../firestore.rules) cover both the Android and iOS apps. The file opens with a plain-English list of every permission it enforces.

**Publish the rules after pulling any change to them**, either by pasting them into Firestore → **Rules**, or with the Firebase CLI from the repo root:

```bash
firebase deploy --only firestore:rules
```

## Where data lives

| Data | Path | Notes |
|---|---|---|
| Profiles | `users/{uid}` | `role`, `requestedRole`, `staffRole` |
| Personal workouts | `users/{uid}/workouts` | Follow the account to every team, General use and every phone until deleted. Team workouts you make are copied here too (badge "From a team"). Premade workouts stay on the phone. |
| Team workouts | `teams/{teamId}/workouts` | Anyone on the team can make or send one; the maker or a coach can edit or delete it. |
| Team sends | `teams/{teamId}/sent` | Sends to a teammate or the whole team (listed from `teams/{teamId}/people`). |
| Friend sends | `inbox/{uid}/items` | Friends are people you follow who follow you back. Shown under **Team workouts** on a team, or **Sent to you** in General use. |
| Follower counts | `followerCounts/{uid}` | Readable only by that person. Who follows whom is never shown. |
| Removed accounts | `removedAccounts/{uid}` | Signals the app to sign a deleted person out. |

**Projected best (Log tab chart):** a set appears on the chart only when its estimated max beats every earlier set of that exercise, so the line steps up there. Logging such a set in a workout says so.
