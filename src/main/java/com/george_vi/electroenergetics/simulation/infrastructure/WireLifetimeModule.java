package com.george_vi.electroenergetics.simulation.infrastructure;

import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.content.wire.SendPositionedWireParticlesPacket;
import com.george_vi.electroenergetics.content.wire.SendWireParticlesPacket;
import com.george_vi.electroenergetics.foundation.nodes.AttachedNode;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNodeConnection;
import com.george_vi.electroenergetics.foundation.nodes.Node;
import com.george_vi.electroenergetics.simulation.SimulationResults;
import com.george_vi.electroenergetics.simulation.WireType;
import com.zurrtum.create.catnip.math.VecHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

public class WireLifetimeModule {

    final InfrastructureSavedData sd;
    final ServerLevel level;
    final WireSimulationState wireSimulationState;

    public WireLifetimeModule(InfrastructureSavedData sd, ServerLevel level, WireSimulationState wireSimulationState) {
        this.sd = sd;
        this.level = level;
        this.wireSimulationState = wireSimulationState;
    }

    public void finishSimulation(SimulationResults results) {
        if (!CEEConfigs.server().wiresBreak.get())
            return;

        InWorldNodeConnection longestWireToBreak = null;
        WireData longestWireDataToBreak = null;
        boolean isCatenary = false;
        for (Map.Entry<InWorldNodeConnection, ConnectionEntry> e : wireSimulationState.getAllConnections()) {
            InWorldNodeConnection connection = e.getKey();
            ConnectionEntry connectionData = e.getValue();
            WireType wireType = connectionData.wireData.wireType();
            List<WireSimulationState.CutWireEntry> cuts = connectionData.cuts;

            double current = 0;
            double wholeWireResistance = connectionData.resistance * connectionData.wireData.length;
            if (cuts == null || cuts.isEmpty()) {
                double vd = connectionData.getVoltageOnWire(results, connection.node1(), connection.node2());
                current = vd / wholeWireResistance;
            } else {
                float prevPoint = 0;
                Node prevNode = connection.node1();
                for (WireSimulationState.CutWireEntry cut : cuts) {
                    float point = cut.point();
                    if (point - prevPoint < 0.01)
                        continue;
                    AttachedNode node = cut.node();
                    float dist = point - prevPoint;
                    prevPoint = point;
                    double vd = Math.abs(results.getVoltageAt(prevNode, node));
                    prevNode = node;
                    current = Math.max(current, vd / (wholeWireResistance * dist));
                }
            }

            float temp = connectionData.wireData.temperature;
            float newTemp = (float) (Math.min(current, 1000));
            newTemp *= Math.min(temp < 0 ? 0 : 1 / (1 + (temp / 1000)), 1);
            newTemp = Math.max(temp - 33.3f + newTemp, 0);
            connectionData.wireData.temperature = newTemp;
            boolean increase = newTemp > temp;

            if (newTemp > wireType.getMaxTemperature() * 0.85 && level.isLoaded(connection.node1().sourcePos())) {
                // Smoke particles

                Vec3 wireCenter = VecHelper.lerp(0.5f, Vec3.atCenterOf(connection.node1().sourcePos()), Vec3.atCenterOf(connection.node2().sourcePos()));
                if (connectionData.isCatenary) {
                    Vec3 pos1 = Vec3.atBottomCenterOf(connection.node1().sourcePos());
                    Vec3 pos2 = Vec3.atBottomCenterOf(connection.node2().sourcePos());
                    CatnipServices.NETWORK.sendToClientsAround(level, wireCenter,
                            Vec3.atCenterOf(connection.node1().sourcePos()).distanceTo(Vec3.atCenterOf(connection.node2().sourcePos())) + 20, new SendPositionedWireParticlesPacket(pos1, pos2, ParticleTypes.SMOKE, 0f, 0.2f));
                    Vec3 topPos1 = pos1.add(0, 1.5, 0);
                    Vec3 topPos2 = pos2.add(0, 1.5, 0);
                    float distance = (float) topPos1.distanceTo(topPos2);
                    CatnipServices.NETWORK.sendToClientsAround(level, wireCenter,
                            Vec3.atCenterOf(connection.node1().sourcePos()).distanceTo(Vec3.atCenterOf(connection.node2().sourcePos())) + 20, new SendPositionedWireParticlesPacket(topPos1, topPos2, ParticleTypes.SMOKE, 350f * (0.05f / distance), 0.2f));
                } else {
                    Vec3 pos1 = sd.getNodePosition(connection.node1());
                    Vec3 pos2 = sd.getNodePosition(connection.node2());
                    if (pos1 != null && pos2 != null) {
                        double distance = pos1.distanceTo(pos2);
                        CatnipServices.NETWORK.sendToClientsAround(level, wireCenter,
                                distance + 20, new SendWireParticlesPacket(connection.node1(), connection.node2(), ParticleTypes.SMOKE, connectionData.wireData.getSag(distance), 0.2f));
                    }
                }
            }

            if (newTemp > wireType.getMaxTemperature() && increase) {
                if (longestWireToBreak == null) {
                    longestWireToBreak = connection;
                    longestWireDataToBreak = connectionData.wireData;
                    isCatenary = connectionData.isCatenary;

                }
                else if (longestWireDataToBreak.length < connectionData.wireData.length) {
                    longestWireToBreak = connection;
                    longestWireDataToBreak = connectionData.wireData;
                    isCatenary = connectionData.isCatenary;
                }
            }

        }

        if (longestWireToBreak != null && sd.level.getRandom().nextFloat() > 0.96f) {
            if (isCatenary) {
                sd.removeCatenary(longestWireToBreak.node1().sourcePos(), longestWireToBreak.node2().sourcePos());
                return;
            }
            WireType replaceWith = longestWireDataToBreak.wireType().overheatedReplacement();
            WireData wireConnectionData = sd.removeConnection(longestWireToBreak);
            Vec3 pos1 = longestWireToBreak.node1().getPosition(level);
            Vec3 pos2 = longestWireToBreak.node2().getPosition(level);
            if (pos1 == null || pos2 == null)
                return;

            if (replaceWith == null) {
                CatnipServices.NETWORK.sendToClientsAround(level, VecHelper.lerp(0.5f,
                                Vec3.atCenterOf(longestWireToBreak.node1().sourcePos()),
                                Vec3.atCenterOf(longestWireToBreak.node2().sourcePos())),
                        Vec3.atCenterOf(longestWireToBreak.node1().sourcePos()).distanceTo(Vec3.atCenterOf(longestWireToBreak.node2().sourcePos())) + 20,
                        new SendWireParticlesPacket(longestWireToBreak.node1(), longestWireToBreak.node2(),
                                ParticleTypes.BUBBLE_POP, longestWireDataToBreak.getSag(pos1.distanceTo(pos2)), 4));
            } else {
                sd.connect(longestWireToBreak.node1(), longestWireToBreak.node2(), new WireData(replaceWith, wireConnectionData.temperature(), wireConnectionData.attachments(), wireConnectionData.length));
                CatnipServices.NETWORK.sendToClientsAround(level, VecHelper.lerp(0.5f,
                                Vec3.atCenterOf(longestWireToBreak.node1().sourcePos()),
                                Vec3.atCenterOf(longestWireToBreak.node2().sourcePos())),
                        Vec3.atCenterOf(longestWireToBreak.node1().sourcePos()).distanceTo(Vec3.atCenterOf(longestWireToBreak.node2().sourcePos())) + 20,
                        new SendWireParticlesPacket(longestWireToBreak.node1(), longestWireToBreak.node2(),
                                ParticleTypes.LARGE_SMOKE, longestWireDataToBreak.getSag(pos1.distanceTo(pos2)), 4));
            }
        }
    }
}
