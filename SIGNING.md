# Signing

Release APKs are built and signed by GitHub Actions using a keystore that
exists only as encrypted repository secrets (`ANDROID_KEYSTORE_B64`,
`ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD`). Nobody — including the maintainer's local
machine — builds "official" release APKs outside CI.

## Pinned certificate

The first signed release is not published yet, so the certificate
SHA-256 fingerprint will be recorded here immediately after the first
`v*` tag build succeeds:

| Field | Value |
|-------|-------|
| Version | *(filled after first release)* |
| Signer | *(filled after first release)* |
| Certificate SHA-256 | *(filled after first release)* |

## How to verify a release APK

1. Download the APK from the
   [Releases](https://github.com/tulavio/fokus-icons/releases) page —
   not from anywhere else.
2. Verify it with `apksigner` (from the Android SDK build-tools) or with
   any APK inspector:

   ```
   apksigner verify --print-certs FokusIcons-1.10.0.apk
   ```

3. Compare the printed `Signer #1 certificate SHA-256 digest` against the
   fingerprint pinned in the table above. If it does not match exactly,
   do not install the APK and please open an issue.

## Lost-key policy

Android refuses to update an app whose new APK is signed with a different
key. If this keystore is ever lost, updates would require a fresh install
(uninstall and reinstall) — which also loses launcher data. To prevent
that, the keystore is backed up by the maintainer in two independent
offline locations in addition to the GitHub secrets.
