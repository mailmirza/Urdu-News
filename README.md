# Urdu News · اردو خبریں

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

**سب** (All) plays one story from each source in turn. The sources are in [`Models.kt`](app/src/main/java/com/mailmirza/urdunews/data/Models.kt), and **ذرائع** (Sources) on the TV switches each one on or off.

## On screen

- **Right to left.** The whole layout is mirrored for Urdu, and all text uses **Noto Nastaliq Urdu**, which is bundled with the app. The font is under the SIL Open Font License (see [FONT-LICENSE.txt](FONT-LICENSE.txt)).
- **One story at a time.** Each story stays for 12 seconds, with a progress bar. The photo sits on the left and fades into the dark behind the text; sources without photos get their own colour.
- **Refreshing.** The app checks every 5 minutes while it's open and refreshes when the news is more than 30 minutes old. If a source is down, its last stories stay on screen.

## Remote

| Key | Action |
|---|---|
| ◀ | Next story |
| ▶ | Previous story |
| ▲ | Choose a source |
| OK | Pause / play |
| ▼ | Buttons: QR, Pause, Next, Refresh, Sources |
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

## Tech

Kotlin · Jetpack Compose for TV · OkHttp · Coil (photos) · ZXing (QR codes) · Android's built-in XmlPullParser. Minimum Android 8.0 (API 26).

News content belongs to the respective publishers. This app only shows the headlines, short descriptions and photos their public feeds provide, and links back to the original articles.
