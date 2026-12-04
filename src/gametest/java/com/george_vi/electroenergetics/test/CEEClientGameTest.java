package com.george_vi.electroenergetics.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class CEEClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (System.getenv("CEE_SHOWCASE") != null || System.getenv("CEE_COMPARE") != null) return; // витрина запускается отдельно
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            world.getServer().runCommand("gamemode creative @a");
            world.getServer().runCommand("rotate @a 0 25");
            world.getServer().runCommand("execute as @p at @s run setblock ~-3 ~ ~3 electroenergetics:creative_battery");
            world.getServer().runCommand("execute as @p at @s run setblock ~-1 ~ ~3 electroenergetics:bulb");
            world.getServer().runCommand("execute as @p at @s run setblock ~1 ~ ~3 electroenergetics:voltmeter");
            world.getServer().runCommand("execute as @p at @s run setblock ~3 ~ ~3 electroenergetics:electrical_panel");
            world.getServer().runCommand("execute as @p at @s run setblock ~-3 ~ ~5 electroenergetics:transformer");
            world.getServer().runCommand("execute as @p at @s run setblock ~-1 ~ ~5 electroenergetics:red_electric_motor");
            world.getServer().runCommand("execute as @p at @s run setblock ~1 ~ ~5 electroenergetics:accumulator");
            world.getServer().runCommand("execute as @p at @s run setblock ~3 ~ ~5 electroenergetics:potentiometer");
            world.getServer().runCommand("execute as @p at @s run setblock ~-3 ~ ~7 electroenergetics:concrete_pole");
            world.getServer().runCommand("execute as @p at @s run setblock ~-1 ~ ~7 electroenergetics:connector");
            world.getServer().runCommand("execute as @p at @s run setblock ~1 ~ ~7 electroenergetics:converter");
            world.getServer().runCommand("execute as @p at @s run setblock ~3 ~ ~7 electroenergetics:energy_meter");
            // --- Цепь: батарея + лампа, соединённые проводами ---
            world.getServer().runCommand("execute as @p at @s run setblock ~-1 ~ ~2 electroenergetics:creative_battery");
            world.getServer().runCommand("execute as @p at @s run setblock ~2 ~ ~2 electroenergetics:bulb");
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().get(0);
                var base = player.blockPosition();
                var batt = base.offset(-1, 0, 2);
                var bulb = base.offset(2, 0, 2);
                var sd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                System.out.println("CEE-TEST nodes before: " + sd.getNodes().size());
                for (int i = 0; i < 2; i++) {
                    var n1 = new com.george_vi.electroenergetics.foundation.nodes.InWorldNode(i, batt);
                    var n2 = new com.george_vi.electroenergetics.foundation.nodes.InWorldNode(i, bulb);
                    System.out.println("CEE-TEST has " + n1 + "=" + sd.getNodes().contains(n1) + " " + n2 + "=" + sd.getNodes().contains(n2));
                    sd.connect(n1, n2, com.george_vi.electroenergetics.CEEWireTypes.COPPER.get());
                }
            });
            context.waitTicks(200);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().get(0);
                var bulb = player.blockPosition().offset(2, 0, 2);
                var st = level.getBlockState(bulb);
                System.out.println("CEE-TEST bulb state: " + st);
                check(st.toString().contains("light=15"), "лампа должна гореть (light=15): " + st);
                // сверка с эталоном: живой старый мод (NeoForge 1.21.1) дал те же числа
                var ref = new java.util.Properties();
                try (var in = java.nio.file.Files.newInputStream(java.nio.file.Path.of("../../../src/test/resources/reference/old_live_circuit.txt"))) { ref.load(in); }
                catch (java.io.IOException ex) { throw new AssertionError("нет эталонного снимка цепи", ex); }
                check(st.toString().contains("light=" + ref.getProperty("bulb_light")), "свет лампы отличается от старого мода: " + st);
                var dsd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level).deviceSD;
                var dev = dsd.getDevice(bulb);
                System.out.println("CEE-TEST bulb device: " + dev);
                var bdev = dsd.getDevice(player.blockPosition().offset(-1, 0, 2));
                check(dev != null, "у лампы нет устройства симуляции");
                System.out.println("CEE-TEST battery device: " + bdev + (bdev instanceof com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice cb ? " V=" + cb.voltage : ""));
                var stats = com.george_vi.electroenergetics.simulation.simulator.SimulationTicker.allStats.get(level);
                check(bdev instanceof com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice cb2 && Math.abs(cb2.voltage - 300.0) < 1e-6, "батарея должна давать 300 В");
                {
                    var ref2 = new java.util.Properties();
                    try (var in = java.nio.file.Files.newInputStream(java.nio.file.Path.of("../../../src/test/resources/reference/old_live_circuit.txt"))) { ref2.load(in); } catch (java.io.IOException ex) { throw new AssertionError(ex); }
                    check(bdev instanceof com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice cb3 && cb3.voltage == Double.parseDouble(ref2.getProperty("battery_voltage")), "напряжение батареи отличается от старого мода");
                }
                System.out.println("CEE-TEST sim stats: " + stats);
                var sd2 = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                System.out.println("CEE-TEST ticker: " + sd2.ticker);
            });
            // --- Провода «как у игрока»: катушка по двум блокам через useItemOn ---
            world.getServer().runCommand("execute as @p at @s run setblock ~-1 ~ ~10 electroenergetics:creative_battery");
            world.getServer().runCommand("execute as @p at @s run setblock ~2 ~ ~10 electroenergetics:bulb");
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().get(0);
                var a = player.blockPosition().offset(-1, 0, 10);
                var b = player.blockPosition().offset(2, 0, 10);
                for (int i = 0; i < 2; i++) { // два провода: по одному на каждый узел (как строит игрок)
                    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                            new net.minecraft.world.item.ItemStack(com.george_vi.electroenergetics.CEEItems.WIRE_SPOOL.asItem()));
                    for (var pos : new net.minecraft.core.BlockPos[]{a, b}) {
                        var spool = player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND);
                        var click = new com.george_vi.electroenergetics.foundation.nodes.InWorldNode(i, pos).getPosition(level);
                        var hit = new net.minecraft.world.phys.BlockHitResult(click, net.minecraft.core.Direction.UP, pos, false);
                        var r = player.gameMode.useItemOn(player, level, spool, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                        System.out.println("CEE-TEST spool node " + i + " " + pos.toShortString() + " -> " + r.getClass().getSimpleName());
                    }
                }
                var sd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                check(!sd.getNodes().isEmpty(), "нет узлов");
            });
            context.waitTicks(200);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var bulb = server.getPlayerList().getPlayers().get(0).blockPosition().offset(2, 0, 10);
                var st = level.getBlockState(bulb);
                System.out.println("CEE-TEST spool-wired bulb: " + st);
                check(st.toString().contains("light=15"), "лампа, соединённая катушкой, должна гореть: " + st);
            });
            // --- Цепь с приборами, как в зонде старого мода: батарея -> амперметр -> лампа, вольтметр параллельно лампе ---
            world.getServer().runCommand("execute as @p at @s run setblock ~0 ~ ~20 electroenergetics:creative_battery");
            world.getServer().runCommand("execute as @p at @s run setblock ~3 ~ ~20 electroenergetics:ammeter");
            world.getServer().runCommand("execute as @p at @s run setblock ~6 ~ ~20 electroenergetics:bulb");
            world.getServer().runCommand("execute as @p at @s run setblock ~6 ~ ~23 electroenergetics:voltmeter");
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition();
                var pa = base.offset(0, 0, 20); var pc = base.offset(3, 0, 20); var pb = base.offset(6, 0, 20); var pd = base.offset(6, 0, 23);
                var sd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                var w = com.george_vi.electroenergetics.CEEWireTypes.COPPER.get();
                record N(int id, net.minecraft.core.BlockPos p) { com.george_vi.electroenergetics.foundation.nodes.InWorldNode n() { return new com.george_vi.electroenergetics.foundation.nodes.InWorldNode(id, p); } }
                sd.connect(new N(0, pa).n(), new N(0, pc).n(), w);
                sd.connect(new N(1, pc).n(), new N(0, pb).n(), w);
                sd.connect(new N(1, pb).n(), new N(1, pa).n(), w);
                sd.connect(new N(0, pd).n(), new N(0, pb).n(), w);
                sd.connect(new N(1, pd).n(), new N(1, pb).n(), w);
            });
            context.waitTicks(320);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition();
                var amm = (com.george_vi.electroenergetics.content.gauge.ElectricGaugeBlockEntity) level.getBlockEntity(base.offset(3, 0, 20));
                var vol = (com.george_vi.electroenergetics.content.gauge.ElectricGaugeBlockEntity) level.getBlockEntity(base.offset(6, 0, 23));
                var ref = new java.util.Properties();
                try (var in = java.nio.file.Files.newInputStream(java.nio.file.Path.of("../../../src/test/resources/reference/old_live_circuit.txt"))) { ref.load(in); }
                catch (java.io.IOException ex) { throw new AssertionError(ex); }
                double ea = Double.parseDouble(ref.getProperty("series_ammeter")), ev = Double.parseDouble(ref.getProperty("series_voltmeter"));
                System.out.println("CEE-TEST series ammeter=" + amm.voltage + " (old " + ea + ") voltmeter=" + vol.voltage + " (old " + ev + ")");
                check(Math.abs(amm.voltage - ea) <= 1e-6 * Math.max(1, Math.abs(ea)) + 1e-9, "ток амперметра отличается от старого мода: " + amm.voltage + " vs " + ea);
                check(Math.abs(vol.voltage - ev) <= 1e-6 * Math.max(1, Math.abs(ev)), "напряжение вольтметра отличается от старого мода: " + vol.voltage + " vs " + ev);
            });
            // --- Все блоки мода: ставим каждый, ждём, сверяем «есть ли устройство симуляции» с живым старым модом ---
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition().offset(0, 0, 40);
                int i = 0;
                for (var id : net.minecraft.core.registries.BuiltInRegistries.BLOCK.keySet()) {
                    if (!id.getNamespace().equals("electroenergetics")) continue;
                    var blk = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(id);
                    var p = slotPos(base, i, blk);
                    level.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true);
                    level.getChunk(p);
                    level.setBlock(p, blk.defaultBlockState(), 3);
                    i++;
                }
                System.out.println("CEE-TEST all blocks placed: " + i);
            });
            context.waitTicks(100);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition().offset(0, 0, 40);
                var sd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                java.util.Map<String, String> actual = new java.util.TreeMap<>();
                int i = 0;
                for (var id : net.minecraft.core.registries.BuiltInRegistries.BLOCK.keySet()) {
                    if (!id.getNamespace().equals("electroenergetics")) continue;
                    var p = slotPos(base, i, net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(id));
                    actual.put(id.getPath(), String.valueOf(sd.deviceSD.getDevice(p) != null));
                    if (id.getPath().equals("ground_rod") || id.getPath().equals("rail_contact_shoe"))
                        System.out.println("CEE-TEST diag " + id.getPath() + " state=" + level.getBlockState(base.offset(i * 3, 0, 0)) + " device=" + sd.deviceSD.getDevice(base.offset(i * 3, 0, 0)));
                    i++;
                }
                java.util.Map<String, String> expected = new java.util.TreeMap<>();
                try {
                    for (var line : java.nio.file.Files.readAllLines(java.nio.file.Path.of("../../../src/test/resources/reference/old_live_devices.txt")))
                        if (line.contains("=")) expected.put(line.substring(0, line.indexOf('=')), line.substring(line.indexOf('=') + 1));
                } catch (java.io.IOException ex) { throw new AssertionError(ex); }
                var onlyOld = new java.util.TreeSet<>(expected.keySet()); onlyOld.removeAll(actual.keySet());
                var onlyNew = new java.util.TreeSet<>(actual.keySet()); onlyNew.removeAll(expected.keySet());
                var diff = new java.util.ArrayList<String>();
                for (var e : expected.entrySet())
                    if (actual.containsKey(e.getKey()) && !actual.get(e.getKey()).equals(e.getValue()))
                        diff.add(e.getKey() + ": старый=" + e.getValue() + ", порт=" + actual.get(e.getKey()));
                System.out.println("CEE-TEST devices: старый=" + expected.size() + " порт=" + actual.size() + " только в старом=" + onlyOld + " только в порте=" + onlyNew + " отличаются=" + diff);
                check(onlyOld.isEmpty(), "блоки старого мода, которых нет в порте: " + onlyOld);
                check(diff.isEmpty(), "устройства симуляции отличаются от старого мода: " + diff);
            });
            // --- Ponder: все сцены мода компилируются без исключений и привязаны к блокам ---
            String ponder = context.computeOnClient(mc -> {
                var access = com.zurrtum.create.client.ponder.foundation.PonderIndex.getSceneAccess();
                int ok = 0; var fails = new java.util.ArrayList<String>();
                for (var e : access.getRegisteredEntries()) {
                    if (!e.getKey().getNamespace().equals("electroenergetics")) continue;
                    try {
                        var scenes = access.compile(java.util.List.of(e.getValue()));
                        if (scenes.isEmpty()) fails.add(e.getKey() + ": пусто");
                        else {
                            ok += scenes.size();
                            for (var sc : scenes) {
                                var title = sc.getTitle();
                                if (title == null || title.isBlank() || title.contains("electroenergetics.ponder"))
                                    fails.add(e.getKey() + ": нет перевода заголовка (" + title + ")");
                            }
                        }
                    } catch (Throwable t) { fails.add(e.getKey() + ": " + t); }
                }
                return ok + "|" + fails;
            });
            System.out.println("CEE-TEST ponder scenes ok|fails: " + ponder);
            check(!ponder.startsWith("0|"), "Ponder: ни одной сцены мода не зарегистрировано: " + ponder);
            check(ponder.endsWith("|[]"), "Ponder: сцены не компилируются: " + ponder);
            // --- Звуки поездов: миксин на CarriageAudioBehaviour применился (пар электропоезда подавляется) ---
            boolean mixinApplied = context.computeOnClient(mc -> {
                try {
                    var c = Class.forName("com.zurrtum.create.client.foundation.entity.behaviour.CarriageAudioBehaviour");
                    for (var m : c.getDeclaredMethods()) if (m.getName().contains("cancelSteam")) return true;
                    return false;
                } catch (ClassNotFoundException e) { return false; }
            });
            check(mixinApplied, "миксин CarriageAudioBehaviourMixin не применился к CarriageAudioBehaviour");
            // --- JEI: плагин мода загружен и зарегистрировал страницы «Описание» ---
            int jeiPages = com.george_vi.electroenergetics.compat.CEEJEI.infoPagesRegistered;
            System.out.println("CEE-TEST jei info pages: " + jeiPages);
            check(jeiPages >= 17, "JEI: плагин мода не зарегистрировал страницы описаний: " + jeiPages);
            // --- Электрический нагреватель: режим Heated/Superheated, уровень тепла для рецептов Create ---
            world.getServer().runCommand("execute as @p at @s run setblock ~0 ~ ~60 electroenergetics:creative_battery");
            world.getServer().runCommand("execute as @p at @s run setblock ~3 ~ ~60 electroenergetics:resistive_heater");
            context.waitTicks(10);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition();
                var heaterPos = base.offset(3, 0, 60);
                var be = (com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity) level.getBlockEntity(heaterPos);
                var out = new StringBuilder();
                record Case(int mode, float heat, String expect) {}
                for (var c : new Case[]{new Case(0, 0.95f, "KINDLED"), new Case(1, 0.95f, "SEETHING"), new Case(1, 0.7f, "KINDLED"),
                        new Case(0, 0.7f, "KINDLED"), new Case(1, 0.5f, "FADING"), new Case(0, 0.05f, "NONE")}) {
                    be.mode.setValue(c.mode());
                    be.heat = c.heat();
                    be.tick();
                    var st = level.getBlockState(heaterPos);
                    var lvl = st.getValue(com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlock.HEAT_LEVEL);
                    var seenByCreate = com.zurrtum.create.content.processing.basin.BasinBlockEntity.getHeatLevelOf(st);
                    out.append(c).append(" -> ").append(lvl).append(" / Create: ").append(seenByCreate).append("\n");
                    check(lvl.name().equals(c.expect()), "нагреватель: режим " + c.mode() + ", нагрев " + c.heat() + " дал " + lvl + ", ожидалось " + c.expect());
                    check(seenByCreate == lvl, "чан Create видит уровень " + seenByCreate + " вместо " + lvl);
                }
                System.out.println("CEE-TEST heater levels:\n" + out);
            });
            // полная цепь: 600 В на нагреватель, в обоих режимах
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition();
                var a = base.offset(0, 0, 60); var b = base.offset(3, 0, 60);
                var sd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                var batt = (com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice) sd.deviceSD.getDevice(a);
                batt.voltage = 600;
                var be = (com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity) level.getBlockEntity(b);
                be.heat = 0; be.mode.setValue(0);
                for (int i = 0; i < 2; i++)
                    sd.connect(new com.george_vi.electroenergetics.foundation.nodes.InWorldNode(i, a), new com.george_vi.electroenergetics.foundation.nodes.InWorldNode(i, b), com.george_vi.electroenergetics.CEEWireTypes.COPPER.get());
            });
            context.waitTicks(400);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var b = server.getPlayerList().getPlayers().get(0).blockPosition().offset(3, 0, 60);
                var be = (com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity) level.getBlockEntity(b);
                var lvl = level.getBlockState(b).getValue(com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlock.HEAT_LEVEL);
                System.out.println("CEE-TEST heater @600V heated mode: heat=" + be.heat + " level=" + lvl);
                check(lvl.name().equals("KINDLED"), "600 В в режиме Heated должны давать KINDLED, а даёт " + lvl + " (нагрев " + be.heat + ")");
                be.mode.setValue(1);
            });
            context.waitTicks(100);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var b = server.getPlayerList().getPlayers().get(0).blockPosition().offset(3, 0, 60);
                var be = (com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity) level.getBlockEntity(b);
                var lvl = level.getBlockState(b).getValue(com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlock.HEAT_LEVEL);
                System.out.println("CEE-TEST heater @600V superheated mode: heat=" + be.heat + " level=" + lvl);
                check(lvl.name().equals("SEETHING"), "600 В в режиме Superheated должны давать SEETHING, а даёт " + lvl + " (нагрев " + be.heat + ")");
            });
            world.getServer().runCommand("execute as @p at @s run tp @s ~3 ~ ~57 facing ~3 ~0.4 ~60");
            context.waitTicks(40);
            context.takeScreenshot("cee_heater_superheated");
            world.getServer().runCommand("execute as @p at @s run tp @s ~-3 ~ ~-57");
            world.getServer().runCommand("rotate @a 0 25");
            context.waitTicks(10);
            // --- Рендереры блок-сущностей: у каждого типа из CLIENT_REGISTRATIONS_TODO есть рендерер ---
            String noRenderer = context.computeOnClient(mc -> {
                var disp = mc.getBlockEntityRenderDispatcher();
                var miss = new java.util.ArrayList<String>();
                var T = com.george_vi.electroenergetics.CEEBlockEntityTypes.class;
                java.util.List<net.minecraft.world.level.block.entity.BlockEntityType<?>> types = java.util.List.of(
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.VOLTMETER.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.AMMETER.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.ELECTRIC_FAN.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.BULB.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.ELECTRIC_MOTOR.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.ALTERNATOR_ROTOR.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.ALTERNATOR_BRUSHES.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.HV_SWITCH.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.PANTOGRAPH.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.RAIL_CONTACT_SHOE.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.CATENARY_HOLDER.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.RESISTOR.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.FUSE_HOLDER.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.INDICATOR_BULB.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.POTENTIOMETER.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.REDSTONE_POTENTIOMETER.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.RESISTIVE_HEATER.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.SYNCHROSCOPE.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.FREQUENCY_METER.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.ELECTRICAL_PANEL.get(),
                        com.george_vi.electroenergetics.CEEBlockEntityTypes.VARIAC.get(), com.george_vi.electroenergetics.CEEBlockEntityTypes.REDSTONE_VARIAC.get());
                for (var t : types) {
                    net.minecraft.world.level.block.state.BlockState st = null;
                    for (var b : net.minecraft.core.registries.BuiltInRegistries.BLOCK)
                        if (t.isValid(b.defaultBlockState())) { st = b.defaultBlockState(); break; }
                    var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(t);
                    if (st == null) { miss.add(id + ": нет блока"); continue; }
                    var be = t.create(net.minecraft.core.BlockPos.ZERO, st);
                    if (be == null || disp.getRenderer(be) == null) miss.add(String.valueOf(id));
                }
                return miss.toString();
            });
            System.out.println("CEE-TEST BE without renderer: " + noRenderer);
            check(noRenderer.equals("[]"), "нет рендерера у блок-сущностей: " + noRenderer);
            // --- Схематика: сохранить участок с проводами в NBT, загрузить в новый шаблон, вставить, лампа должна гореть ---
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition();
                var from = base.offset(-1, 0, 10);
                var tpl = new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
                tpl.fillFromWorld(level, from, new net.minecraft.core.Vec3i(4, 1, 1), false, java.util.List.of());
                var tag = tpl.save(new net.minecraft.nbt.CompoundTag());
                check(tag.contains("electroenergetics_data"), "схематика не сохранила провода (нет electroenergetics_data)");
                var loaded = new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
                loaded.load(level.holderLookup(net.minecraft.core.registries.Registries.BLOCK), tag);
                var dest = base.offset(-1, 0, 14);
                boolean ok = loaded.placeInWorld(level, dest, dest, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), level.getRandom(), 2);
                System.out.println("CEE-TEST schematic placed=" + ok + " at " + dest.toShortString());
                check(ok, "схематика не вставилась");
            });
            context.waitTicks(200);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var bulb = server.getPlayerList().getPlayers().get(0).blockPosition().offset(2, 0, 14);
                var st = level.getBlockState(bulb);
                System.out.println("CEE-TEST schematic bulb: " + st);
                check(st.toString().contains("light=15"), "лампа из схематики с проводами должна гореть: " + st);
            });
            // --- GUI: вложение панели + экран Redstone Link (автоматическая проверка) ---
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().get(0);
                var panel = player.blockPosition().offset(3, 0, 3);
                var be = (com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlockEntity) level.getBlockEntity(panel);
                var face = level.getBlockState(panel).getValue(com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlock.FACING);
                var type = com.george_vi.electroenergetics.CEERegistries.PANEL_ATTACHMENT_TYPE.stream()
                        .filter(t -> com.george_vi.electroenergetics.CEERegistries.PANEL_ATTACHMENT_TYPE.getKey(t).getPath().contains("cut_off"))
                        .findFirst().orElseThrow(() -> new AssertionError("нет вложения cut_off_switch"));
                var slot = type.mode.possibleSlots().keySet().iterator().next();
                var att = type.createNew(panel, type.mode.getNodesFor(panel, slot), level, slot, face, level.registryAccess());
                var arr = be.getAttachments();
                arr[slot.ordinal()] = att;
                be.setAttachments(arr);
                be.attachmentUpdate();
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(panel), face, panel, false);
                var link = new net.minecraft.world.item.ItemStack(com.zurrtum.create.AllBlocks.REDSTONE_LINK.asItem());
                var r = att.onInteract(link, player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                System.out.println("CEE-TEST gui interact=" + r + " menu=" + player.containerMenu.getClass().getSimpleName());
                if (player.containerMenu instanceof net.minecraft.world.inventory.InventoryMenu)
                    throw new AssertionError("GUI не открылся: menu=" + player.containerMenu);
            });
            context.waitTicks(20);
            String screenName = context.computeOnClient(mc -> mc.gui.screen() == null ? "null" : mc.gui.screen().getClass().getName());
            System.out.println("CEE-TEST client screen: " + screenName);
            if (screenName.equals("null")) throw new AssertionError("клиент не открыл экран");
            context.takeScreenshot("cee_gui");
            // --- Поведение GUI: кладём частоты в ghost-слоты кликами по меню, закрываем, проверяем сохранение ---
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().get(0);
                var menu = player.containerMenu;
                check(menu instanceof com.george_vi.electroenergetics.content.electrical_panel.link.AbstractLinkMenu, "ожидалось меню связи: " + menu);
                var items = new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.DIAMOND, net.minecraft.world.item.Items.EMERALD};
                int ghostStart = menu.slots.size() - 2;
                for (int i = 0; i < 2; i++) {
                    menu.setCarried(new net.minecraft.world.item.ItemStack(items[i]));
                    menu.clicked(ghostStart + i, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
                }
                player.closeContainer(); // removed() -> saveData()
                var panel = player.blockPosition().offset(3, 0, 3);
                var be = (com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlockEntity) level.getBlockEntity(panel);
                com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLink link = null;
                for (var a : be.getAttachments())
                    if (a instanceof com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLink l) link = l;
                check(link != null, "в панели нет вложения со связью");
                var f = link.getLinkFrequencies();
                System.out.println("CEE-TEST gui freqs: " + f[0] + " / " + f[1]);
                check(f[0].is(net.minecraft.world.item.Items.DIAMOND) && f[1].is(net.minecraft.world.item.Items.EMERALD),
                        "частоты не сохранились после закрытия GUI: " + f[0] + " / " + f[1]);
                // сохранение в NBT и чтение обратно
                var att = (com.george_vi.electroenergetics.content.electrical_panel.attachments.PanelAttachment) link;
                var tag = new net.minecraft.nbt.CompoundTag();
                att.write(tag, false, level.registryAccess());
                var copy = att.type.createNew(att.pos, att.nodes, level, att.slot, att.panelFacing, level.registryAccess());
                copy.read(tag, false, level.registryAccess());
                var f2 = ((com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLink) copy).getLinkFrequencies();
                check(f2[0].is(net.minecraft.world.item.Items.DIAMOND) && f2[1].is(net.minecraft.world.item.Items.EMERALD),
                        "частоты потерялись при записи/чтении NBT: " + f2[0] + " / " + f2[1]);
            });
            context.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE);
            context.waitTick();
            world.getServer().runCommand("execute as @p at @s run setblock ~5 ~ ~3 electroenergetics:ammeter");
            context.waitTicks(5);
            // --- CC: Tweaked: периферия находится у каждого поддерживаемого блока ---
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var base = server.getPlayerList().getPlayers().get(0).blockPosition();
                String[][] cases = {{"1,0,5", "accumulator"}, {"1,0,3", "voltmeter"}, {"3,0,7", "energy_meter"}, {"5,0,3", "ammeter"}};
                for (var c : cases) {
                    var o = c[0].split(",");
                    var pos = base.offset(Integer.parseInt(o[0]), Integer.parseInt(o[1]), Integer.parseInt(o[2]));
                    dan200.computercraft.api.peripheral.IPeripheral per = null;
                    for (var d : net.minecraft.core.Direction.values()) {
                        per = dan200.computercraft.api.peripheral.PeripheralLookup.get().find(level, pos, d);
                        if (per != null) break;
                    }
                    System.out.println("CEE-TEST cc " + c[1] + " -> " + (per == null ? null : per.getType()));
                    check(per != null, "CC: у блока " + c[1] + " нет периферии");
                }
            });
            // --- CC: настоящий компьютер рядом с аккумулятором выполняет Lua-программу ---
            world.getServer().runCommand("execute as @p at @s run setblock ~1 ~ ~4 computercraft:computer_advanced[facing=north]");
            context.waitTicks(5);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var pos = server.getPlayerList().getPlayers().get(0).blockPosition().offset(1, 0, 4);
                var be = (dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity) level.getBlockEntity(pos);
                var sc = be.createServerComputer();
                int id = sc.getID();
                var dir = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("computercraft/computer/" + id);
                try {
                    java.nio.file.Files.createDirectories(dir);
                    java.nio.file.Files.writeString(dir.resolve("startup.lua"),
                            "local n = peripheral.getNames()\n" +
                            "local out = 'names=' .. table.concat(n, ',')\n" +
                            "for _, name in ipairs(n) do\n" +
                            "  if peripheral.hasType(name, 'ElectroEnergetics_Accumulator') then\n" +
                            "    out = out .. ';two=' .. tostring(peripheral.call(name, 'hasTwoCells'))\n" +
                            "  end\n" +
                            "end\n" +
                            "local f = fs.open('result.txt', 'w'); f.write(out); f.close()\n");
                } catch (java.io.IOException e) { throw new AssertionError(e); }
                System.out.println("CEE-TEST cc computer id=" + id + " dir=" + dir);
                sc.turnOn();
            });
            context.waitTicks(100);
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var pos = server.getPlayerList().getPlayers().get(0).blockPosition().offset(1, 0, 4);
                var be = (dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity) level.getBlockEntity(pos);
                var dir = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("computercraft/computer/" + be.getComputerID());
                try {
                    var f = dir.resolve("result.txt");
                    check(java.nio.file.Files.exists(f), "CC: программа не записала result.txt (компьютер не запустился)");
                    var res = java.nio.file.Files.readString(f);
                    System.out.println("CEE-TEST cc lua result: " + res);
                    check(res.contains("two="), "CC: Lua не увидел периферию аккумулятора: " + res);
                } catch (java.io.IOException e) { throw new AssertionError(e); }
            });
            var packs = context.computeOnClient(mc -> String.join(",", mc.getResourcePackRepository().getAvailableIds()));
            System.out.println("CEE-TEST resource packs: " + packs);
            if (!packs.contains("alt_seed_meal")) throw new AssertionError("встроенный ресурспак alt_seed_meal не зарегистрирован: " + packs);
            world.getServer().runCommand("rotate @a 0 5");
            context.waitTicks(40);
            context.waitTicks(40);
            context.takeScreenshot("cee_blocks");
        }
    }


    /** Жидкие блоки растекаются и вытесняют соседей, поэтому ставим их в отдельный дальний ряд. */
    private static net.minecraft.core.BlockPos slotPos(net.minecraft.core.BlockPos base, int i, net.minecraft.world.level.block.Block b) {
        return base.offset(i * 3, 0, b instanceof net.minecraft.world.level.block.LiquidBlock ? 12 : 0);
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }
}
