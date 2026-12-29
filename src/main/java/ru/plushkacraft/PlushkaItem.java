package ru.plushkacraft;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.DyeColor;

public class PlushkaItem extends Item {
    private final DyeColor color;

    public PlushkaItem(DyeColor color, Settings settings) {
        super(settings);
        this.color = color;
    }

    public DyeColor getColor() { return color; }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        BlockPos pos = context.getBlockPos().offset(context.getSide());
        if (player == null || !world.getBiome(pos).isIn(BiomeTags.IS_SNOWY)) {
            return ActionResult.FAIL;
        }
        if (!world.isClient) {
            PlushkaEntity entity = new PlushkaEntity(world, pos.getX() + 0.5,
                    pos.getY() + 0.15, pos.getZ() + 0.5, color);
            world.spawnEntity(entity);
            if (!player.getAbilities().creativeMode) context.getStack().decrement(1);
        }
        return ActionResult.SUCCESS;
    }
}
