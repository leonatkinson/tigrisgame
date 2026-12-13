# UI icons

All icons are kept as source SVG plus a normalized 512×512 transparent
PNG mask. The game loads the PNG masks from the jar and tints them at
draw time.

## Dynasty icons

| Mask | Dynasty |
| --- | --- |
| `dynasty-0-lion.png` | 0 — Lion |
| `dynasty-1-ox.png` | 1 — Ox |
| `dynasty-2-eagle.png` | 2 — Eagle |
| `dynasty-3-dragon.png` | 3 — Dragon |

The dynasty artwork is public domain. Each mask has a square, centred
viewBox with 8% padding and a single black fill with even-odd holes
preserved. The lion is given 10% extra transparent margin so its
denser silhouette does not dominate the other three. On the board the
leader symbols are gold; in the right-hand player roster they are
white. The old geometric glyphs remain as a fallback when an image
cannot be loaded.

## Tile icons

| Mask | Tile | Source | License |
| --- | --- | --- | --- |
| `tile-blue-farm.png` | Blue — Farm | [Farm Hay](https://www.svgrepo.com/svg/443636/farm-hay/) by Diemen Design (Libre Variety Filled Icons) | [MIT](https://www.svgrepo.com/page/licensing/#MIT) |
| `tile-green-market.png` | Green — Market | [Circles Stack Symbol](https://www.svgrepo.com/svg/175578/circles-stack-symbol/) (Network Vectors) | [SVG Repo License](https://www.svgrepo.com/page/licensing/#SVG%20Repo) |
| `tile-black-palace.png` | Black — Palace | [Palace](https://www.svgrepo.com/svg/431837/palace/) by Richard9394 (Mingcute Tiny Bold Filled Icons) | [Apache License](https://www.svgrepo.com/page/licensing/#Apache) |
| `tile-red-temple.png` | Red — Temple | [Monument Temple Columns](https://www.svgrepo.com/svg/12646/monument-temple-columns/) (Universal Interface Icons) | [SVG Repo License](https://www.svgrepo.com/page/licensing/#SVG%20Repo) |

The tile masks have a 10% transparent margin and are drawn in white on
the game board only; the tile hand and conflict panels keep the plain
coloured squares. The original `farm.svg`, `market.svg`, `palace.svg`
and `temple.svg` sources are kept alongside the masks.

## Monument icon

| Mask | Source | License |
| --- | --- | --- |
| `monument.png` | [Obelisk Monument](https://www.svgrepo.com/svg/178252/obelisk-monument/) (Monuments 4) | [SVG Repo License](https://www.svgrepo.com/page/licensing/#SVG%20Repo) |

The monument mask is drawn in white over the central tile-sized square
of a four-space monument. `monument.svg` is kept alongside the mask.
