# Urdu News · اردو خبریں

<p><img src="docs/artwork/icon.png" width="96" alt="App icon"> &nbsp; <img src="docs/artwork/banner.png" width="256" alt="TV banner"></p>

An Android TV app that plays Pakistani Urdu news headlines like a news channel. It's the Urdu sister of [News Feeds](https://github.com/mailmirza/World-News): one story fills the screen with its photo, headline and short description, then moves on by itself. A QR button opens the full story on your phone.

## Sources

The **top 10 stories from each source**, in the order the publisher lists them. There are no date filters, because some sources publish wrong dates.

| Tab | Feed |
|---|---|
| ایکسپریس | https://www.express.pk/feed |
| جنگ | https://jang.com.pk/rss/2/22 (اہم خبریں) |
| اے آر وائی | https://urdu.arynews.tv/feed (no photos) |
| بی بی سی اردو | https://feeds.bbci.co.uk/urdu/rss.xml |
| 24 نیوز | https://www.24urdu.com/rss/latest |
| ڈان نیوز | https://www.dawnnews.tv/feeds/latest-news (dates are wrong at the source; stories are current) |

**سب** (All) plays one story from each source in turn. The sources are in [`Models.kt`](app/src/main/java/com/mailmirza/urdunews/data/Models.kt) and Settings on the TV switches each one on or off.

## Screenshots

On a TCL Android TV, 3 Dec 2026.

**A story playing**: Jang's top stories, with the buttons row open (▼):

![A story from Jang playing](docs/screenshots/player-jang.jpg)

**سب (All)**: one story from each source in turn, with the Up next strip:

![The All tab with the buttons row](docs/screenshots/player-buttons.jpg)

**Choose a source (▲)**:

![The source picker](docs/screenshots/source-picker.jpg)

**Settings**: font, text size and sources:

![The Settings screen](docs/screenshots/settings.jpg)

## On screen

- **Urdu news, English controls.** Headlines, descriptions, source names and the date are in Urdu. Buttons, hints and Settings are in English.
- **Right to left.** The layout is mirrored for Urdu: the text sits on the right, and the photo on the left fades into the dark behind it. Sources without photos get their own colour.
- **One story at a time.** Each story stays for 12 seconds, with a progress bar.
- **Refreshing.** The app checks every 5 minutes while it's open and refreshes when the news is more than 30 minutes old. If a source is down, its last stories stay on screen.

## Settings (▼ then ⚙ Settings)

- **Font:** **Gulzar** (default), a Nastaliq designed for screens, or **Noto Naskh**. Both are bundled under the SIL Open Font License (see [FONT-LICENSE.txt](FONT-LICENSE.txt)).
- **Text size:** Small, Medium (default) or Large. Scales all text together.
- **Sources:** switch each source on or off.

All choices are remembered on the TV.

## Remote

| Key | Action |
|---|---|
| ▶ | Next story |
| ◀ | Previous story |
| ▲ | Choose a source |
| OK | Pause / play |
| ▼ | Buttons: QR, Pause, Next, Refresh, Settings |
| BACK | Close whatever is open |

## Build

Every push to `main` triggers GitHub Actions. It runs the unit tests and builds the APK, then:

- pushes `UrduNews.apk` and `BUILD.txt` to the **`apk`** branch, replacing the previous build
- attaches the APK to a GitHub Release (signed builds only)
- if the build fails, pushes the log to the **`build-log`** branch

To install on the TV:

```powershell
tvi UrduNews.apk
```

### Signing

Release builds are signed with a key that is **not** in this repo. CI reads it from these repository secrets:

| Secret | Value |
|---|---|
| `URDUNEWS_KEYSTORE_BASE64` | the `.jks` file, base64-encoded |
| `URDUNEWS_KEYSTORE_PASSWORD` | keystore password |
| `URDUNEWS_KEY_ALIAS` | `urdunews` |
| `URDUNEWS_KEY_PASSWORD` | key password |

Every update must be signed with the same key, or Android will refuse to install it over the existing app. Google Play also needs this key later, so keep a backup.

## Artwork

The app icon and TV banner, with the files used to draw them, are in [`docs/artwork`](docs/artwork).

## Tech

Kotlin · Jetpack Compose for TV · OkHttp · Coil (photos) · ZXing (QR codes) · Android's built-in XmlPullParser. Minimum Android 8.0 (API 26).

News content belongs to the respective publishers. This app only shows the headlines, short descriptions and photos their public feeds provide, and links back to the original articles.
