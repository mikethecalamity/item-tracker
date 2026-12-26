# App logic and saved data

What the numbers mean is in `docs/spec/`. These are the rules the code depends on.

- **Calculations stay pure.** `Calc`, `Alerts`, `Csv` and the merge and JSON parts of `Store` use no Android UI or network. Pass
  `today` in; tests rely on it.
- **Every edit to an item or history entry sets its `updatedAt`.** Sync keeps the newest version, so an edit without it can be lost.
- **Never remove a deleted item or entry from the list.** Mark it `deleted = true` with a new `updatedAt`, or sync brings it back.
  Read `liveItems` and `liveHistory` to skip them.
- **A new saved field** goes in `Model.kt` and in both `toJson` and `itemFromJson` in `Store.kt`, with a default for files that
  don't have it: older data must still load. Decide whether the CSV needs it too, and test the round trip.
- **Save only through `Store.saveLocal`, and have it fetch the current data itself.** Saves overlap; it runs them one at a time.
- **Never rename a saved key**, in JSON or `SettingsStore`: the old value would be lost. Heads-up days is still saved as `dueSoonDays`.
- **Older CSV exports must still import.** Missing columns get defaults.
- **No WorkManager, and no boot, wake-lock or foreground-service permissions.** Together with the in-app installer they made Play
  Protect flag the app (Nov 5, 2026). The daily check is a plain alarm in `Reminders.kt`.
- **Blocking calls** (`Amazon`, `Updater`, files) run on `Dispatchers.IO`. Amazon often blocks page reads, so every result can be null.
- **Shares come in through `ShareActivity`**, which reopens the app in its own window. Don't move the share filter to `MainActivity`.
