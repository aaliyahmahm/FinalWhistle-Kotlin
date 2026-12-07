# Final Whistle: Penalty Shootout
Native Kotlin Android game. Five shots; three goals to win. Keeper picks randomly. Secret name: GoldenBoot. Personal best persists locally.

## Setup
1. Download or clone this GitHub repository.
2. Open the FinalWhistle project folder in Android Studio.
3. Allow Gradle to sync and install any required dependencies.
4. Select an Android emulator or physical Android device.
5. Click Run to launch the game.

The game is developed in Kotlin using native Android Views and requires a minimum SDK of 23.

## Challenges
1 restart; 2 saved instance state; 3 results activity and intent extras; 4 outcomes array; 5 player name; 6 GoldenBoot; 7 toolbar; 8 ACTION_SEND; 12 custom onDraw; 13 pitch shapes; 14 ball animation; 15 AnimatorSet; 17 icon; 18 dynamic scoreboard.

## Test checklist
- Five shots end the game; 3+ goals win, otherwise lose.
- GoldenBoot guarantees five goals; normal names use random keeper.
- Rotate after two shots and during a shot: score/history remain, in-flight animation settles.
- Restart during animation and after game; no extra shots after five.
- Results shows correct name, goals and best; share opens chooser; Play again resets.
- Close/reopen: best persists. Check small screen scrolling and landscape.

Successfully built and tested in Android Studio using a Medium Phone API 37 emulator.