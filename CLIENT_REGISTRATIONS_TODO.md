# Клиентские регистрации, убранные из CEEBlockEntityTypes / CEEEntityTypes / CEEMenuTypes

Вернуть в клиентском порте (CEEClient): BlockEntityRenderers, Flywheel-визуалы, экраны меню, рендереры сущностей.

| Файл | Запись | Вызов | Что |
|---|---|---|---|
| CEEBlockEntityTypes.java | ENERGY_METER | displaySource | `.displaySource(CEEDisplaySources.ENERGY_METER)` |
| CEEBlockEntityTypes.java | ENERGY_METER | displaySource | `.displaySource(CEEDisplaySources.WATTMETER)` |
| CEEBlockEntityTypes.java | VOLTMETER | displaySource | `.displaySource(CEEDisplaySources.VOLTAGE)` |
| CEEBlockEntityTypes.java | VOLTMETER | renderer | `.renderer(() -> ElectricGaugeRenderer::voltmeter)` |
| CEEBlockEntityTypes.java | AMMETER | displaySource | `.displaySource(CEEDisplaySources.AMPERAGE)` |
| CEEBlockEntityTypes.java | AMMETER | renderer | `.renderer(() -> ElectricGaugeRenderer::ammeter)` |
| CEEBlockEntityTypes.java | ELECTRIC_FAN | renderer | `.renderer(() -> ElectricFanBlockEntityRenderer::new)` |
| CEEBlockEntityTypes.java | BULB | renderer | `.renderer(() -> BulbBlockEntityRenderer::new)` |
| CEEBlockEntityTypes.java | ELECTRIC_MOTOR | visual | `.visual(() -> OrientedRotatingVisual.of(CEEPartialModels.ELECTRIC_MOTOR_SHAFT), false)` |
| CEEBlockEntityTypes.java | ELECTRIC_MOTOR | renderer | `.renderer(() -> ElectricMotorRenderer::new)` |
| CEEBlockEntityTypes.java | ALTERNATOR_ROTOR | visual | `.visual(() -> SingleAxisRotatingVisual.of(CEEPartialModels.ROTOR), false)` |
| CEEBlockEntityTypes.java | ALTERNATOR_ROTOR | renderer | `.renderer(() -> KineticBlockEntityRenderer::new)` |
| CEEBlockEntityTypes.java | ALTERNATOR_BRUSHES | visual | `.visual(() -> OrientedRotatingVisual.of(CEEPartialModels.ALTERNATOR_BRUSHES_SHAFT), false)` |
| CEEBlockEntityTypes.java | ALTERNATOR_BRUSHES | renderer | `.renderer(() -> AlternatorBrushesRenderer::new)` |
| CEEBlockEntityTypes.java | HV_SWITCH | renderer | `.renderer(()  -> HVSwitchRenderer::new)` |
| CEEBlockEntityTypes.java | PANTOGRAPH | renderer | `.renderer(() -> PantographRenderer::new)` |
| CEEBlockEntityTypes.java | RAIL_CONTACT_SHOE | renderer | `.renderer(() -> RailContactShoeRenderer::new)` |
| CEEBlockEntityTypes.java | CATENARY_HOLDER | renderer | `.renderer(() -> CatenaryHolderRenderer::new)` |
| CEEBlockEntityTypes.java | RESISTOR | renderer | `.renderer(() -> ResistorRenderer::new)` |
| CEEBlockEntityTypes.java | FUSE_HOLDER | renderer | `.renderer(() -> FuseHolderRenderer::new)` |
| CEEBlockEntityTypes.java | INDICATOR_BULB | renderer | `.renderer(() -> IndicatorBulbRenderer::new)` |
| CEEBlockEntityTypes.java | POTENTIOMETER | renderer | `.renderer(() -> PotentiometerRenderer::new)` |
| CEEBlockEntityTypes.java | REDSTONE_POTENTIOMETER | renderer | `.renderer(() -> RedstonePotentiometerRenderer::new)` |
| CEEBlockEntityTypes.java | RESISTIVE_HEATER | renderer | `.renderer(() -> ResistiveHeaterRenderer::new)` |
| CEEBlockEntityTypes.java | SYNCHROSCOPE | renderer | `.renderer(() -> SynchroscopeRenderer::new)` |
| CEEBlockEntityTypes.java | FREQUENCY_METER | renderer | `.renderer(() -> FrequencyMeterRenderer::new)` |
| CEEBlockEntityTypes.java | ELECTRICAL_PANEL | renderer | `.renderer(() -> ElectricalPanelRenderer::new)` |
| CEEBlockEntityTypes.java | VARIAC | renderer | `.renderer(() -> VariacRenderer::new)` |
| CEEBlockEntityTypes.java | REDSTONE_VARIAC | renderer | `.renderer(() -> RedstoneVariacRenderer::new)` |
| CEEEntityTypes.java | DETACHED_NODE | renderer | `.renderer(() -> NoopRenderer::new)` |
| CEEMenuTypes.java | electrical_panel_link | screen | `ElectricalPanelLinkScreen` |
| CEEMenuTypes.java | bidirectional_link | screen | `BiDirectionalLinkScreen` |
