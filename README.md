# Lite Client (Fabric 1.21.11)

Візуальний Fabric-мод із кубічними партіклами, Kill Effect, меню на **Right Shift**, списком друзів, локальними мітками на **V** та `.cfg` командами.

## Нове у v1.5.0
- **Particles (Cubes)** — плаваючі неонові куби (фіолетовий / бірюзовий / рожевий) навколо гравця та спалах при ударі. У меню на `Right Shift` налаштовуються:
  - `Particles (Cubes): ON/OFF`
  - `Cube Size`: `0.10` / `0.18` / `0.28` / `0.40`
  - `Cube Speed`: `0.5x` / `1.0x` / `1.5x` / `2.0x`
- **Kill Effect** — спіральний вибух із 28 неонових кубів, кільце іскор `END_ROD` та звук `AMETHYST_BLOCK_CHIME` при знищенні останньої атакованої сутності.

## Гарячі клавіші
- `Right Shift` — меню налаштувань
- `V` — поставити локальну мітку
- `H` — HUD | `O` — FPS Opt | `B` — Block Outline | `G` — Fullbright | `T` — Time Changer

## Локальні команди в чаті
- `.cfg save [назва]` | `.cfg load [назва]` | `.cfg dir`
- `.friend add <нік>` | `.friend remove <нік>` | `.friend list`
- `.wp list` | `.wp del <назва>` | `.wp clear`

## Збірка у `.jar`
1. Розпакуйте архів і відкрийте папку в IntelliJ IDEA або терміналі.
2. За потреби оновіть `yarn_mappings` і `fabric_version` у `gradle.properties` під вашу точну підверсію `1.21.11`.
3. Виконайте `./gradlew build` — готовий `.jar` з'явиться в `build/libs/`.
