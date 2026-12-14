# Research record (2026-12-14)

These sources were examined as documentation/search excerpts, not verified by running Minecraft.

| Topic | Source | Finding / uncertainty |
|---|---|---|
| Fabric 1.20 | https://fabricmc.net/2023/05/25/120.html | 1.20 introduced DrawContext; 1.20/1.20.1 use Java 17-era tooling. Code uses DrawContext; uncompiled. |
| Fabric events | https://maven.fabricmc.net/docs/fabric-api-0.86.1+1.20.1/index-all.html | 1.20.1 Fabric API contains client tick and keybinding APIs. Not runtime tested. |
| Attack interaction | https://maven.fabricmc.net/docs/yarn-1.20.1+build.9/net/minecraft/client/network/ClientPlayerInteractionManager.html | attackEntity takes a player and an entity; returns void, so invocation does not prove server damage. |
| Combat cooldown | https://maven.fabricmc.net/docs/yarn-1.20.1+build.10/net/minecraft/entity/player/PlayerEntity.html | PlayerEntity exposes getAttackCooldownProgress; used conservatively, exact server outcomes unverified. |
| Inventory | https://maven.fabricmc.net/docs/yarn-1.20.1-rc1+build.2/net/minecraft/entity/player/PlayerInventory.html | selectedSlot is a hotbar index; offhand is after main and armour. Exact release must still be compiled. |
| Current combat reference | https://minecraft.wiki/w/Melee_attack | Cooldown affects melee; article covers newer versions too, so newer reach/spear details are not assumed for 1.20.1. |
| Project layout | https://github.com/FabricMC/fabric-example-mod/tree/1.20.1 | Fabric example and Gradle wrapper used as a starting point; dependency versions pinned separately. |

No claim is made to have researched every technique requested. Behaviour, movement, shield interactions, healing, and terrain risks require controlled 1.20.1 gameplay tests.
