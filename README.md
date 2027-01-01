<p align="center"><img width="100%" src="docs/images/banner.png" alt="Cove. Mix a soundscape for focus."></p>

<p align="center">
<a href="https://github.com/intensivefootcream/cove/releases/latest"><img alt="Download APK" src="https://img.shields.io/badge/Download-APK-9be2cf?style=flat-square"></a>
<a href="#compatibility"><img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-ffb485?style=flat-square"></a>
<a href="https://github.com/intensivefootcream/cove/releases/latest"><img alt="1.82 MB" src="https://img.shields.io/badge/APK-1.82_MB-b7c7ee?style=flat-square"></a>
<a href="#permissions-and-privacy"><img alt="Offline playback" src="https://img.shields.io/badge/Playback-offline-9be2cf?style=flat-square"></a>
<a href="https://github.com/intensivefootcream/cove/actions/workflows/android.yml"><img alt="Android build" src="https://github.com/intensivefootcream/cove/actions/workflows/android.yml/badge.svg"></a>
</p>

**Pick a sound, name the next small step and put the screen away.**

## The problem

When you are trying to start a task, picking the perfect playlist can turn into a task of its own. Some people prefer steady noise. Others find it distracting. A [2024 review of 13 studies](https://pubmed.ncbi.nlm.nih.gov/38428577/) found small average benefits from white or pink noise on short tasks among children and young adults with ADHD or elevated symptoms. The review found no eligible studies of brown noise. Cove lets you try different sounds, including silence, without prescribing a treatment.

## The fix

Tap Play to start with pink noise and a little rain. Tap **Country rain** to explore the field recordings. Add your own song and adjust the three layers separately. Your last mix is remembered, even if you never name it.

```mermaid
flowchart TD
    A["Play in Cove, a widget, Quick Settings or Aster"] --> B["Recall the last mix"]
    B --> C["Generate coloured noise"]
    B --> N["Crossfade a field recording"]
    N --> E
    B --> D["Loop an optional audio file"]
    C --> E["Apply levels and timer"]
    D --> E
    E --> F{"Timed session?"}
    F -->|Yes| G["Fade into a break, another round or silence"]
    F -->|No| H["Play until paused or ended"]
```

## What makes it different

| Typical task | In Cove |
|---|---|
| Find a background track | Combine a noise colour with one of 12 field recordings. Add a song as a third layer. |
| Get started when a full session feels too big | Choose **First five** and enter one concrete action, such as “Open the report”. |
| Stay with the task | Focus view hides the mixer and clock. Look for the four corners on smaller screens. There are no streaks or scores. |
| Identify a distracting sound | Tap **Solo** on that layer. **Exit** brings back the mix. Tap a speaker to mute or restore a layer. |
| Return to a useful mix | Save the mix by name or use the quick panel to play your last settings. |

## Night train

| A quiet carriage | Expanded notification |
|---|---|
| <img src="docs/images/train.png" width="300" alt="Night train with a moonlit viaduct and sleep timer"> | <img src="docs/images/notification.png" width="300" alt="Cove session controls in the Android notification shade"> |
| Choose **Mixes → Night train**. The train moves across the bridge as the timer runs. | Allow notifications and expand the session card. Android 15 emulator shown. |

Night train uses a real recording from a sleeping car at night, with Sleeper car at 44% and Brown noise at 14%. It mutes your Cove song and switches off alongside mode. Press Play and the mix will fade away over the last two minutes of a 45-minute session. There is no end chime. Use **Solo** on Sleeper car for train sounds alone.

To use another duration or a different recording, tap the time and choose **Sleep timer**. Choose 15, 30, 45, 60, 90 or 120 minutes. Focus timers keep your existing chime preference. Only audio inside Cove fades.

## Sound library

Real wind in pine trees, waves, rain, a stream, wood fire, rain against glass, Swedish woodland, night crickets, distant thunder underwater sound and a train at night. See the [complete catalogue and recording credits](docs/nature/v1/README.md).

1. Tap the recording name in **Mixer**. Tap a download size to save that sound and select it. Press Play if the player is paused.
2. Tap **Solo** to hear the recording by itself. **Exit** restores your mix. A muted nature layer stays muted when you change sounds.
3. Use **Manage** to remove individual downloads. Choose **Off** or another sound before removing the active one. You can download it again later.

For offline setup use **Import ZIP** with the [original 11-recording pack](https://github.com/intensivefootcream/cove/releases/download/v1.2/Cove-Nature-1.2.zip), or the original six-file pack. Keep the ZIP intact. Cove recognises only the catalogue files and checks their sizes and SHA-256 digests. Country rain and Sleeper car are in the APK and the ten optional downloads use about 25 MB. Older mixes automatically map rain, waves, pine wind, fire and streams to their field recordings. Select a mix to download any missing audio.

**Loop crossfade** is in the Sound library and Settings. Cove cues a second copy, then fades the first out while the second fades in. The default is six seconds. Try twelve for wind and waves, or two if individual bird calls overlap. The new setting applies to the next transition. The music layer keeps its own loop. Distinct calls or thunder can still sound familiar on repeat.

## Follow the boat

Choose a postcard under **Mixes**. Each shows its sound layers, timer and download size or offline status. Built-in mixes keep your current music choice. Night train starts with the music layer muted. Your own saved mixes restore their original music.

Tap the time beside Play to pick a session. Selecting another timer starts a fresh session if sound is already playing.

| Timer | What happens |
|---|---|
| Pomodoro | Four 25-minute rounds. Breaks last five minutes, with a final 15-minute break. |
| Quick sprints | Three 10-minute rounds with two-minute breaks. |
| Deep work | Two 50-minute rounds with ten-minute breaks. |
| Just start and Countdown | Five minutes or a single countdown of 1–720 minutes. |
| Sleep timer | A two-minute fade and silent finish. |
| Open focus | Count up until you decide to stop. |
| Custom intervals | Choose a focus duration, break and number of rounds. |

The boat sails to the lighthouse during focus and returns during a break. Open focus makes one crossing per hour. The sound drops to a quarter of its usual gain on breaks and fades up for the next round. Tap the time during a cycle to skip ahead. The last break ends the session. Turn off **Gentle motion** for still scenery or enter **Focus view** to hide both boat and timer.

## Keep your place

| Panorama and Mini | Choose your sound |
|---|---|
| <img src="docs/images/widgets.png" width="325" alt="Cove widget controls in the in-app widget preview"> | <img src="docs/images/colors.png" width="325" alt="Noise colour picker with individual colours and listening notes"> |
| Interactive preview in Cove on Android 15. Widget placement depends on your launcher. | The name, slider and percentage share a colour. Labels also show the level and mute state. |

1. Open **Settings → Widgets** to try both layouts. Tap **Add Panorama to Home** or **Add Mini**, or use the Home screen widget picker.
2. **Mini** shows the time and Play or Pause. **Panorama** adds a moving landscape, mix name, Next mix and End. On wider layouts, **+5** extends the current phase. The system updates the clock. The journey advances about every 30 seconds. Gentle motion adds ripples or twinkling stars where the host supports animation.
3. Save two mixes with noise or nature to create a rotation. Next mix changes only the sound layers and keeps the timer and music. It skips missing downloads and song-only mixes. With fewer than two saved options it also offers Rainy desk and Rain study.
4. Choose a black background or hide mix names in **Settings → Widgets**. Your task and song filename stay out of these controls. Cover art may still suggest the recording.

**Session card.** On Android 13 and later, allow notifications when you first play a mix in Cove. Swipe down to notifications and expand the Cove card for the panorama. The compact view shows the clock and a playback button. **Settings → Widgets** lets you disable the extra card or open Android notification settings. The standard media player remains separate. Black widget backgrounds and disabled animations suppress scene motion.

**Lock screen.** Allow lock screen notifications for Cove. On Galaxy, choose **Cards** and allow Cove to show content if you want to see the mix. Android and One UI control how much appears while locked and may show a static or collapsed view. Try the lock screen widget picker on compatible devices. On Galaxy devices with [Good Lock / LockStar](https://galaxystore.samsung.com/detail/com.samsung.systemui.lockstar), check its app widget options. For the [Galaxy Tab S11 Ultra](https://www.samsung.com/us/support/answer/ANS10007364/), enable **Settings → Lock screen → Now bar → Media player**. Start playback, then lock the screen. The system chooses the visible buttons and may require unlocking. Now Bar uses the media session and has its own layout.

**Timer chime.** A soft tap marks automatic focus timer changes and completion. Sleep timers always finish silently. Choose **Settings → Timer chime → Off**, **Whisper** (default) or **Soft**. Selecting a sound plays a preview using media volume. Manual skips are silent.

## Screenshots

| Choose a soundscape | Set a timer |
|---|---|
| <img src="docs/images/mixes.png" width="325" alt="Mixes with hand-drawn landscapes, durations and download sizes"> | <img src="docs/images/timers.png" width="325" alt="The session timer with Pomodoro, sprints and open focus"> |
| Thirteen illustrated starting points. | Pick a rhythm or build your own. |


| Ready to start | Listen to one layer |
| --- | --- |
| <img src="docs/images/phone.png" width="325" alt="Cove with the Rainy desk mix ready to play"> | <img src="docs/images/muted.png" width="325" alt="Cove playing High pines while Brown noise is muted"> |
| Pick a mix or adjust any layer. | Brown is muted. Only High pines is playing. |

<img src="docs/images/tablet.png" width="100%" alt="Cove in a wide Android window with the task and player beside the mixer">

Android 15 emulator captures. In a wide window the player stays beside the mixer.

<img src="docs/images/library.png" width="360" alt="The Sound library with recordings, durations and download sizes">

Each row shows the length and offline availability of a recording. Open **Loop crossfade** at the bottom to adjust the transition.

## Install

Already have Cove? Choose **Settings → Check now** or install the APK over the existing version. Keep the existing app installed to preserve saved mixes.

1. Download **Cove.apk** from the [latest release](https://github.com/intensivefootcream/cove/releases/latest).
2. Open it on Android 10 or later. If prompted, allow your browser or file manager to install this app. You can turn that permission back off after installation.
3. Start with low media volume. Tap **Play**. For a one-tap shortcut, open the sliders at the top and select **Add Quick Settings tile**. On older Android versions, edit the panel and drag Cove into it.

## Permissions and privacy

| Android permission or access | Purpose | When |
|---|---|---|
| Foreground service and media playback | Keep a visible media session while sound is playing | Required for playback |
| Notifications | Show the optional silent session card while playing and briefly while paused | Optional |
| Wake lock | Keep generating audio when the screen sleeps | Only during playback |
| File picker grant | Read the song you select, including when a saved mix is recalled | Optional |
| Internet | Download selected recordings and check or install updates from GitHub over HTTPS | Optional |
| Request package installs and update without user action | Let the Android installer handle a verified Cove update | Optional, subject to Android approval |

No account, tracking, adverts, microphone, contacts, location or broad storage access. Paused sessions, mixes, the task and selected file references live in private app storage. Android backup is disabled. Choose a local file for offline music. A cloud file provider may use its own connection. Opening external links uses your browser.

Recordings download from raw.githubusercontent.com when selected. GitHub receives the request and your IP address. Imported recordings stay in private app storage. Cove uses no account and never uploads your song or ZIP.

Update checks are off by default. Choose **Settings → Automatic updates** for daily checks on open or automatic installation when supported. Cove checks the release digest, package name, version and signing certificate. Android may still require confirmation. See [Android installer rules](https://developer.android.com/reference/android/content/pm/PackageInstaller.SessionParams#setRequireUserAction(int)).

## Using Cove

- **Mixer** — tap a layer name to see choices and explanations. Drag the circular grip or tap the ribbon to change volume. Its filled section shows the selected gain. Tap the speaker to mute or restore the previous volume. Changing a muted layer’s sound keeps it muted. Black silences the noise generator. Green and grey are interpretations. Velvet produces sparse soft impulses.
- **Solo** — hear one Cove layer at a time. Tap **Exit** to return to the mix. You can listen to a muted sound in Solo and it will return to mute on exit. Music from a separate app stays under that app’s control.
- **Music** — pick one supported file to loop it. Or choose **Play alongside another app**, then start your music elsewhere. The other app controls its own volume and keeps playing when Cove’s timer ends. In this mode Cove skips audio focus requests, so interruption behaviour can vary.
- **Session** — tap the time to set up a session. While playing, **+5** extends the timer. **Pause** saves the phase, time and playback positions locally. Cove releases the audio hardware and wake lock. Paused media controls stay available for up to ten minutes while Android keeps the service alive. After that, resume from a widget or the app. **End** resets the session. Loading a preset starts its duration afresh if already playing.
- **Quick access** — use the panel tile, the system media controls or Space with the app in keyboard mode. Headphone disconnection pauses on Android’s noisy-output event. If Space moves focus without playing, press Tab first or use the on-screen button. Esc leaves focus view in DeX.
- **Aster** — long-press the main Cove icon for **Play / Pause** on supported launchers. For a direct Aster alias, turn on **Settings → Aster launcher icon**. This optional second icon belongs to the same app. Hide it in the same menu. Reopen [Aster](https://github.com/intensivefootcream/aster), search for **Cove Toggle**, long-press the result and select **Set alias**. Enter `focus`. Type `focus` and press Enter to play or pause. Any launcher can call this optional action. It cannot change your mix or read your task.
- **Listening comfort** — levels are relative gains. They cannot measure the sound pressure at your ears. Keep device volume modest and take breaks. See [WHO safe listening advice](https://cdn.who.int/media/docs/default-source/ncds/tips-for-safe-listening.pdf).

## Troubleshooting

<details><summary>My lock screen has no Cove widget.</summary>

Check whether the device supports adding third-party widgets to the lock screen. If it only offers system widgets, try LockStar on supported Galaxy devices, use the media player while listening or add the Cove Quick Settings tile. A widget may be available on Home only.
</details>

<details><summary>My recording is silent or the download failed.</summary>

Look for **Muted** on the nature row and check whether another layer is in Solo. Tap a speaker to restore the previous volume. If your network blocks GitHub, transfer the complete ZIP from another device and use **Import ZIP**. When you select a recording while stopped, press Play to hear it.
</details>


<details><summary>How can I tell Brown noise and High pines apart?</summary>

Choose **Mixes → First five** and press Play. Tap the speaker on Brown. The label changes to **Muted** and the player lists only High pines. Raise the green wave to hear rustling needles. Switch Brown to White while muted, then tap the crossed speaker to bring it back. Use **Solo** on White to compare colours while listening.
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
javac -d /tmp/cove-check app/src/main/java/io/github/intensivefootcream/cove/{Sound,Session,Cross}.java tests/*.java
java -cp /tmp/cove-check io.github.intensivefootcream.cove.AudioCheck
java -cp /tmp/cove-check io.github.intensivefootcream.cove.IsolationCheck
java -cp /tmp/cove-check io.github.intensivefootcream.cove.SessionCheck
```

For your own release set `COVE_STORE` to an absolute path to your keystore with alias `cove` and set `COVE_PASSWORD` through your local secret manager. Run `gradle :app:assembleRelease` or `bash build-sdk.sh` with `ANDROID_HOME` set. The SDK script writes `build/sdk/Cove.apk`. Keep the signing key private. A fork needs its own release endpoint, package and signing key. Version changes apply to both build paths.

| File | Role |
|---|---|
| Home, Coast, Rail, Voyage, CollectionView, Postcard, Glyph and Level | Responsive controls, accessible labels and hand-drawn scenery |
| Mix and Sound | Saved session settings and the stereo signal generators |
| Player, Cross and Session | Foreground service, overlapping nature decoders, separate song, media session and focus timing |
| Field and Nature | Catalogue, integrity checks, offline storage, import and picker |
| Panel, Shortcut and Toggle | Quick Settings and the optional launcher action |
| Harbor, Mini, Card and WidgetSheet | Live Android widgets, privacy options and interactive preview |
| Chime | Locally generated, volume-limited timer cue |
| Updates and UpdateResult | GitHub release checks and Android installation |
| tests | Standalone audio tests and a fresh-emulator smoke test |
| app/src/debug | Instrumentation to exercise controls and check the active player against saved levels. Excluded from the release |

## Compatibility

Android 10+ (API 29). Targets Android 15 (API 35). Country rain and Sleeper car account for about 1.71 MB of the 1.82 MB APK.

| Check | Coverage |
|---|---|
| Android 15 emulator | Phone and tablet layouts, light and AMOLED themes, play, pause, foreground media service and keyboard resume |
| Widgets | Exercise both interactive layouts in Cove, extend a session, cycle mixes, check privacy and resume a paused round |
| Mixer | Raise High pines with Brown muted, switch to White while muted, restore the previous volume and switch colours in Solo |
| Playback | Import three catalogue entries, use a recording as a local song, verify that both nature players overlap and hand off while noise and the song play |
| Timing | Test a Pomodoro break and the next focus round on Android. Run accelerated clock checks for the final long break, open sessions, extensions and paused time |
| Sleep | Play the bundled train mix, check the half-faded level, silent end and removal of the session card |
| Signal | Verify digital silence after the 8 ms noise ramp, switches across all eight active colours and the equal-power fade curve |

The emulator checks player state, gain and the same RemoteViews used by the widget preview. Screenshots show Cove and the Android notification shade. Listening with headphones and testing physical lock screens, Samsung Now Bar and LockStar, DeX, Bluetooth latency and other music apps still need physical devices. Sound and battery use vary by device. No clinical or hearing calibration is implied.

## Licence

Code and artwork are [MIT](LICENSE) © intensivefootcream. Field recordings are [CC0](docs/nature/v1/README.md).

<img src="docs/images/icon-128.png" width="48" alt="Cove sunrise">
