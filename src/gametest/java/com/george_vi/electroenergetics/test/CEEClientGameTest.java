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
            context.waitTicks(40);
            context.waitTicks(40);
            context.takeScreenshot("cee_blocks");
        }
    }
}
