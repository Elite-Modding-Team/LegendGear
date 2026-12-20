package mod.emt.legendgear.event;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.augment.MedallionAugmentRegistry;
import mod.emt.legendgear.util.MedallionAugmentHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@SuppressWarnings("deprecation")
@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID, value = Side.CLIENT)
public class LGAugmentTooltipEvent
{
    @SubscribeEvent
    public static void tooltipEvent(ItemTooltipEvent event)
    {
        try
        {
            ItemStack stack = event.getItemStack();
            if (stack != null && !stack.isEmpty())
            {
                String medallionKey = MedallionAugmentHelper.getAugment(stack);
                if (medallionKey != null)
                {
                    String translationKey = "augment.legendgear." + medallionKey;
                    String tooltipLine;

                    if (I18n.canTranslate(translationKey))
                    {
                        String localizedName = I18n.translateToLocal(translationKey);
                        tooltipLine = TextFormatting.GOLD + localizedName;
                    } else
                    {
                        tooltipLine = TextFormatting.RED + "Missing Lang: " + translationKey;
                    }

                    if (MedallionAugmentRegistry.getAugmentIcon(medallionKey) != null)
                    {
                        tooltipLine = "   " + tooltipLine;
                    }

                    event.getToolTip().add(1, tooltipLine);
                }
            }
        } catch (Exception ignored)
        {
        }
    }

    @SubscribeEvent
    public static void renderTooltipEvent(RenderTooltipEvent.PostText event)
    {
        ItemStack stack = event.getStack();
        if (stack != null && !stack.isEmpty())
        {
            String medallionKey = MedallionAugmentHelper.getAugment(stack);
            if (medallionKey != null)
            {
                ResourceLocation texture = MedallionAugmentRegistry.getAugmentIcon(medallionKey);
                if (texture != null)
                {
                    Minecraft mc = Minecraft.getMinecraft();
                    int itemX = event.getX();
                    int itemY = event.getY() + 11;
                    GlStateManager.pushMatrix();
                    GlStateManager.disableLighting();
                    GlStateManager.enableBlend();
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    mc.getTextureManager().bindTexture(texture);
                    Gui.drawModalRectWithCustomSizedTexture(itemX, itemY, 0.0F, 0.0F, 8, 8, 8.0F, 8.0F);
                    GlStateManager.disableBlend();
                    GlStateManager.popMatrix();
                }
            }
        }
    }
}