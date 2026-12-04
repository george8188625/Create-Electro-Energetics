package com.george_vi.electroenergetics.test;

import com.george_vi.electroenergetics.CEEWireTypes;
import com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice;
import com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Снимки «до/после» для визуальных блоков (включается CEE_COMPARE=1): одинаковая сцена на любой версии кода. */
public class CEEVisualCompareGameTest implements FabricClientGameTest {
    ClientGameTestContext c;
    TestServerContext srv;

    void look(double x, double y, double z, Vec3 t) {
        srv.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.3f %.3f %.3f", x, y, z));
        c.waitTicks(2);
        double dx = t.x - x, dy = t.y - (y + 1.62), dz = t.z - z;
        c.getInput().lookAt((float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
        c.waitTicks(4);
    }

    void shot(String name) {
        c.runOnClient(mc -> mc.gui.toastManager().clear());
        c.takeScreenshot(name);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        if (System.getenv("CEE_COMPARE") == null) return;
        this.c = context;
        try (var world = context.worldBuilder().create()) {
            c.getInput().resizeWindow(1920, 1080);
            world.getConnection().waitForChunksRender();
            srv = world.getServer();
            srv.runCommand("gamerule send_command_feedback false");
            srv.runCommand("gamerule announce_advancements false");
            srv.runCommand("time set 6000");
            srv.runCommand("forceload add 94 94 120 106");
            srv.runCommand("gamemode spectator @a");
            c.waitTicks(10);
            // четыре нагревателя в разных состояниях
            for (int i = 0; i < 4; i++) srv.runCommand("setblock " + (100 + 3 * i) + " -60 100 electroenergetics:resistive_heater[facing=south]");
            // лампа с питанием и вольтметр на источнике
            srv.runCommand("setblock 112 -60 97 electroenergetics:creative_battery");
            srv.runCommand("setblock 112 -60 100 electroenergetics:bulb");
            srv.runCommand("setblock 116 -60 97 electroenergetics:creative_battery");
            srv.runCommand("setblock 116 -60 100 electroenergetics:voltmeter");
            c.waitTicks(20);
            srv.runOnServer(s -> {
                var level = s.overworld();
                float[] heat = {0f, 0.3f, 0.7f, 1f};
                int[] mode = {0, 0, 0, 1};
                for (int i = 0; i < 4; i++) {
                    var be = (ResistiveHeaterBlockEntity) level.getBlockEntity(new BlockPos(100 + 3 * i, -60, 100));
                    be.mode.setValue(mode[i]);
                    be.heat = heat[i];
                    be.tick();
                    be.sendData();
                }
                var sd = InfrastructureSavedData.load(level);
                for (int[] pair : new int[][]{{112, 112}, {116, 116}}) {
                    var a = new BlockPos(pair[0], -60, 97);
                    var b = new BlockPos(pair[1], -60, 100);
                    for (int i = 0; i < 2; i++)
                        sd.connect(new InWorldNode(i, a), new InWorldNode(i, b), CEEWireTypes.COPPER.get());
                }
            });
            c.waitTicks(200);

            look(105.5, -59.4, 105.0, new Vec3(105.5, -59.5, 100.5));
            shot("c1_heaters_wide");
            look(101.0, -59.2, 102.6, new Vec3(101.0, -59.6, 100.5));
            shot("c2_heater_off");
            look(107.0, -59.4, 102.4, new Vec3(107.0, -59.6, 100.5));
            shot("c3_heater_heated");
            look(110.0, -59.4, 102.4, new Vec3(110.0, -59.6, 100.5));
            shot("c4_heater_superheated");
            look(112.5, -59.0, 103.0, new Vec3(112.5, -59.4, 100.5));
            shot("c5_bulb_lit");
            look(116.5, -59.0, 103.0, new Vec3(116.5, -59.4, 100.5));
            shot("c6_voltmeter");
        }
    }
}
