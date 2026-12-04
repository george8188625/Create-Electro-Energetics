package com.george_vi.electroenergetics.ponder;

import com.george_vi.electroenergetics.CEEBlocks;
import com.george_vi.electroenergetics.CEEFluids;
import com.george_vi.electroenergetics.CEEItems;
import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.zurrtum.create.client.infrastructure.ponder.AllCreatePonderTags;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.PonderTagRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.SharedTextRegistrationHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

public class CEEPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return CreateElectroEnergetics.ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {

        // Практическая цепочка «с нуля до рабочей схемы»: идёт первой у предметов, с которых начинают
        helper.forComponents(CEEBlocks.CREATIVE_BATTERY.getId(), CEEBlocks.BULB.getId(),
                        CEEItems.WIRE_SPOOL.getId(), CEEItems.EMPTY_SPOOL.getId(), CEEItems.COPPER_WIRE_SPOOL.getId(),
                        CEEBlocks.CONNECTOR.getId(), CEEBlocks.VOLTMETER.getId(), CEEBlocks.AMMETER.getId())
                .addStoryBoard("first_circuit", GettingStartedScenes::firstCircuit)
                .addStoryBoard("wire_tools", GettingStartedScenes::wireTools)
                .addStoryBoard("troubleshooting", GettingStartedScenes::troubleshooting);

        helper.forComponents(CEEBlocks.CONNECTOR.getId(), CEEBlocks.DOUBLE_CONNECTOR.getId(), CEEBlocks.TRIPLE_CONNECTOR.getId(), CEEBlocks.QUAD_CONNECTOR.getId(),
                        CEEItems.WIRE_SPOOL.getId(), CEEItems.COPPER_WIRE_SPOOL.getId(), CEEItems.IRON_WIRE_SPOOL.getId(), CEEItems.IRON_BUS_SPOOL.getId(),
                        CEEItems.CREATIVE_WIRE_SPOOL.getId(), CEEItems.HEAVILY_INSULATED_WIRE_SPOOL.getId())
                .addStoryBoard("basics", ElectricityBasicsScenes::theBasics)
                .addStoryBoard("voltage_introduction", ElectricityBasicsScenes::voltageIntroduction)
                .addStoryBoard("connectors", ConnectorScenes::connectors)
                .addStoryBoard("connectors_chunks", ConnectorScenes::chunks)
                .addStoryBoard("wire_attachments", ConnectorScenes::wireAttachments);

        helper.forComponents(CEEBlocks.ACCUMULATOR.getId())
                .addStoryBoard("accumulator", AccumulatorScenes::accumulator)
                .addStoryBoard("accumulators_series", AccumulatorScenes::accumulatorsSeries);

        helper.forComponents(CEEBlocks.AMMETER.getId())
                .addStoryBoard("basics", ElectricityBasicsScenes::theBasics)
                .addStoryBoard("gauges", ElectricityBasicsScenes::gauges);

        helper.forComponents(CEEBlocks.BULB.getId())
                .addStoryBoard("basics", ElectricityBasicsScenes::theBasics)
                .addStoryBoard("bulb_mob_spawning", ConnectorScenes::bulbMobSpawning);

        helper.forComponents(CEEBlocks.TRANSFORMER.getId())
                .addStoryBoard("transformer_core", TransformerScenes::turns)
                .addStoryBoard("transformer", TransformerScenes::transformer)
                .addStoryBoard("transformer_losses", TransformerScenes::losses);

        helper.forComponents(CEEBlocks.CURRENT_TRANSFORMER.getId())
                .addStoryBoard("current_transformer", TransformerScenes::currentTransformer);

        helper.forComponents(CEEBlocks.TRANSFORMER_CORE.getId())
                .addStoryBoard("transformer_core", TransformerScenes::turns)
                .addStoryBoard("transformer_core_multiblock", TransformerScenes::transformerCore);

        helper.forComponents(CreateElectroEnergetics.rl("transformer_oil_bucket"))
                .addStoryBoard("transformer_core_multiblock", TransformerScenes::transformerCore);

        helper.forComponents(CEEBlocks.PANTOGRAPH.getId(), CEEBlocks.CATENARY_HOLDER.getId())
                .addStoryBoard("railway_electrification", RailwayElectrificationScenes::setup)
                .addStoryBoard("electric_train_sounds", RailwayElectrificationScenes::sounds);

        helper.forComponents(CEEBlocks.RAIL_CONTACT_SHOE.getId())
                .addStoryBoard("third_rail", RailwayElectrificationScenes::thirdRail);

        helper.forComponents(CEEBlocks.DIODE.getId())
                .addStoryBoard("diode", ElectricityBasicsScenes::diode);

        helper.forComponents(CEEBlocks.VOLTMETER.getId())
                .addStoryBoard("voltage_introduction", ElectricityBasicsScenes::voltageIntroduction)
                .addStoryBoard("gauges", ElectricityBasicsScenes::gauges);

        helper.forComponents(CEEBlocks.HV_SWITCH.getId())
                .addStoryBoard("hv_switch", SwitchScenes::hvSwitch);

        helper.forComponents(CEEBlocks.SF6_BREAKER.getId())
                .addStoryBoard("sf6_breaker_introduction", SwitchScenes::sf6Breaker);

        helper.forComponents(CEEBlocks.ALTERNATOR_ROTOR.getId(), CEEBlocks.STATOR.getId())
                .addStoryBoard("alternator", GeneratorScenes::alternator);

        helper.forComponents(CEEBlocks.RELAY.getId())
                .addStoryBoard("relay", SwitchScenes::relay);

        helper.forComponents(CEEBlocks.CUT_OFF_SWITCH.getId(), CEEBlocks.DOUBLE_SWITCH.getId(), CEEBlocks.MOMENTARY_SWITCH.getId())
                .addStoryBoard("switch", SwitchScenes::cutOffSwitch);

        helper.forComponents(CEEBlocks.VOLTAGE_REGULATOR.getId())
                .addStoryBoard("voltage_regulator", GeneratorScenes::voltageRegulator);

        helper.forComponents(CEEBlocks.ALTERNATOR_BRUSHES.getId())
                .addStoryBoard("alternator", GeneratorScenes::alternator)
                .addStoryBoard("electric_train_sounds", RailwayElectrificationScenes::sounds);

        helper.forComponents(CEEBlocks.RESISTOR.getId())
                .addStoryBoard("resistance", ElectricityBasicsScenes::resistance);

        helper.forComponents(CEEBlocks.GROUND_ROD.getId())
                .addStoryBoard("grounding", ElectricityBasicsScenes::grounding);

        helper.forComponents(CEEBlocks.ENERGY_METER.getId())
                .addStoryBoard("energy_meter", InfrastructureScenes::energy_meter);
    }

    @Override
    public void registerSharedText(SharedTextRegistrationHelper helper) {
        helper.registerSharedText("voltage0", "0V");
        helper.registerSharedText("voltage12", "12V");
        helper.registerSharedText("voltage24", "24V");
        helper.registerSharedText("voltage240", "240V");
        helper.registerSharedText("voltage300", "300V");
        helper.registerSharedText("voltage600", "600V");
        helper.registerSharedText("voltage1500", "1500V");
        helper.registerSharedText("ratio1over2", "1 / 2");
        helper.registerSharedText("ratio1over3", "1 / 3");
        helper.registerSharedText("ratio3over1", "3 / 1");
        helper.registerSharedText("turns10", "10 turns");
        helper.registerSharedText("turns50", "50 turns");
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<Identifier> helper) {
        // Навигация по задачам: «с чего начать», «источники», «передача», «защита», «измерения»
        helper.registerTag(CreateElectroEnergetics.rl("getting_started")).addToIndex()
                .item(CEEItems.WIRE_SPOOL, true, false).title("Getting Started").description("Start here: build your first circuit step by step").register();
        helper.registerTag(CreateElectroEnergetics.rl("power_sources")).addToIndex()
                .item(CEEBlocks.ALTERNATOR_ROTOR, true, false).title("Power Sources").description("Batteries, accumulators and generators").register();
        helper.registerTag(CreateElectroEnergetics.rl("transmission")).addToIndex()
                .item(CEEBlocks.TRANSFORMER, true, false).title("Transmission").description("Wires, connectors and transformers").register();
        helper.registerTag(CreateElectroEnergetics.rl("protection_switching")).addToIndex()
                .item(CEEBlocks.FUSE, true, false).title("Protection and Switching").description("Fuses, switches and grounding").register();
        helper.registerTag(CreateElectroEnergetics.rl("measuring")).addToIndex()
                .item(CEEBlocks.VOLTMETER, true, false).title("Measuring").description("Voltmeters, ammeters and energy meters").register();

        helper.addToTag(CreateElectroEnergetics.rl("getting_started"))
                .add(CEEItems.WIRE_SPOOL.getId()).add(CEEItems.EMPTY_SPOOL.getId()).add(CEEBlocks.CREATIVE_BATTERY.getId())
                .add(CEEBlocks.BULB.getId()).add(CEEBlocks.CONNECTOR.getId()).add(CEEBlocks.VOLTMETER.getId()).add(CEEBlocks.AMMETER.getId());
        helper.addToTag(CreateElectroEnergetics.rl("power_sources"))
                .add(CEEBlocks.CREATIVE_BATTERY.getId()).add(CEEBlocks.ACCUMULATOR.getId()).add(CEEBlocks.ALTERNATOR_ROTOR.getId())
                .add(CEEBlocks.STATOR.getId()).add(CEEBlocks.ALTERNATOR_BRUSHES.getId()).add(CEEBlocks.ELECTRIC_MOTORS[DyeColor.RED.ordinal()].getId());
        helper.addToTag(CreateElectroEnergetics.rl("transmission"))
                .add(CEEBlocks.CONNECTOR.getId()).add(CEEBlocks.DOUBLE_CONNECTOR.getId()).add(CEEBlocks.TRIPLE_CONNECTOR.getId()).add(CEEBlocks.QUAD_CONNECTOR.getId())
                .add(CEEBlocks.TRANSFORMER.getId()).add(CEEBlocks.TRANSFORMER_CORE.getId()).add(CEEBlocks.CURRENT_TRANSFORMER.getId())
                .add(CEEBlocks.VOLTAGE_REGULATOR.getId()).add(CEEBlocks.PANTOGRAPH.getId()).add(CEEBlocks.CATENARY_HOLDER.getId());
        helper.addToTag(CreateElectroEnergetics.rl("protection_switching"))
                .add(CEEBlocks.FUSE.getId()).add(CEEBlocks.CUT_OFF_SWITCH.getId()).add(CEEBlocks.DOUBLE_SWITCH.getId())
                .add(CEEBlocks.HV_SWITCH.getId()).add(CEEBlocks.SF6_BREAKER.getId()).add(CEEBlocks.GROUND_ROD.getId()).add(CEEBlocks.DIODE.getId());
        helper.addToTag(CreateElectroEnergetics.rl("measuring"))
                .add(CEEBlocks.VOLTMETER.getId()).add(CEEBlocks.AMMETER.getId())
                .add(CEEBlocks.ENERGY_METER.getId()).add(CEEBlocks.TRI_POLAR_ENERGY_METER.getId());

        helper.registerTag(CreateElectroEnergetics.rl("electrical"))
                .addToIndex()
                .item(CEEBlocks.CONNECTOR, true, false)
                .title("Electrical Components")
                .description("Components that use electricity")
                .register();

        helper.registerTag(CreateElectroEnergetics.rl("electricity_basics"))
                .addToIndex()
                .item(CEEBlocks.DIODE, true, false)
                .title("Electricity Basics")
                .description("How electricity works")
                .register();

        helper.registerTag(CreateElectroEnergetics.rl("electric_train_sound_changing"))
                .addToIndex()
                .item(CEEBlocks.ALTERNATOR_BRUSHES, true, false)
                .title("Electric Train Sound Changers")
                .description("These blocks change electric train sounds.")
                .register();

        helper.addToTag(CreateElectroEnergetics.rl("electrical"))
                .add(CEEBlocks.CONNECTOR.getId())
                .add(CEEBlocks.DOUBLE_CONNECTOR.getId())
                .add(CEEBlocks.TRIPLE_CONNECTOR.getId())
                .add(CEEBlocks.QUAD_CONNECTOR.getId())
                .add(CEEItems.WIRE_SPOOL.getId())
                .add(CEEItems.HEAVILY_INSULATED_WIRE_SPOOL.getId())
                .add(CEEItems.COPPER_WIRE_SPOOL.getId())
                .add(CEEItems.IRON_WIRE_SPOOL.getId())
                .add(CEEItems.IRON_BUS_SPOOL.getId())
                .add(CEEItems.CREATIVE_WIRE_SPOOL.getId())
                .add(CEEBlocks.TRANSFORMER_CORE.getId())
                .add(CEEBlocks.TRANSFORMER.getId())
                .add(CEEBlocks.VOLTAGE_REGULATOR.getId())
                .add(CEEBlocks.ELECTRIC_MOTORS[DyeColor.RED.ordinal()].getId())
                .add(CEEBlocks.ALTERNATOR_ROTOR.getId())
                .add(CEEBlocks.ALTERNATOR_BRUSHES.getId())
                .add(CEEBlocks.FUSE.getId())
                .add(CEEBlocks.VOLTMETER.getId())
                .add(CEEBlocks.AMMETER.getId())
                .add(CEEBlocks.ENERGY_METER.getId())
                .add(CEEBlocks.TRI_POLAR_ENERGY_METER.getId())
                .add(CEEBlocks.BULB.getId())
                .add(CEEBlocks.CUT_OFF_SWITCH.getId())
                .add(CEEBlocks.HV_SWITCH.getId())
                .add(CEEBlocks.DOUBLE_SWITCH.getId())
                .add(CEEBlocks.PANTOGRAPH.getId())
                .add(CEEBlocks.CATENARY_HOLDER.getId())
                .add(CEEBlocks.DIODE.getId())
                .add(CEEBlocks.RESISTOR.getId())
                .add(CEEBlocks.GROUND_ROD.getId())
                ;

        helper.addToTag(CreateElectroEnergetics.rl("electricity_basics"))
                .add(CEEBlocks.BULB.getId())
                .add(CEEBlocks.VOLTMETER.getId())
                .add(CEEBlocks.AMMETER.getId())
                .add(CEEBlocks.DIODE.getId())
                .add(CEEBlocks.RESISTOR.getId())
                .add(CEEBlocks.CAPACITOR.getId())
                .add(CEEBlocks.RESISTOR.getId())
                .add(CEEBlocks.TRANSFORMER_CORE.getId())
                .add(CEEBlocks.GROUND_ROD.getId())
                ;

        helper.addToTag(CreateElectroEnergetics.rl("electric_train_sound_changing"))
                .add(CEEBlocks.ALTERNATOR_BRUSHES.getId())
                .add(CEEBlocks.MAGNET_BLOCK.getId())
                ;

        helper.addToTag(AllCreatePonderTags.TRAIN_RELATED)
                .add(CEEBlocks.PANTOGRAPH.getId())
                .add(CEEBlocks.CATENARY_HOLDER.getId())
                ;

        helper.addToTag(AllCreatePonderTags.DISPLAY_SOURCES)
                .add(CEEBlocks.AMMETER.getId())
                .add(CEEBlocks.VOLTMETER.getId())
                .add(CEEBlocks.ENERGY_METER.getId())
                ;
    }
}
