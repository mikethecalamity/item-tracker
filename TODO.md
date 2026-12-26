# To-do

Found by reading the code on Dec 26, 2026; none reproduced yet.

- [ ] **Possible data loss:** when `data.json` can't be read, `Store.loadLocal` returns an empty list, and the next change saves
      over the file. Keep a copy of the unreadable file first.
- [ ] **CSV drops the size of the unit in use** (`activeSize`), so exporting and importing loses it.
- [ ] **The signing key is public:** the keystore and its password are in this repository, so anyone can sign an APK that Android
      accepts as an update. Changing the key makes everyone reinstall the app. Mike's call.
