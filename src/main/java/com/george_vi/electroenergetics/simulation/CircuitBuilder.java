package com.george_vi.electroenergetics.simulation;

import com.george_vi.electroenergetics.foundation.nodes.*;
import com.george_vi.electroenergetics.simulation.electrical_properties.CoupledProperties;
import com.george_vi.electroenergetics.simulation.electrical_properties.ElectricalProperties;
import com.george_vi.electroenergetics.simulation.electrical_properties.MicroTickingElectricalProperties;
import com.george_vi.electroenergetics.simulation.electrical_properties.ResistorProperties;
import com.george_vi.electroenergetics.simulation.simulator.Network;
import com.george_vi.electroenergetics.simulation.util.DataPacker;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectDoublePair;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.*;

public class CircuitBuilder {
    List<SimulationNode> allIndexedNodes;
    Object2IntMap<Node> nodeIndexes;
    Int2IntMap defaultZeroPotentials;  // K -> node id, V -> priority
    int id = 0;

    public CircuitBuilder(Set<InWorldNode> nodes) {
        allIndexedNodes = new ArrayList<>(nodes.size() * 2);
        nodeIndexes = new Object2IntOpenHashMap<>(nodes.size() * 2);
        nodeIndexes.defaultReturnValue(-1);
        defaultZeroPotentials = new Int2IntOpenHashMap();
        for (Node node : nodes) {
            SimulationNode indexedNode = new SimulationNode(node, id);
            allIndexedNodes.add(indexedNode);
            nodeIndexes.put(node, id);
            id++;
        }
    }

    public CircuitBuilder(int id, List<SimulationNode> allLazyIndexedNodes, Object2IntOpenHashMap<Node> lazyIndexedNodeIndexes) {
        allIndexedNodes = new ArrayList<>(allLazyIndexedNodes);
        nodeIndexes = lazyIndexedNodeIndexes.clone();
        nodeIndexes.defaultReturnValue(-1);
        defaultZeroPotentials = new Int2IntOpenHashMap();

        this.id = id;
    }

    public ElectricalProperties getConnectionProperties(int n1, int n2) {
        checkOutOfBounds(n1);
        checkOutOfBounds(n2);

        SimulationNode indexedNode1 = allIndexedNodes.get(n1);
        return indexedNode1.adjacency.get(n2);
    }

    public ElectricalProperties getConnectionProperties(SimulationNode n1, SimulationNode n2) {
        return n1.adjacency.get(n2.ordinal);
    }

    public ElectricalProperties getConnectionProperties(Node n1, Node n2) {
        int nodeId1 = nodeIndexes.getIntOr(n1, 0);
        int nodeId2 = nodeIndexes.getIntOr(n2, 0);
        if (nodeId1 == -1 || nodeId2 == -1)
            return ResistorProperties.ZERO_CONDUCTANCE;
        return getConnectionProperties(nodeId1, nodeId2);
    }

    public void connect(int n1, int n2, ElectricalProperties properties) {
        checkOutOfBounds(n1);
        checkOutOfBounds(n2);
        if (n1 == n2) {
            if (FMLEnvironment.production)
                return;
            else
                throw new IllegalArgumentException("Tried to create an electrical connection between a single node: " + allIndexedNodes.get(n1).node);
        }
        if (Double.isNaN(properties.resistance()) || Double.isNaN(properties.voltageSource()) || Double.isNaN(properties.currentSource()))
            return;

        SimulationNode indexedNode1 = allIndexedNodes.get(n1);
        SimulationNode indexedNode2 = allIndexedNodes.get(n2);

        if (properties instanceof CoupledProperties cp && cp.isPrimary()) { // Mark the node so it's solved in the same circuit as the coupled nodes
            SimulationNode in1 = getNode(cp.coupledNodes().node1());
            if (in1 != null) {
                indexedNode1.invisibleAdjacency.add(in1.ordinal);
                in1.invisibleAdjacency.add(indexedNode1.ordinal);
            }
        }

        indexedNode1.adjacency.put(n2, properties);
        indexedNode2.adjacency.put(n1, properties.invert());
    }

    public void connect(SimulationNode n1, SimulationNode n2, ElectricalProperties properties) {
        if (Double.isNaN(properties.resistance()) || Double.isNaN(properties.voltageSource()) || Double.isNaN(properties.currentSource()))
            return;

        if (properties instanceof CoupledProperties cp && cp.isPrimary()) { // Mark the node so it's solved in the same circuit as the coupled nodes
            SimulationNode n = getNode(cp.coupledNodes().node1());
            if (n != null)
                n1.invisibleAdjacency.add(n.ordinal);
        }

        n1.adjacency.put(n2.ordinal, properties);
        n2.adjacency.put(n1.ordinal, properties.invert());
    }

    public void connect(Node n1, Node n2, ElectricalProperties properties) {
        int i1 = nodeIndexes.getIntOr(n1, 0);
        if (i1 == -1)
            i1 = addNode(n1).ordinal;

        int i2 = nodeIndexes.getIntOr(n2, 0);
        if (i2 == -1)
            i2 = addNode(n2).ordinal;

        connect(i1, i2, properties);
    }

    public void ground(int node, double conductance) {
        checkOutOfBounds(node);

        allIndexedNodes.get(node).groundConductance = conductance;
    }

    public void ground(SimulationNode node, double conductance) {
        node.groundConductance = conductance;
    }

    public void ground(Node node, double conductance) {
        int i = nodeIndexes.getIntOr(node, 0);
        if (i == -1)
            i = addNode(node).ordinal;
        ground(i, conductance);
    }

    public void defaultZeroPotential(int node, int priority) {
        checkOutOfBounds(node);
        defaultZeroPotentials.put(node, priority);
    }

    public void defaultZeroPotential(SimulationNode node, int priority) {
        defaultZeroPotentials.put(node.ordinal, priority);
    }

    public void defaultZeroPotential(Node node, int priority) {
        int i = nodeIndexes.getIntOr(node, 0);
        if (i == -1)
            i = addNode(node).ordinal;
        defaultZeroPotential(i, priority);
    }

    public SimulationNode addNode(Node node) {
        SimulationNode indexedNode = new SimulationNode(node, id);
        allIndexedNodes.add(indexedNode);
        nodeIndexes.put(node, id);
        id++;
        return indexedNode;
    }

    List<List<SimulationNode>> allNetworks;
    private Deque<SimulationNode> dequeStack;

    // For Network(s):
    // it's here because there are multiple networks and these arrays are created during DFS
    public byte[] currentRegionGrounded;
    public double[] currentRegionZeroPotential;
    public double[] nodeGroundConductance;
    public int[] nodeCurrentRegionID;

    /**
     * Separates all network nodes into isolated sub-circuits. Applies ground to a node with the highest priority, if the sub-circuit doesn't contain a ground node.
     * @return List of isolated circuits
     */
    public List<List<SimulationNode>> dfsAndGround() {
        dequeStack = new ArrayDeque<>();
        List<List<SimulationNode>> allNetworks = new ArrayList<>(allIndexedNodes.size());
        nodeGroundConductance = new double[allIndexedNodes.size()];
        nodeCurrentRegionID = new int[allIndexedNodes.size()];
        boolean[] visited = new boolean[allIndexedNodes.size()];
        for (int i = 0; i < allIndexedNodes.size(); i++) {
            if (visited[i])
                continue;
            visited[i] = true;
            SimulationNode node = allIndexedNodes.get(i);
            List<SimulationNode> networkNodes = new ArrayList<>();
            networkNodes.add(node);
            if (dfsInner(node, visited, networkNodes, false))
                allNetworks.add(networkNodes);
        }

        // can add stuff to current regions here

        // Turn the ground into a separate node so it can be optimized better
        // TODO: realistic grounding?
        for (int i = 0; i < allNetworks.size(); i++) {
            List<SimulationNode> network = allNetworks.get(i);
            SimulationNode ground = addNode(new AttachedNode(i, "ExposedGroundNode"));
            boolean foundGround = false;
            for (SimulationNode node : network) {
                if (node.groundConductance != 0) {
                    foundGround = true;
                    ElectricalProperties properties = ElectricalProperties.resistor(1 / node.groundConductance);
                    node.adjacency.put(ground.ordinal, properties);
                    ground.adjacency.put(node.ordinal, properties);
                    node.groundConductance = 0;
                }
            }

            if (foundGround) {
                network.add(ground);
                ground.groundConductance = 1;
            }
        }
        //

        nodeGroundConductance = new double[allIndexedNodes.size()];
        nodeCurrentRegionID = new int[allIndexedNodes.size()];

        int currentRegionID = 0;
        currentRegionGrounded = new byte[allNetworks.size()];
        currentRegionZeroPotential = new double[allNetworks.size()];

        for (List<SimulationNode> networkNodes : allNetworks) {
            SimulationNode highestPriorityGround = null;
            int highestPriority = Integer.MIN_VALUE;
            boolean foundGround = false;

            for (SimulationNode node : networkNodes) {
                node.currentRegionID = currentRegionID;
                nodeCurrentRegionID[node.ordinal] = currentRegionID;
                if (node.groundConductance != 0d) {
                    nodeGroundConductance[node.ordinal] = node.groundConductance;
                    foundGround = true;
                }

                if (foundGround) {
                    highestPriorityGround = null;
                    continue;
                }

                int priority = defaultZeroPotentials.get(node.ordinal);
                if (priority == highestPriority) {
                  if (highestPriorityGround == null || highestPriorityGround.node.hashCode() > node.node.hashCode())
                      highestPriorityGround = node;
                } else if (priority > highestPriority) {
                    highestPriorityGround = node;
                    highestPriority = priority;
                }
            }

            if (highestPriorityGround != null) {
                nodeGroundConductance[highestPriorityGround.ordinal] = 1000;
                highestPriorityGround.groundConductance = 1000d;
            }

            currentRegionID++;
        }

        allNetworks.clear();
        visited = new boolean[allIndexedNodes.size()];
        for (int i = 0; i < allIndexedNodes.size(); i++) {
            if (visited[i])
                continue;
            visited[i] = true;
            SimulationNode node = allIndexedNodes.get(i);
            List<SimulationNode> networkNodes = new ArrayList<>();
            networkNodes.add(node);
            if (dfsInner(node, visited, networkNodes, true))
                allNetworks.add(networkNodes);
        }
        this.allNetworks = allNetworks;
        return allNetworks;
    }

    /**
     * @return false if it only consists of resistors, otherwise true.
     */
    private boolean dfsInner(SimulationNode startNode, boolean[] visited, List<SimulationNode> networkNodes, boolean invis) {
        dequeStack.clear();
        dequeStack.push(startNode);
        boolean hasSource = false;
        while (!dequeStack.isEmpty()) {
            SimulationNode node = dequeStack.pop();
            if (!node.invisibleAdjacency.isEmpty())
                hasSource = true;

            for (Int2ObjectMap.Entry<ElectricalProperties> e : node.adjacency.int2ObjectEntrySet()) {
                int i = e.getIntKey();
                if (!hasSource && !e.getValue().isSimpleResistor())
                    hasSource = true;
                if (visited[i])
                    continue;
                visited[i] = true;
                SimulationNode adjacentNode = allIndexedNodes.get(i);
                networkNodes.add(adjacentNode);
                dequeStack.push(adjacentNode);
            }

            if (invis)
                for (int i : node.invisibleAdjacency) {
                    if (visited[i])
                        continue;
                    visited[i] = true;
                    SimulationNode adjacentNode = allIndexedNodes.get(i);
                    networkNodes.add(adjacentNode);
                    dequeStack.push(adjacentNode);
                }
        }

        return hasSource;
    }

    private void checkOutOfBounds(int id) {
        if (id >= allIndexedNodes.size())
            throw new IllegalArgumentException("(Indexed) node of ID: " + id + " doesn't exist");
    }

    public List<SimulationNode> allNodes() {
        return allIndexedNodes;
    }

    public SimulationNode getNode(int id) {
        checkOutOfBounds(id);
        return allIndexedNodes.get(id);
    }

    public SimulationNode getNode(Node node) {
        int i = nodeIndexes.getIntOr(node, 0);
        if (i == -1)
            return null;
        return allIndexedNodes.get(i);
    }

    /**
     * This is used primarily for connecting wires on the electrical thread instead of wasting time on that on the main thread.
     * The wire assembler just creates a list of connections to create, and this connects them, but on the electrical thread.
     * @param connections list of connections to connect
     */
    public void connectAll(List<ObjectDoublePair<DirectionalNodeConnection>> connections) {
        for (ObjectDoublePair<DirectionalNodeConnection> pair : connections) {
            DirectionalNodeConnection connection = pair.left();
            connect(connection.node1(), connection.node2(), ElectricalProperties.resistor(pair.rightDouble()));
        }
    }
}
