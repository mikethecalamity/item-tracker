# Releases and updates

Versions, signing and the in-app updater. Part of the spec: start at `SPEC.md`.

The app version lives in `version.txt`. A push publishes a release (tagged `v<version>`) only when that version has not
been released yet, so bump it for every release: patch for fixes, minor for features. Android's internal versionCode is
derived from it (0.1.1 → 101). Builds are signed with `app/release.keystore`, so each new build installs over the previous one and keeps your data.

- **Never change** the package name `com.itemtracker.app` or `app/release.keystore`: Android would refuse to install the update
  over the app people have, and they'd have to uninstall it and lose their data.
- **The APK must stay attached to the GitHub release**, with a name ending in `.apk`, and the tag must be `v<version>`. The
  updater in the app looks for exactly that.
- Keep the minor and patch numbers under 100, or the versionCode runs into the next version's.
- **This needs the repository to stay public**, since the app reads the latest release without signing in to GitHub.
