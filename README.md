# DARKFALL

**2D Pixel Art Dark Fantasy Action RPG** built with Godot 4 and GDScript.

DARKFALL is a side-view action RPG focused on fast, responsive combat, procedural dungeons, meaningful loot, and a persistent hub.

## Current milestone: First Playable foundation

This initial repository setup contains:

- Godot 4 project configuration using the Compatibility renderer.
- A first playable character scene with a temporary procedural pixel-style knight.
- Horizontal movement, jumping, a basic attack pose, and a short dodge.
- A dark fantasy test arena with a camera that follows the player.
- Initial mobile touch-control overlay.
- Keyboard controls for desktop testing.

## Controls

| Action | Keyboard |
|---|---|
| Move | A / D or Arrow keys |
| Jump | Space / W / Up |
| Attack | J / Z |
| Dodge | K / X |

On supported mobile builds, touch controls appear near the bottom of the screen.

## Open the project

1. Download or clone this repository.
2. Open Godot 4 Android Editor.
3. Import the folder containing `project.godot`.
4. Open the project and run the main scene.

## Project structure

```
DARKFALL/
├── project.godot
├── scenes/
│   ├── main/
│   │   └── main.tscn
│   └── player/
│       └── player.tscn
└── scripts/
    ├── player/
    │   ├── player_controller.gd
    │   └── player_visual.gd
    ├── ui/
    │   └── virtual_controls.gd
    └── world/
        └── arena_visual.gd
```

## Design pillars

- Fast, readable, skill-based combat.
- Death returns the player to the hub and removes loot from the current expedition.
- Equipment brought from the hub and permanent progression are retained.
- Procedural dungeons are assembled from authored room templates.
- The game is designed for mobile play from the beginning.

## Development status

The current character art is a temporary procedural placeholder. It will be replaced by a consistent original pixel-art asset set as the visual direction is produced and integrated.
