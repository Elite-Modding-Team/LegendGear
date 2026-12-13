package mod.emt.legendgear.client.render;

import org.jetbrains.annotations.NotNull;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.entity.LGEntityHookshot;
import mod.emt.legendgear.item.LGItemHookshot;

@SideOnly(Side.CLIENT)
public class LGRenderHookshot extends Render<LGEntityHookshot>
{
    private static final ResourceLocation BARB_TEXTURE = new ResourceLocation(LegendGear.MOD_ID, "textures/items/hookshot_barb.png");

    public LGRenderHookshot(RenderManager renderManager)
    {
        super(renderManager);
    }

    @Override
    public void doRender(LGEntityHookshot entity, double x, double y, double z, float entityYaw, float partialTicks)
    {
        EntityPlayer player = entity.shooter;
        if (player == null || !(player.getHeldItemMainhand().getItem() instanceof LGItemHookshot))
        {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        boolean firstPerson = player == mc.player && mc.gameSettings.thirdPersonView == 0;
        Vec3d hook = interpolate(entity, partialTicks);
        Vec3d body = interpolate(player, partialTicks);
        Vec3d eyes = body.add(0.0D, player.getEyeHeight(), 0.0D);
        int side = player.getPrimaryHand() == EnumHandSide.RIGHT ? 1 : -1;
        Vec3d hand;

        if (firstPerson)
        {
            float fov = mc.gameSettings.fovSetting / 100.0F;
            float yaw = player.prevRotationYaw + MathHelper.wrapDegrees(player.rotationYaw - player.prevRotationYaw) * partialTicks;
            float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
            hand = eyes.add(new Vec3d(-side * 0.5D * fov, -0.1D * fov, 0.4D).rotatePitch(-pitch * 0.017453292F).rotateYaw(-yaw * 0.017453292F));
        }
        else
        {
            float yaw = (player.prevRenderYawOffset + MathHelper.wrapDegrees(player.renderYawOffset - player.prevRenderYawOffset) * partialTicks) * 0.017453292F;
            hand = body.add(-MathHelper.cos(yaw) * side * 0.35D - MathHelper.sin(yaw) * 0.8D, player.getEyeHeight() - 0.8D - (player.isSneaking() ? 0.1875D : 0.0D), -MathHelper.sin(yaw) * side * 0.35D + MathHelper.cos(yaw) * 0.8D);
        }

        double barbOffset = entity.getHookState() == LGEntityHookshot.ANCHORED_BLOCK || entity.getHookState() == LGEntityHookshot.ANCHORED_ENTITY ? 0.0D : 0.25D;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + barbOffset, z);
        GlStateManager.scale(0.8F, 0.8F, 0.8F);
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawBarb();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();

        Vec3d delta = hand.subtract(hook.add(0.0D, barbOffset, 0.0D));
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(x, y + barbOffset, z).color(0, 0, 0, 255).endVertex();
        buffer.pos(x + delta.x, y + barbOffset + delta.y, z + delta.z).color(0, 0, 0, 255).endVertex();
        tessellator.draw();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    private Vec3d interpolate(Entity entity, float partialTicks)
    {
        return new Vec3d(entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks, entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks, entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(@NotNull LGEntityHookshot entity)
    {
        return BARB_TEXTURE;
    }

    private void drawBarb()
    {
        Minecraft.getMinecraft().getTextureManager().bindTexture(BARB_TEXTURE);

        float minU = 0.0F;
        float maxU = 1.0F;
        float minV = 0.0F;
        float maxV = 1.0F;

        GlStateManager.rotate(180.0F - renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((Minecraft.getMinecraft().gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F) * -renderManager.playerViewX, 1.0F, 0.0F, 0.0F);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);

        float size = 0.5F;
        buffer.pos(-size, -size, 0).tex(maxU, maxV).endVertex();
        buffer.pos(size, -size, 0).tex(minU, maxV).endVertex();
        buffer.pos(size, size, 0).tex(minU, minV).endVertex();
        buffer.pos(-size, size, 0).tex(maxU, minV).endVertex();

        tessellator.draw();
    }

    public static class Factory implements IRenderFactory<LGEntityHookshot>
    {
        @Override
        public Render<? super LGEntityHookshot> createRenderFor(RenderManager manager)
        {
            return new LGRenderHookshot(manager);
        }
    }
}
