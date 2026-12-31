# ChessVision-Android

Offline chess study app: set up a position, analyse it with Stockfish, see the best move as an arrow.

Status: first stage. **Not yet compiled or tested.**

## Build
1. Open this folder in a current Android Studio (JDK 17) and let Gradle sync. The Gradle wrapper is not included; with Gradle 8.9+ installed, run `gradle wrapper`.
2. Download the Android ARMv8 build from https://stockfishchess.org/download/ , extract it, and save the binary as `app/src/main/jniLibs/arm64-v8a/libstockfish.so`.
3. Run on an arm64 phone (Android 10+), or build with `./gradlew assembleDebug`. Tests: `./gradlew testDebugUnitTest`.

## Structure
`Fen.kt` position and validation, `engine/` UCI process and five modes, `ui/Board.kt` board and arrow.

## Troubleshooting
"Stockfish is missing": check step 2 and the exact file name. x86 emulators are not supported.

## Not done yet
Image/photo piece recognition, history, settings persistence, play against Stockfish, screenshots.

## Licence
Stockfish is GPLv3. If you distribute the app with it, release this project under GPLv3 and include the licence text and Stockfish source link.
