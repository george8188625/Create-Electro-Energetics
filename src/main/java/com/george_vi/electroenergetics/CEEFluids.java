package com.george_vi.electroenergetics;

import com.zurrtum.create.infrastructure.fluids.FluidEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.material.MapColor;
import com.zurrtum.create.infrastructure.fluids.FluidBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.NotNull;


public class CEEFluids {

    public static final FluidEntry TRANSFORMER_OIL = create("transformer_oil", MapColor.COLOR_GREEN);
    public static final FluidEntry PLANT_OIL = create("plant_oil", MapColor.COLOR_YELLOW);

    private static FluidEntry create(String name, MapColor color) {
        FluidEntry entry = new FluidEntry();
        Registry.register(BuiltInRegistries.FLUID, CreateElectroEnergetics.rl("flowing_" + name), entry.flowing);
        Registry.register(BuiltInRegistries.FLUID, CreateElectroEnergetics.rl(name), entry.still);
        Identifier id = CreateElectroEnergetics.rl(name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        entry.block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new FluidBlock(entry.still,
                BlockBehaviour.Properties.of().mapColor(color).replaceable().noCollision().strength(100f).noLootTable()
                        .liquid().pushReaction(PushReaction.DESTROY).setId(blockKey)));
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CreateElectroEnergetics.rl(name + "_bucket"));
        entry.bucket = Registry.register(BuiltInRegistries.ITEM, itemKey, new BucketItem(entry.still,
                new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).setId(itemKey)));
        registerFluidDispenseBehavior(entry.bucket);
        return entry;
    }

    private static final DispenseItemBehavior DEFAULT = new DefaultDispenseItemBehavior();
    private static final DispenseItemBehavior DISPENSE_FLUID = new DefaultDispenseItemBehavior() {
        @Override
        protected @NotNull ItemStack execute(BlockSource pSource, ItemStack pStack) {
            DispensibleContainerItem dispensibleContainerItem = (DispensibleContainerItem) pStack.getItem();
            BlockPos pos = pSource.pos().relative(pSource.state().getValue(DispenserBlock.FACING));
            Level level = pSource.level();
            if (dispensibleContainerItem.emptyContents(null, level, pos, null, pStack)) {
                return new ItemStack(Items.BUCKET);
            }
            return DEFAULT.dispense(pSource, pStack);
        }
    };

    private static void registerFluidDispenseBehavior(BucketItem bucket) {
        DispenserBlock.registerBehavior(bucket, DISPENSE_FLUID);
    }

    public static void register() {

    }
}
