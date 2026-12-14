package smuggle;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TruckEntity extends PathAwareEntity {
    public static final String[] NAMES = {"wheels", "tank", "seat", "rear"};
    public final SimpleInventory[] stashes = new SimpleInventory[NAMES.length];

    public TruckEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        for (int i = 0; i < stashes.length; i++) stashes[i] = new SimpleInventory(9);
        setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0);
    }

    @Override
    public ActionResult interactAt(PlayerEntity player, Vec3d hitPos, Hand hand) {
        if (player.isSneaking()) {
            if (!getWorld().isClient) {
                // local z points forward, y is height above the ground
                Vec3d local = hitPos.rotateY(getYaw() * MathHelper.RADIANS_PER_DEGREE);
                int i = local.y < 0.6 ? 0 : local.z > 0.5 ? 2 : local.z < -0.9 ? 3 : 1;
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> new GenericContainerScreenHandler(
                                ScreenHandlerType.GENERIC_9X1, syncId, inv, stashes[i], 1),
                        Text.translatable("stash.smuggle." + NAMES[i])));
            }
            return ActionResult.success(getWorld().isClient);
        }
        if (!hasPassengers()) {
            if (!getWorld().isClient) player.startRiding(this);
            return ActionResult.success(getWorld().isClient);
        }
        return ActionResult.PASS;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof PlayerEntity player ? player : null;
    }

    @Override
    protected void tickControlled(PlayerEntity player, Vec3d input) {
        super.tickControlled(player, input);
        setRotation(getYaw() - player.sidewaysSpeed * 4.0f, 0.0f);
        prevYaw = bodyYaw = headYaw = getYaw();
    }

    @Override
    protected Vec3d getControlledMovementInput(PlayerEntity player, Vec3d input) {
        double forward = player.forwardSpeed > 0 ? 1.0 : player.forwardSpeed < 0 ? -0.4 : 0.0;
        return new Vec3d(0.0, 0.0, forward);
    }

    @Override
    protected float getSaddledSpeed(PlayerEntity player) {
        return (float) getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3d(0.0, 1.9, 0.9).rotateY(-getYaw() * MathHelper.RADIANS_PER_DEGREE);
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    protected void dropInventory() {
        super.dropInventory();
        for (SimpleInventory stash : stashes) ItemScatterer.spawn(getWorld(), this, stash);
        dropStack(new ItemStack(SmuggleMod.TRUCK_ITEM));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        for (int i = 0; i < stashes.length; i++) {
            nbt.put(NAMES[i], stashes[i].toNbtList(getRegistryManager()));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        for (int i = 0; i < stashes.length; i++) {
            stashes[i].readNbtList(nbt.getList(NAMES[i], NbtElement.COMPOUND_TYPE), getRegistryManager());
        }
    }
}
