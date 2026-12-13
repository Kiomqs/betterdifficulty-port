package com.crispytwig.naturalist.common.dispenser;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** Dispenser behavior that spawns the given entity in front of the dispenser (data driven in 26.4). */
public record SpawnEntityDispenseBehavior(EntityType<?> entityType) implements DispenseBehavior {
    public static final MapCodec<SpawnEntityDispenseBehavior> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity_type").forGetter(SpawnEntityDispenseBehavior::entityType)
    ).apply(i, SpawnEntityDispenseBehavior::new));

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(direction);
        if (this.entityType.spawn(source.level(), pos, EntitySpawnReason.DISPENSER) != null) {
            dispensed.shrink(1);
            return DispenseResult.success(dispensed);
        }
        return DispenseResult.failure();
    }

    @Override
    public MapCodec<SpawnEntityDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
