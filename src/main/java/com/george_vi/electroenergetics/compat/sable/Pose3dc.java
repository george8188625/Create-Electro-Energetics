package com.george_vi.electroenergetics.compat.sable;

import net.minecraft.world.phys.Vec3;

/** Заглушка позы подуровня Sable (Sable отложен до после релиза). */
public interface Pose3dc {
    Vec3 transformPosition(Vec3 position);

    Vec3 transformPositionInverse(Vec3 position);
}
