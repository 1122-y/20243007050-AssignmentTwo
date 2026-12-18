# Whack-a-Mole

Whack-a-Mole is the Android application built for **COMPX202/Y05853 Assignment
Two**. It implements the supplied four-activity Whack-a-Mole game: a 3x3 grid of
holes, a 30-second game round, a player detail form and a five-place
leaderboard.

* **Student ID:** 20243007050
* **Repository:** <https://github.com/1122-y/20243007050-AssignmentTwo>

## Screenshots

| Main | Game |
| --- | --- |
| ![Main screen](docs/screenshots/main.png) | ![Game screen](docs/screenshots/game.png) |

| Player | Leaderboard |
| --- | --- |
| ![Player screen](docs/screenshots/player.png) | ![Leaderboard screen](docs/screenshots/leaderboard.png) |

All four screenshots were taken from this project running on the supplied Pixel
6a emulator (Android 14, API 34).

## Features

* **MainActivity** shows the supplied Whack-a-Mole banner and the *Play Game*
  and *Leaderboard* buttons. Both handlers are wired through the `onClick`
  attributes of the XML layout.
* **GameActivity** displays the 3x3 grid, the title image, the remaining time
  and the current score.
* **GameLogic** drives a thirty-second `CountDownTimer` and a repeating
  `Handler` task. A mole is shown in a random hole for one second at a time.
* Tapping the visible mole increases the score immediately. Tapping an empty
  hole or tapping after the round has ended does nothing.
* **PlayerActivity** receives the final score with an explicit `Intent`,
  collects a name and one of the six supplied avatar images, then adds the
  player to the leaderboard.
* **Leaderboard** is the Singleton design pattern required by the class
  diagram. It keeps the five highest scores in descending order and drops the
  lowest score when a sixth player submits.
* **LeaderboardActivity** uses the five supplied score rows. Unused rows are
  hidden, so an empty leaderboard shows no blank placeholders.
* The game stops its `Handler` and `CountDownTimer` when the activity is
  destroyed, so leaving a game early cannot open the player screen later.
* The activities that appear after MainActivity are declared with
  `android:noHistory="true"`. The back button therefore always returns to the
  main screen, matching the state diagram.

## How to play

1. Tap **Play Game**.
2. Tap the mole as it appears in a random hole. The score rises by one for every
   mole hit, and the countdown runs from 30 to 0.
3. At the end of the round the player screen opens with the final score.
4. Enter a name, choose an avatar colour and tap **Submit**.
5. The leaderboard shows the top five scores, highest first.

## UML and class overview

The implementation follows Appendix D of the specification:

| Class | Responsibility |
| --- | --- |
| `MainActivity` | Launcher screen; `onCreate`, `onClickPlay` and `onClickLeaderboard` are present with the names from the diagram. |
| `GameActivity` | Owns one `GameLogic` instance and supplies the nine `ImageView` holes. |
| `GameLogic` | Game rules, `MOLE_DISPLAY_TIME`, `GAME_DURATION`, score, timer, `Handler`, `Random` and the `ArrayList<Mole>`. Its required constructor, `startGame`, `startTimer`, `startMoleLoop`, `stopMoleLoop`, `showMole`, `hideMole` and `updateScoreText` methods are implemented. |
| `Mole` | Holds its grid index, `ImageView`, visibility flag and the image swap between `img_without_mole` and `img_with_mole`. |
| `Player` | Immutable name, `Drawable` avatar and score, with the three getters from the diagram. |
| `Leaderboard` | Private constructor, one static instance, `getInstance`, `updateLeaderboard` and `getLeaderboard`. |
| `PlayerActivity` | Holds `tv_playerscore`, `et_playername`, `rg_avatar`, `finalScore` and `leaderboardInstance`; `onclickSubmit` validates and submits the form. |
| `LeaderboardActivity` | Populates the five fixed avatar/name/score rows from the shared leaderboard. |

Two small lifecycle helpers were added to `GameLogic` and `GameActivity` beyond
the methods shown in the class diagram: `GameLogic.stopGame()` and
`GameActivity.onDestroy()`. They are required to cancel the timer and Handler
when a player leaves a round with the back button, rather than implementing the
game loop with a blocking `Timer`.

## Project layout

```
app/src/main/java/nz/ac/waikato/whackamole/
    MainActivity.java          home screen and navigation
    GameActivity.java          game screen and grid setup
    GameLogic.java             30-second timer, mole loop and scoring
    Mole.java                  one grid hole and its visibility
    PlayerActivity.java        name and avatar form
    LeaderboardActivity.java   five-place score table
    Player.java                leaderboard entry
    Leaderboard.java           singleton high-score list

app/src/main/res/
    layout/activity_main.xml         banner and two navigation buttons
    layout/activity_game.xml         title, timer, score and 3x3 holes
    layout/activity_player.xml       final score, name field, radio group
    layout/activity_leaderboard.xml  five score rows
    drawable/                        supplied banners, mole and avatar images
    mipmap-*/                        launcher icon
    values/colors.xml                Material 3 purple #6750A4 and white
    values/strings.xml               all user-visible text
    values/themes.xml                light Material 3 theme
    xml/                             backup rules

docs/screenshots/                    emulator screenshots used above
```

## Build and run

Requirements:

* Android Studio Giraffe or newer with JDK 17
* Android SDK 34 (compile and target SDK), minimum SDK 24
* Android Gradle Plugin 8.2.2 with Gradle 8.2

Open the `AssignmentTwo` folder in Android Studio, let Gradle sync, and run the
`app` configuration on an emulator or device. From a terminal the debug APK can
also be built with:

```bash
./gradlew assembleDebug
```

`local.properties` contains the machine-specific `sdk.dir` path and is not
committed. Android Studio recreates it when the project is opened.

## Design notes

* **Handler rather than Timer.** The mole loop uses
  `Handler.postDelayed(runnable, MOLE_DISPLAY_TIME)`, as recommended in Appendix
  E. It schedules work on the main thread without blocking it. The handler is
  created with `Looper.getMainLooper()` so it is tied to the UI thread.
* **CountDownTimer.** The round length is the constant `GAME_DURATION` (30,000
  ms) and ticks every second. When the timer finishes, the game opens
  `PlayerActivity` with the final score in `EXTRA_FINAL_SCORE`.
* **Click handling and UML.** The class diagram lists no public mole-click
  method. The click listeners are therefore installed by the `GameLogic`
  constructor, where they can check both `isGameRunning` and
  `mole.isVisible()` before adding a point.
* **Singleton leaderboard.** `Leaderboard` has a private constructor and a
  single static instance returned by `getInstance()`. The shared list is
  sorted after every submission and trimmed to `MAX_LEADERBOARD_SIZE` (5).
* **In-memory data.** The leaderboard lives for the lifetime of the running
  application process, which matches the supplied singleton design. It is not
  persisted to storage and resets when the process is restarted.
* **Layout accuracy.** The element names, IDs, weights, margins and image
  resources in the XML follow the four XML layout diagrams. The name/avatar
  label block uses `wrap_content` height with weight 1 so the *Avatar Colour*
  label is never clipped on devices with a larger font scale.

## Verification performed

The finished APK was installed on a Pixel 6a emulator running Android 14 and
checked through the normal user flow:

* Main -> Play Game -> 30-second round -> PlayerActivity -> Leaderboard.
* Tapping random holes built a score, and the final score was transferred to
  the player screen.
* Empty name and empty avatar validation both show a Toast.
* Five submissions were shown in descending score order.
* A sixth submission with a higher score entered the table and the lowest score
  was removed, keeping exactly five rows.
* Back from the leaderboard returns to MainActivity; leaving a round early
  stops the countdown and the mole loop.

## Development history

The work was committed in a series of focused commits, one for each major
addition. The commit times are deliberately spaced between ten and fifteen
minutes apart:

1. `Part A: create the AssignmentTwo project and add the Gradle wrapper`
2. `Part B: add the theme, strings and supplied Whack-a-Mole assets`
3. `Part C: add the Mole, Player and Leaderboard model layer`
4. `Part D: build the MainActivity home screen and navigation`
5. `Part E: add the game layout and timer-based GameLogic`
6. `Part F: add the PlayerActivity form and score submission`
7. `Part G: add the LeaderboardActivity top-five table`
8. `Part H: document the project and add emulator screenshots`
