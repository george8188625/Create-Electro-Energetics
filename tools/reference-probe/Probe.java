package eeprobe;

import com.george_vi.electroenergetics.CEEWireTypes;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("eeprobe")
public class Probe {
    static int t = 0;
    static final BlockPos A = new BlockPos(0, 100, 0), B = new BlockPos(3, 100, 0);

    static final BlockPos PA = new BlockPos(0, 100, 10), PC = new BlockPos(3, 100, 10), PB = new BlockPos(6, 100, 10), PD = new BlockPos(6, 100, 13);

    static void put(ServerLevel level, BlockPos p, String id) {
        level.setBlock(p, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("electroenergetics:" + id)).defaultBlockState(), 3);
    }

    public Probe(IEventBus bus) {
        NeoForge.EVENT_BUS.addListener(Probe::tick);
    }

    static void tick(ServerTickEvent.Post e) {
        ServerLevel level = e.getServer().overworld();
        t++;
        if (t == 60) {
            level.getChunk(A);
            level.setBlock(A, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("electroenergetics:creative_battery")).defaultBlockState(), 3);
            level.setBlock(B, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("electroenergetics:bulb")).defaultBlockState(), 3);
        }
        if (t == 70) {
            InfrastructureSavedData sd = InfrastructureSavedData.load(level);
            for (int i = 0; i < 2; i++)
                sd.connect(new InWorldNode(i, A), new InWorldNode(i, B), CEEWireTypes.COPPER.get());
        }
        if (t == 80) {
            level.getChunk(PB);
            put(level, PA, "creative_battery"); put(level, PC, "ammeter"); put(level, PB, "bulb"); put(level, PD, "voltmeter");
        }
        if (t == 90) {
            InfrastructureSavedData sd = InfrastructureSavedData.load(level);
            var w = CEEWireTypes.COPPER.get();
            sd.connect(new InWorldNode(0, PA), new InWorldNode(0, PC), w);
            sd.connect(new InWorldNode(1, PC), new InWorldNode(0, PB), w);
            sd.connect(new InWorldNode(1, PB), new InWorldNode(1, PA), w);
            sd.connect(new InWorldNode(0, PD), new InWorldNode(0, PB), w);
            sd.connect(new InWorldNode(1, PD), new InWorldNode(1, PB), w);
        }
        if (t == 400) {
            var amm = (com.george_vi.electroenergetics.content.gauge.ElectricGaugeBlockEntity) level.getBlockEntity(PC);
            var vol = (com.george_vi.electroenergetics.content.gauge.ElectricGaugeBlockEntity) level.getBlockEntity(PD);
            System.out.println("EE-PROBE series ammeter=" + amm.voltage);
            System.out.println("EE-PROBE series voltmeter=" + vol.voltage);
            System.out.println("EE-PROBE series bulb=" + level.getBlockState(PB));
        }
        if (t == 120) {
            int i = 0;
            for (var id : BuiltInRegistries.BLOCK.keySet()) {
                if (!id.getNamespace().equals("electroenergetics")) continue;
                BlockPos p = new BlockPos(i * 3, 100, 40);
                level.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true);
                level.getChunk(p);
                level.setBlock(p, BuiltInRegistries.BLOCK.get(id).defaultBlockState(), 3);
                i++;
            }
            System.out.println("EE-DEV placed " + i);
        }
        if (t == 220) {
            InfrastructureSavedData sd = InfrastructureSavedData.load(level);
            int i = 0;
            for (var id : BuiltInRegistries.BLOCK.keySet()) {
                if (!id.getNamespace().equals("electroenergetics")) continue;
                BlockPos p = new BlockPos(i * 3, 100, 40);
                System.out.println("EE-DEV " + id.getPath() + "=" + (sd.deviceSD.getDevice(p) != null));
                i++;
            }
        }
        if (t == 300) {
            InfrastructureSavedData sd = InfrastructureSavedData.load(level);
            var batt = sd.deviceSD.getDevice(A);
            double v = batt instanceof com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice cb ? cb.voltage : Double.NaN;
            System.out.println("EE-PROBE bulb=" + level.getBlockState(B));
            System.out.println("EE-PROBE battery V=" + v);
            System.out.println("EE-PROBE bulb device=" + (sd.deviceSD.getDevice(B) != null));
        }
    }
}
