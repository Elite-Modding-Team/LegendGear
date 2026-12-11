package mod.emt.legendgear.client.render;

import javax.annotation.Nullable;

import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;
import mod.emt.legendgear.entity.LGEntityEnderBomb;

@SideOnly(Side.CLIENT)
public class LGRenderEnderBomb extends Render<LGEntityEnderBomb>
{
    private static int getAlpha(LGEntityEnderBomb entity, float partialTicks)
    {
        float continuousTime = entity.lifespan_timer - 1 + partialTicks;
        float pulse = (float) Math.sin(continuousTime * 0.4F) * 0.15F + 0.85F;
        float ticksRemaining = entity.EXPAND_TIME + entity.COLLAPSE_TIME - continuousTime;
        float fade = MathHelper.clamp(ticksRemaining / 2.0F, 0.0F, 1.0F);
        return (int) (255 * pulse * fade);
    }

    Random rand = new Random();

    protected LGRenderEnderBomb(RenderManager renderManager)
    {
        super(renderManager);
    }

    @Override
    public void doRender(LGEntityEnderBomb entity, double x, double y, double z, float entityYaw, float partialTicks)
    {
        if (entity.isDead)
        {
            return;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();

        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tess.getBuffer();

        drawRingVertices(entity, bufferbuilder, partialTicks, 30, 13, 53); // #1E0D35
        drawRingVertices(entity, bufferbuilder, partialTicks, 78, 32, 138); // #4E208A
        drawRingVertices(entity, bufferbuilder, partialTicks, 144, 64, 255); // #9040FF

        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();

        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(LGEntityEnderBomb entity)
    {
        return null;
    }

    private void drawRingVertices(LGEntityEnderBomb entity, BufferBuilder buffer, float partialTicks, int r, int g, int b)
    {
        int alpha = getAlpha(entity, partialTicks);
        double radius = getRenderRadius(entity, partialTicks);

        if (radius <= 0 || alpha <= 0) return;

        buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);

        int segments = 12;
        double fuzz = 0.05D * radius;
        double firstX = 0;
        double firstY = 0;
        double firstZ = 0;

        for (int i = 0; i < segments; i++)
        {
            double th = 2.0D * Math.PI * i / segments + radius;
            double x = Math.cos(th) * radius;
            double y = 0.0D;
            double z = Math.sin(th) * radius;

            x += rand.nextGaussian() * fuzz;
            y += rand.nextGaussian() * fuzz;
            z += rand.nextGaussian() * fuzz;

            if (i == 0)
            {
                firstX = x;
                firstY = y;
                firstZ = z;
            }

            buffer.pos(x, y + 0.5D, z).color(r, g, b, alpha).endVertex();
        }

        buffer.pos(firstX, firstY + 0.5D, firstZ).color(r, g, b, alpha).endVertex();
        Tessellator.getInstance().draw();
    }

    private static double getRenderRadius(LGEntityEnderBomb entity, float partialTicks)
    {
        return Math.max(0.0D, entity.prevRadius + (entity.radius - entity.prevRadius) * partialTicks);
    }

    public static class Factory implements IRenderFactory<LGEntityEnderBomb>
    {
        @Override
        public Render<? super LGEntityEnderBomb> createRenderFor(RenderManager manager)
        {
            return new LGRenderEnderBomb(manager);
        }
    }
}
