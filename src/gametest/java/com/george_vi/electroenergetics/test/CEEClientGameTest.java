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
            world.getServer().runCommand("tp @a 1 82 -5 facing 5 80 2");
            world.getServer().runCommand("setblock 3 80 0 electroenergetics:creative_battery");
            world.getServer().runCommand("setblock 4 80 0 electroenergetics:bulb");
            world.getServer().runCommand("setblock 5 80 0 electroenergetics:voltmeter");
            world.getServer().runCommand("setblock 3 80 2 electroenergetics:electrical_panel");
            world.getServer().runCommand("setblock 5 80 2 electroenergetics:transformer");
            world.getServer().runCommand("setblock 3 80 4 electroenergetics:red_electric_motor");
            world.getServer().runCommand("setblock 5 80 4 electroenergetics:accumulator");
            world.getServer().runCommand("setblock 7 80 0 electroenergetics:potentiometer");
            world.getServer().runCommand("setblock 7 80 2 electroenergetics:concrete_pole");
            context.waitTicks(40);
            context.waitTicks(40);
            context.takeScreenshot("cee_blocks");
        }
    }
}
