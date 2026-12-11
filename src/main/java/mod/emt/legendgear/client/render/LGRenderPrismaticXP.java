package mod.emt.legendgear.client.render;

import mod.emt.legendgear.LegendGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import mod.emt.legendgear.util.Rainbow;
import org.jetbrains.annotations.NotNull;

@SideOnly(Side.CLIENT)
public class LGRenderPrismaticXP extends Render<EntityXPOrb>
{
    private static final ResourceLocation TEXTURE = new ResourceLocation(LegendGear.MOD_ID + ":textures/misc/xp_orb.png");

    public LGRenderPrismaticXP(RenderManager renderManager)
    {
        super(renderManager);
        this.shadowSize = 0.15F;
        this.shadowOpaque = 0.75F;
    }

    @Override
    public void doRender(@NotNull EntityXPOrb orb, double x, double y, double z, float entityYaw, float partialTicks)
    {
        if (this.renderOutlines)
        {
            return;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y + 0.1D, z);

        this.bindEntityTexture(orb);
        int frame = orb.getTextureByXP();
        float uMin = (frame % 4) * 0.25F;
        float uMax = uMin + 0.25F;
        float vMin = (frame / 4) * 0.25F;
        float vMax = vMin + 0.25F;
        double orbX = orb.lastTickPosX + (orb.posX - orb.lastTickPosX) * partialTicks;
        double orbZ = orb.lastTickPosZ + (orb.posZ - orb.lastTickPosZ) * partialTicks;
        float phase = (float) ((Minecraft.getSystemTime() % 1000L) / 1000.0F + (orbX + orbZ) * 0.05D);
        int color = Rainbow.getColor(phase);
        int r = (color >> 16) & 255;
        int g = (color >> 8) & 255;
        int b = color & 255;
        float previousLightX = OpenGlHelper.lastBrightnessX;
        float previousLightY = OpenGlHelper.lastBrightnessY;

        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.rotate(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((this.renderManager.options.thirdPersonView == 2 ? -1.0F : 1.0F) * -this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(0.3F, 0.3F, 0.3F);
        GlStateManager.disableLighting();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buffer = tess.getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
        buffer.pos(-0.5D, -0.25D, 0.0D).tex(uMin, vMax).color(r, g, b, 255).normal(0.0F, 1.0F, 0.0F).endVertex();
        buffer.pos( 0.5D, -0.25D, 0.0D).tex(uMax, vMax).color(r, g, b, 255).normal(0.0F, 1.0F, 0.0F).endVertex();
        buffer.pos( 0.5D,  0.75D, 0.0D).tex(uMax, vMin).color(r, g, b, 255).normal(0.0F, 1.0F, 0.0F).endVertex();
        buffer.pos(-0.5D,  0.75D, 0.0D).tex(uMin, vMin).color(r, g, b, 255).normal(0.0F, 1.0F, 0.0F).endVertex();
        tess.draw();
        GlStateManager.enableLighting();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, previousLightX, previousLightY);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();

        super.doRender(orb, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(@NotNull EntityXPOrb orb)
    {
        return TEXTURE;
    }
}