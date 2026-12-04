package com.george_vi.electroenergetics.test;

import com.george_vi.electroenergetics.CEEWireTypes;
import com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryDevice;
import com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlock;
import com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import com.zurrtum.create.content.processing.basin.BasinBlockEntity;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

/**
 * Витрина нагревателя: кадры по ходу сценария для видео и скриншотов (включается CEE_SHOWCASE=1).
 * Строка «CEE-SHOT имя|подпись» в логе сопоставляет кадр с подписью.
 */
public class CEEHeaterShowcaseGameTest implements FabricClientGameTest {
    static final BlockPos HEATER = new BlockPos(100, -60, 100), BASIN = HEATER.above(), MIXER = BASIN.above(2),
            MOTOR = MIXER.east(), BATTERY = new BlockPos(97, -60, 100);
    int n = 0;

    void shot(ClientGameTestContext c, String caption) {
        String name = String.format("s%03d", n++);
        c.takeScreenshot(name);
        System.out.println("CEE-SHOT " + name + "|" + caption);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        if (System.getenv("CEE_SHOWCASE") == null) return;
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            var server = world.getServer();
            server.runCommand("gamemode spectator @a");
            server.runCommand("tp @p 95.5 -58.6 105.5 -145 17");
            server.runCommand("forceload add 96 96 104 104");
            context.waitTicks(20);

            // --- постройка ---
            server.runCommand("setblock 100 -60 100 electroenergetics:resistive_heater[facing=south]");
            server.runCommand("setblock 100 -59 100 create:basin");
            server.runCommand("setblock 100 -57 100 create:mechanical_mixer");
            server.runCommand("setblock 101 -57 100 create:creative_motor[facing=west]");
            server.runCommand("setblock 97 -60 100 electroenergetics:creative_battery");
            context.waitTicks(20);
            shot(context, "Нагреватель стоит под чаном, миксер сверху, слева источник питания");
            context.waitTicks(10);
            shot(context, "Нагреватель выключен (напряжения нет)");

            // --- подключаем двумя проводами ---
            server.runOnServer(s -> {
                var level = s.overworld();
                var sd = InfrastructureSavedData.load(level);
                for (int i = 0; i < 2; i++)
                    sd.connect(new InWorldNode(i, BATTERY), new InWorldNode(i, HEATER), CEEWireTypes.COPPER.get());
                ((CreativeBatteryDevice) sd.deviceSD.getDevice(BATTERY)).voltage = 600;
            });
            shot(context, "Подключаем источник 600 В к нагревателю двумя проводами");

            // --- нагрев в режиме Heated ---
            loopUntil(context, server, 60, 4, "Нагрев… режим Heated", () -> level(server).equals("KINDLED"));
            shot(context, "Heated: нагреватель достиг уровня «heated» (оранжевое свечение)");

            // --- смешивание латуни (рецепт требует heated) ---
            server.runOnServer(s -> {
                var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
                basin.itemCapability.setItem(0, new ItemStack(Items.COPPER_INGOT, 2));
                basin.itemCapability.setItem(1, new ItemStack(com.zurrtum.create.AllItems.ZINC_INGOT, 2));
                basin.setChanged();
                basin.notifyChangeOfContents();
            });
            shot(context, "Кладём в чан медь и цинк: рецепт латуни требует «heated»");
            loopUntil(context, server, 80, 5, "Миксер смешивает: медь + цинк → латунь", () -> basinHasItems(server));
            shot(context, "Готово: латунь получена на нагреве «heated»");

            // --- переключаем режим на Superheated ---
            server.runOnServer(s -> ((ResistiveHeaterBlockEntity) s.overworld().getBlockEntity(HEATER)).mode.setValue(1));
            shot(context, "Переключаем режим на Superheated (настройка на блоке)");
            loopUntil(context, server, 90, 4, "Superheated: нужно больше нагрева…", () -> level(server).equals("SEETHING"));
            shot(context, "Superheated: уровень «superheated» (голубое свечение)");

            // --- superheated рецепт: лава из булыжника ---
            server.runOnServer(s -> {
                var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
                basin.itemCapability.setItem(0, new ItemStack(Items.COBBLESTONE, 4));
                basin.setChanged();
                basin.notifyChangeOfContents();
            });
            shot(context, "Кладём булыжник: рецепт лавы требует «superheated»");
            loopUntil(context, server, 80, 5, "Миксер плавит булыжник в лаву", () -> basinHasFluid(server));
            shot(context, "Готово: лава получена только на «superheated»");

            // --- остывание ---
            server.runOnServer(s -> {
                var sd = InfrastructureSavedData.load(s.overworld());
                ((CreativeBatteryDevice) sd.deviceSD.getDevice(BATTERY)).voltage = 0;
            });
            shot(context, "Отключаем напряжение: нагреватель остывает");
            loopUntil(context, server, 40, 8, "Остывание…", () -> level(server).equals("NONE"));
            shot(context, "Нагреватель остыл");
        }
    }

    void loopUntil(ClientGameTestContext c, net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, int max, int step, String caption, BooleanSupplier done) {
        for (int i = 0; i < max; i++) {
            c.waitTicks(step);
            shot(c, caption + " [" + level(server) + "]");
            if (done.getAsBoolean()) return;
        }
    }

    static String level(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server) {
        AtomicReference<String> r = new AtomicReference<>("?");
        server.runOnServer(s -> r.set(s.overworld().getBlockState(HEATER).getValue(ResistiveHeaterBlock.HEAT_LEVEL).name()));
        return r.get();
    }

    static boolean basinHasItems(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server) {
        AtomicReference<Boolean> r = new AtomicReference<>(false);
        server.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            for (int i = 0; i < basin.itemCapability.getContainerSize(); i++)
                if (basin.itemCapability.getItem(i).is(com.zurrtum.create.AllItems.BRASS_INGOT)) r.set(true);
        });
        return r.get();
    }

    static boolean basinHasFluid(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server) {
        AtomicReference<Boolean> r = new AtomicReference<>(false);
        server.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            var tank = basin.getTanks().getSecond().getPrimaryHandler();
            r.set(tank != null && !tank.getFluid().isEmpty());
        });
        return r.get();
    }
}
