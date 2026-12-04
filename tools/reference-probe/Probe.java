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
