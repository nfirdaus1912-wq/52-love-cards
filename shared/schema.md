# Card schema

`netlify/public/packs.json` uses this shape. It is the only source of cards.

```json
{
  "version": 1,
  "packs": [
    {
      "id": "couple",
      "name": "Couple",
      "cards": [
        {
          "id": "couple-1",
          "text": "Question shown on the single card chrome.",
          "highlight": "single card",
          "mood": "romantic",
          "roundType": "know_me",
          "intensity": "light"
        }
      ]
    }
  ]
}
```

- `blurb`: optional short line on the pack tile
- `highlight`: optional phrase from `text` drawn in the pack's accent colour (see `theme.md`). Matched case-insensitively, first occurrence only; if missing or not found, the card shows without a highlight. Custom cards never have one.
- `version`: shown on the Home screen only. The app always uses the file it just downloaded, or its last saved copy when offline.
- `mood`: `romantic` | `challenge`
- `roundType`: `know_me` | `your_turn`
- `intensity`: `light` | `medium` | `spicy`
- No images in the JSON. Card art is a bundled mascot picked by pack `id` (see `theme.md`); only `text` changes.

Draw: Romantic → `know_me`. Challenge → `your_turn`. Mix → 4 + 4. Session length 8 when subscribed. Free: one romantic card.
