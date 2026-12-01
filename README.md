<div align="center">

<img src="assets/icon.png" alt="Fokus Icons app icon" width="128">

# Fokus Icons

A minimal, text-first Android launcher — with **any icon pack you want**.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
![Platform](https://img.shields.io/badge/platform-Android-green)
![Min SDK](https://img.shields.io/badge/minSdk-26-informational)

<a href="obtainium://addApp/?url=https://github.com/tulavio/fokus-icons">
  <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png"
       alt="Add to Obtainium" height="64">
</a>

</div>

---

Fokus Icons is a fork of [Fokus Launcher](https://github.com/luantak/FokusLauncher)
by [@luantak](https://github.com/luantak). It tracks upstream and adds one
feature: **third-party icon pack support**. It is not affiliated with,
endorsed by, or supported by the upstream project or its maintainer.

## Install

Releases ship a signed APK built by GitHub Actions. The recommended way to
install and stay up to date is [Obtainium](https://github.com/ImranR98/Obtainium):
click the badge above on your device and Obtainium opens with this repo
pre-filled. From then on it checks GitHub releases and offers updates
automatically.

Alternatively, grab the APK directly from the
[Releases](https://github.com/tulavio/fokus-icons/releases) page and
install it manually (enable "install unknown apps" for your browser or
file manager).

Side by side with the original Fokus Launcher: supported. This fork uses
its own application ID (`io.github.badhrihari.fokusicons`), so both can
be installed at once.

### Verify the signature

Release APKs are signed with a keystore held only in this repository's
GitHub Actions secrets; the private key never leaves CI. To confirm an
APK is genuinely from this project:

```
apksigner verify --print-certs FokusIcons-<version>.apk
```

and compare the certificate SHA-256 digest with the one pinned in
[SIGNING.md](SIGNING.md). If they differ, do not install the APK.

## What is different from upstream?

Upstream Fokus Launcher only supports its bundled Arcticons variants for
drawer and home app icons. This fork adds a generic, pack-agnostic icon
pipeline:

- Any installed icon pack that follows the standard icon pack contract
  (`appfilter.xml` plus the usual ADW/Apex/GO discovery actions) works.
  Delta, Whicons, Squible, Lawnicons, and others load the same way as
  Arcticons. No pack-specific code.
- Settings → Appearance gains an **icon pack** picker listing every
  discovered pack. Your choice persists across restarts.
- No pack is privileged: automatic selection treats every discovered
  pack equally (alphabetical, deterministic), and the app never links
  to any store or recommends a specific pack.
- Colored packs render in their own colors. Plain monochrome-vector
  packs keep launcher tinting.
- Material You packs re-tint when your wallpaper palette changes.
- Installing or uninstalling a pack re-resolves the active pack
  automatically.

Everything else — features, bug fixes, translations — matches upstream.
Read the upstream
[README](https://github.com/luantak/FokusLauncher/blob/master/README.md)
for the full feature tour, screenshots, build instructions, permissions,
and translation details.

## Issues and support

- Problems with the launcher itself belong in the upstream tracker:
  [luantak/FokusLauncher issues](https://github.com/luantak/FokusLauncher/issues).
  Upstream receives no support requests from this fork.
- Problems specific to third-party icon packs (missing icons, wrong
  artwork) belong to the pack you selected, not this launcher.
- Bugs or regressions introduced by this fork's icon pack changes can be
  reported in this repository's issues.

## Relationship to upstream

This fork merges upstream changes regularly. The icon pack feature was
originally developed as
[PR #296](https://github.com/luantak/FokusLauncher/pull/296); upstream
declined it, so this fork maintains it independently.

## Build

Same as upstream: JDK 21, Android SDK 36, `./gradlew assembleDebug`. See
the upstream README for details. Release builds are reproducible from
the workflow in `.github/workflows/android-build-and-release.yml`.

## License

GNU General Public License v3.0, inherited from upstream. See
[LICENSE](LICENSE).
