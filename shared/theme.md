# Theme tokens (Night Pink)

Black glass pack tiles with a pink wave, a cream question card, and one 3D mascot per pack shown at the bottom of the card. Preview: `design/preview/index.html`.

| Token | Value |
|---|---|
| App background | `#070709` (pink radial glow top-left) |
| Pack tile | `#1A1A20` → `#121216` |
| Accent | `#FF3D88` |
| Accent gradient | `#FF5A97` → `#FF2E7A` |
| Card fill | `#FFFDFC` |
| Ink | `#111114` |
| Muted | `#8B8B93` |
| Dark button / input | `#1A1A1F` |
| Card behind stack | `#2A2A30` |
| Card corner | 30 |
| Card ratio | 0.74 |
| Tile corner | 24 |
| Tile ratio | 0.95 |
| Font | Soft rounded: Nunito on Android (`res/font/nunito_*.ttf`, OFL), SF Rounded on iOS (`fontDesign(.rounded)`, iOS 16.1+) |

## Pack art

| Pack id | Mascot | Emoji | Highlight accent |
|---|---|---|---|
| `couple` | `mascot-couple` | ❤️ | `#E8336B` |
| `soulmates` | `mascot-soulmates` | ♾️ | `#D7655B` |
| `deep` | `mascot-deep` | 🌙 | `#2F3A8F` |
| `long_distance` | `mascot-long-distance` | ✈️ | `#E0528A` |
| `spicy` | `mascot-spicy` | 🔥 | `#F2542D` |
| `wyr` | `mascot-wyr` | ❓ | `#B8804F` |
| `dares` | `mascot-dares` | 🎯 | `#D61F7A` |
| `our_cards` | `mascot-our-cards` | ✏️ | none |

Unknown pack ids fall back to `couple` (art and accent). Mascots are 800×578 JPGs: iOS `Assets.xcassets/mascot-*.imageset`, Android `res/drawable-nodpi/mascot_*.jpg`.
