# Fokus Icons

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

Fokus Icons is a fork of [Fokus Launcher](https://github.com/luantak/FokusLauncher)
by [@luantak](https://github.com/luantak). It tracks upstream and adds one
feature: **third-party icon pack support**. It is not affiliated with,
endorsed by, or supported by the upstream project or its maintainer.

## Install

Releases ship a signed APK built by GitHub Actions. The recommended way to
install and stay up to date is [Obtainium](https://github.com/ImranR98/Obtainium):

<a href="obtainium://addApp/?url=https://github.com/tulavio/FokusLauncher-any-icons">
  <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png"
       alt="Add to Obtainium" height="80">
</a>

Or grab the APK directly from the
[Releases](https://github.com/tulavio/FokusLauncher-any-icons/releases) page.

To install side by side with the original Fokus Launcher: supported. This
fork uses its own application ID (`io.github.tulavio.fokuslauncheranyicons`),
so both can be installed at once.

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
- Choosing a third-party pack shows a one-time disclaimer: this launcher
  is not responsible for how third-party packs look or which apps they
  cover, and offers no support for them.
- Colored packs render in their own colors. Monochrome packs such as the
  Arcticons variants keep launcher tinting, exactly as upstream.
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
the upstream README for details.

## License

GNU General Public License v3.0, inherited from upstream. See
[LICENSE](LICENSE).
