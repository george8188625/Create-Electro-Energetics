package com.george_vi.electroenergetics.compat.sable;

/** Заглушка подуровня Sable. Без Sable подуровней нет: все запросы возвращают null. */
public interface SubLevelAccess {
    Pose3dc lastPose();

    Pose3dc logicalPose();
}
