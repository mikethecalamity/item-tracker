# Saved data, sync, CSV and backups

How the data is kept on the phone, and where it goes when it leaves. Rules for changing the code are in `app/src/main/java/com/itemtracker/app/CLAUDE.md`. Part of the spec: start at `SPEC.md`.

## On the phone
Everything is in one file, `data.json`, saved after each change. If the app can't read it, it starts empty, says so, and keeps a
copy as `unreadable-<date in milliseconds>.json` next to it, so the next save can't destroy it. There's no screen to open that copy;
with sync on, the items come back from the sync file.

## Google Drive sync
Settings → *Create a new sync file*, then choose **Drive** in the picker (the Google Drive app must be installed).
The app reads and merges the file on open and writes it shortly after each change.
For partner mode, both phones choose the same file ("Use an existing sync file"). The newest change to each item and each history entry wins, and deletes carry over.
If your partner shared the file with you, add it to your My Drive (Drive → ⋮ → Organize → Add shortcut) so it shows up in the picker.

## CSV
`name,amazon_url,quantity,units_left,size,size_unit,in_use_since,subscription,last_delivery,use_start,use_end,use_size` with one row per past use and dates as `YYYY-MM-DD`.
Import replaces everything, but a backup is saved first (Settings → *Undo the last import*).
