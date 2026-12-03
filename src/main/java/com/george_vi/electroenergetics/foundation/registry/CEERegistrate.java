package com.george_vi.electroenergetics.foundation.registry;

import com.george_vi.electroenergetics.CreateElectroEnergetics;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Замена Registrate из NeoForge-версии: тот же fluent-API, но регистрация идёт сразу в ванильные реестры.
 * Данные (blockstates, модели, лут, теги, рецепты, перевод) больше не генерируются: они лежат
 * готовыми в {@code src/generated/resources}. Методы датагена здесь не нужны, их вызовы удалены из кода.
 */
public class CEERegistrate {
    private final String modId;

    private CEERegistrate(String modId) {
        this.modId = modId;
    }

    public static CEERegistrate create(String modId) {
        return new CEERegistrate(modId);
    }

    public String modId() {
        return modId;
    }

    private Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(modId, name);
    }

    // ----- Свойства блоков, которые Create раньше давал через SharedProperties -----

    public static Properties stone() {
        return Properties.ofFullCopy(Blocks.ANDESITE);
    }

    public static Properties softMetal() {
        return Properties.ofFullCopy(Blocks.GOLD_BLOCK).sound(SoundType.NETHERITE_BLOCK).mapColor(MapColor.TERRACOTTA_BLUE);
    }

    public static Properties copperMetal() {
        return Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().pick(WeatheringCopper.WeatherState.UNAFFECTED)).mapColor(MapColor.TERRACOTTA_ORANGE);
    }

    public static Properties netheriteMetal() {
        return Properties.ofFullCopy(Blocks.NETHERITE_BLOCK);
    }

    /** Аналог {@code BlockBuilder.transform(pickaxeOnly())}: тег mineable/pickaxe уже в данных, остаётся флаг инструмента. */
    public static <T extends Block> UnaryOperator<BlockBuilder<T>> pickaxeOnly() {
        return b -> b.properties(Properties::requiresCorrectToolForDrops);
    }

    // ----- Билдеры -----

    public <T extends Block> BlockBuilder<T> block(String name, Function<Properties, T> factory) {
        return new BlockBuilder<>(this, name, factory);
    }

    public <T extends Item> ItemBuilder<T, Block> item(String name, Function<Item.Properties, T> factory) {
        return new ItemBuilder<T, Block>(this, null, name, (block, p) -> factory.apply(p));
    }

    public <T extends BlockEntity> BlockEntityBuilder<T> blockEntity(String name, BlockEntityFactory<T> factory) {
        return new BlockEntityBuilder<>(this, name, factory);
    }

    public <T extends Entity> EntityBuilder<T> entity(String name, EntityType.EntityFactory<T> factory, MobCategory category) {
        return new EntityBuilder<>(this, name, factory, category);
    }

    public <T extends AbstractContainerMenu> MenuBuilder<T> menu(String name, MenuFactory<T> factory) {
        return new MenuBuilder<>(this, name, factory);
    }

    /** Фабрика BlockEntity в стиле Registrate: первым аргументом получает свой тип. */
    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockEntityType<T> type, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state);
    }

    @FunctionalInterface
    public interface MenuFactory<T extends AbstractContainerMenu> {
        T create(MenuType<T> type, int containerId, net.minecraft.world.entity.player.Inventory inventory,
                 net.minecraft.network.RegistryFriendlyByteBuf buf);
    }

    // ----- Блок -----

    public static class BlockBuilder<T extends Block> {
        private final CEERegistrate parent;
        private final String name;
        private final Function<Properties, T> factory;
        private Supplier<Properties> initial = Properties::of;
        private final List<UnaryOperator<Properties>> modifiers = new ArrayList<>();
        private final List<Consumer<T>> onRegister = new ArrayList<>();
        private ItemBuilder<? extends Item, T> itemBuilder;

        BlockBuilder(CEERegistrate parent, String name, Function<Properties, T> factory) {
            this.parent = parent;
            this.name = name;
            this.factory = factory;
        }

        public BlockBuilder<T> initialProperties(Supplier<Properties> initial) {
            this.initial = initial;
            return this;
        }

        public BlockBuilder<T> properties(UnaryOperator<Properties> modifier) {
            modifiers.add(modifier);
            return this;
        }

        @SafeVarargs
        public final BlockBuilder<T> tag(TagKey<Block>... tags) {
            return this; // теги уже лежат в сгенерированных данных
        }

        public BlockBuilder<T> transform(UnaryOperator<BlockBuilder<T>> transformer) {
            return transformer.apply(this);
        }

        public BlockBuilder<T> onRegister(Consumer<T> callback) {
            onRegister.add(callback);
            return this;
        }

        public ItemBuilder<BlockItem, T> item() {
            ItemBuilder<BlockItem, T> b = new ItemBuilder<>(parent, this, name, (block, p) -> new BlockItem(block, p));
            itemBuilder = b;
            return b;
        }

        public <I extends Item> ItemBuilder<I, T> item(BiFunction<T, Item.Properties, I> factory) {
            ItemBuilder<I, T> b = new ItemBuilder<>(parent, this, name, factory);
            itemBuilder = b;
            return b;
        }

        public BlockEntry<T> register() {
            Identifier id = parent.id(name);
            ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
            Properties properties = initial.get();
            for (UnaryOperator<Properties> m : modifiers)
                properties = m.apply(properties);
            T block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
            if (itemBuilder != null)
                itemBuilder.registerWithBlock(block);
            onRegister.forEach(c -> c.accept(block));
            return new BlockEntry<>(id, block);
        }
    }

    // ----- Предмет -----

    public static class ItemBuilder<T extends Item, B extends Block> {
        private final CEERegistrate parent;
        private final BlockBuilder<B> blockBuilder;
        private final String name;
        private final BiFunction<B, Item.Properties, T> factory;
        private final List<UnaryOperator<Item.Properties>> modifiers = new ArrayList<>();
        private final List<Consumer<T>> onRegister = new ArrayList<>();
        private boolean forBlock;

        @SuppressWarnings("unchecked")
        ItemBuilder(CEERegistrate parent, BlockBuilder<B> blockBuilder, String name, BiFunction<B, Item.Properties, T> factory) {
            this.parent = parent;
            this.blockBuilder = blockBuilder;
            this.name = name;
            this.factory = factory;
            this.forBlock = blockBuilder != null;
        }

        public ItemBuilder<T, B> properties(UnaryOperator<Item.Properties> modifier) {
            modifiers.add(modifier);
            return this;
        }

        @SafeVarargs
        public final ItemBuilder<T, B> tag(TagKey<Item>... tags) {
            return this;
        }

        public ItemBuilder<T, B> onRegister(Consumer<T> callback) {
            onRegister.add(callback);
            return this;
        }

        /** Возврат к билдеру блока. */
        public BlockBuilder<B> build() {
            return blockBuilder;
        }

        void registerWithBlock(B block) {
            Identifier id = parent.id(name);
            T item = Registry.register(BuiltInRegistries.ITEM, ResourceKey.create(Registries.ITEM, id), factory.apply(block, newProperties(id, true)));
            onRegister.forEach(c -> c.accept(item));
        }

        private Item.Properties newProperties(Identifier id, boolean blockItem) {
            Item.Properties p = new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
            if (blockItem)
                p = p.useBlockDescriptionPrefix();
            for (UnaryOperator<Item.Properties> m : modifiers)
                p = m.apply(p);
            return p;
        }

        /**
         * Как в Registrate: у предмета блока {@code register()} регистрирует родительский блок и возвращает запись блока,
         * у самостоятельного предмета - запись предмета. Тип результата выводится из присваивания.
         */
        @SuppressWarnings("unchecked")
        public <E> E register() {
            if (blockBuilder != null)
                return (E) blockBuilder.register();
            Identifier id = parent.id(name);
            T item = Registry.register(BuiltInRegistries.ITEM, ResourceKey.create(Registries.ITEM, id), factory.apply(null, newProperties(id, false)));
            onRegister.forEach(c -> c.accept(item));
            return (E) new ItemEntry<>(id, item);
        }
    }

    // ----- BlockEntity -----

    public static class BlockEntityBuilder<T extends BlockEntity> {
        private final CEERegistrate parent;
        private final String name;
        private final BlockEntityFactory<T> factory;
        private final List<Supplier<? extends Block>> blocks = new ArrayList<>();

        BlockEntityBuilder(CEERegistrate parent, String name, BlockEntityFactory<T> factory) {
            this.parent = parent;
            this.name = name;
            this.factory = factory;
        }

        public BlockEntityBuilder<T> validBlock(Supplier<? extends Block> block) {
            blocks.add(block);
            return this;
        }

        @SafeVarargs
        public final BlockEntityBuilder<T> validBlocks(Supplier<? extends Block>... suppliers) {
            blocks.addAll(List.of(suppliers));
            return this;
        }

        /** TODO(26.2): рендер BlockEntity (extract-render state) подключается в клиентском порте. */
        public BlockEntityBuilder<T> renderer(Supplier<?> renderer) {
            return this;
        }

        /** TODO(26.2): визуалы Flywheel подключаются в клиентском порте. */
        public BlockEntityBuilder<T> visual(Supplier<?> visual, boolean... skipVanillaRender) {
            return this;
        }

        /** TODO(26.2): источники данных дисплейных ссылок подключаются отдельно. */
        public BlockEntityBuilder<T> displaySource(Object... sources) {
            return this;
        }

        public BlockEntityEntry<T> register() {
            Identifier id = parent.id(name);
            Set<Block> valid = new java.util.LinkedHashSet<>();
            blocks.forEach(s -> valid.add(s.get()));
            @SuppressWarnings("unchecked")
            BlockEntityType<T>[] holder = new BlockEntityType[1];
            holder[0] = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id,
                    new BlockEntityType<T>((pos, state) -> factory.create(holder[0], pos, state), valid));
            return new BlockEntityEntry<>(id, holder[0]);
        }
    }

    // ----- Сущность -----

    public static class EntityBuilder<T extends Entity> {
        private final CEERegistrate parent;
        private final String name;
        private final EntityType.Builder<T> builder;

        EntityBuilder(CEERegistrate parent, String name, EntityType.EntityFactory<T> factory, MobCategory category) {
            this.parent = parent;
            this.name = name;
            this.builder = EntityType.Builder.of(factory, category);
        }

        public EntityBuilder<T> properties(UnaryOperator<EntityType.Builder<T>> modifier) {
            modifier.apply(builder);
            return this;
        }

        /** TODO(26.2): рендерер сущности подключается в клиентском порте. */
        public EntityBuilder<T> renderer(Supplier<?> renderer) {
            return this;
        }

        public EntityEntry<T> register() {
            Identifier id = parent.id(name);
            ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
            EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
            return new EntityEntry<>(id, type);
        }
    }

    // ----- Меню -----

    public static class MenuBuilder<T extends AbstractContainerMenu> {
        private final CEERegistrate parent;
        private final String name;
        private final MenuFactory<T> factory;

        MenuBuilder(CEERegistrate parent, String name, MenuFactory<T> factory) {
            this.parent = parent;
            this.name = name;
            this.factory = factory;
        }

        public MenuEntry<T> register() {
            Identifier id = parent.id(name);
            // TODO(26.2): меню с дополнительными данными (RegistryFriendlyByteBuf) через ExtendedScreenHandlerType Fabric API.
            MenuType<T>[] holder = new MenuType[1];
            holder[0] = Registry.register(BuiltInRegistries.MENU, id,
                    new MenuType<T>((containerId, inventory) -> factory.create(holder[0], containerId, inventory, null), FeatureFlags.VANILLA_SET));
            return new MenuEntry<>(id, holder[0]);
        }
    }
}
