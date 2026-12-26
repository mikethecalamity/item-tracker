# Screens

- **Colors come from `MaterialTheme.colorScheme`**, defined in `Theme.kt` for light and dark; check both. On an item, `primary`
  (green) means in use, `tertiary` (orange) order soon and `error` (red) check this. Elsewhere `primary` is only the main button,
  and `error` only failures and deleting.
- **Starting, stopping and deleting always ask first**, with `ConfirmDialog` where it fits.
- **No calculations here.** Get dates, averages and labels from `Calc`.
- Content starts 16dp from the screen edge. A `TextButton` in a column or card gets `contentPadding = PaddingValues(0.dp)`, so its
  text lines up with the text around it.
- Icon buttons need a `contentDescription`, and text must still fit at large font sizes.
- Plain English labels, and the same words as `docs/spec/`. A label change goes in the spec too.
