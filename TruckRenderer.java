package smuggle;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class TruckRenderer extends EntityRenderer<TruckEntity> {
    private final BlockRenderManager blocks;

    public TruckRenderer(EntityRendererFactory.Context context) {
        super(context);
        blocks = context.getBlockRenderManager();
    }

    @Override
    public void render(TruckEntity truck, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        // frame, cabin, tank
        box(Blocks.GRAY_CONCRETE, 0, 0.5f, 0, 1.6f, 0.3f, 3.6f, matrices, consumers, light);
        box(Blocks.RED_CONCRETE, 0, 0.8f, 1.2f, 1.8f, 1.1f, 1.2f, matrices, consumers, light);
        box(Blocks.IRON_BLOCK, 0, 0.8f, -0.6f, 1.4f, 1.2f, 2.2f, matrices, consumers, light);
        for (float x : new float[]{-0.9f, 0.9f}) {
            for (float z : new float[]{-1.2f, 1.2f}) {
                box(Blocks.BLACK_CONCRETE, x, 0, z, 0.35f, 0.75f, 0.75f, matrices, consumers, light);
            }
        }
        matrices.pop();
        super.render(truck, yaw, tickDelta, matrices, consumers, light);
    }

    private void box(Block block, float x, float y, float z, float sx, float sy, float sz,
                     MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        matrices.push();
        matrices.translate(x - sx / 2, y, z - sz / 2);
        matrices.scale(sx, sy, sz);
        blocks.renderBlockAsEntity(block.getDefaultState(), matrices, consumers, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(TruckEntity truck) {
        return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
    }
}
