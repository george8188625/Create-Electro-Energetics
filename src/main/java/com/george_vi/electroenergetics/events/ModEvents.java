package com.george_vi.electroenergetics.events;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Прежние события мод-шины NeoForge. Остался флаг перезагрузки конфигов; остальное перенесено:
 * реестры - в CEERegistries, триггеры достижений - в CEEAdvancements, capability-регистрации - в GameEvents.register.
 * TODO(26.2, клиентский порт): Ponder-плагин, render layer жидкостей, радиальное меню ключа, оверлей свойств,
 * кастомные рендереры предметов (LinemansStick, ClampMeter), standalone-модель столба-распорки.
 * Датаген (GatherDataEvent) удалён: ресурсы лежат готовыми в src/generated/resources (см. todo-datagen/).
 */
public class ModEvents {
    public static final AtomicBoolean changedConfigs = new AtomicBoolean(false);
}
