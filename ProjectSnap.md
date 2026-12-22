I am developing an Android 16 (API 36) app in Kotlin + Jetpack Compose + Material 3 called "Toddler Music Playroom" (com.toddler.musicplayroom) for 2–4-year-old toddlers.

Current Project Architecture & State

• Build & Target: Gradle 8.11.1, AGP 8.9.0, Kotlin 2.1.10, compileSdk = 36, targetSdk = 36, minSdk = 26, landscape-locked immersive fullscreen (WindowInsetsControllerCompat).
• Audio Engine (audio/):
	• SoundEngine.kt: Interface for pentatonic notes (0..5 = C4, D4, E4, G4, A4, C5), 6 animal sounds (LION, FROG, DUCK, COW, MONKEY, BIRD), and 5-voice multi-touch synth.
	• ProceduralSoundEngine.kt: Zero-asset PCM 16-bit synthesizer (AudioTrack MODE_STATIC for one-shots + low-latency MODE_STREAM mixer thread for 5-finger synth).
• UI Components (ui/components/):
	• ParentGateBackButton.kt: Top-left icon button requiring a 1.0-second continuous press with a circular progress ring.
	• ToddlerVectors.kt: Custom Canvas drawings for the 6 cute animal faces.
• Screens (ui/screens/ & MainActivity.kt):
	• HomePlayroomScreen.kt: 2x2 grid of bouncing icon cards triggering immediately on awaitFirstDown.
	• XylophoneScreen.kt: 6 rainbow bars with multi-touch slide-glissando (awaitEachGesture) and particle bursts.
	• AnimalDrumScreen.kt: 2x3 grid of 6 animal pads with multi-touch palm-slap support and spring bounce animations.
	• FingerPaintSynthScreen.kt: Dark starry canvas supporting 5 simultaneous fingers with neon trails, Y-axis pitch snapping, and X-axis vibrato.
	• FollowLightsPianoScreen.kt: Upright wooden piano UI with 6 white ivory keys, decorative black sharps, color-coded dots, wait-for-input star guide, and an icon-only top-right selector for 3 songs (Twinkle Twinkle, Mary Had a Little Lamb, Row Your Boat).

Next Task

Please follow my modular chunking rule (max 200 lines per code block) and help me with: [INSERT YOUR NEXT FEATURE OR CHANGE HERE]
