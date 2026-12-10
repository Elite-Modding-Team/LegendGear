package mod.emt.legendgear.event;

import mod.emt.legendgear.config.LGConfig;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.init.LGSoundEvents;
import mod.emt.legendgear.item.LGItemEmeraldPiece;
import mod.emt.legendgear.item.LGItemEmeraldShard;
import mod.emt.legendgear.item.LGItemRecoveryHeart;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGEntityItemPickupEvent
{
    @SubscribeEvent
    public static void onEntityItemPickup(EntityItemPickupEvent event)
    {
        EntityPlayer player = event.getEntityPlayer();
        EntityItem entityItem = event.getItem();
        ItemStack stack = entityItem.getItem();
        Item item = stack.getItem();
        int count = stack.getCount();
        World world = player.getEntityWorld();
        if (item instanceof LGItemRecoveryHeart)
        {
            int healAmount = count * 2;
            if (!LGConfig.GENERAL_SETTINGS.recoveryHeartsHealOnly || player.getHealth() <= player.getMaxHealth() - healAmount)
            {
                stack.shrink(count);
                player.heal(healAmount);
                world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_RECOVERY_HEART_PICKUP.getSoundEvent(), SoundCategory.PLAYERS, 0.75F, 1F);
            }
            event.setCanceled(true);
            return;
        }
        if (!canAccept(player, stack)) return;
        if (item == Items.EMERALD && LGConfig.GENERAL_SETTINGS.emeraldPickupSound)
        {
            world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_EMERALD_DROP_PICKUP_LARGE.getSoundEvent(), SoundCategory.PLAYERS, 0.75F, 1F);
        }
        else if (item instanceof LGItemEmeraldPiece && LGConfig.GENERAL_SETTINGS.emeraldPiecePickupSound)
        {
            world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_EMERALD_DROP_PICKUP_MEDIUM.getSoundEvent(), SoundCategory.PLAYERS, 0.75F, 1F);
        }
        else if (item instanceof LGItemEmeraldShard && LGConfig.GENERAL_SETTINGS.emeraldShardPickupSound)
        {
            world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_EMERALD_DROP_PICKUP_SMALL.getSoundEvent(), SoundCategory.PLAYERS, 0.75F, 1F);
        }
    }

    private static boolean canAccept(EntityPlayer player, ItemStack pickup) {
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack.isEmpty()) return true;
            if (ItemStack.areItemsEqual(stack, pickup) && ItemStack.areItemStackTagsEqual(stack, pickup) && stack.isStackable() && stack.getCount() < Math.min(stack.getMaxStackSize(), player.inventory.getInventoryStackLimit())) {
                return true;
            }
        }
        return false;
    }
}
