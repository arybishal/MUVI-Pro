# Muvi — MUVI Pro artwork (the main app icon)

Derived from `logo/muvi dark logo.jpg` and `logo/muvi light logo.jpg` (the unit is the
logo folder at the repository root). Nothing is redrawn or recoloured beyond removing
the background around the existing artwork.

- `muvi-emblem-transparent.png`: the grey tile with the white ribbon M (and download
  arrow), the black around its rounded corners made transparent. This is the app icon
  artwork; the lettering is too small to read at launcher sizes, so it is not in the icon.
- `muvi-stacked-transparent.png`: tile + "MUVI Pro" lettering for the About/setup screens.
- `muvi-stacked-light.png` / `muvi-wordmark-light.png`: the light logo's cobalt and
  orange artwork with the white tile dropped out, for light backgrounds.
- `muvi-wordmark-transparent.png`: the white lettering alone, for the sidebar and splash.

## Reproduce

With Python and Pillow installed, run `python assets/branding/muvi-pro/prepare.py` from
the repository root. Then `npm run icons:build` regenerates every shipped icon
(the main variant is `muvi-pro` in `assets/icons/variants/index.json`).
