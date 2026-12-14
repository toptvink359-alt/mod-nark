package smuggle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CustomsBlock extends Block {
    public CustomsBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            List<TruckEntity> trucks = world.getEntitiesByClass(TruckEntity.class, new Box(pos).expand(8), t -> true);
            if (trucks.isEmpty()) {
                player.sendMessage(Text.translatable("customs.smuggle.no_truck"), false);
            } else {
                TruckEntity truck = trucks.get(0);
                List<Integer> order = new ArrayList<>(List.of(0, 1, 2, 3));
                Collections.shuffle(order);
                boolean found = false;
                for (int i : order.subList(0, 2)) {
                    player.sendMessage(Text.translatable("customs.smuggle.check",
                            Text.translatable("stash.smuggle." + TruckEntity.NAMES[i])), false);
                    found |= truck.stashes[i].containsAny(Set.of(SmuggleMod.BLUE_CRYSTAL, SmuggleMod.LIQUID_CRYSTAL));
                }
                player.sendMessage(Text.translatable(found ? "customs.smuggle.found" : "customs.smuggle.clean"), false);
            }
        }
        return ActionResult.success(world.isClient);
    }
}
