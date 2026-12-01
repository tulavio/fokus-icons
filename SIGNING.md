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
| Certificate SHA-256 | `D4:03:65:48:D3:D2:1B:73:2F:DB:7D:8B:61:5C:5C:7E:96:69:28:3C:1E:8C:4B:B3:A1:45:B3:E2:4A:1D:5A:14` |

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
