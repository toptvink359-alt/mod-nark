package smuggle;

import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TruckItem extends Item {
    public TruckItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (!world.isClient) {
            TruckEntity truck = SmuggleMod.TRUCK.create(world);
            if (truck == null) return ActionResult.FAIL;
            BlockPos pos = context.getBlockPos().offset(context.getSide());
            truck.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                    context.getPlayerYaw(), 0.0f);
            world.spawnEntity(truck);
            context.getStack().decrement(1);
        }
        return ActionResult.success(world.isClient);
    }
}
