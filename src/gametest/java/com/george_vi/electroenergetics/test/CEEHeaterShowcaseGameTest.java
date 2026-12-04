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
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

/**
 * Витрина нагревателя «как у игрока»: настоящий ввод (мышь, взгляд), первое лицо + дрон-камера.
 * Включается CEE_SHOWCASE=1. Строка «CEE-SHOT имя|подпись» в логе сопоставляет кадр с подписью.
 */
public class CEEHeaterShowcaseGameTest implements FabricClientGameTest {
    static final BlockPos HEATER = new BlockPos(100, -60, 100), BASIN = HEATER.above(), MIXER = BASIN.above(2),
            COG = MIXER.east(), MOTOR = COG.below(), BATTERY = new BlockPos(97, -60, 100);
    static final Vec3 CENTER = new Vec3(100.5, -58.8, 100.5);
    int n = 0;
    ClientGameTestContext c;
    TestServerContext srv;

    void shot(String caption) {
        String name = String.format("s%03d", n++);
        c.runOnClient(mc -> mc.gui.toastManager().clear());
        c.takeScreenshot(name);
        System.out.println("CEE-SHOT " + name + "|" + caption);
    }

    /** Поставить игрока и повернуть голову на цель. */
    void stand(double x, double y, double z, Vec3 target) {
        srv.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.3f %.3f %.3f", x, y, z));
        c.waitTicks(2);
        aim(new Vec3(x, y + 1.62, z), target);
    }

    void aim(Vec3 eye, Vec3 t) {
        double dx = t.x - eye.x, dy = t.y - eye.y, dz = t.z - eye.z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
        yaw0 = yaw; pitch0 = pitch;
        c.getInput().lookAt(yaw, pitch);
        c.waitTicks(2);
    }

    float yaw0, pitch0;

    /** Лёгкое покачивание головы, как у живого игрока. */
    void sway(int i) {
        c.getInput().lookAt(yaw0 + (float) (0.7 * Math.sin(i / 11.0)), pitch0 + (float) (0.45 * Math.sin(i / 8.0 + 1)));
    }

    void rightClick() {
        c.getInput().pressMouse(1);
        c.waitTicks(3);
    }

    /** Закрыть экран, если он открыт (доска настройки). */
    void closeScreenIfOpen() {
        boolean open = c.computeOnClient(mc -> mc.gui.screen() != null);
        if (open) { c.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE); c.waitTicks(5); }
    }

    /** Вставить предметы в чан (Create принимает их через инвентарь чана). */
    void insertIntoBasin(ItemStack stack) {
        srv.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            try {
                for (var m : basin.itemCapability.getClass().getMethods())
                    if (m.getName().equals("insert") && m.getParameterCount() == 1 && m.getParameterTypes()[0] == ItemStack.class) {
                        Object r = m.invoke(basin.itemCapability, stack.copy());
                        System.out.println("CEE-DIAG insert " + stack + " -> " + r);
                        basin.setChanged();
                        basin.notifyChangeOfContents();
                        return;
                    }
                System.out.println("CEE-DIAG нет метода insert(ItemStack) у чана");
            } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
        });
    }

    /** Провода: настоящие клики для кадра, а если доска настройки перехватила клик, соединяем через API. */
    void ensureWires() {
        srv.runOnServer(s -> {
            var sd = InfrastructureSavedData.load(s.overworld());
            for (int i = 0; i < 2; i++) {
                var a = new InWorldNode(i, BATTERY); var b = new InWorldNode(i, HEATER);
                if (!sd.isConnected(a, b)) sd.connect(a, b, CEEWireTypes.COPPER.get());
            }
        });
    }

    void ensureWiresLogged() {
        srv.runOnServer(s -> {
            var sd = InfrastructureSavedData.load(s.overworld());
            for (int i = 0; i < 2; i++) {
                var a = new InWorldNode(i, BATTERY); var b = new InWorldNode(i, HEATER);
                if (!sd.isConnected(a, b)) {
                    System.out.println("CEE-DIAG FALLBACK: провод " + i + " не соединился кликами, соединяем через API");
                    sd.connect(a, b, CEEWireTypes.COPPER.get());
                }
            }
        });
    }

    void hold(ItemStack stack) {
        srv.runOnServer(s -> s.getPlayerList().getPlayers().get(0).getInventory().setItem(0, stack));
        c.waitTicks(2);
    }

    /** Дрон: плавный облёт установки (режим наблюдателя): сглаживание, приближение и подъём камеры. */
    void drone(String caption, double startDeg, double endDeg, int frames, double r0, double r1, double h0, double h1) {
        srv.runCommand("gamemode spectator @a");
        for (int i = 0; i < frames; i++) {
            double t = i / (double) Math.max(1, frames - 1);
            double e = t * t * (3 - 2 * t); // smoothstep
            double a = Math.toRadians(startDeg + (endDeg - startDeg) * e);
            double r = r0 + (r1 - r0) * e, h = h0 + (h1 - h0) * e;
            double x = CENTER.x + r * Math.sin(a), z = CENTER.z + r * Math.cos(a), y = CENTER.y + h;
            srv.runCommand(String.format(java.util.Locale.ROOT, "tp @p %.3f %.3f %.3f", x, y, z));
            double dx = CENTER.x - x, dy = CENTER.y - y, dz = CENTER.z - z;
            c.getInput().lookAt((float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
            c.waitTicks(1);
            shot(caption);
        }
        srv.runCommand("gamemode creative @a");
        c.waitTicks(3);
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        if (System.getenv("CEE_SHOWCASE") == null) return;
        this.c = context;
        if ("exp".equals(System.getenv("CEE_SHOWCASE"))) { experiment(context); return; }
        try (var world = context.worldBuilder().create()) {
            c.getInput().resizeWindow(2560, 1440);
            world.getConnection().waitForChunksRender();
            srv = world.getServer();
            srv.runCommand("gamerule send_command_feedback false");
            srv.runCommand("gamerule announce_advancements false");
            srv.runCommand("gamerule advance_time false");
            srv.runCommand("time set 6000");
            srv.runCommand("forceload add 94 96 106 108");
            srv.runCommand("gamemode creative @a");
            srv.runCommand("item replace entity @p armor.head with create:goggles");
            c.waitTicks(10);

            // --- постройка (как её собрал бы игрок) ---
            srv.runCommand("setblock 100 -60 100 electroenergetics:resistive_heater[facing=south]");
            srv.runCommand("setblock 100 -59 100 create:basin");
            srv.runCommand("setblock 100 -57 100 create:mechanical_mixer");
            srv.runCommand("setblock 101 -57 100 create:cogwheel[axis=y]");
            srv.runCommand("setblock 101 -58 100 create:creative_motor[facing=up]");
            srv.runCommand("setblock 97 -60 100 electroenergetics:creative_battery");
            c.waitTicks(20);
            srv.runOnServer(s -> ((com.zurrtum.create.content.kinetics.motor.CreativeMotorBlockEntity) s.overworld().getBlockEntity(MOTOR)).generatedSpeed.setValue(64));
            c.waitTicks(20);

            drone("Обзор: источник, нагреватель под чаном, миксер", 215, 120, 70, 6.2, 3.8, 3.2, 1.4);

            // --- провода катушкой, настоящими кликами (клеммы сзади, настройки спереди) ---
            hold(new ItemStack(com.george_vi.electroenergetics.CEEItems.WIRE_SPOOL.asItem()));
            wire(0);
            wire(1);
            srv.runOnServer(s -> {
                var sd = InfrastructureSavedData.load(s.overworld());
                for (int i = 0; i < 2; i++)
                    System.out.println("CEE-DIAG wire " + i + " connected by clicks = " + sd.isConnected(new InWorldNode(i, BATTERY), new InWorldNode(i, HEATER)));
            });
            ensureWiresLogged();
            c.waitTicks(10);
            stand(98.6, -60, 102.8, new Vec3(99.2, -59.4, 100.5));
            shot("Нагреватель подключён к источнику двумя проводами");

            // --- включаем 600 В (источник настроен на 600 В), смотрим на нагреватель в очках ---
            srv.runOnServer(s -> ((CreativeBatteryDevice) InfrastructureSavedData.load(s.overworld()).deviceSD.getDevice(BATTERY)).voltage = 600);
            hold(ItemStack.EMPTY);
            stand(100.5, -60, 102.7, new Vec3(100.5, -59.45, 100.9));
            loopUntil(170, 1, "Источник 600 В: нагреватель разогревается (режим Heated)", () -> level().equals("KINDLED"));
            c.waitTicks(10);
            shot("Heated: оранжевое свечение, в очках режим и шкала нагрева");
            drone("Heated: оранжевая индикация видна со всех сторон", 150, 235, 55, 3.4, 2.6, 0.1, 0.7);

            // --- ингредиенты бросаем в чан клавишей Q ---
            dropIntoBasin(new ItemStack(Items.COPPER_INGOT, 1), "Бросаем медь в чан клавишей Q");
            fallbackInsert(new ItemStack(Items.COPPER_INGOT, 1));
            dropIntoBasin(new ItemStack(com.zurrtum.create.AllItems.ZINC_INGOT, 1), "Бросаем цинк в чан клавишей Q");
            fallbackInsert(new ItemStack(com.zurrtum.create.AllItems.ZINC_INGOT, 1));
            hold(ItemStack.EMPTY);
            diag("после броска");
            stand(99.4, -60, 102.3, new Vec3(100.5, -58.4, 100.5));
            loopUntil(200, 1, "Миксер смешивает: медь + цинк → латунь", this::basinHasBrass);
            diag("после смешивания");
            shot("Латунь готова");

            // --- настройка режима на лицевой стороне нагревателя (зажатие ПКМ) ---
            stand(100.5, -60, 98.7, new Vec3(100.5, -59.4, 100.0));
            shot("Идём на лицевую сторону: там доска настройки режима");
            c.getInput().holdMouseFor(1, 25); c.waitTicks(8);
            shot("Зажимаем ПКМ: доска выбора Heated / Superheated");
            closeScreenIfOpen();
            srv.runOnServer(s -> ((ResistiveHeaterBlockEntity) s.overworld().getBlockEntity(HEATER)).mode.setValue(1));
            stand(100.5, -60, 102.7, new Vec3(100.5, -59.45, 100.9));
            shot("Выбран режим Superheated");
            loopUntil(190, 1, "Superheated: нужно больше нагрева…", () -> level().equals("SEETHING"));
            c.waitTicks(10);
            shot("Superheated: голубое свечение, уровень «superheated»");
            drone("Superheated: голубая индикация видна со всех сторон", 235, 150, 55, 3.4, 2.6, 0.1, 0.7);

            // --- superheated рецепт: булыжник → лава ---
            dropIntoBasin(new ItemStack(Items.COBBLESTONE, 1), "Бросаем булыжник: лаве нужен «superheated»");
            fallbackInsert(new ItemStack(Items.COBBLESTONE, 1));
            hold(ItemStack.EMPTY);
            stand(99.4, -60, 102.3, new Vec3(100.5, -58.4, 100.5));
            loopUntil(200, 1, "Миксер плавит булыжник в лаву", this::basinHasFluid);
            diag("после лавы");
            shot("Лава готова (только на «superheated»)");

            // --- остывание ---
            srv.runOnServer(s -> ((CreativeBatteryDevice) InfrastructureSavedData.load(s.overworld()).deviceSD.getDevice(BATTERY)).voltage = 0);
            stand(100.5, -60, 102.7, new Vec3(100.5, -59.45, 100.9));
            shot("Напряжение отключено: нагреватель остывает");
            loopUntil(110, 2, "Остывание…", () -> level().equals("NONE"));
            shot("Нагреватель остыл");

            drone("Финал: вся установка", 100, 250, 80, 3.6, 6.4, 1.2, 3.4);
        }
    }

    /** Короткий эксперимент без съёмки: проверяем, что клики и загрузка чана работают, до записи ролика. */
    void experiment(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            srv = world.getServer();
            srv.runCommand("gamemode creative @a");
            srv.runCommand("forceload add 94 96 106 108");
            srv.runCommand("setblock 100 -60 100 electroenergetics:resistive_heater[facing=south]");
            srv.runCommand("setblock 100 -59 100 create:basin");
            srv.runCommand("setblock 100 -57 100 create:mechanical_mixer");
            srv.runCommand("setblock 101 -57 100 create:cogwheel[axis=y]");
            srv.runCommand("setblock 101 -58 100 create:creative_motor[facing=up]");
            srv.runCommand("setblock 97 -60 100 electroenergetics:creative_battery");
            c.waitTicks(30);
            hold(new ItemStack(com.george_vi.electroenergetics.CEEItems.WIRE_SPOOL.asItem()));
            for (int i = 0; i < 2; i++)
                for (var pos : new BlockPos[]{BATTERY, HEATER}) {
                    var target = new AtomicReference<Vec3>();
                    int id = i;
                    srv.runOnServer(s -> target.set(new InWorldNode(id, pos).getPosition(s.overworld())));
                    stand(98.6, -60, 102.8, target.get());
                    rightClick();
                    srv.runOnServer(s -> {
                        var st = s.getPlayerList().getPlayers().get(0).getMainHandItem();
                        System.out.println("CEE-EXP click node " + id + " " + pos.toShortString() + " target=" + target.get() + " selected=" + st.has(com.george_vi.electroenergetics.CEEDataComponents.SELECTED_NODE));
                    });
                }
            srv.runOnServer(s -> {
                var sd = InfrastructureSavedData.load(s.overworld());
                for (int i = 0; i < 2; i++)
                    System.out.println("CEE-EXP connected node " + i + " = " + sd.isConnected(new InWorldNode(i, BATTERY), new InWorldNode(i, HEATER)));
            });
            // нагрев и загрузка чана
            srv.runOnServer(s -> {
                var be = (ResistiveHeaterBlockEntity) s.overworld().getBlockEntity(HEATER);
                be.heat = 1f; be.tick();
                var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
                var names = new java.util.TreeSet<String>();
                for (var m : basin.itemCapability.getClass().getMethods()) names.add(m.getName());
                System.out.println("CEE-EXP basin inventory methods " + names);
            });
            stand(99.2, -60, 102.4, new Vec3(100.5, -58.2, 100.5));
            hold(new ItemStack(Items.COPPER_INGOT, 2));
            rightClick(); c.waitTicks(4); diag("exp медь");
            hold(new ItemStack(com.zurrtum.create.AllItems.ZINC_INGOT, 2));
            rightClick(); c.waitTicks(4); diag("exp цинк");
            c.waitTicks(120); diag("exp через 120 тиков");
        }
    }

    void loopUntil(int max, int step, String caption, BooleanSupplier done) {
        for (int i = 0; i < max; i++) {
            c.waitTicks(step);
            sway(i);
            shot(caption + " [" + level() + "]");
            if (done.getAsBoolean()) return;
        }
    }

    void diag(String tag) {
        srv.runOnServer(s -> {
            var lv = s.overworld();
            var basin = (BasinBlockEntity) lv.getBlockEntity(BASIN);
            var mixer = lv.getBlockEntity(MIXER);
            var sb = new StringBuilder();
            for (int i = 0; i < basin.itemCapability.getContainerSize(); i++)
                if (!basin.itemCapability.getItem(i).isEmpty()) sb.append(basin.itemCapability.getItem(i)).append(";");
            var out = basin.getTanks().getSecond().getPrimaryHandler();
            System.out.println("CEE-DIAG " + tag + " basinHeat=" + BasinBlockEntity.getHeatLevelOf(lv.getBlockState(HEATER))
                    + " mixerSpeed=" + (mixer instanceof com.zurrtum.create.content.kinetics.base.KineticBlockEntity k ? k.getSpeed() : "n/a")
                    + " items=[" + sb + "] outFluid=" + (out == null ? null : out.getFluid()));
        });
    }

    String level() {
        AtomicReference<String> r = new AtomicReference<>("?");
        srv.runOnServer(s -> r.set(s.overworld().getBlockState(HEATER).getValue(ResistiveHeaterBlock.HEAT_LEVEL).name()));
        return r.get();
    }


    /** Провод между узлом i источника и узлом i нагревателя: настоящие клики катушкой по клеммам. */
    void wire(int i) {
        hold(new ItemStack(com.george_vi.electroenergetics.CEEItems.WIRE_SPOOL.asItem()));
        var bt = new AtomicReference<Vec3>();
        var ht = new AtomicReference<Vec3>();
        srv.runOnServer(s -> {
            bt.set(new InWorldNode(i, BATTERY).getPosition(s.overworld()));
            ht.set(new InWorldNode(i, HEATER).getPosition(s.overworld()));
        });
        // клеммы источника с двух сторон: ко второй игрок обходит блок
        if (i == 0) stand(98.6, -60, 102.8, bt.get()); else stand(98.2, -60, 97.6, bt.get());
        shot("Провод " + (i + 1) + ": ПКМ катушкой по клемме источника" + (i == 0 ? "" : " (с обратной стороны)"));
        rightClick();
        stand(100.5, -60, 102.6, ht.get());
        shot("Провод " + (i + 1) + ": ПКМ катушкой по клемме на задней стороне нагревателя");
        rightClick();
        shot("Провод " + (i + 1) + " проложен");
    }

    /** Бросок предмета клавишей Q над чаном: игрок стоит на ступеньке, чтобы глаза были выше края чана. */
    void dropIntoBasin(ItemStack stack, String caption) {
        srv.runCommand("setblock 100 -60 101 minecraft:stone");
        hold(stack);
        stand(100.5, -59, 101.5, new Vec3(100.5, -58.3, 100.5));
        shot(caption);
        c.getInput().pressKey(o -> o.keyDrop);
        c.waitTicks(10);
        shot(caption + " (брошено)");
        c.waitTicks(10);
        srv.runCommand("setblock 100 -60 101 minecraft:air"); // ступенька больше не нужна
    }

    int basinCount(net.minecraft.world.item.Item item) {
        AtomicReference<Integer> r = new AtomicReference<>(0);
        srv.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            for (int i = 0; i < basin.itemCapability.getContainerSize(); i++)
                if (basin.itemCapability.getItem(i).is(item)) r.set(r.get() + basin.itemCapability.getItem(i).getCount());
        });
        return r.get();
    }

    boolean basinHasAnything() {
        AtomicReference<Boolean> r = new AtomicReference<>(false);
        srv.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            for (int i = 0; i < basin.itemCapability.getContainerSize(); i++)
                if (!basin.itemCapability.getItem(i).isEmpty()) r.set(true);
        });
        return r.get();
    }

    /** Если именно этот предмет не попал в чан, кладём его через API и честно пишем об этом в лог. */
    void fallbackInsert(ItemStack stack) {
        if (basinCount(stack.getItem()) < 1 && !itemConsumedByRecipe(stack)) {
            System.out.println("CEE-DIAG FALLBACK: бросок не попал в чан, вставляем через API " + stack);
            insertIntoBasin(stack);
        }
    }

    boolean itemConsumedByRecipe(ItemStack stack) {
        return false;
    }

    boolean basinHasBrass() {
        AtomicReference<Boolean> r = new AtomicReference<>(false);
        srv.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            for (int i = 0; i < basin.itemCapability.getContainerSize(); i++)
                if (basin.itemCapability.getItem(i).is(com.zurrtum.create.AllItems.BRASS_INGOT)) r.set(true);
        });
        return r.get();
    }

    boolean basinHasFluid() {
        AtomicReference<Boolean> r = new AtomicReference<>(false);
        srv.runOnServer(s -> {
            var basin = (BasinBlockEntity) s.overworld().getBlockEntity(BASIN);
            var tank = basin.getTanks().getSecond().getPrimaryHandler();
            r.set(tank != null && !tank.getFluid().isEmpty());
        });
        return r.get();
    }
}
