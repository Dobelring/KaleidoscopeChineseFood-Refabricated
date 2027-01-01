## About
# Kaleidoscope Chinese Food (Fabric)
# 森罗物语：国味 - Fabric 移植

> A Minecraft Fabric mod that adds a rich Chinese / Sichuan cuisine expansion to Kaleidoscope Cookery.

## Compendium
- This is the **Fabric port** of [**Kaleidoscope Chinese Food**](https://modrinth.com/mod/kaleidoscopechinesefood) (森罗物语：国味).
- Requires [**Kaleidoscope Cookery Refabricated**](https://modrinth.com/mod/kaleidoscope-cookery-refabricated) (森罗物语：厨房 重制) and [**Forge Config API Port**](https://modrinth.com/mod/forge-config-api-port).
- Optional: [**Kaleidoscope Tavern Refabricated**](https://modrinth.com/mod/kaleidoscope-tavern-refabricated) (森罗物语：酒馆 重制) — when present, the tavern tap can fill Cookery stockpots and teapots with water or lava.

## Overview
![Minecraft](https://img.shields.io/badge/Minecraft-Java%20Edition-brightgreen)
![Fabric](https://img.shields.io/badge/Fabric-1.20.1%20%7C%201.21.1%20%7C%201.21.11%20%7C%2026.x-orange)
[![License](https://img.shields.io/badge/License-ARR-lightgrey)](LICENSE)

This mod brings a variety of Chinese cuisine and folk items to "Kaleidoscope: Cookery".

## Content
- A large collection of Chinese dishes: mooncake (月饼), wonton (抄手), wonton noodles, yangrou paomo (羊肉泡馍), sauerkraut beef noodles, maocai (冒菜), twice-cooked pork (回锅肉), big plate chicken (大盘鸡), Yangzhou fried rice (扬州炒饭), four-joy meatballs (四喜丸子), yellow croaker soups (黄花鱼汤), douzhi (豆汁), and many more.
- Freezer (冰箱): a multi-slot storage block, available in 6 colors.
- Pickle Jar (泡菜坛): pickles ingredients into preserved food.
- Clay Mortar (陶擂钵) for pounding chilies and mixing rice.
- Couplet (对联), Fu character (福字) and horizontal banner (横批): display player-written text.
- Kongming lantern (孔明灯) and firecracker (鞭炮).
- Eggplant crop (茄子).
- Status effects include Lava Swim (熔岩游泳), Saturation Shield (饱食护盾), Fiery Kick (劲辣) and Bountiful Harvest (颗粒归仓).

## Compat
- **JEI / REI / EMI**: view pickling / refrigerating / freezing / mortar recipes, plus a virtual mooncake-mold entry (mold + stuffed dough → raw mooncake).
- **Jade**: shows progress for the pickle jar and mortar.
- **Create (机械动力)**: freezer / pickle jar / bowl stack keep running and stay interactive on moving contraptions (virtual block entities + moving-interaction behaviours); attached/brittle movement checks for the freezer.
- **Kaleidoscope Doll (森罗物语：玩偶)**: contributor doll items (gated — loads only with the Doll mod present and 森罗厨 / 森罗彼岸 absent).

## Build
Targets **Minecraft 1.20.1 (Fabric)** — branch `1.20.1-fabric`. Gradle runs on **JDK 21**，字节码目标 **Java 17**。

Dependencies are resolved from maven coordinates declared in `gradle.properties` (no bundled jars needed):
Kaleidoscope Cookery Refabricated, Kaleidoscope Doll, Jade, EMI and Create from the Modrinth maven, JEI from Jared's maven,
Forge Config API Port from the Fuzs maven.

```
./gradlew build
```

The artifact is produced in `build/libs/`.

## License
This project is a **Fabric port** of the original Kaleidoscope Chinese Food (森罗物语：国味). All rights reserved (ARR) for both source code and assets. See [LICENSE](LICENSE).

## Permission form the author
<img width="837" height="307" alt="d0932e68-9eae-4895-9ad9-696ac16d4eaf" src="https://github.com/user-attachments/assets/28f601af-c46e-417d-a903-cc3f54a4b6b0" />

Original mod by 辰笺渡月 (chenjdy / ChenjdyUltra), 白馒头 (BmtUltra), 白帆小喵L (bf_meow), witzig梦行粥. Fabric port by [Dobelring](https://github.com/Dobelring).
