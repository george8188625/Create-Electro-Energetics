package com.george_vi.electroenergetics.ponder;

import com.george_vi.electroenergetics.CEEItems;
import com.george_vi.electroenergetics.content.bulb.BulbBlock;
import com.george_vi.electroenergetics.content.bulb.BulbBlockEntity;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.client.ponder.api.PonderPalette;
import com.zurrtum.create.client.ponder.api.element.ElementLink;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import com.zurrtum.create.catnip.math.Pointing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Пошаговые «практические» гайды: что поставить, чем соединить, как проверить.
 * Теория (электроны, законы Кирхгофа) осталась в сценах «basics» и других, здесь только «как пользоваться».
 */
public class GettingStartedScenes {

    /** Шаг 1: первая рабочая цепь «батарея → лампа» с пошаговыми подсказками. */
    public static void firstCircuit(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        WireConnectionInstructions connections = new WireConnectionInstructions(builder);
        scene.title("first_circuit", "Your first circuit: battery and lamp");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos battery = util.grid().at(1, 1, 2);
        BlockPos bulb = util.grid().at(3, 1, 2);
        scene.world().modifyBlock(bulb, bs -> bs.setValue(BulbBlock.LIGHT, 0), false);

        scene.world().showSection(util.select().position(battery), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(80)
                .text("Step 1. Place a Creative Battery. It is a ready-made 300V source. In survival you will build a generator instead.")
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(90);

        scene.world().showSection(util.select().position(bulb), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(80)
                .text("Step 2. Place a Bulb nearby. Every device has two terminals, and current has to travel through both.")
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(90)
                .text("Step 3. Take a Wire Spool. Right-click one terminal of the battery, then one terminal of the bulb.")
                .colored(PonderPalette.BLUE)
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(20);
        scene.overlay().showControls(util.vector().centerOf(battery), Pointing.DOWN, 25)
                .withItem(CEEItems.WIRE_SPOOL.asStack()).rightClick();
        scene.idle(35);
        scene.overlay().showControls(util.vector().centerOf(bulb), Pointing.DOWN, 25)
                .withItem(CEEItems.WIRE_SPOOL.asStack()).rightClick();
        scene.idle(35);
        ElementLink<WirePonderElement> wire1 = connections.createConnection(new InWorldNode(0, battery), new InWorldNode(0, bulb));
        scene.idle(60);

        scene.overlay().showText(90)
                .text("Step 4. One wire is not enough: the current must come back. Connect the second pair of terminals as well.")
                .colored(PonderPalette.RED)
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(20);
        scene.overlay().showControls(util.vector().centerOf(battery), Pointing.DOWN, 25)
                .withItem(CEEItems.WIRE_SPOOL.asStack()).rightClick();
        scene.idle(35);
        scene.overlay().showControls(util.vector().centerOf(bulb), Pointing.DOWN, 25)
                .withItem(CEEItems.WIRE_SPOOL.asStack()).rightClick();
        scene.idle(35);
        ElementLink<WirePonderElement> wire2 = connections.createConnection(new InWorldNode(1, battery), new InWorldNode(1, bulb));
        scene.idle(10);
        scene.world().modifyBlock(bulb, bs -> bs.setValue(BulbBlock.LIGHT, 15), false);
        scene.world().modifyBlockEntity(bulb, BulbBlockEntity.class, be -> be.setLight(1));
        connections.createCurrentVisualization(new InWorldNode(0, battery), new InWorldNode(0, bulb), 1, 1, true);
        connections.createCurrentVisualization(new InWorldNode(1, battery), new InWorldNode(1, bulb), 1, 1, true);
        scene.idle(40);

        scene.overlay().showText(90)
                .text("Done: the loop is closed and the bulb lights up. Next, check the Wires guide and the Troubleshooting guide.")
                .colored(PonderPalette.GREEN)
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(100);
    }

    /** Шаг 2: как работать с проводами — соединить, снять, покрасить, пределы. */
    public static void wireTools(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        WireConnectionInstructions connections = new WireConnectionInstructions(builder);
        scene.title("wire_tools", "Working with wires");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos battery = util.grid().at(1, 1, 2);
        BlockPos bulb = util.grid().at(3, 1, 2);
        scene.world().modifyBlock(bulb, bs -> bs.setValue(BulbBlock.LIGHT, 0), false);
        scene.world().showSection(util.select().position(battery), Direction.DOWN);
        scene.world().showSection(util.select().position(bulb), Direction.DOWN);
        scene.idle(20);

        scene.overlay().showText(80)
                .text("Connect: right-click a terminal with a Wire Spool, then right-click the second terminal.")
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(20);
        scene.overlay().showControls(util.vector().centerOf(battery), Pointing.DOWN, 25).withItem(CEEItems.WIRE_SPOOL.asStack()).rightClick();
        scene.idle(35);
        scene.overlay().showControls(util.vector().centerOf(bulb), Pointing.DOWN, 25).withItem(CEEItems.WIRE_SPOOL.asStack()).rightClick();
        scene.idle(35);
        ElementLink<WirePonderElement> wire = connections.createConnection(new InWorldNode(0, battery), new InWorldNode(0, bulb));
        scene.idle(40);

        scene.overlay().showText(90)
                .text("Changed your mind? Sneak and right-click with the spool to cancel a connection you have just started.")
                .colored(PonderPalette.BLUE)
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(100);

        scene.overlay().showText(90)
                .text("Remove: right-click both ends of an existing wire with an Empty Spool.")
                .colored(PonderPalette.RED)
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(20);
        scene.overlay().showControls(util.vector().centerOf(battery), Pointing.DOWN, 25).withItem(CEEItems.EMPTY_SPOOL.asStack()).rightClick();
        scene.idle(35);
        scene.overlay().showControls(util.vector().centerOf(bulb), Pointing.DOWN, 25).withItem(CEEItems.EMPTY_SPOOL.asStack()).rightClick();
        scene.idle(35);
        connections.removeConnection(wire);
        scene.idle(40);

        scene.overlay().showText(100)
                .text("Every spool type has its own maximum voltage and length. A wire that carries too much will heat up, so match the spool to your circuit.")
                .colored(PonderPalette.WHITE)
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(110);

        scene.overlay().showText(80)
                .text("Insulated wires can be dyed: hold a dye in your off-hand while connecting.")
                .colored(PonderPalette.GREEN)
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(90);
    }

    /** Шаг 3: чек-лист «лампа не горит». */
    public static void troubleshooting(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        WireConnectionInstructions connections = new WireConnectionInstructions(builder);
        scene.title("troubleshooting", "Why is my circuit not working?");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos battery = util.grid().at(1, 1, 2);
        BlockPos bulb = util.grid().at(3, 1, 2);
        scene.world().modifyBlock(bulb, bs -> bs.setValue(BulbBlock.LIGHT, 0), false);
        scene.world().showSection(util.select().position(battery), Direction.DOWN);
        scene.world().showSection(util.select().position(bulb), Direction.DOWN);
        scene.idle(20);

        scene.overlay().showText(80)
                .text("Check 1. Is there a source at all? A circuit with no battery or generator will never light anything.")
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(90);

        connections.createConnection(new InWorldNode(0, battery), new InWorldNode(0, bulb));
        scene.idle(20);
        scene.overlay().showText(90)
                .text("Check 2. Does every device have two wires? A single wire leaves the loop open, so no current flows.")
                .colored(PonderPalette.RED)
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(100);

        connections.createConnection(new InWorldNode(1, battery), new InWorldNode(1, bulb));
        scene.world().modifyBlock(bulb, bs -> bs.setValue(BulbBlock.LIGHT, 15), false);
        scene.world().modifyBlockEntity(bulb, BulbBlockEntity.class, be -> be.setLight(1));
        scene.idle(30);

        scene.overlay().showText(100)
                .text("Check 3. Never connect a source straight to itself without a load. That is a short circuit and it overheats the wire.")
                .colored(PonderPalette.RED)
                .pointAt(Vec3.atBottomCenterOf(battery))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(110);

        scene.overlay().showText(90)
                .text("Still unsure? Put a Voltmeter across the load and an Ammeter in series with it, and read the numbers.")
                .colored(PonderPalette.BLUE)
                .pointAt(Vec3.atBottomCenterOf(bulb))
                .attachKeyFrame()
                .placeNearTarget();
        scene.idle(100);
    }
}
