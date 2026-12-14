# HW1 – Obstacle Race 🏎️

Android obstacle race game written in Kotlin.

## Features
- Three-lane road
- Car that moves left and right (arrow buttons)
- Obstacles (rocks) on the road
- Driving at a constant speed – the obstacles come toward the car
- Crash notification – Toast message + vibration
- 3 lives (hearts at the top of the screen)
- Endless game – 3 new lives after losing all of them

## Implementation
- **No Canvas** – the road is a grid of `AppCompatImageView`s (7 rows × 3 lanes + car row). Movement is shown only by switching visibility.
- `logic/GameManager` – game logic only: obstacles matrix, car lane, lives and collisions.
- `utilities/SignalManager` – Toast + vibration (singleton).
- `utilities/Constants` – game, timer, logging and state keys constants.
- `MainActivity` – UI only. A `Handler` + `Runnable` game loop starts in `onStart` and stops in `onStop`.
- Game state is kept on rotation / process recreation with `onSaveInstanceState`.

## Demo video
▶️ [Watch the demo video (Google Drive)](https://drive.google.com/file/d/1kjQX7T7ZtaGAqNndkvYWK_vvS2p1CtbJ/view?usp=sharing)

A copy of the video is also in [`demo/HW1-demo.mp4`](demo/HW1-demo.mp4).
