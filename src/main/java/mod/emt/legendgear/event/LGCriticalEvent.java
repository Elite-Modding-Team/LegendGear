package mod.emt.legendgear.event;

import mod.emt.legendgear.augment.AugmentEnderMedallion;
import mod.emt.legendgear.util.MedallionAugmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.init.LGSoundEvents;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGCriticalEvent {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCriticalHit(CriticalHitEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        World world = entity.getEntityWorld();
        EntityPlayer player = event.getEntityPlayer();
        ItemStack mainhand = player.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND);
        MedallionAugmentHelper data = MedallionAugmentHelper.getPlayer(player);

        // Ender Medallion critical hit
        // Also increase critical hit damage from 1.5x to 2x
        if (data.getRecallTime() > 0) {
            world.playSound(null, entity.getPosition(), LGSoundEvents.RANDOM_SWORD_SLASH.getSoundEvent(), SoundCategory.PLAYERS, 0.6F, 1.3F + world.rand.nextFloat() * 0.4F);
            event.setResult(Result.ALLOW);
            event.setDamageModifier(2.0F);
            if (!world.isRemote) {
                AugmentEnderMedallion.bamf((EntityPlayerMP) player, data.getRecallX(), data.getRecallY(), data.getRecallZ(), false, true);
                data.clearRecall();
            }
        }
        // 50% chance for the Starglass Sword to cause a critical hit
        // Also increase critical hit damage from 1.5x to 2x
        else if (mainhand.getItem() == LGItems.STARGLASS_SWORD) {
            if (world.rand.nextDouble() <= 0.5D) {
                event.setResult(Result.ALLOW);
            }

            if (event.getResult() == Result.ALLOW || (event.getResult() == Result.DEFAULT && event.isVanillaCritical())) {
                event.setDamageModifier(2.0F);
                world.playSound(null, entity.getPosition(), LGSoundEvents.RANDOM_SWORD_SLASH.getSoundEvent(), SoundCategory.PLAYERS, 0.6F, 1.3F + world.rand.nextFloat() * 0.4F);
            }
        }
    }
}
