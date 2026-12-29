package ru.plushkacraft;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class PlushkaEntity extends Entity {
    public static EntityType<PlushkaEntity> TYPE;
    private static final TrackedData<Integer> COLOR =
            DataTracker.registerData(PlushkaEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private double rideSpeed = 0.0;

    public static void register() {
        TYPE = Registry.register(Registries.ENTITY_TYPE, PlushkaCraft.id("plushka"),
            EntityType.Builder.<PlushkaEntity>create(PlushkaEntity::new, net.minecraft.entity.SpawnGroup.MISC)
                .dimensions(1.15f, 0.35f).maxTrackingRange(10).trackingTickInterval(2).build());
    }

    public PlushkaEntity(EntityType<? extends PlushkaEntity> type, World world) { super(type, world); }
    public PlushkaEntity(World world, double x, double y, double z, DyeColor color) {
        this(TYPE, world);
        setPosition(x, y, z);
        dataTracker.set(COLOR, color.getId());
    }

    @Override protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(COLOR, DyeColor.RED.getId());
    }
    public DyeColor getColor() { return DyeColor.byId(dataTracker.get(COLOR)); }

    @Override public boolean canAddPassenger(Entity passenger) {
        return getPassengerList().isEmpty() && passenger instanceof PlayerEntity;
    }
    @Override protected boolean canStartRiding(Entity entity) { return true; }
    @Override public double getMountedHeightOffset() { return 0.12; }

    @Override public void tick() {
        super.tick();
        if (isRemoved()) return;
        if (getWorld().isClient) return;

        if (hasPassengers()) {
            Entity rider = getFirstPassenger();
            float forward = rider.forwardSpeed;
            float sideways = rider.sidewaysSpeed;
            Vec3d look = rider.getRotationVector();
            BlockPos below = BlockPos.ofFloored(getX(), getY() - 0.25, getZ());
            BlockState ground = getWorld().getBlockState(below);
            boolean snow = getWorld().getBiome(below).isIn(net.minecraft.registry.tag.BiomeTags.IS_SNOWY);
            if (!snow) {
                rideSpeed *= 0.75;
                setVelocity(Vec3d.ZERO);
            } else {
                double slope = Math.max(0, -getWorld().getBlockState(below.down()).getBlock().getDefaultState()
                        .getCollisionShape(getWorld(), below.down()).getMax(Direction.Axis.Y));
                double downhill = Math.max(0.0, -getVelocity().y);
                rideSpeed += 0.012 + downhill * 0.018;
                if (forward > 0) rideSpeed += 0.008;
                rideSpeed = Math.min(rideSpeed, 1.35);
                Vec3d horizontal = new Vec3d(look.x, 0, look.z).normalize().multiply(rideSpeed);
                if (sideways != 0) horizontal = horizontal.rotateY((float)(sideways * 0.045));
                setVelocity(horizontal.x, getVelocity().y - 0.035, horizontal.z);
            }
            if (rider.isSneaking()) rideSpeed *= 0.82;
        } else {
            rideSpeed *= 0.94;
        }
        move(MovementType.SELF, getVelocity());
        setVelocity(getVelocity().multiply(0.985, 0.98, 0.985));
        if (horizontalCollision) rideSpeed *= 0.65;
    }

    @Override public void onPlayerCollision(PlayerEntity player) {
        if (!getWorld().isClient && !hasPassengers() && player.isSneaking()) player.startRiding(this);
    }

    @Override protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("PlushkaColor")) dataTracker.set(COLOR, nbt.getInt("PlushkaColor"));
        rideSpeed = nbt.getDouble("RideSpeed");
    }
    @Override protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("PlushkaColor", dataTracker.get(COLOR));
        nbt.putDouble("RideSpeed", rideSpeed);
    }
    @Override public Item getPickBlockStack() {
        return PlushkaCraft.PLUSHKAS[getColor().getId()];
    }
}
