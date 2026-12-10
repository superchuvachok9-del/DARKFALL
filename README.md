# Happy Farm (formerly DARKFALL)

A small Android idle-farm prototype built with Kotlin and OpenGL ES 2.0.

## Project
- Android Studio / CodeAssist Gradle project
- Kotlin + Android SDK
- OpenGL ES 2.0 isometric 3D scene
- Landscape orientation
- Min SDK 23

## First prototype features
- Stylized isometric farm scene with farmhouse, barn, crop beds, trees, fence and a moving chicken
- Basic coin and wheat counters
- Plant / harvest / upgrade buttons
- Persistent progress and capped offline earnings
- No external assets, paid APIs, or network permission required

## Open in CodeAssist
1. Clone this repository.
2. Open the repository root (the folder containing `settings.gradle.kts`) as a Gradle project.
3. Allow Gradle sync to finish.
4. Build and run the `:app` configuration.

## Build requirements
- JDK 17
- Android SDK platform 35
- Android Gradle Plugin 8.6.1
- Kotlin 2.0.21

This is the foundation prototype, not the finished game. The next development pass should add real crop growth timers, animal production, better 3D meshes/materials, sound, and a proper upgrade/shop screen.
