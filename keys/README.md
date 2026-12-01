# keys/

| File | What it is |
|---|---|
| `catpack-debug.keystore` | Shared **debug** signing key (password `android`). Everyone signs debug builds with it, so one SHA-1 fingerprint in Firebase covers the whole team for Google sign-in. It is not used for Play Store releases. |
| `catpack-upload.jks` | Empty placeholder. Never commit the real **upload** key for Play Store releases. |

See [Admin & Firebase Setup → Google sign-in keys](../docs/admin-setup.md#google-sign-in-keys).
