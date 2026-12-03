package com.george_vi.electroenergetics.simulation.simulator;

import com.george_vi.electroenergetics.CEESimulatedDeviceFeatureTypes;
import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.george_vi.electroenergetics.devices.device.SimulatedDevice;
import com.george_vi.electroenergetics.events.AddToElectricGraphEvent;
import com.george_vi.electroenergetics.events.FinishElectricSimulationEvent;
import com.george_vi.electroenergetics.foundation.device.TickingElectricalDevice;
import com.george_vi.electroenergetics.foundation.nodes.DirectionalNodeConnection;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.george_vi.electroenergetics.simulation.*;
import com.george_vi.electroenergetics.simulation.electrical_properties.ElectricalProperties;
import com.george_vi.electroenergetics.simulation.electrical_properties.MicroTickingElectricalProperties;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import com.george_vi.electroenergetics.simulation.util.DataPacker;
import com.george_vi.electroenergetics.simulation.util.SimulatorProfiler;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectDoublePair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import com.george_vi.electroenergetics.events.GameEvents;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SimulationTicker {

    public static SimulatorProfiler profiler = new SimulatorProfiler();
    public static Map<Level, SimulationStats> allStats = new Object2ObjectArrayMap<>();

    public final ServerLevel level;
    public final InfrastructureSavedData sd;

    public SimulationResults lastResults;
    private CircuitBuilder circuitBuilder;
    private SimulationStats stats;
    public List<SimulatorProfiler.ResultEntry> lastProfilerResults;
    public SimulationStats lastStats;

    public int microTicks = 1;

    public Future<SimulationResults> future = null;

    public SimulationTicker(ServerLevel level, InfrastructureSavedData sd) {
        this.level = level;
        this.sd = sd;
    }

    private static ExecutorService electricalExecutorService;

    public static void runServer() {
        electricalExecutorService = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setName("CEE-Electrical-Simulator");
            t.setDaemon(true);
            return t;
        });
    }

    public static void stopServer() {
        electricalExecutorService.shutdownNow();
    }

    public void tick() {
        if (level.tickRateManager().isFrozen())
            return;
        microTicks = CEEConfigs.server().simulationConfig.microTicks.get();

        profiler.push(level.dimension().identifier().toString());
        // Setup
        profiler.push("setupNodes");

        Set<InWorldNode> inWorldNodes = sd.getNodes();
        DevicesSavedData deviceSD = DevicesSavedData.load(level);
        Collection<SimulatedDevice> devices = deviceSD.getDevices(CEESimulatedDeviceFeatureTypes.TICKING_ELECTRICAL.get());

        if (inWorldNodes.isEmpty() && devices.isEmpty()) {
            profiler.pop();
            profiler.pop();
            return;
        }

        circuitBuilder = sd.wireSimulationState.createCircuitBuilder();

        profiler.popPush("preTick");

        // PreTick
        BridgeCollector bridgeCollector = new BridgeCollector(circuitBuilder, sd, microTicks);
        for (SimulatedDevice device : devices)
            ((TickingElectricalDevice)device).preTick(bridgeCollector);

        if (inWorldNodes.isEmpty()) {
            profiler.pop();
            profiler.pop();
            return;
        }

        profiler.popPush("addToGraphEvent");

        GameEvents.addToElectricGraph(new AddToElectricGraphEvent(circuitBuilder, level, sd));

        profiler.pop();
        profiler.pop();

        long thrStart = System.nanoTime();

        // This is done to reduce performance overhead from creating connections on the main thread.
        // Some systems can define which connections to add, which will later be connected.
        // This moves wire creation away from the main thread and into the electrical thread.
        List<ObjectDoublePair<DirectionalNodeConnection>> wiresToJoin = new ArrayList<>(sd.wireSimulationState.getLazyConnections());

        stats = new SimulationStats();
        future = electricalExecutorService.submit(() -> {
            circuitBuilder.connectAll(wiresToJoin);
            List<List<SimulationNode>> networks = circuitBuilder.dfsAndGround();
            stats.totalNodes = circuitBuilder.allNodes().size();
            stats.totalSeparatedNodes = new int[networks.size()];
            stats.totalOptimizedNodes = new int[networks.size()];
            stats.totalDevices = devices.size();
            // Solve
            double[] allVoltages = new double[circuitBuilder.allNodes().size() * microTicks];
            Map<BlockPos, Object2DoubleMap<DirectionalNodeConnection>> sourceAmps = new HashMap<>();

            List<Network> allNetworks = new ArrayList<>(networks.size());
            int l = 0;
            for (List<SimulationNode> networkNodes : networks) {
                if (networkNodes.size() == 1)
                    continue;
                if (networkNodes.size() == 2) {
                    Iterator<SimulationNode> iterator = networkNodes.iterator();
                    SimulationNode node1 = iterator.next();
                    SimulationNode node2 = iterator.next();
                    ElectricalProperties properties = node1.adjacency.get(node2.ordinal);
                    if (properties.isSimpleResistor())
                        continue;
                }

                boolean foundSource = false;
                NodeLoop:
                for (SimulationNode node : networkNodes) {
                    for (ElectricalProperties properties : node.adjacency.values()) {
                        if (!properties.isSimpleResistor()) {
                            foundSource = true;
                            break NodeLoop;
                        }
                    }
                }

                if (!foundSource)
                    continue;

                Network network = new Network(networkNodes, circuitBuilder, sd);

                if (CEEConfigs.server().simulationConfig.optimizeGraph.get())
                    network.optimize();
                stats.totalSeparatedNodes[l] = networkNodes.size();
                stats.totalOptimizedNodes[l] = network.allNodes.size();
                l++;
                network.mapToSimNodes();
                allNetworks.add(network);
                stats.totalMicroTickers += network.simulationMicroTicked.size();
            }
            long solveStart = System.nanoTime();

            for (int i = 0; i < microTicks; i++) {
                for (Network network : allNetworks) {
                    for (Long2ObjectMap.Entry<ElectricalProperties> entry : network.originalMicroTicked.long2ObjectEntrySet()) {
                        int first = DataPacker.unpackFirstI(entry.getLongKey());
                        int second = DataPacker.unpackSecondI(entry.getLongKey());
                        if (entry.getValue() instanceof MicroTickingElectricalProperties properties) {
                            properties.tick(allVoltages, i, microTicks, first, second);
                        }
                    }
                }
                for (Network network : allNetworks) {
                    network.runSolver(allVoltages, i, microTicks);
                }
                for (Network network : allNetworks) {
                    for (Long2ObjectMap.Entry<ElectricalProperties> entry : network.originalMicroTicked.long2ObjectEntrySet()) {
                        int first = DataPacker.unpackFirstI(entry.getLongKey());
                        int second = DataPacker.unpackSecondI(entry.getLongKey());
                        if (entry.getValue() instanceof MicroTickingElectricalProperties properties) {
                            properties.afterTick(allVoltages, first, second, i, microTicks);
                        }
                    }
                }
            }

            profiler.addThreadedNanos(System.nanoTime() - thrStart);
            profiler.addSolverNanos(System.nanoTime() - solveStart);
            return new SimulationResults(allVoltages, microTicks, circuitBuilder, sd);
        });
    }

    public void endTick() {
        SimulationResults simulationResults = null;

        if (future != null) {
            try {
                simulationResults = future.get();
            } catch (InterruptedException | ExecutionException e) {
                InfrastructureSavedData.LOGGER.warn("Error while waiting for the electrical simulation to finish!", e);
                return;
            }
        }

        if (simulationResults == null)
            return;

        profiler.push(level.dimension().identifier().toString());

        profiler.push("postTick");
        DevicesSavedData deviceSD = DevicesSavedData.load(level);
        Collection<SimulatedDevice> devices = deviceSD.getDevices(CEESimulatedDeviceFeatureTypes.TICKING_ELECTRICAL.get());

        for (SimulatedDevice device : devices)
            ((TickingElectricalDevice)device).postTick(simulationResults);

        profiler.popPush("finish");
        
        sd.wireLifetimeModule.finishSimulation(simulationResults);

        GameEvents.finishElectricSimulation(new FinishElectricSimulationEvent(simulationResults, level, sd));

        if (!circuitBuilder.allNodes().isEmpty())
            sd.setDirty();

        profiler.push("syncVoltages");
        VoltageSync.finishSimulation(sd, level, simulationResults);
        lastResults = simulationResults;
        lastStats = stats;
        lastProfilerResults = profiler.getResults();

        profiler.pop();
        profiler.pop();
        profiler.pop();

        SimulationTicker.allStats.put(level, stats);
        deviceSD.setDirty();
    }
}
