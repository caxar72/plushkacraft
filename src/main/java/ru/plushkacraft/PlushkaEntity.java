package ru.plushkacraft;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.DyeColor;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PlushkaEntity extends Entity {
    public static EntityType<PlushkaEntity> TYPE;

    private static final TrackedData<String> COLOR =
            DataTracker.registerData(PlushkaEntity.class, TrackedDataHandlerRegistry.STRING);

    private double rideSpeed = 0.0;

    public static void register() {
        RegistryKey<EntityType<?>> key =
                RegistryKey.of(RegistryKeys.ENTITY_TYPE, PlushkaCraft.id("plushka"));

        TYPE = Registry.register(Registries.ENTITY_TYPE, PlushkaCraft.id("plushka"),
                EntityType.Builder.<PlushkaEntity>create(PlushkaEntity::new, SpawnGroup.MISC)
                        .dimensions(1.15f, 0.35f)
                        .maxTrackingRange(10)
                        .trackingTickInterval(2)
                        .build(key));
    }

    public PlushkaEntity(EntityType<? extends PlushkaEntity> type, World world) {
        super(type, world);
    }

    public PlushkaEntity(World world, double x, double y, double z, DyeColor color) {
        this(TYPE, world);
        setPosition(x, y, z);
        dataTracker.set(COLOR, color.getId());
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(COLOR, DyeColor.RED.getId());
    }

    public DyeColor getColor() {
        return DyeColor.byId(dataTracker.get(COLOR), DyeColor.RED);
    }

    public static boolean isSnowyBiome(World world, BlockPos pos) {
        return world.getBiome(pos).getKey()
                .map(key -> {
                    String path = key.getValue().getPath();
                    return path.contains("snow") || path.contains("frozen")
                            || path.contains("ice") || path.contains("grove")
                            || path.contains("taiga") || path.contains("peaks");
                }).orElse(false);
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        // The inflatable tube is intentionally indestructible.
        return false;
    }

    @Override
    public boolean canAddPassenger(Entity passenger) {
        return getPassengerList().isEmpty() && passenger instanceof PlayerEntity;
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved() || getEntityWorld().isClient()) return;

        if (hasPassengers() && isSnowyBiome(getEntityWorld(),
                BlockPos.ofFloored(getX(), getY(), getZ()))) {
            Entity rider = getFirstPassenger();
            Vec3d look = rider.getRotationVector();
            Vec3d horizontalLook = new Vec3d(look.x, 0, look.z);

            if (horizontalLook.lengthSquared() > 0.0001) {
                horizontalLook = horizontalLook.normalize();
            }

            BlockPos under = BlockPos.ofFloored(getX(), getY() - 0.15, getZ());
            boolean snowUnder = isSnowBlock(getEntityWorld(), under);
            double downhillBoost = Math.max(0.0, -getVelocity().y) * 0.06;

            if (snowUnder) {
                rideSpeed += 0.006 + downhillBoost;
                rideSpeed = Math.min(rideSpeed, 1.25);
                Vec3d horizontal = horizontalLook.multiply(rideSpeed);
                setVelocity(horizontal.x, Math.max(getVelocity().y - 0.025, -0.35), horizontal.z);
            } else {
                rideSpeed *= 0.80;
                setVelocity(getVelocity().multiply(0.75, 1.0, 0.75));
            }

            if (rider.isSneaking()) {
                rideSpeed *= 0.78;
                setVelocity(getVelocity().multiply(0.82, 1.0, 0.82));
            }
        } else {
            rideSpeed *= 0.92;
        }

        move(MovementType.SELF, getVelocity());
        setVelocity(getVelocity().multiply(0.985, 0.98, 0.985));
        if (horizontalCollision) rideSpeed *= 0.55;
    }

    private static boolean isSnowBlock(World world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.SNOW_BLOCK)
                || world.getBlockState(pos).isOf(Blocks.SNOW)
                || world.getBlockState(pos).isOf(Blocks.POWDER_SNOW)
                || world.getBlockState(pos).isOf(Blocks.ICE)
                || world.getBlockState(pos).isOf(Blocks.PACKED_ICE)
                || world.getBlockState(pos).isOf(Blocks.BLUE_ICE);
    }

    /** ПКМ по установленной плюшке сажает игрока; Shift больше не обязателен. */
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hasPassengers()) {
            return ActionResult.PASS;
        }
        if (!getEntityWorld().isClient()) {
            player.startRiding(this);
        }
        return ActionResult.SUCCESS;
    }

    /** Для удобства можно также сесть, подойдя и нажав Shift. */
    @Override
    public void onPlayerCollision(PlayerEntity player) {
        if (!getEntityWorld().isClient() && !hasPassengers() && player.isSneaking()) {
            player.startRiding(this);
        }
    }

    @Override
    protected void readCustomData(ReadView view) {
        dataTracker.set(COLOR, view.getString("PlushkaColor", DyeColor.RED.getId()));
        rideSpeed = view.getDouble("RideSpeed", 0.0);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        view.putString("PlushkaColor", dataTracker.get(COLOR));
        view.putDouble("RideSpeed", rideSpeed);
    }

    @Override
    public ItemStack getPickBlockStack() {
        Item item = PlushkaCraft.PLUSHKAS[getColor().getIndex()];
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }
}
