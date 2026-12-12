# Dynasty icons

Monochrome lion/ox/eagle/dragon artwork used for the four dynasties:

| File | Dynasty |
| --- | --- |
| `dynasty-0-lion.png` | 0 — Lion |
| `dynasty-1-ox.png` | 1 — Ox |
| `dynasty-2-eagle.png` | 2 — Eagle |
| `dynasty-3-dragon.png` | 3 — Dragon |

The artwork is public domain. The source SVGs are kept alongside the
PNGs for future editing. Each icon is normalized to a square,
centred viewBox with 8% padding, has a single black fill (with
even-odd holes preserved), and is exported as a 512×512 transparent
PNG mask. The lion is given 10% extra transparent margin so its
denser silhouette does not dominate the other three. `TigrisGraphics`
tints the mask at draw time, so the icons follow the leader's
foreground colour and the roster's contrast colours. The old
geometric glyphs remain as a fallback when an image cannot be loaded.
