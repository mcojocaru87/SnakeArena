# Snake Arena — product and acceptance criteria

Build an original Android game inspired by the user's reference, not a copy of its assets or branding. No network permissions, ads, account or backend. Target 100 simultaneous snakes including the player, with AI competitors and respawns.

## Milestone 1: playable prototype
- Menu: name, 5 skins, 3 difficulty levels, best score.
- Arena: continuous movement, drag steering and separate multitouch boost, food and magnet pickups, body collisions, death drops, map, rank, kills and leader indicator.
- Pause/resume, retry and local best score.

## Milestone 2: quality
- Tune collision fairness, spawn protection, AI personalities, boost costs, growth and magnet feel.
- Add polished original art, skin previews, particles, optional sound/haptics, settings and persistent statistics.
- Profile frame pacing and allocations; validate stable 60 FPS on the owner's actual Android device. Optimize only against measured bottlenecks (including moving the rendering loop to SurfaceView if needed).
- Test touch control, interruptions, screen insets, orientation and long sessions.

## Release gate
A successful build is not sufficient. Owner must confirm responsive controls, smooth gameplay with 100 participants, understandable HUD, fair collisions, replayability and no crashes in multiple long sessions. Compare directly against the reference on the same phone. Do not claim parity until verified.

## CI budget policy
One feature branch and one PR per milestone. No build on push, PR, schedule or merge. Manual debug APK build only after review; no emulator CI, paid runners or automatic retries. 15-minute timeout, one-day artifact retention, cancel redundant runs. Public repository with standard GitHub-hosted Linux runner. Review usage before repeated builds; artifact storage can have separate limits. No credentials in source.
