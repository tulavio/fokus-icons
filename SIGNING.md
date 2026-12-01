# Signing

Release APKs are built and signed by GitHub Actions using a keystore that
exists only as encrypted repository secrets (`ANDROID_KEYSTORE_B64`,
`ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD`). Nobody — including the maintainer's local
machine — builds "official" release APKs outside CI.

## Pinned certificate

All release APKs are signed with this pinned certificate:

| Field | Value |
|-------|-------|
| Version | 1.10.0 (first signed release) |
| Signer | CN=Fokus Icons, O=tulavio |
| Alias | `fokusicons` |
| Validity | 2026-11-30 through 2056-11-22 (30 years) |
| Certificate SHA-256 | `2E:9E:94:8F:57:18:DD:74:C7:CF:B5:01:A9:04:2A:7E:4F:4D:CA:E2:5E:D4:17:4F:1C:7C:E8:6C:21:F6:E2:60` |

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
