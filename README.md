# Happy Farm

Android idle-farm game in Kotlin and OpenGL ES 2.0. The project is being developed in playable milestones; it is not yet a finished commercial-quality game.

## Current gameplay foundation
- Persistent farm state stored locally as structured JSON in SharedPreferences.
- Three crop types with different seed costs, growth times, yields and level unlocks.
- Six farm plots, three initially open; additional plots unlock through progression.
- Harvest rewards coins, resources and experience.
- Level progression, level-up rewards and production upgrades.
- Chicken, cow and sheep production tracks, with offline production capped at eight hours.
- Resource counters and a compact landscape HUD.
- OpenGL scene reuses one cube vertex buffer instead of allocating a new direct buffer for every object on every frame.
- OpenGL interactions are queued onto the GL thread.

## Current controls
1. Select a crop.
2. Press **ПОСАДИТЬ** to seed the next available plot.
3. Wait for its growth timer, then use **СОБРАТЬ ВСЁ**.
4. Collect animal products with **ПРОДУКТЫ**.
5. Spend coins on new plots and production upgrades; level milestones unlock carrots, corn, cows and sheep.

## Build
- JDK 17
- Android SDK 35
- Android Gradle Plugin 8.6.1
- Kotlin 2.0.21
- Min SDK 23

Open the repository root in CodeAssist and let Gradle sync. The current milestone has not yet been verified by a local Android build or a fresh device install.

## Roadmap to the complete game
1. Replace primitive block scenery with custom low-poly meshes, soft lighting, shadows, animated vegetation, water and richer building silhouettes.
2. Add individually selectable plots, crop-specific growth stages, weather bonuses and harvest feedback.
3. Add animal pens with visible animals, feeding, happiness, production and upgrade levels.
4. Add production chains: wheat → flour → bread; milk → cheese; wool → cloth.
5. Add order board, customer requests, contracts, daily tasks, achievements and seasonal events.
6. Add a real shop, inventory, building placement, territory expansion and unlock progression.
7. Add sound, haptics, accessibility settings, save migration/backup and performance profiling on target Android devices.

The code in this repository is an evolving foundation. Features listed in the roadmap are not represented as already completed.
