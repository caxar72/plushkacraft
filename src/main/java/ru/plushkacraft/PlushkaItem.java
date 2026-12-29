package ru.plushkacraft;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlushkaItem extends Item {
    private final DyeColor color;

    public PlushkaItem(DyeColor color, Settings settings) {
        super(settings);
        this.color = color;
    }

    public DyeColor getColor() {
        return color;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        BlockPos spawnPos = context.getBlockPos().offset(context.getSide());
        BlockPos floorPos = spawnPos.down();

        if (player == null || !PlushkaEntity.isSnowyBiome(world, spawnPos)
                || !isSnowSurface(world, floorPos)) {
            return ActionResult.FAIL;
        }

        if (!world.isClient()) {
            PlushkaEntity entity = new PlushkaEntity(world,
                    spawnPos.getX() + 0.5, spawnPos.getY() + 0.08,
                    spawnPos.getZ() + 0.5, color);
            if (world.spawnEntity(entity) && !player.getAbilities().creativeMode) {
                context.getStack().decrement(1);
            }
        }
        return ActionResult.SUCCESS;
    }

    private static boolean isSnowSurface(World world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.SNOW_BLOCK)
                || world.getBlockState(pos).isOf(Blocks.SNOW)
                || world.getBlockState(pos).isOf(Blocks.POWDER_SNOW)
                || world.getBlockState(pos).isOf(Blocks.ICE)
                || world.getBlockState(pos).isOf(Blocks.PACKED_ICE)
                || world.getBlockState(pos).isOf(Blocks.BLUE_ICE);
    }
}
