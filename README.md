# The Mythics 

**The Mythics** is a Minecraft `26.4` Fabric mod that adds 12 unique, world-limited legendary items (including the Dragon Crown and Legendary Trident), 5 craftable Cores, Golden Heads, Warden's Heart drops, modified Netherite/Golden Apple progression, and a full ownership and item-recovery system.

---

## Downloads

- **[Download The Mythics – Client](releases/The-Mythics-Client.jar)** — Fabric client mod (also supports singleplayer/LAN) with the custom 3D Dragon Crown renderer, built-in custom item textures, and synchronized Mythics gameplay.
- **[Download The Mythics – Server](releases/The-Mythics-Server.jar)** — Authoritative server-side Fabric mod using vanilla-compatible item markers so vanilla clients can join.

> **Direct Public Downloads Note:** These links currently point to the local `releases/` folder in this repository. On GitHub, relative repository links open the file view in the browser rather than triggering a direct download. To enable one-click public downloads, publish a **GitHub Release** on `Parth-Pingle10/first-mod`, upload `The-Mythics-Client.jar` and `The-Mythics-Server.jar` as release assets, and replace the links above with the resulting GitHub Release asset URLs.

### Compatibility & Requirements
- **Minecraft:** `26.4` (`~26.4`)
- **Fabric Loader:** `>=0.20.1`
- **Fabric API:** `0.169.4+26.4` (`*`)
- **Java:** `25` or newer

### Which JAR Should You Install?
- **On a Dedicated Server:** Install **`The-Mythics-Server.jar`** (plus Fabric API `0.169.4+26.4`) into the server's `mods/` folder.
- **On a Client:**
  - **Vanilla Clients:** Can join a `The-Mythics-Server.jar` server **without** installing `The-Mythics-Client.jar`, Fabric Loader, or Fabric API. To see custom item textures on a vanilla client, enable [`server mod/firstmod-resourcepack.zip`](server%20mod/firstmod-resourcepack.zip) (either via `server.properties` or manually in `.minecraft/resourcepacks/`).
  - **Fabric Clients / Singleplayer:** Install **`The-Mythics-Client.jar`** (plus Fabric Loader `>=0.20.1` and Fabric API `0.169.4+26.4`) into `.minecraft/mods/` for the custom 3D Dragon Crown armor model, built-in custom item textures without needing the resource pack, or singleplayer/LAN play.

---

## 1. About The Mythics

### Major Features
- **12 Unique Legendary Items:** Only one of each legendary item can be crafted per world.
- **Dragon Crown:** A special crown crafted from a Netherite Helmet and a Dragon Egg that grants **+10 bonus hearts** independently and upgrades the powers of Legendary Chestplate, Leggings, and Boots.
- **Legendary Trident:** Riptide III without water or rain, Impaling V melee damage bonus, guaranteed critical hits on wet targets, Unbreakable, and fire/explosion resistance.
- **5 Craftable Cores:** Weapon Core, Armor Core, Density Core, Breach Core, and God Core—validated with distinct-player head UUID checks and exact enchantment checks.
- **Special Items:** Warden's Heart (75% drop from Wardens), stackable Golden Heads, and the in-game **Mythics Guide** book.
- **Ownership & Recovery:** Automatic recovery on despawn, destruction, void fall, or non-PvP death, plus PvP ownership transfer.
- **Server-Side Vanilla Compatibility:** The `server mod` uses vanilla base items with `minecraft:custom_data` and `minecraft:custom_model_data` so **vanilla clients can join** using only the server resource pack.

### Version Requirements
| Component | Required Version |
| :--- | :--- |
| **Minecraft** | `26.4` (`~26.4`) |
| **Fabric Loader** | `0.20.1` or newer |
| **Fabric API** | `0.169.4+26.4` |
| **Java** | `25` or newer |
| **Mod ID** | `firstmod` (`v1.0.0`) |

### Client & Server Project Structure
This repository contains two independently buildable Fabric projects:
- **`Server Mod/`**: The authoritative server-side mod and `firstmod-resourcepack.zip` (`resourcepack/`). Designed so vanilla clients can connect without installing any mods.
- **`Client Mod/`**: The client-side mod (also singleplayer-capable). Includes the custom 3D **Dragon Crown** armor model renderer (`DragonCrownRenderer`), built-in item model dispatchers (`assets/minecraft/items/*.json`), and synchronized Mythics gameplay/recipes.

---

## 2. Installation

### Dedicated Server (`Server Mod`)
1. Install **Fabric Loader** (`>=0.20.1`) for Minecraft `26.4` on your server.
2. Place **Fabric API** (`0.169.4+26.4`) into the server's `mods/` folder.
3. Copy [`releases/The-Mythics-Server.jar`](releases/The-Mythics-Server.jar) (or `Server Mod/build/libs/firstmod-1.0.0.jar`) into the server's `mods/` folder.
4. Start the server once, then configure an admin recovery location in-game using `/Mythics setspawn` (recommended).

### Server Resource Pack Setup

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
- Players need to accept it to see the intended Mythics textures (Cores, Golden Heads, and Dragon Crown).
- The resource pack is separate from the server mod JAR (`The-Mythics-Server.jar`).
- When the resource-pack ZIP changes, its download URL and `resource-pack-sha1` may need updating.

*(Alternatively, players can manually place `Server Mod/firstmod-resourcepack.zip` into `.minecraft/resourcepacks/` and enable it in **Options → Resource Packs**.)*

### Client (`Client Mod`)
> **Note:** Players joining a `Server Mod` server with a **vanilla client** do **not** need Fabric Loader, Fabric API, or `Client Mod`. Install `Client Mod` if you want the custom 3D Dragon Crown model on players' heads, built-in custom textures without needing the resource pack, or singleplayer/LAN play.
1. Install **Fabric Loader** (`>=0.20.1`) for Minecraft `26.4`.
2. Install **Fabric API** (`0.169.4+26.4`) in `.minecraft/mods/`.
3. Copy [`releases/The-Mythics-Client.jar`](releases/The-Mythics-Client.jar) (or `Client Mod/build/libs/firstmod-1.0.0.jar`) into `.minecraft/mods/`.

---

## 3. Every Custom Item

### Unique Legendary Equipment (1 per world)
All unique legendary items (except Dragon Crown, which inherits enchantments from the helmet used to craft it) are **Unbreakable** and resistant to explosions (Trident and Maces are also resistant to fire via `#firstmod:legendary_resistant`).

| Item Name | Base Item | Color | Enchantments | Special Abilities / Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Dragon Crown** | `minecraft:netherite_helmet` | Gold | Inherits input helmet | Grants **+10 bonus hearts** (+20 max health) and upgrades Legendary Chestplate, Leggings, and Boots. Uses custom 3D crown model in `client mod`. |
| **Legendary Helmet** | `minecraft:netherite_helmet` | `#55AAFF` | Protection V | No solo passive ability. Combine with a Dragon Egg to craft Dragon Crown. |
| **Legendary Chestplate** | `minecraft:netherite_chestplate` | `#3B82F6` | Protection V | Grants **Strength I** (upgraded to **Strength II** when wearing Dragon Crown). |
| **Legendary Leggings** | `minecraft:netherite_leggings` | `#6366F1` | Protection V | Grants **Speed I** (upgraded to **Speed II** when wearing Dragon Crown). |
| **Legendary Boots** | `minecraft:netherite_boots` | `#38BDF8` | Protection V | Reduces fall damage by **50%** (upgraded to **75%** when wearing Dragon Crown). |
| **Legendary Sword** | `minecraft:netherite_sword` | `#FF4D4D` | Sharpness VI | Unbreakable, explosion-resistant. |
| **Legendary Axe** | `minecraft:netherite_axe` | `#FF7A00` | Sharpness VI | Unbreakable, explosion-resistant. |
| **Legendary Spear** | `minecraft:netherite_spear` | `#10B981` | Sharpness VI, Lunge III | Unbreakable, explosion-resistant. |
| **Density Mace** | `minecraft:mace` | `#A855F7` | Density VI | Unbreakable, explosion & fire resistant. |
| **Breach Mace** | `minecraft:mace` | `#14B8A6` | Breach V | Unbreakable, explosion & fire resistant. |
| **God Mace** | `minecraft:mace` | `#F43F5E` | Density V, Breach IV | Unbreakable, explosion & fire resistant. |
| **Legendary Trident** | `minecraft:trident` | `#00E5FF` | Impaling V, Riptide III *(also Unbreaking III when given via `/Mythics give`)* | Riptide without water/rain, Impaling V melee bonus (+3.0 damage), guaranteed crits on wet targets, Unbreakable, explosion & fire resistant. |

### Cores & Special Items (Repeatable / Non-Unique)
| Item Name | Base Item | Color | How to Obtain | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| **Weapon Core** | `minecraft:blaze_rod` | Red | Crafting | Crafts Legendary Sword, Axe, Spear, or 3× Golden Heads. |
| **Armor Core** | `minecraft:diamond` | Aqua | Crafting | Crafts Legendary Helmet, Chestplate, Leggings, Boots, or 3× Golden Heads. |
| **Density Core** | `minecraft:heavy_core` | Dark Purple | Crafting | Crafts Density Mace, God Mace, or 3× Golden Heads. |
| **Breach Core** | `minecraft:echo_shard` | Dark Aqua | Crafting | Crafts Breach Mace, God Mace, or 3× Golden Heads. |
| **God Core** | `minecraft:nether_star` | Light Purple | Crafting | Crafts God Mace or 3× Golden Heads. |
| **Warden's Heart** | `minecraft:disc_fragment_5` | Dark Purple | 75% drop from Warden (player kill) or `/Mythics give` | Required center ingredient for Armor Core. |
| **Golden Head** | `minecraft:player_head` | Gold | Crafting (from Player Head or Core) or `/Mythics give` | Stackable (64) consumable granting Regen II, Absorption II, Speed II. Cannot be placed as a block. |
| **Mythics Guide** | `minecraft:written_book` | Gold | `/Mythics give mythics_guide` | In-game illustrated reference book with clickable Table of Contents. |
| **Legendary Core** | `minecraft:netherite_ingot` | `#FFE066` | `/Mythics give legendary_core` only | Admin/command item (no crafting recipe). |
| **Breeze Core** | `minecraft:breeze_rod` | `#7FFFD4` | `/Mythics give breeze_core` only | Admin/command item (no crafting recipe). |

---

## 4. Every Crafting Recipe

> **Custom Recipe Validation (`ShapedRecipeValidationMixin`, `ShapelessRecipeValidationMixin`, `TransmuteRecipeValidationMixin`):**
> - Ordinary vanilla recipes reject any Mythics special items as ingredients.
> - Recipes requiring **Player Heads** validate that every head is a real player head with a non-zero UUID and that **all player heads in the recipe belong to distinct players** (you cannot stack or reuse the same player's head in one craft).
> - **Disabled Vanilla Recipes:** Vanilla `minecraft:mace` and vanilla `minecraft:netherite_*_smithing` (helmet, chestplate, leggings, boots, sword, axe, spear) are disabled (`minecraft:barrier`).

### Cores (Shaped 3×3)

#### Weapon Core
```text
P S P
D N D
P S P
```
- `P` = Player Head (**4 distinct player UUIDs required**)
- `S` = Wither Skeleton Skull
- `D` = Diamond Block
- `N` = Netherite Ingot

#### Armor Core
```text
E P E
P W P
E P E
```
- `E` = Echo Shard
- `P` = Player Head (**4 distinct player UUIDs required**)
- `W` = **Warden's Heart** (must be the Mythics Warden's Heart, not a normal Disc Fragment 5)

#### Density Core
```text
D P D
O H O
P N P
```
- `D` = Enchanted Book with **exact level Density V**
- `P` = Player Head (**3 distinct player UUIDs required**)
- `O` = Ominous Trial Key
- `H` = Heavy Core
- `N` = Netherite Ingot

#### Breach Core
```text
D P D
O H O
P N P
```
- `D` = Enchanted Book with **exact level Breach IV**
- `P` = Player Head (**3 distinct player UUIDs required**)
- `O` = Ominous Trial Key
- `H` = Heavy Core
- `N` = Netherite Ingot

#### God Core
```text
N P N
A E A
P D P
```
- `N` = Nether Star
- `P` = Player Head (**3 distinct player UUIDs required**)
- `A` = Enchanted Golden Apple
- `E` = Netherite Block
- `D` = Dragon's Breath

---

### Legendary Armor & Dragon Crown

#### Legendary Helmet, Chestplate, Leggings, Boots (Shaped 3×3)
```text
T C T
N D N
N N N
```
- `T` = Netherite Upgrade Smithing Template
- `C` = **Armor Core**
- `N` = Netherite Ingot
- `D` = Matching Diamond Armor (`diamond_helmet`, `diamond_chestplate`, `diamond_leggings`, or `diamond_boots`)

#### Dragon Crown (Shapeless)
- **Ingredients:** `1× Netherite Helmet` + `1× Dragon Egg`
- **Special Behavior:** Copies all existing enchantments from the input Netherite Helmet onto the Dragon Crown. (Cannot use another Mythics special item.)

---

### Legendary Weapons (Shaped 3×3)

#### Legendary Sword, Axe, Spear
```text
T W T
N D N
N N N
```
- `T` = Netherite Upgrade Smithing Template
- `W` = **Weapon Core**
- `N` = Netherite Ingot
- `D` = Matching Diamond Weapon (`diamond_sword`, `diamond_axe`, or `diamond_spear`)

#### Density Mace
```text
N H N
O D O
O B O
```
- `N` = Netherite Ingot
- `H` = Heavy Core
- `O` = Ominous Trial Key
- `D` = **Density Core** (center slot)
- `B` = Breeze Rod

#### Breach Mace
```text
N H N
O B O
O R O
```
- `N` = Netherite Ingot
- `H` = Heavy Core
- `O` = Ominous Trial Key
- `B` = **Breach Core** (center slot)
- `R` = Breeze Rod

#### God Mace
```text
H G H
D R B
N R N
```
- `H` = Heavy Core
- `G` = **God Core** (top center)
- `D` = **Density Core** (middle left)
- `R` = Breeze Rod
- `B` = **Breach Core** (middle right)
- `N` = Netherite Ingot

#### Legendary Trident
```text
N C N
H T H
I T I
```
- `N` = Nether Star
- `C` = Conduit
- `H` = Heart of the Sea
- `T` = Trident
- `I` = Netherite Ingot

---

### Golden Heads & Modified Vanilla Recipes

#### Golden Head (from Player Head — Shaped 3×3 → 1× Golden Head)
```text
G G G
G P G
G G G
```
- `G` = Gold Ingot
- `P` = Ordinary Player Head (non-special)

#### Golden Head (from Core — Shaped 3×3 → 3× Golden Heads)
```text
G G G
G C G
G G G
```
- `G` = Gold Ingot
- `C` = Any 1 of: **Weapon Core**, **Armor Core**, **Density Core**, **Breach Core**, or **God Core**

#### Modified Netherite Ingot (Shapeless → 1× Netherite Ingot)
- **Ingredients:** `2× Netherite Scrap` + `2× Gold Ingot`

#### Modified Golden Apple (Shaped 3×3 → 1× Golden Apple)
```text
. G .
G A G
. G .
```
- `G` = Gold Ingot (4 total)
- `A` = Apple

---

## 5. Armor Powers

All armor powers are evaluated server-side every tick (`DragonCrownPowers`) and on fall damage (`LegendaryFallDamageMixin`):

| Piece | Base Power (Solo) | Upgraded Power (with Dragon Crown) |
| :--- | :--- | :--- |
| **Legendary Helmet** | No individual ability | *(Replaced by Dragon Crown in helmet slot)* |
| **Legendary Chestplate** | **Strength I** | **Strength II** |
| **Legendary Leggings** | **Speed I** | **Speed II** |
| **Legendary Boots** | **50% fall damage reduction** | **75% fall damage reduction** |
| **Dragon Crown** | **+10 bonus hearts** (+20.0 Max Health) independently | Upgrades Chestplate, Leggings, and Boots above |

> **Important:** Wearing the Dragon Crown **alone** only grants the **+10 bonus hearts**; it does **not** grant Strength, Speed, or fall damage reduction unless the corresponding Legendary Chestplate, Leggings, or Boots are also worn.

---

## 6. Weapon Powers

### Legendary Trident
- **Dry-Land Riptide:** Riptide III works anywhere—no water or rain required (`LegendaryTridentMixin` also syncs velocity to the client).
- **Impaling V Melee Bonus:** Impaling V acts like Sharpness V on melee attacks, adding **+3.0 bonus melee damage** against all targets (`LegendaryTridentDamageMixin`).
- **Wet Critical Hits:** Melee attacks against any living entity that is **in water or rain** are guaranteed **critical hits** (`LegendaryTridentWaterCritMixin`).
- **Durability & Resistance:** Unbreakable and resistant to both **explosions** and **fire**.
- **No Drowned Drops / No Duplication:** Drowned mobs never drop a Legendary Trident, and only one can be crafted per world.

### Other Legendary Weapons
- **Legendary Sword / Axe / Spear:** Sharpness VI (Spear also has Lunge III), Unbreakable, explosion-resistant.
- **Density Mace / Breach Mace / God Mace:** Density VI / Breach V / Density V + Breach IV, Unbreakable, explosion- and fire-resistant.

---

## 7. Special Drop Mechanics

- **Warden's Heart:** Has a **75% chance** to drop when a **Warden** is killed by a player (`getKillCredit() instanceof ServerPlayer`).
- **Player Head:** Always drops when a player is killed by another player (`getKillCredit() instanceof ServerPlayer`, excluding self-kills), preserving the victim's profile and skin.
- **Mannequin Head (`client mod` only):** Drops a `PLAYER_HEAD` with the mannequin's profile when killed by a player.
- **No Mob Drops for Legendaries/Cores:** No Legendary Equipment, Dragon Crown, or Cores drop from mobs (including Drowned).

---

## 8. Golden Heads

- **Stackable:** Up to **64** per stack.
- **Cannot Be Placed:** Right-clicking a block with a Golden Head will not place it (`GoldenHeadBlockPlaceMixin`).
- **Consumption Effects** (1.6s eat time, can always eat, +4 nutrition, +9.6 saturation):
  - **Regeneration II** for **10 seconds** (200 ticks)
  - **Absorption II** for **2 minutes** (2400 ticks)
  - **Speed II** for **5 seconds** (100 ticks)
- **How to Obtain:** Surround a Player Head with 8 Gold Ingots (crafts 1), or surround any of the 5 craftable Cores with 8 Gold Ingots in a 3×3 crafting table (crafts **3**).

---

## 9. Ownership and Recovery

- **1-Per-World Claiming:** When any of the 12 unique legendary items is crafted, `LegendaryRegistry` permanently marks its `legendaryId` as claimed and records the crafter as its owner (`firstmod_owner`). Attempting to craft a claimed item again is blocked (`LegendaryCraftingMixin`, `LegendaryQuickMoveMixin`).
- **Despawn Recovery:** If a dropped legendary item reaches age `5998` ticks (just before the 6000-tick vanilla despawn), it is removed and respawned at the configured recovery location (`LegendaryItemEntityMixin`).
- **Destruction Recovery:** If a dropped legendary item takes lethal damage (e.g., cactus, lava if not fire-resistant), it is intercepted before destruction and sent to the recovery location (`LegendaryItemEntityMixin`).
- **Void Recovery:** If a dropped legendary item falls below the world (`onBelowWorld`), it is intercepted and sent to the recovery location (`LegendaryVoidRecoveryMixin`).
- **Non-PvP Death Recovery:** On non-PvP death, all legendary items in the victim's inventory are removed and queued in `pending_recovery` for that player, then automatically returned on respawn (or via `/Mythics recover`).
- **PvP Ownership Transfer:** If a player is killed by another player (`getKillCredit()`), all legendary items in the victim's inventory are transferred directly to the killer's inventory (or dropped at the killer's feet if full), updating ownership in `LegendaryRegistry` and on the item's `firstmod_owner` tag.

---

## 10. Commands

All commands require **Operator Permission Level 2**.
*(Note: Vanilla `/give <player> firstmod:*` is blocked by `BlockModGiveMixin` and hidden from tab-completion by `HideModGiveSuggestionsMixin`.)*

| Command | Description | Example |
| :--- | :--- | :--- |
| `/Mythics setspawn` or `/Mythics set` | Sets the world recovery location to your current dimension and coordinates. | `/Mythics setspawn` |
| `/Mythics show` | Displays the currently configured recovery dimension and coordinates. | `/Mythics show` |
| `/Mythics clear` | Clears the configured recovery location. | `/Mythics clear` |
| `/Mythics recover` | Claims any pending recovery items queued for your UUID. | `/Mythics recover` |
| `/Mythics give <item>` | Gives you any Mythics item (`dragon_crown`, `golden_head`, `warden_heart`, `mythics_guide`, `legendary_core`, `weapon_core`, `armor_core`, `density_core`, `breach_core`, `breeze_core`, `god_core`, `legendary_trident`, `legendary_helmet`, `legendary_chestplate`, `legendary_leggings`, `legendary_boots`, `legendary_sword`, `legendary_axe`, `legendary_spear`, `density_mace`, `breach_mace`, `god_mace`). | `/Mythics give mythics_guide` |
| `/Mythics resetclaims` | Resets all world-wide legendary claims and owners. | `/Mythics resetclaims` |
| `/Mythics resetclaim <id>` | Resets the claim for one specific legendary item (`dragon_crown`, `legendary_trident`, `legendary_helmet`, `legendary_chestplate`, `legendary_leggings`, `legendary_boots`, `legendary_sword`, `legendary_axe`, `legendary_spear`, `density_mace`, `breach_mace`, `god_mace`). | `/Mythics resetclaim dragon_crown` |

---

## 11. Crafting Announcements

- **When Broadcast:** When a player crafts one of the 12 unique legendary items for the first time (`LegendaryCraftingResultMixin`), the server broadcasts a system message to all online players.
- **Format:**
  ```text
  <PlayerName> has crafted the <ItemDisplayName>!
  ```
  Example: `Steve has crafted the Dragon Crown!`
- **Why Cores & Golden Heads Are Not Announced:** Cores and Golden Heads are repeatable utility items and do not carry `firstmod_legendary_id`, so crafting them does not trigger a server-wide announcement or claim lock.

---

## 12. Troubleshooting

- **Custom items look like vanilla items (Blaze Rod, Diamond, Netherite Helmet, etc.):**
  - On a **vanilla client** joining a `server mod` server: make sure `server mod/firstmod-resourcepack.zip` is enabled on the client (or configured in `server.properties`).
  - On a **Fabric client**: make sure you are using the synchronized `client mod` JAR.
- **Dragon Crown looks like a flat Netherite Helmet instead of a 3D crown:**
  - The 3D Technoblade-style crown model (`DragonCrownRenderer`) is a `client mod` feature. Vanilla clients see the resource pack's item icon and equipment texture.
- **Core recipe won't craft even with the right items:**
  - Check that all **Player Heads** in the recipe belong to **distinct players** (different UUIDs) and are not Golden Heads.
  - For **Armor Core**, the center item must be a **Warden's Heart**, not a normal Disc Fragment 5.
  - For **Density Core / Breach Core**, the Enchanted Books must be **exact level** (`Density V` / `Breach IV`).
- **Legendary item recipe won't craft:**
  - Only one of each legendary item can be crafted per world. An admin can check/reset claims with `/Mythics resetclaim <id>`.
- **Despawned/voided legendary item didn't reappear:**
  - An admin must first set a recovery location using `/Mythics setspawn`.
- **Mod fails to load:**
  - Verify **Minecraft `26.4`**, **Fabric Loader `>=0.20.1`**, **Fabric API `0.169.4+26.4`**, and **Java `25+`**.
