package mod.emt.legendgear.event;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.item.LGItemQuiver;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGQuiverEvent
{
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDrawBow(ArrowNockEvent event)
    {
        EntityPlayer player = event.getEntityPlayer();
        if (player.capabilities.isCreativeMode)
        {
            return;
        }

        if (event.getAction() != null)
        {
            return;
        }

        ItemStack bow = event.getBow();
        if (bow.getItem() != Items.BOW)
        {
            return;
        }

        ItemStack quiver = findNonEmptyQuiver(player);
        if (quiver.isEmpty())
        {
            return;
        }

        player.setActiveHand(event.getHand());
        event.setAction(new ActionResult<>(EnumActionResult.SUCCESS, bow));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onReleaseBow(ArrowLooseEvent event)
    {
        EntityPlayer player = event.getEntityPlayer();
        World world = event.getWorld();
        ItemStack bow = event.getBow();

        if (player.capabilities.isCreativeMode)
        {
            return;
        }

        if (bow.getItem() != Items.BOW)
        {
            return;
        }

        ItemStack quiver = findNonEmptyQuiver(player);
        if (quiver.isEmpty())
        {
            return;
        }

        event.setCanceled(true);

        float velocity = ItemBow.getArrowVelocity(event.getCharge());
        if (velocity < 0.1F)
        {
            return;
        }

        if (!world.isRemote)
        {
            ItemBow itemBow = (ItemBow) bow.getItem();
            ItemArrow itemArrow = (ItemArrow) Items.ARROW;
            ItemStack ammunition = new ItemStack(Items.ARROW);
            boolean infinite = itemArrow.isInfinite(ammunition, bow, player);
            EntityArrow arrow = itemArrow.createArrow(world, ammunition, player);

            arrow = itemBow.customizeArrow(arrow);
            arrow.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, velocity * 3.0F, 1.0F);

            if (velocity == 1.0F)
            {
                arrow.setIsCritical(true);
            }

            int power = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, bow);

            if (power > 0)
            {
                arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
            }

            int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, bow);

            if (punch > 0)
            {
                arrow.setKnockbackStrength(punch);
            }

            if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, bow) > 0)
            {
                arrow.setFire(100);
            }

            if (infinite)
            {
                arrow.pickupStatus = EntityArrow.PickupStatus.CREATIVE_ONLY;
            }

            if (!world.spawnEntity(arrow))
            {
                return;
            }

            bow.damageItem(1, player);

            if (!infinite)
            {
                LGItemQuiver.setArrowCount(quiver, LGItemQuiver.getArrowCount(quiver) - 1);
                quiver.setAnimationsToGo(5);
                player.inventory.markDirty();
            }

            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F / (player.getRNG().nextFloat() * 0.4F + 1.2F) + velocity * 0.5F);
            player.addStat(StatList.getObjectUseStats(itemBow));
        }
    }

    @SubscribeEvent
    public static void onArrowPickup(EntityItemPickupEvent event)
    {
        ItemStack stack = event.getItem().getItem();
        if (stack.getItem() != Items.ARROW)
        {
            return;
        }

        EntityPlayer player = event.getEntityPlayer();

        if (player.world.isRemote)
        {
            return;
        }

        boolean collected = false;
        while (!stack.isEmpty())
        {
            ItemStack quiver = findNonFullQuiver(player);
            if (quiver.isEmpty())
            {
                break;
            }

            int arrowCount = LGItemQuiver.getArrowCount(quiver);
            int space = LGItemQuiver.getCapacity() - arrowCount;
            int amount = Math.min(stack.getCount(), space);

            if (amount <= 0)
            {
                break;
            }

            LGItemQuiver.setArrowCount(quiver, arrowCount + amount);
            quiver.setAnimationsToGo(5);
            stack.shrink(amount);
            collected = true;
        }

        if (collected)
        {
            player.inventory.markDirty();
            player.world.playSound(null, player.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.2F, 0.4F);

            if (stack.isEmpty())
            {
                event.setResult(Event.Result.ALLOW);
            }
        }
    }

    private static ItemStack findNonFullQuiver(EntityPlayer player)
    {
        for (ItemStack stack : player.inventory.mainInventory)
        {
            if (!stack.isEmpty() && stack.getItem() == LGItems.QUIVER && LGItemQuiver.getArrowCount(stack) < LGItemQuiver.getCapacity())
            {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack findNonEmptyQuiver(EntityPlayer player)
    {
        for (ItemStack stack : player.inventory.mainInventory)
        {
            if (!stack.isEmpty() && stack.getItem() == LGItems.QUIVER && LGItemQuiver.getArrowCount(stack) > 0)
            {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }
}