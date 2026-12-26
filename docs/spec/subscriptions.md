# Subscriptions and notifications

Delivery dates, warnings and the daily summary. Part of the spec: start at `SPEC.md`.

## Subscriptions
In **☰ → Edit**, set the item's subscription frequency and the date of a past delivery. The app rolls that date forward
by the frequency to find the next delivery.
- With no finished uses yet, the tile shows the subscription in gray italics for reference. It is never used for the
  average, the run-out or order dates, or the order badge; those wait for real usage. Once there's an average, it
  shows upright, in full color.
- With history, a red **⚠** (in the tile's top corner) and red border appear when the subscription disagrees with the average:
  the frequency doesn't match it, the next delivery comes after you run out (beyond the grace days), or it comes more
  than one week or month (the subscription's unit) before you need it. Tap the ⚠ for details and a suggested frequency.

## Notifications
Once a day (about 9 AM, using a plain alarm so the app needs no start-at-boot or background-service permissions; after a restart it resumes when you open the app) the app posts one summary, and only when something needs attention. It only covers items with
finished uses. Each kind can be switched off in Settings.
- **Delivery alerts:** when the next order day is within **Heads-up days**, it suggests skipping an item that would
  arrive more than a week or month (its subscription unit) before you need it, or adding one that would run out (beyond
  the grace days) before its own next delivery. This needs a subscription and last delivery date.
- **"Did you run out?":** for items still in use a week past their estimated run-out.

**Heads-up days** (formerly "Due soon") sets both the order badge and how early delivery alerts appear. Set it a bit
earlier than Amazon's cutoff for changing a delivery.
