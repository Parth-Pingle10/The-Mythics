# The Mythics (Server Mod)

The authoritative server-side Minecraft `26.4` Fabric mod for **The Mythics**, adding 12 unique legendary items, 5 craftable Cores, Golden Heads, Warden's Heart drops, ownership tracking, and recovery mechanics. Uses vanilla-compatible item markers so **vanilla clients can join without installing any mods**.

## Client-Side vs. Server-Side Responsibilities
- **Server-Side (`The-Mythics-Server.jar`):** Handles all authoritative gameplay logic, crafting validation, item ownership, recovery, drops, commands (`/Mythics`), and Dragon Crown / armor powers.
- **Client-Side (`The-Mythics-Client.jar` or Resource Pack):** Vanilla clients only need the resource pack to see custom Mythics item textures. Players who install `Client Mod` also get the custom 3D Dragon Crown armor model (`DragonCrownRenderer`) and built-in item model dispatchers.

## Features

- 12 unique legendary items (1 per world).
- Five craftable crafting cores (Weapon, Armor, Density, Breach, God).
- Dragon Crown with passive powers (+10 bonus hearts and armor upgrades).
- Stackable Golden Head with custom effects.
- Modified Golden Apple and Netherite Ingot crafting recipes.
- Server-wide uniqueness: only one of each legendary item can be claimed.
- Legendary item transfer after PvP deaths.
- Recovery after non-PvP deaths, void falls, destruction, and despawns.

## Requirements

- Minecraft 26.4
- Fabric Loader 0.20.1 or newer
- Fabric API 0.169.4+26.4 (compatible with Minecraft 26.4)
- Java 25 or newer

## Installation

1. Install Fabric Loader (`>=0.20.1`) for Minecraft 26.4 on your server.
2. Install Fabric API (`0.169.4+26.4`) into the server's `mods` folder.
3. Place `The-Mythics-Server.jar` (or `Server Mod/build/libs/firstmod-1.0.0.jar`) inside the server's `mods` folder.
4. Configure the server resource pack in `server.properties` (see below).

Vanilla clients can join without installing the client mod or Fabric.

## Server Resource Pack Setup

Add the following Seedloaf configuration to your server's `server.properties` file:

```properties
require-resource-pack=true
resource-pack=https\://download.mc-packs.net/pack/e6f5409cc16ee9439a40f142c506ce4d46e5093f.zip
resource-pack-id=f057a571-58aa-4ace-8ee7-2873ce3c6d84
resource-pack-prompt={"text"\:"Our server uses a custom resource pack\!", "color"\:"gold"}
resource-pack-sha1=e6f5409cc16ee9439a40f142c506ce4d46e5093f
```

- These settings belong in the server's `server.properties` file.
- The resource pack is hosted on **MC-Packs**.
- Players are automatically prompted to download and accept the resource pack when joining.
- Players need to accept it to see the intended Mythics textures.
- The resource pack is separate from the server mod JAR (`The-Mythics-Server.jar`).
- When the resource-pack ZIP changes, its download URL and `resource-pack-sha1` may need updating.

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
- D = Diamond
- N = Netherite Ingot

#### Armor Core

```text
E P E
P S P
E P E
```

- E = Echo Shard
- P = Player Head
- S = Sculk Shrieker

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