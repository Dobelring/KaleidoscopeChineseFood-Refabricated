## About
# Kaleidoscope Chinese Food (Fabric)
# 森罗物语：国味 - Fabric 移植

> A Minecraft Fabric mod that adds a rich Chinese / Sichuan cuisine expansion to Kaleidoscope Cookery.

## Compendium
- This is the **Fabric port** of [**Kaleidoscope Chinese Food**](https://modrinth.com/mod/kaleidoscopechinesefood) (森罗物语：国味).
- Requires [**Kaleidoscope Cookery Refabricated**](https://modrinth.com/mod/kaleidoscope-cookery-refabricated) (森罗物语：厨房 重制) and [**Forge Config API Port**](https://modrinth.com/mod/forge-config-api-port).

## Overview
![Minecraft](https://img.shields.io/badge/Minecraft-Java%20Edition-brightgreen)
![Fabric](https://img.shields.io/badge/Fabric-1.20.1%20%7C%201.21.1%20%7C%201.21.11%20%7C%2026.x-orange)
[![License](https://img.shields.io/badge/License-ARR-lightgrey)](LICENSE)

This mod brings a variety of Chinese cuisine and folk items to "Kaleidoscope: Cookery".

## Content
- A large collection of Chinese dishes: mooncake (月饼), wonton (抄手), wonton noodles, yangrou paomo (羊肉泡馍), sauerkraut beef noodles, maocai (冒菜), twice-cooked pork (回锅肉), big plate chicken (大盘鸡), Yangzhou fried rice (扬州炒饭), four-joy meatballs (四喜丸子), and many more.
- Freezer (冰箱): a multi-slot storage block, available in 6 colors.
- Pickle Jar (泡菜坛): pickles ingredients into preserved food.
- Clay Mortar (陶擂钵) for pounding chilies and mixing rice.
- Couplet (对联), Fu character (福字) and horizontal banner (横批): display player-written text.
- Kongming lantern (孔明灯) and firecracker (鞭炮).
- Eggplant crop (茄子).
- Two unique status effects: Lava Swim (熔岩游泳) and Saturation Shield (饱食护盾).

## Compat
- **JEI / REI / RRV**: view pickling / refrigerating / freezing / mortar recipes, plus a virtual mooncake-mold entry (mold + stuffed dough → raw mooncake).
- **Jade**: shows progress for the pickle jar and mortar.
- **Create (机械动力)**: freezer / pickle jar / bowl stack keep running and stay interactive on moving contraptions (virtual block entities + moving-interaction behaviours); attached/brittle movement checks for the freezer.

## Build
Use JDK 25 or newer. This branch targets Minecraft Java Edition 26.x. See `minecraft_version` in `gradle.properties` for the exact build version.

For a local workspace, build the matching worktrees first. Gradle selects each JAR by the version declared in its producer’s `gradle.properties`. Tavern is a compile-only integration.

```sh
./gradlew --project-dir ../../KaleidoscopeCookery-Refabricated/26.4.1-fabric jar
./gradlew --project-dir ../../KaleidoscopeTavern-Refabricated/26.4.1-fabric jar
./gradlew build
```

Without a local Cookery JAR, build the Cookery revision pinned in `gradle.properties` as in CI. Run these commands from the Chinese Food repository in Git Bash or a POSIX shell.

```sh
cookery_commit="$(sed -n 's/^kaleidoscope_cookery_commit=//p' gradle.properties | tr -d '\r')"
loom_version="$(sed -n 's/^loom_version=//p' gradle.properties | tr -d '\r')"
git init ../cookery
git -C ../cookery fetch --depth 1 https://github.com/NightEpiphany/KaleidoscopeCookery-Refabricated.git "$cookery_commit"
git -C ../cookery checkout --detach "$cookery_commit"
./gradlew --project-dir ../cookery jar "-Ploom_version=$loom_version"
./gradlew build
```

Use `-Pcookery_jar=/path/to/kaleidoscope_cookery-1.8.0.2-fabric+mc26.4.1.jar` to build against a Cookery JAR in another location.

The Chinese Food JAR is produced in `build/libs/`. Install it alongside the Cookery JAR, Fabric API, and Forge Config API Port on both clients and dedicated servers.

## License
This project is a **Fabric port** of the original Kaleidoscope Chinese Food (森罗物语：国味). All rights reserved (ARR) for both source code and assets. See [LICENSE](LICENSE).

Original mod by 辰笺渡月 (chenjdy / ChenjdyUltra), 白馒头 (BmtUltra), 白帆小喵L (bf_meow), witzig梦行粥. Fabric port by [Dobelring](https://github.com/Dobelring).
