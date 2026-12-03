package com.george_vi.electroenergetics.events.advancement;

import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Достижения мода. Сами advancement-JSON лежат в сгенерированных данных, здесь только рантайм:
 * простые триггеры {@code <id>_builtin}, которые выдаются из кода через {@link Advancement#awardTo(Player)}.
 */
public class CEEAdvancements {
    public static final Advancement BLOWN_FUSE = new Advancement("blown_fuse");
    public static final Advancement FUSE_STREAK = new Advancement("fuse_streak");
    public static final Advancement FUSE_BYPASS = new Advancement("fuse_bypass");
    public static final Advancement SHORT_CIRCUIT = new Advancement("short_circuit");
    public static final Advancement CONNECT_WIRES = new Advancement("connect_wires");
    public static final Advancement ENERGY_METER_TOTAL = new Advancement("energy_meter_total");
    public static final Advancement ESTOP = new Advancement("estop");

    public static void register() {
        // Регистрация триггеров происходит в конструкторе Advancement (поля выше), метод нужен для инициализации класса.
    }

    public static class Advancement {
        private final Trigger trigger;

        Advancement(String id) {
            this.trigger = Registry.register(BuiltInRegistries.TRIGGER_TYPES, CreateElectroEnergetics.rl(id + "_builtin"), new Trigger());
        }

        public void awardTo(Player player) {
            if (player instanceof ServerPlayer sp)
                trigger.award(sp);
        }
    }

    public static class Trigger extends SimpleCriterionTrigger<Trigger.Instance> {
        public void award(ServerPlayer player) {
            trigger(player, instance -> true);
        }

        @Override
        public Codec<Instance> codec() {
            return Instance.CODEC;
        }

        public record Instance(Optional<ContextAwarePredicate> player) implements SimpleInstance {
            public static final Codec<Instance> CODEC = RecordCodecBuilder.create(i -> i.group(
                    EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player)
            ).apply(i, Instance::new));
        }
    }
}
