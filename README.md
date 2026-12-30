<p align="center"><img width="100%" src="docs/images/banner.png" alt="Cove. Mix a soundscape for focus."></p>

<p align="center">
<a href="https://github.com/intensivefootcream/cove/releases/latest"><img alt="Download APK" src="https://img.shields.io/badge/Download-APK-9be2cf?style=flat-square"></a>
<a href="#compatibility"><img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-ffb485?style=flat-square"></a>
<a href="https://github.com/intensivefootcream/cove/releases/latest"><img alt="Under 75 KiB" src="https://img.shields.io/badge/APK-under_75_KiB-b7c7ee?style=flat-square"></a>
<a href="#permissions-and-privacy"><img alt="Offline playback" src="https://img.shields.io/badge/Playback-offline-9be2cf?style=flat-square"></a>
<a href="https://github.com/intensivefootcream/cove/actions/workflows/android.yml"><img alt="Android build" src="https://github.com/intensivefootcream/cove/actions/workflows/android.yml/badge.svg"></a>
</p>

**Start your favourite mix with one tap, write down one small step and hide the controls.**

## The problem

When you are trying to start a task, picking the perfect playlist can turn into a task of its own. Some people prefer steady noise. Others find it distracting. A [2024 review of 13 studies](https://pubmed.ncbi.nlm.nih.gov/38428577/) found small average benefits from white or pink noise on short tasks among children and young adults with ADHD or elevated symptoms. The review found no eligible studies of brown noise. Cove lets you try different sounds, including silence, without prescribing a treatment.

## The fix

Tap Play to start with pink noise and a little rain. Tap **Nature library** to pick a field recording or a generated sound. Add your own song and adjust the three layers separately. Your last mix is remembered, even if you never name it.

```mermaid
flowchart TD
    A["Play in Cove, Quick Settings or Aster"] --> B["Recall the last mix"]
    B --> C["Generate coloured noise"]
    B --> N["Play a recording or generate nature"]
    N --> E
    B --> D["Loop an optional audio file"]
    C --> E["Apply levels and timer"]
    D --> E
    E --> F{"Timed session?"}
    F -->|Yes| G["Fade over the final 12 seconds"]
    F -->|No| H["Play until paused or ended"]
```

## What makes it different

| Typical task | In Cove |
|---|---|
| Find a background track | Combine a noise colour with one of 11 real recordings or five generated sounds. Add a song as a third layer. |
| Get started when a full session feels too big | Choose **First five** and enter one concrete action, such as “Open the report”. |
| Stay with the task | Focus view hides the mixer and clock. Look for the four corners on smaller screens. There are no streaks or scores. |
| Identify a distracting sound | Tap **Solo** on that layer. **Exit** brings back the mix. Tap a speaker to mute or restore a layer. |
| Return to a useful mix | Save the mix by name or use the quick panel to play your last settings. |

## Nature library

Real wind in pine trees, waves, rain, a stream, wood fire, rain against glass, Swedish woodland, night crickets, distant thunder and underwater sound. See the [complete catalogue and recording credits](docs/nature/v1/README.md).

1. Tap the nature sound in **Mixer**. Under **Recordings**, tap a download size to save that sound and select it. Press Play if the player is paused.
2. Tap **Solo** to hear the recording by itself. **Exit** restores your mix. A muted nature layer stays muted when you change sounds.
3. Use **Manage** to remove individual downloads. Choose **Off** or another sound before removing the active one. You can download it again later.

For offline setup use **Import ZIP** with the [complete recording pack](https://github.com/intensivefootcream/cove/releases/download/v1.2/Cove-Nature-1.2.zip), or the original six-file pack. Keep the ZIP intact. Cove recognises only the catalogue files and checks their sizes and SHA-256 digests. The complete pack takes about 26.4 MB after import. Generated sounds always work without a download.

## Screenshots

| Ready to start | Listen to one layer |
| --- | --- |
| <img src="docs/images/phone.png" width="325" alt="Cove with the Rainy desk mix ready to play"> | <img src="docs/images/muted.png" width="325" alt="Cove playing Pine wind while Brown noise is muted"> |
| Pick a mix or adjust any layer. | Brown is muted. Only Pine wind is playing. |

<img src="docs/images/tablet.png" width="100%" alt="Cove in a wide Android window with the task and player beside the mixer">

Android 15 emulator captures. In a wide window the player stays beside the mixer.

<img src="docs/images/library.png" width="360" alt="The Nature library with recordings, durations and download sizes">

Each row shows the length and offline availability of a recording.

## Install

Already have Cove? Choose **Settings → Check now** or install the APK over the existing version. Keep the existing app installed to preserve saved mixes.

1. Download **Cove.apk** from the [latest release](https://github.com/intensivefootcream/cove/releases/latest).
2. Open it on Android 10 or later. If prompted, allow your browser or file manager to install this app. You can turn that permission back off after installation.
3. Start with low media volume. Tap **Play**. For a one-tap shortcut, open the sliders at the top and select **Add Quick Settings tile**. On older Android versions, edit the panel and drag Cove into it.

## Permissions and privacy

| Android permission or access | Purpose | When |
|---|---|---|
| Foreground service and media playback | Keep a visible media session while sound is playing | Required for playback |
| Wake lock | Keep generating audio when the screen sleeps | Only during playback |
| File picker grant | Read the song you select, including when a saved mix is recalled | Optional |
| Internet | Download selected recordings and check or install updates from GitHub over HTTPS | Optional |
| Request package installs and update without user action | Let the Android installer handle a verified Cove update | Optional, subject to Android approval |

No account, tracking, adverts, microphone, contacts, location or broad storage access. Mixes, the task and selected file references live in private app storage. Android backup is disabled. Choose a local file for offline music. A cloud file provider may use its own connection. Opening external links uses your browser.

Recordings download from raw.githubusercontent.com when selected. GitHub receives the request and your IP address. Imported recordings stay in private app storage. Cove uses no account and never uploads your song or ZIP.

Update checks are off by default. Choose **Settings → Automatic updates** for daily checks on open or automatic installation when supported. Cove checks the release digest, package name, version and signing certificate. Android may still require confirmation. See [Android installer rules](https://developer.android.com/reference/android/content/pm/PackageInstaller.SessionParams#setRequireUserAction(int)).

## Using Cove

- **Mixer** — tap a layer name to see choices and explanations. Drag the wave to set volume. The wave shows the level you selected. Tap the speaker to mute or restore the previous volume. Changing a muted layer’s sound keeps it muted. Black silences the noise generator. Green and grey are interpretations. Velvet produces sparse soft impulses.
- **Solo** — hear one Cove layer at a time. Tap **Exit** to return to the mix. You can listen to a muted sound in Solo and it will return to mute on exit. Music from a separate app stays under that app’s control.
- **Music** — pick one supported file to loop it. Or choose **Play alongside another app**, then start your music elsewhere. The other app controls its own volume and keeps playing when Cove’s timer ends. In this mode Cove skips audio focus requests, so interruption behaviour can vary.
- **Session** — tap the duration for 5 to 90 minutes, a custom 1 to 720 minutes or continuous play. While playing, **+5** extends the timer. **Pause** preserves your place while the process remains in memory. **End** resets the session. Loading a preset starts its duration afresh if already playing.
- **Quick access** — use the panel tile, the system media controls or Space with the app in keyboard mode. Headphone disconnection pauses on Android’s noisy-output event. If Space moves focus without playing, press Tab first or use the on-screen button. Esc leaves focus view in DeX.
- **Aster** — enable **Settings → Aster shortcut** to expose an extra launcher icon. Reopen [Aster](https://github.com/intensivefootcream/aster), search for **Cove Toggle**, long-press the result and select **Set alias**. Enter `focus`. Type `focus` and press Enter to play or pause. Any launcher can call this optional action. It cannot change your mix or read your task.
- **Listening comfort** — levels are relative gains. They cannot measure the sound pressure at your ears. Keep device volume modest and take breaks. See [WHO safe listening advice](https://cdn.who.int/media/docs/default-source/ncds/tips-for-safe-listening.pdf).

## Troubleshooting

<details><summary>My recording is silent or the download failed.</summary>

Look for **Muted** on the nature row and check whether another layer is in Solo. Tap a speaker to restore the previous volume. If your network blocks GitHub, transfer the complete ZIP from another device and use **Import ZIP**. When you select a recording while stopped, press Play to hear it.
</details>


<details><summary>How can I tell Brown noise and Pine wind apart?</summary>

Choose **Mixes → First five** and press Play. Tap the speaker on Brown. The label changes to **Muted** and the player lists only Pine wind. Raise the green wave to hear rustling needles. Switch Brown to White while muted, then tap the crossed speaker to bring it back. Use **Solo** on White to compare colours while listening.
</details>

<details><summary>My music stops or gets quieter.</summary>

Android manages audio focus between apps. Choose the alongside option first. If your player or device still interrupts the mix, select a local file instead. Streaming subscriptions and protected downloads cannot be imported as files.
</details>

<details><summary>The audio stops with the screen off.</summary>

Check whether Cove appears in Samsung’s sleeping or deep sleeping apps. If necessary, remove it from that list. Unrestricted battery use can increase power consumption. Do not force-stop the app.
</details>

<details><summary>Aster cannot find the shortcut.</summary>

Check for the second Cove Toggle icon in the launcher. Close and reopen Aster so it reloads launcher entries. A duplicate alias needs a different keyword.
</details>

<details><summary>A saved song is unavailable.</summary>

Reselect the file after moving or deleting it, revoking access, or disconnecting cloud storage. Save the updated mix again.
</details>

## Build from source

Use JDK 17, Android SDK 35, build tools 35.0.0, Gradle 8.14.3 and Android Gradle Plugin 8.7.3. No third-party runtime dependencies.

```sh
gradle :app:assembleDebug
javac -d /tmp/cove-check app/src/main/java/io/github/intensivefootcream/cove/Sound.java tests/AudioCheck.java tests/IsolationCheck.java
java -cp /tmp/cove-check io.github.intensivefootcream.cove.AudioCheck
java -cp /tmp/cove-check io.github.intensivefootcream.cove.IsolationCheck
```

For your own release set `COVE_STORE` to an absolute path to your keystore with alias `cove` and set `COVE_PASSWORD` through your local secret manager. Run `gradle :app:assembleRelease` or `bash build-sdk.sh` with `ANDROID_HOME` set. The SDK script writes `build/sdk/Cove.apk`. Keep the signing key private. A fork needs its own release endpoint, package and signing key. Version changes apply to both build paths.

| File | Role |
|---|---|
| Home, Coast, Glyph and Level | Responsive controls, accessible labels and hand-drawn scenery |
| Mix and Sound | Saved session settings and the stereo signal generators |
| Player | Foreground service, separate nature and song decoders, media session and timer |
| Field and Nature | Catalogue, integrity checks, offline storage, import and picker |
| Panel and Toggle | Quick Settings and the optional launcher action |
| Updates and UpdateResult | GitHub release checks and Android installation |
| tests | Standalone audio tests and a fresh-emulator smoke test |
| app/src/debug | Instrumentation to exercise controls and check the active player against saved levels. Excluded from the release |

## Compatibility

Android 10+ (API 29). Targets Android 15 (API 35). Android 15 emulator checks covered phone and tablet layouts, touch playback and pause, the foreground media session, and keyboard resume after Tab. The mixer test raises Pine wind with Brown muted, changes the muted colour to White, restores the previous level and changes colour in Solo. Automated sample tests check exact silence and compare the muted mix with a separate wind-only generator. The engine fades a muted layer to zero over 8 ms. Device and Bluetooth buffers add latency. The Android debug test imports two recordings, uses one as a stand-in for a local song, checks both decoders and verifies mute and Solo while coloured noise is active. Samsung One UI, DeX, real headphones and third-party player behaviour need physical-device testing. Synthesis runs continuously during playback. Sound and battery use vary by device. No clinical or hearing calibration is implied.

## Licence

Code and artwork are [MIT](LICENSE) © intensivefootcream. Field recordings are [CC0](docs/nature/v1/README.md).

<img src="docs/images/icon-128.png" width="48" alt="Cove sunrise">
