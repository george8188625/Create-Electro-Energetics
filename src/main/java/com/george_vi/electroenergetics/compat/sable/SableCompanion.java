package com.george_vi.electroenergetics.compat.sable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Заглушка Sable Companion. Интеграция с Sable/Simulated отложена на после релиза (см. PORT_26_2.md),
 * поэтому подуровней не существует: позиции не проецируются, расстояния обычные.
 * TODO(после релиза): вернуть настоящую интеграцию.
 */
public final class SableCompanion {
    public static final SableCompanion INSTANCE = new SableCompanion();

    private SableCompanion() {
    }

    @Nullable
    public SubLevelAccess getContaining(Level level, BlockPos pos) {
        return null;
    }

    @Nullable
    public SubLevelAccess getContaining(Level level, Position pos) {
        return null;
    }

    public Vec3 projectOutOfSubLevel(Level level, Position pos) {
        return new Vec3(pos.x(), pos.y(), pos.z());
    }

    public double distanceSquaredWithSubLevels(Level level, Position a, Position b) {
        double dx = a.x() - b.x(), dy = a.y() - b.y(), dz = a.z() - b.z();
        return dx * dx + dy * dy + dz * dz;
    }
}
