# Artwork

| File | Size | Used for |
|---|---|---|
| `icon.png` | 192 × 192 | App icon (`app/src/main/res/drawable-nodpi/ic_launcher.png`) |
| `banner.png` | 640 × 360 | Android TV home-screen banner (`app/src/main/res/drawable-nodpi/banner.png`) |
| `social-preview.png` | 1280 × 640 | GitHub social preview, the picture shown when the repo link is shared (Settings → Social preview) |

Both were drawn from the HTML files here (`icon.html`, `banner.html`, `social.html`) and saved as screenshots at exactly those sizes.

The lettering is **Noto Nastaliq Urdu Bold** (SIL Open Font License). The font isn't bundled in the app any more, so to redraw the artwork, download `NotoNastaliqUrdu-Bold.ttf` from [notofonts/nastaliq](https://github.com/notofonts/nastaliq) into this folder first.

The colours are dark navy `#0e121a`, card `#1c2130`, green `#1fae5b` and grey lines `#7a8194`.

Google Play will later need a 512 × 512 icon. It can be drawn from `icon.html` at that size.
