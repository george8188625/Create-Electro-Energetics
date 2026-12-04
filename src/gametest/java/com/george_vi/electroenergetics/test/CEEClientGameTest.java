package com.george_vi.electroenergetics.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class CEEClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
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
                var dsd = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level).deviceSD;
                var dev = dsd.getDevice(bulb);
                System.out.println("CEE-TEST bulb device: " + dev);
                var bdev = dsd.getDevice(player.blockPosition().offset(-1, 0, 2));
                System.out.println("CEE-TEST battery device: " + bdev + (bdev instanceof com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice cb ? " V=" + cb.voltage : ""));
                var stats = com.george_vi.electroenergetics.simulation.simulator.SimulationTicker.allStats.get(level);
                System.out.println("CEE-TEST sim stats: " + stats);
                var sd2 = com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData.load(level);
                System.out.println("CEE-TEST ticker: " + sd2.ticker);
            });
            // --- GUI: ставим переключатель на панель и открываем экран Redstone Link ---
            world.getServer().runOnServer(server -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().get(0);
                var panel = player.blockPosition().offset(3, 0, 3);
                var face = level.getBlockState(panel).getValue(com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlock.FACING);
                System.out.println("CEE-TEST panel facing: " + face);
                var hit = new net.minecraft.world.phys.BlockHitResult(
                        net.minecraft.world.phys.Vec3.atCenterOf(panel).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5),
                        face, panel, false);
                var sw = new net.minecraft.world.item.ItemStack(com.george_vi.electroenergetics.CEERegistries.PANEL_ATTACHMENT_TYPE.stream()
                        .filter(t -> t.getClass() != null && t.item != null && t.item.asItem().getDefaultInstance().is(com.george_vi.electroenergetics.CEETags.ELECTRICAL_PANEL_ATTACHMENT))
                        .findFirst().get().item.asItem());
                System.out.println("CEE-TEST attachment item: " + sw);
                var r1 = player.gameMode.useItemOn(player, level, sw, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                System.out.println("CEE-TEST place attachment: " + r1);
                var be = level.getBlockEntity(panel);
                if (be instanceof com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlockEntity pbe)
                    System.out.println("CEE-TEST attachments: " + java.util.Arrays.toString(pbe.getAttachments()) + " above=" + level.getBlockState(panel.above()) + " north=" + level.getBlockState(panel.north()));
                var link = new net.minecraft.world.item.ItemStack(com.zurrtum.create.AllBlocks.REDSTONE_LINK.asItem());
                var r2 = player.gameMode.useItemOn(player, level, link, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                System.out.println("CEE-TEST open gui: " + r2 + " menu=" + player.containerMenu);
            });
            context.waitTicks(20);
            context.takeScreenshot("cee_gui");
            world.getServer().runCommand("rotate @a 0 5");
            context.waitTicks(40);
            context.waitTicks(40);
            context.takeScreenshot("cee_blocks");
        }
    }
}
