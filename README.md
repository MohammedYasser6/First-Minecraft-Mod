# 💎 Blue Sapphire Mod (First Mod)

A Fabric mod for **Minecraft 1.21**. Mine Blue Sapphire, build your gear, open a portal to **The Corrupted Lands**, and wake up **Rafeek the Magus King**.

![Rafeek the Magus King in front of his throne](docs/images/rafeek.jpg)

---

## ✨ What's in the mod

![Sapphire items, tools, armor and blocks](docs/images/sapphire_set.png)

### 🌍 Blue Sapphire
* **Ore:** generates in stone and deepslate between Y -48 and Y 48. It is most common around Y 0.
* **Raw Blue Sapphire:** drops from the ore. Smelt or blast it to get a **Blue Sapphire**.

### ⚔️ Tools
| | Blue Sapphire |
| :--- | :--- |
| Durability | 850 |
| Mining speed | 7.0 |
| Enchantability | 18 |
| Mining level | Iron (can mine diamonds, but not obsidian) |

* **Sword, Pickaxe, Axe, Shovel and Hoe**
* **Hammer:** mines a 3x3 area.
* **Chisel:** right-click a block to turn it into another version, like Stone into Stone Bricks. Works on 29 blocks.
* **Super Bow:** arrows fly 1.5x faster and hit harder. Nearby creatures glow while you draw it.

### 🛡️ Armor
Helmet, Chestplate, Leggings and Boots. Wear the full set to get **Speed II** and **Strength I**.

### 🏗️ Building blocks
* Block of Blue Sapphire and Block of Raw Blue Sapphire
* Stairs, Slab, Wall, Fence, Fence Gate, Door, Trapdoor, Button and Pressure Plate
* **Blue Sapphire Lamp:** right-click to turn it on and off.

### 🧪 Food and potions
* **Beef Sandwich:** fills 12 hunger, with a 20% chance of Strength for 20 seconds.
* **Sapphire Crystal Potion:** freezes its target, so it can't walk or jump. It can also be made into splash, lingering and arrow versions.

---

## 🌌 The Corrupted Lands

![Floating islands, crystals and spires in The Corrupted Lands](docs/images/corrupted_lands.jpg)

A dark dimension of floating islands, purple crystals, dead trees and lava falls. Only Endermen live here.

**How to get there**
1. Build a portal frame out of **Blocks of Blue Sapphire**, the same shape as a Nether portal (at least 2 wide and 3 high inside).
2. Right-click the frame with a **Corrupted Eye**.
3. Walk in.

**How to find the king**
1. Climb the tall **spires** and open the chests on top. Each one holds 1 or 2 **Corrupted Shards**.
2. Throw a Corrupted Eye to see which way the throne arena is.
3. Put one shard on each of the **4 pedestals** in the arena. Then get ready. He does not wake up on Peaceful difficulty.

![The throne arena](docs/images/arena.jpg)

---

## 👑 Rafeek the Magus King

A boss with **600 health**, made to be much harder than the Wither. He gets stronger for every extra player in the fight.

| Phase | What happens |
| :--- | :--- |
| **1. Armor** | Heavy punches, shockwaves and thrown boulders. |
| **2. Magus** | His armor breaks and he draws his staff: homing bolts, lightning storms and a freezing ring. |
| **3. Crystal shield** | He floats behind a shield. Break all 4 crystals to bring him down, and hit him while he is stunned. |
| **Last stand** | He gets faster and combines his powers. |

**Tips:** jump over the shockwave and the freezing ring, and hit his bolts back at him.

<details>
<summary>What you get for winning (spoiler)</summary>

* The **Corrupted Core**, used to craft your own **Magus Staff**. Right-click to shoot Magus Bolts.
* A painting of Rafeek.

</details>

---

## 📜 Recipes

Empty slots are shown as `-`. Tools (except the Hammer), armor and building blocks use the normal Minecraft patterns.

| Item | Top row | Middle row | Bottom row |
| :--- | :--- | :--- | :--- |
| **Hammer** | Sapphire, Sapphire, Sapphire | Sapphire, Stick, Sapphire | -, Stick, - |
| **Chisel** | -, Sapphire, - | -, Iron Ingot, - | -, Stick, - |
| **Super Bow** | -, String, Stick | String, -, Sapphire | -, String, Stick |
| **Lamp** | Sapphire, Sapphire, Sapphire | Sapphire, Redstone, Sapphire | Sapphire, Sapphire, Sapphire |
| **Beef Sandwich** | -, Bread, - | -, Cooked Beef, - | -, Bread, - |
| **Magus Staff** | Amethyst Shard, Corrupted Core, Amethyst Shard | Gold Ingot, Blaze Rod, Gold Ingot | -, Blaze Rod, - |

* **Corrupted Eye:** Eye of Ender + Blue Sapphire + Amethyst Shard, in any order.
* **Corrupted Bricks:** 4 Corrupted Stone in a square.
* **Sapphire Crystal Potion:** brew an Awkward Potion with a Blue Sapphire.

---

## 📦 Installation

You need **Minecraft Java Edition 1.21**, **Fabric Loader 0.18.4** or newer, and **Fabric API**.

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 1.21.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.
3. Put Fabric API and the mod's `.jar` file in your `.minecraft/mods` folder.

## 🛠️ Build it yourself

You need **Java 21** or newer.

```
git clone https://github.com/MohammedYasser6/First-Minecraft-Mod.git
cd First-Minecraft-Mod
./gradlew build
```

The mod file is created in `build/libs` (use the one without `-sources`). To start a test game, run `./gradlew runClient`. Most recipes, models, loot tables and tags come from code; after changing them, run `./gradlew runDatagen`.

---

## 👤 Author

Made by **Mohammed Yasser**.

Licensed under [CC0 1.0](LICENSE).
