package mod.emt.legendgear.event;

import mod.emt.legendgear.network.LGPacketHandler;
import mod.emt.legendgear.network.LGPacketPhoenixActivation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import baubles.api.BaublesApi;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.init.LGSoundEvents;
import mod.emt.legendgear.util.InventoryHelper;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGPhoenixFeatherEvent
{
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void phoenixEffect(LivingDeathEvent event)
    {
        if (!event.getEntityLiving().getEntityWorld().isRemote && event.getEntityLiving() instanceof EntityPlayer)
        {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            int slot = BaublesApi.isBaubleEquipped(player, LGItems.PHOENIX_CHARM);

            // Phoenix Feather
            if (InventoryHelper.deleteFirstMatchingItemStack(player, LGItems.PHOENIX_FEATHER))
            {
                activatePhoenix(player, false);
                event.setCanceled(true);
            }
            // Phoenix Charm
            else if (slot > 5)
            {
                BaublesApi.getBaublesHandler(player).extractItem(slot, 1, false);
                activatePhoenix(player, true);
                event.setCanceled(true);
            }
        }
    }

    private static void activatePhoenix(EntityPlayer player, boolean charm)
    {
        player.setHealth(1);
        player.hurtResistantTime = 65;
        player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 28, 3));
        player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 65, 4));
        player.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 65, 0));
        player.removePotionEffect(MobEffects.POISON);
        player.removePotionEffect(MobEffects.WITHER);
        player.setFire(3);
        player.getEntityWorld().playSound(null, player.getPosition(), LGSoundEvents.ITEM_PHOENIX_FEATHER_ACTIVATE.getSoundEvent(), SoundCategory.PLAYERS, 2.5F, 1.0F);
        player.getEntityWorld().playSound(null, player.getPosition(), LGSoundEvents.ITEM_PHOENIX_FEATHER_REVIVE.getSoundEvent(), SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.getEntityWorld().playSound(null, player.getPosition(), LGSoundEvents.ITEM_PHOENIX_FEATHER_USE.getSoundEvent(), SoundCategory.PLAYERS, 0.8F, 1.0F);

        if (player instanceof EntityPlayerMP)
        {
            WorldServer world = (WorldServer) player.world;
            world.spawnParticle(EnumParticleTypes.LAVA, player.posX, player.posY + player.height * 0.5D, player.posZ, 30, 0.5D, 0.75D, 0.5D, 0.2D);
            LGPacketHandler.INSTANCE.sendTo(new LGPacketPhoenixActivation(charm), (EntityPlayerMP) player);
        }
    }
}
