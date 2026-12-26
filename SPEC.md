# Subscription Tracker: product spec

A personal Android app that tracks how long household items last, so you can set subscription and reorder frequencies. It
describes the app as it is. Open work is in `TODO.md`.

## Where to look

One file per topic. Read the ones your work touches.

| File                         | What's in it                                                                       |
| ---------------------------- | ---------------------------------------------------------------------------------- |
| `docs/spec/tracking.md`      | Tiles, units and orders, sizes, averages, rounding, order dates, adding from Amazon |
| `docs/spec/subscriptions.md` | Delivery dates, subscription warnings, the daily notification                      |
| `docs/spec/data.md`          | Google Drive sync, CSV import and export, backups                                  |
| `docs/spec/releases.md`      | Version numbers, signing, publishing, the in-app updater                           |

A new decision goes in its topic's file, with who and when: "(Mike, Dec 24)". It goes here only if it applies everywhere.
Each rule is written once; other files point to it.

## Rules that apply everywhere

- **Estimates come only from real, finished uses.** A subscription never feeds an average, a date or an alert's run-out.
- **No account and no server.** Data stays on the phone, and in the sync file if the user picks one.
- **As few permissions as possible.** Why, and which ones not to add: `app/src/main/java/com/itemtracker/app/CLAUDE.md`.
