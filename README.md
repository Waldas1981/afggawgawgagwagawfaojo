# Auto PvP — experimental Fabric client mod

A small **experimental, gameplay-untested** rule-based starting point targeting Minecraft Java **1.20.1**, Yarn `1.20.1+build.10`, Fabric Loader **0.15.11+**, Fabric API **0.92.2+1.20.1**, Java 17. This is not a finished PvP AI. Only use automation where permitted and with the consent of other players; it can attack nearby players automatically. Test in an isolated, backed-up world. No bypass or concealment is included.

## Build and install

Install JDK 17 and ensure your network can reach Gradle, Fabric Maven, Maven Central, and Mojang's Minecraft libraries. Run `./gradlew build` (Windows: `gradlew.bat build`). If it succeeds, the remapped distribution should be `build/libs/autopvp-0.1.1.jar`, not `*-sources.jar` or a development jar. The build runs on GitHub Actions; check the release page for a published artifact. Install Fabric Loader for 1.20.1, put the built jar and Fabric API for 1.20.1 in `.minecraft/mods`, then launch the Fabric profile. Remove incompatible versions from the mods folder. Check `.minecraft/logs/latest.log` if loading fails. Minecraft stores keybinds in `.minecraft/options.txt`; this mod has no separate configuration file or other settings yet.

## Controls and operation

In a world, press **[** to open the dashboard, press Start, and the screen closes. **\\** is an emergency stop; both keys can be rebound in Options → Controls → Key Binds → Auto PvP. Resolve conflicts in that menu. Opening any screen pauses movement; closing it resumes. Stop and Emergency Stop turn the AI off; Start must be pressed again. The dashboard's Rescan reads the current inventory. Stop also happens on death, world/player changes, disconnect, or a caught tick error. The AI manipulates the forward key state, so stopping may briefly interfere with a physically held forward key.

The code scans actual inventory slots, including armour and offhand, initially and every 20 active gameplay ticks. It counts swords/axes, block items, shields, bows/crossbows, arrows, and **recovery candidates** (golden apples and *all* normal/splash potions, not necessarily healing). It only selects swords/axes in the hotbar using basic item damage, ignoring enchantments and attack speed. Place a weapon in the hotbar. Counts include items not immediately usable. Inventory selection is refreshed on a timer and when the chosen slot no longer contains a sword or axe. The dashboard does not display individual slots, durability, enchantments, potion effects, or capacity.

The rule loop retains a visible non-creative, non-spectator, living player target within 12 blocks (excluding scoreboard teammates); it eases aim toward the target with bounded per-tick turns, walks toward them only with a simple feet/head/floor check, waits for a nearly full cooldown and an entity crosshair hit, then calls the client attack interaction. It does not know whether the server accepted or damaged the target. The floor check is **not** reliable pathfinding or complete hazard avoidance: lava, cliffs, collision shapes, lag and server plugins can defeat it. Do not leave unattended. Unknown non-scoreboard allies may be targeted. Target names and activity are displayed only in the dashboard.

## Scope and limitations

There is no healing, shield combat, ranged combat, strafing, pathfinding, placement, trap escape, pickup, opponent modelling, recording, machine learning, settings persistence beyond Minecraft keybindings, or team configuration. Counts do not enable corresponding actions. There are no anti-cheat bypasses. Automatic mode is a basic experimental melee rule loop, not a trained model. Compatibility with servers and other versions is unverified. Server authority may reject any action.

## Verification

The sandbox had no Java or Gradle installation and outbound network denied Fabric Maven and Gradle distributions. `./gradlew test build` stopped immediately because Java was missing. Minecraft could not be launched. A prior GitHub Actions push build succeeded, but Minecraft gameplay has not been tested. Aim smoothing is tick-based and has not been visually evaluated in-game; it is not a guarantee of human-looking behaviour. See `RESEARCH.md`.
