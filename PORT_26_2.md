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
- [x] Сборка: Loom (non-obf), Java 25, Gradle 9.8.2, Create Fly через Modrinth Maven, `fabric.mod.json`.
- [x] Массовая замена импортов Create/Catnip/Ponder/Flywheel на `com.zurrtum.*` (164 класса).
- [x] Замены MC 26.2: `OnlyIn` -> `Environment`, `ResourceLocation` -> `Identifier`, NBT `getXxxOr`, `ValueInput/ValueOutput`,
      `InteractionResult`, `Vec3.atCenterOf`, `ChunkPos/BlockPos.asLong`, переехавшие классы ванили (скрипт `remap_vanilla`).
- [x] Энергия: Forge Energy -> **Team Reborn Energy 5.0.0** (конвертер на `Transaction`).
- [x] Регистрации: прослойка `foundation/registry/CEERegistrate` (тот же fluent-API, ванильные реестры, без датагена),
      `DeferredRegister/DeferredHolder`, кастомные реестры через `FabricRegistryBuilder` (`CEERegistries`).
- [x] Сеть: `foundation/net/CEENetwork` на Fabric Networking (24 пакета).
- [x] События: `events/GameEvents` на колбэках Fabric API; достижения: `events/advancement/CEEAdvancements`.
- [x] Конфиги: система конфигов Create Fly (`config/electroenergetics/{client,server}.json`).
- [x] Scroll-value поведения разделены на серверные (`foundation/scroll_value/Server*`) и клиентские (`client/scroll_value/*`),
      клиентские регистрируются в `client/CEEClientBehaviours`. Убранные клиентские регистрации (рендереры, визуалы, экраны): `CLIENT_REGISTRATIONS_TODO.md`.
- [x] Sable/Simulated: заглушки `compat/sable` (интеграция отложена). Отложенный код: `todo-integrations/`, датаген: `todo-datagen/`.

## Устройство Create Fly, которое нужно учитывать
- **Раздельные server/client классы.** BlockEntity-поведения: серверные (`ServerScrollValueBehaviour`, значение + `ValueSettings`,
  тип `BehaviourType`) в `foundation.blockEntity.behaviour`, клиентские (`ScrollValueBehaviour`, доска, формат, слот) в
  `client.foundation.blockEntity.behaviour`. Клиентские регистрируются через `AllBlockEntityBehaviours.add(type, factory)` /
  `BlockEntityBehaviour.CLIENT_REGISTRY`. Все 6 `*ScrollValueBehaviour` EE нужно разрезать так же.
- **Регистрация блоков аддонами:** entrypoint `create_plugin` (`CreateRegisterPlugin.onBlockRegister`) для блоков/жидкостей,
  у нас пока обычная регистрация в `onInitialize`.
- **Рендер:** BlockEntity/Entity/GUI рисуются через «extract state -> render» (`BlockEntityRenderer<T, S>`, `GuiGraphicsExtractor`),
  `MultiBufferSource`/`GuiGraphics`/`BakedModel`/`LightTexture` удалены.
- **Ресурсы 1.21.1 -> 26.2:** item-модели теперь в `assets/<ns>/items/<id>.json` (item model definitions) — нужно сгенерировать
  для всех предметов; сверить формат blockstate/рецептов.

## Дальше
1. Остальные BlockEntity-поведения, где есть server/client разделение (если найдутся при сборке).
2. Блоки: конструкторы и `useItemOn/useWithoutItem` по образцу Create Fly (около 300 ошибок `invalid method reference`/`override`).
3. Рендер: BlockEntity-рендереры, Flywheel-визуалы, GUI (`GuiGraphicsExtractor`), частичные модели, оверлей, Ponder.
4. Жидкости (`CEEFluids`) по образцу `AllFluidEntries` Create Fly.
5. Меню с дополнительными данными (`RegistryFriendlyByteBuf`) через Fabric API.
6. Миксины: сверить цели (`CarriageSounds`, `SafeBlockEntityRenderer` и др.), `MouseHandler` -> `GameEvents.mouseScrolled`.
7. Ресурсы: `assets/.../items/*.json`, проверка форматов. Потом CC: Tweaked, затем отложенные интеграции.
CarriageSoundsMixin: в Create Fly нет CarriageSounds — отключён, см. todo-integrations
ComparatorBlockMixin удалён: в 26.2 ваниль уже передаёт Direction в getAnalogOutputSignal
plant_oil: семена -> дробилка -> жмых (seed_meal); 2 жмыха + вода (подогрев) -> масло в миксере
CC: Tweaked: опциональная интеграция (compat/computercraft), peripherals: energy meter, accumulator, voltmeter/ammeter

## Эталонный сервер (живой прогон старого мода)

NeoForge 21.1.268 + Create 6.0.10 + EE 1.21.1-1.1.4 запущены на JDK 21 (`Done` за ~1.8 с). Через консоль проверено: все 96 блоков
из blockstates старого мода размещаются (`setblock`), снимок id лежит в `src/test/resources/reference/old_live_placeable_blocks.txt`
и используется в `ReferenceParityTest`. Числовое сравнение напряжений/токов (нужен зонд-мод под NeoForge) пока не сделано.

### Числовой дифференциал решателей
`OldModDifferentialTest` загружает классы `simulation.util.*` прямо из jar старого мода (`EE_REFERENCE_JAR=/path/electroenergetics-1.21.1-1.1.4.jar`)
и сравнивает ответы LU, Cholesky и BiCGStab с портом на случайных SPD-матрицах (150 прогонов каждый). Без переменной тест пропускается.

### Целая цепь на живом старом сервере
`tools/reference-probe/Probe.java` — мини-мод под NeoForge 1.21.1: ставит батарею и лампу, соединяет двумя проводами (как в gametest порта) и печатает числа.
Старый мод: `bulb light=15`, `battery V=300.0`, у лампы есть устройство. Снимок: `src/test/resources/reference/old_live_circuit.txt`;
клиентский gametest порта сверяется с ним.

Вторая цепь (батарея → амперметр → лампа, вольтметр параллельно лампе, медные провода): старый мод даёт ток 0.0030027997409865694 и
вольтметр 299.9799856366637; порт — 0.0030027997410079902 и 299.9799856366636 (совпадение до ~1e-10, тест с допуском 1e-6).
