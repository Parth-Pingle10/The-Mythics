# The Mythics (Client Mod)

The client-side (and singleplayer/LAN) Minecraft `26.4` Fabric mod for **The Mythics**. Provides custom client-side rendering (including the 3D Dragon Crown model) and built-in custom item textures, while remaining fully compatible with `Server Mod`.

## Client-Side vs. Server-Side Responsibilities
- **Client-Side (`The-Mythics-Client.jar`):** Renders the custom 3D Dragon Crown armor model (`DragonCrownRenderer` via `DragonCrownArmorLayerMixin`) and includes built-in item model dispatchers (`assets/minecraft/items/*.json`) so custom Mythics textures appear without needing the external resource pack.
- **Server-Side (`The-Mythics-Server.jar`):** In multiplayer, the dedicated server remains authoritative for all gameplay logic, crafting validation, ownership, recovery, and drops. Vanilla clients can join a `Server Mod` server without installing `Client Mod` (using the server resource pack instead).

## Features

- Custom 3D Dragon Crown rendering and built-in Mythics item textures.
- Full singleplayer/LAN support for all 12 legendary items and 5 crafting cores.
- Dragon Crown with passive powers (+10 bonus hearts and armor upgrades).
- Stackable Golden Head with custom effects.
- Modified Golden Apple and Netherite Ingot crafting recipes.
- World-wide uniqueness, PvP transfer, and death/void/despawn recovery (in singleplayer).

## Requirements

- Minecraft 26.4
- Fabric Loader 0.20.1 or newer
- Fabric API 0.169.4+26.4 (compatible with Minecraft 26.4)
- Java 25 or newer

## Installation

1. Install Fabric Loader (`>=0.20.1`) for Minecraft 26.4.
2. Install Fabric API (`0.169.4+26.4`) into `.minecraft/mods/`.
3. Place `The-Mythics-Client.jar` (or `Client Mod/build/libs/firstmod-1.0.0.jar`) inside `.minecraft/mods/`.
4. Launch Minecraft using the Fabric profile.

> **Multiplayer Note:** If you are joining a `Server Mod` dedicated server, installing `Client Mod` is optional—vanilla clients can join using the server's MC-Packs resource pack.

## Crafting Recipes

All shaped recipes below use a 3×3 crafting grid.

### 1. Crafting Cores

#### Weapon Core

```text
P S P
D N D
P S P
```

- P = Player Head
- S = Wither Skeleton Skull
- D = Diamond block
- N = Netherite Ingot


#### Armor Core

```text
E P E
P S P
E P E
```

- E = Echo Shard
- P = Player Head
- S = warden heart



#### Density Core

```text
B P B
P H P
B P B
```

- B = Breeze Rod
- P = Player Head
- H = Heavy Core

#### Breach Core

```text
D P D
P H P
D P D
```

- D = Diamond Block
- P = Player Head
- H = Heavy Core

#### God Core

```text
N P N
A E A
P D P
```

- N = Nether Star
- P = Player Head
- A = Enchanted Golden Apple
- E = Netherite Block
- D = Dragon's Breath

### 2. Legendary Armor

All four armor pieces use the same recipe.

```text
T C T
N D N
N N N
```

- T = Netherite Upgrade Smithing Template
- C = Armor Core
- N = Netherite Ingot
- D = Matching Diamond Armor Piece

Crafting results:

- Diamond Helmet → Legendary Helmet
- Diamond Chestplate → Legendary Chestplate
- Diamond Leggings → Legendary Leggings
- Diamond Boots → Legendary Boots

**Bonuses:**
- Protection V
- Unbreakable
- Resistant to explosion damage

### 3. Legendary Weapons

All three weapons use this recipe:

```text
T W T
N D N
N N N
```

- T = Netherite Upgrade Smithing Template
- W = Weapon Core
- N = Netherite Ingot
- D = Matching Diamond Weapon

Crafting results:

- Diamond Sword → Legendary Sword
- Diamond Axe → Legendary Axe
- Diamond Spear → Legendary Spear

**Enchantments:**

| Weapon | Enchantments |
|---|