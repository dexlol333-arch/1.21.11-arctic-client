# P8 Client — Fabric 1.21.11

Target: Minecraft Java 1.21.11, Fabric Loader 0.18.1+, Fabric API 0.141.6+1.21.11, Yarn 1.21.11+build.6, Loom 1.14, Gradle 9.2.1 (wrapper), JDK 21.

## Build

```sh
./gradlew build            # jar: build/libs/p8client-0.1.0.jar
./gradlew runClient        # dev client
```
If Loom complains about the Gradle version: `./gradlew wrapper --gradle-version latest`, then build again.

Install: drop the jar plus Fabric API into `.minecraft/mods`.

## Controls

- Right Shift opens the ClickGUI. Left-click a module to toggle it, right-click to expand its settings, drag panel headers to move them, type to search, scroll to move all panels.
- Click the **Bind** row, then press a key (Esc cancels, Del clears; mouse buttons 3+ work too).
- Chat: `.toggle <module>`, `.bind <module> <key|none>`, `.config list|save|load <name>`.
- Profiles: `config/p8client/profiles/<name>.json`. A malformed file is moved aside as `*.corrupt-<time>`, never deleted.

## Modules

| Category | Modules |
|---|---|
| Combat | AutoClicker, AimAssist, Reach, Hitboxes, Velocity |
| Movement | Sprint, WTap, Scaffold, BridgeAssist |
| Utility | FastPlace, BlockHit (shield) |
| Visual | Fullbright, ESP (outline), Nametags, Crosshair |
| HUD | ArrayList, Info, Armor, Potions, TargetHUD |
| Client | ClickGUI, AntiRubberband |

### BridgeAssist
Backwards speed-bridging helper. Look down at the side of the edge block (pitch ≥ Min Pitch), walk backwards with blocks in hand.
It predicts when your footprint leaves the edge, taps sneak just in time, right-clicks via vanilla `doItemUse` when your crosshair is on
the face that fills the gap, then releases sneak. It never changes your rotation. Needs the sneak key on **Hold** (not Toggle).

### AntiRubberband (2b2t)
2b2t's exact movement/placement limits are not public, so nothing is hard-coded. When the server sends position corrections
(`PlayerPositionLookS2CPacket`) Threshold times within Window ticks, Scaffold, BridgeAssist placement and FastPlace pause for Backoff ticks.
Joins, respawns and /tp also send this packet, hence the threshold.

## Not included
- Chams: needs entity-render pipeline hooks that changed heavily in 1.21.x; not written rather than guessed.
- Velocity ignores explosion knockback.
- No anticheat-specific bypasses.
