# Порт на Fabric 26.2 (Create Fly)

Целевая платформа: сервер Stardust (`StarDustWinter2026`): Minecraft 26.2, Fabric Loader 0.20.1, Fabric API 0.161.0+26.2, Java 25,
**Create Fly 26.2-6.0.9-2** (пакет `com.zurrtum.create`, Catnip/Ponder/Flywheel встроены, Registrate нет).

## Принятые решения
- **FE (Forge Energy) убран.** Вместо него мост к **Team Reborn Energy 5.0.0** (`team.reborn.energy.api.EnergyStorage`,
  Fabric Transfer API). Это та же шина, которую на сервере использует Create Addition (jar-in-jar). Конвертер работает по курсу
  `wattFeTConversionRate` (1 FE/t = 34 Вт), единицы в TR Energy: `long`, операции через `Transaction`.
- **Интеграции откладываются на после релиза (TODO):** Sable, Simulated, Aeronautics, Supplementaries, Strut Your Stuff, JEI.
- **CC: Tweaked** вернём в самом конце порта (есть под Fabric 26.2).

## Сделано
- [x] Сборка: Loom (non-obf), Java 25, Gradle 9.8.2, зависимость Create Fly через Modrinth Maven.
- [x] `fabric.mod.json` вместо `neoforge.mods.toml`.
- [x] Массовая замена импортов Create/Catnip/Ponder/Flywheel на `com.zurrtum.*` (164 класса, по таблице соответствий).
- [x] `OnlyIn/Dist` -> `Environment/EnvType`, `ResourceLocation` -> `Identifier`, `isClientSide()`, `getRandom()`, `javax.annotation`.
- [x] Конвертер (`ConverterDevice`, `ConverterBlockEntity`) на Team Reborn Energy.

## Известные системные изменения 26.2 (нужно пройти по всему коду)
- NBT: `CompoundTag.getDouble/getBoolean/...` возвращают `Optional` -> `getDoubleOr(key, default)` и т.п.
- `SmartBlockEntity.addBehaviours(List<BlockEntityBehaviour<?>>)`, `read/write` теперь на ValueInput/ValueOutput (без `HolderLookup.Provider`).
- `ValueBoxTransform.Sided.getLocalOffset` — другая сигнатура.

## Дальше
1. Системные правки NBT/BlockEntity по всему коду.
2. Регистрации: Registrate -> статические регистрации по образцу `AllBlocks`/`AllBlockEntityTypes` Create Fly.
3. Сеть (`CatnipServices.NETWORK`, 56 файлов) -> Fabric Networking / AllPackets из Create Fly.
4. События/шина NeoForge -> Fabric API.
5. Рендер и Flywheel-визуалы.
6. Mixins (21), конфиги, datagen, Ponder, ресурсы.
7. CC: Tweaked, затем отложенные интеграции.
