package mod.emt.legendgear.event;

import baubles.api.BaublesApi;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.item.LGItemTitanBand;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID, value = Side.CLIENT)
public class LGTitanBandRenderEvent
{
    @SubscribeEvent
    public static void onRenderPre(RenderLivingEvent.Pre<?> event)
    {
        if (isCarried(event.getEntity()))
        {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0D, LGItemTitanBand.carryOffset, 0.0D);
        }
    }

    @SubscribeEvent
    public static void onRenderPost(RenderLivingEvent.Post<?> event)
    {
        if (isCarried(event.getEntity()))
        {
            GlStateManager.popMatrix();
        }
    }

    private static boolean isCarried(Entity entity)
    {
        if (entity instanceof EntityLiving && entity.getRidingEntity() instanceof EntityPlayer)
        {
            EntityPlayer player = (EntityPlayer) entity.getRidingEntity();
            return BaublesApi.isBaubleEquipped(player, LGItems.TITAN_BAND) >= 0;
        }

        return false;
    }
}