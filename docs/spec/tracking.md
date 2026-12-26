# Tracking items

The tiles, units, sizes, averages and order dates, and adding items from Amazon. Part of the spec: start at `SPEC.md`.

## Using the app

- **Tap** an item that isn't in use to start it. You'll be asked to confirm; "Other day…" picks a past start date.
- **Tap** an item that's in use to stop it. You'll be asked to confirm. "Other day…" lets you choose when it ran out.
- **Long-press** an item to set a past start date, or to correct the current one.
- **Green border** = in use. **Red border** = check the subscription. **Thin gray border** = not in use.
- **A gray italic duration** = your subscription setting, not measured yet (Mike, Dec 26). It turns upright, in full color, after the first
  finished use.
- **The bar (along the bottom)** drains as the unit in use gets closer to its expected run-out. It needs at least one finished use.
- **☰ (beside the duration)**: order date, run-out dates, history, Reorder on Amazon. **Edit** has the picture and details, and
  **🗑** next to it deletes the item (asks first).
  Tap a history entry to edit it, swipe left to delete it, or use **Add past use** to backfill.
- **+ (bottom middle)**: add an item. From the Amazon app, **Share → Subscription Tracker** fills in the link, name and picture.
- **The order date (a label in the tile's top corner, without the year)** appears when the order date is within your "due soon" window. Items are sorted by estimated run-out date, soonest first (ties by name), then items without an estimate A→Z.

## Units and orders
- Every timer tracks **one unit** (one tube, one bottle).
- **Order quantity** (☰ → Edit) is how many units come per order. The tile shows the per-order time: per-unit
  average × order quantity.
- **Units left** includes the one in use. It drops by one each time you finish a unit. Starting a unit with 0 left
  counts a new order (units left becomes the order quantity), and **Delivery arrived** on the item screen adds an
  order's worth and sets the last delivery to today. You can always correct it in Edit.
- **This unit runs out** = start + per-unit average. **All units run out** = start + per-unit average × units left;
  the order date, badge, ⚠ timing check and delivery alerts use it.

## Sizes
Optional, in ☰ → Edit: the usual **size of one** unit and its unit (lb, oz, fl oz, item, or Other with your own name;
defaults to item, which the main screen never shows). When one unit is a different size, such as a 5 lb tub of a
usually 7.5 lb powder, enter its size when you start it (or when editing a history entry). Its use is scaled to the
usual size, so it counts fairly toward the average, and its own run-out estimate is scaled to its smaller size.

## The numbers
- Each use is one unit, stored in exact days. The per-order average is the per-unit mean × the order quantity,
  so changing the order quantity rescales it.
- Shown values round **up** to: 1, 2, 3 weeks, 1 month, 5, 6, 7 weeks, 2 months, 3 months, …
  (Months allow ~1.5 days of slack because calendar months vary in length.)
- **Run-out** = when all units on hand run out (see "Units and orders").
- **Order date** = the first order day (Settings) on or after run-out, if that's within "Days without" (default 7).
  Otherwise, the order day one month earlier.

## Amazon
Amazon retired its product API for apps like this in 2026. The replacement requires an affiliate account with sales.
The app reads the product page's title and picture the way a link preview does. If Amazon blocks that, add a picture yourself from the ☰ screen.
