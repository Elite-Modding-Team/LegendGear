package mod.emt.legendgear.event;

import com.expandedevents.api.event.entity.player.PlayerPickupArrowEvent;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.mixins.EntityArrowAccessor;
import mod.emt.legendgear.util.QuiverHelper;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;

import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGQuiverEvent
{
    @SubscribeEvent
    public static void onArrowPickup(EntityItemPickupEvent event)
    {
        EntityPlayer player = event.getEntityPlayer();
        ItemStack stack = event.getItem().getItem();

        if (player.world.isRemote)
        {
            return;
        }

        int collected = QuiverHelper.collectAmmo(player, stack);

        if (collected > 0)
        {
            player.world.playSound(null, player.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.2F, 0.4F);

            if (stack.isEmpty())
            {
                event.setResult(Event.Result.ALLOW);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onProjectilePickup(PlayerPickupArrowEvent event)
    {
        EntityPlayer player = event.getEntityPlayer();
        EntityArrow arrow = event.getEntityArrow();

        if (player.world.isRemote || arrow.isDead)
        {
            return;
        }

        if (event.getPickupStatus() != EntityArrow.PickupStatus.ALLOWED)
        {
            return;
        }

        ItemStack ammo = ((EntityArrowAccessor) arrow).legendgear$getArrowStack();

        if (QuiverHelper.collectAmmo(player, ammo) > 0)
        {
            player.onItemPickup(arrow, 1);
            arrow.setDead();
            event.setCanceled(true);
        }
    }
}