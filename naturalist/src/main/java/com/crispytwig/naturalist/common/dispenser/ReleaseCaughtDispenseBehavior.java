package com.crispytwig.naturalist.common.dispenser;

import com.crispytwig.naturalist.common.item.CaughtEntityItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** Dispenser behavior that releases the creature held by a caught-entity item (crab, butterfly...). */
public final class ReleaseCaughtDispenseBehavior implements DispenseBehavior {
    public static final ReleaseCaughtDispenseBehavior INSTANCE = new ReleaseCaughtDispenseBehavior();
    public static final MapCodec<ReleaseCaughtDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private ReleaseCaughtDispenseBehavior() {
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(direction);
        if (dispensed.getItem() instanceof CaughtEntityItem caught) {
            caught.checkExtraContent(null, source.level(), dispensed, pos);
            dispensed.shrink(1);
            return DispenseResult.success(dispensed);
        }
        return DispenseResult.failure();
    }

    @Override
    public MapCodec<ReleaseCaughtDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
