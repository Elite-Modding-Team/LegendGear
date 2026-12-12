package mod.emt.legendgear.util;

import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.item.LGItemQuiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class QuiverHelper
{
    private static final Map<ItemStack, ItemStack> AMMO = Collections.synchronizedMap(new WeakHashMap<>());

    public static ItemStack findNonFullQuiver(EntityPlayer player)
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

    public static ItemStack findNonEmptyQuiver(EntityPlayer player)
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

    public static ItemStack findAmmo(EntityPlayer player)
    {
        ItemStack quiver = findNonEmptyQuiver(player);

        if (quiver.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        ItemStack ammo = new ItemStack(Items.ARROW);
        AMMO.put(ammo, quiver);
        return ammo;
    }

    public static void consumeAmmo(EntityPlayer player, ItemStack ammo, int amount)
    {
        ItemStack quiver = AMMO.remove(ammo);
        if (quiver == null || player.world.isRemote || player.capabilities.isCreativeMode || amount <= 0)
        {
            return;
        }

        if (quiver.isEmpty() || quiver.getItem() != LGItems.QUIVER)
        {
            return;
        }

        boolean present = false;
        for (ItemStack stack : player.inventory.mainInventory)
        {
            if (stack == quiver)
            {
                present = true;
                break;
            }
        }

        if (!present)
        {
            return;
        }

        LGItemQuiver.setArrowCount(quiver, LGItemQuiver.getArrowCount(quiver) - amount);
        quiver.setAnimationsToGo(5);
        player.inventory.markDirty();
    }

    public static int collectAmmo(EntityPlayer player, ItemStack ammo)
    {
        if (player.world.isRemote || ammo.isEmpty() || ammo.getItem() != Items.ARROW || ammo.hasTagCompound())
        {
            return 0;
        }

        int collected = 0;

        while (!ammo.isEmpty())
        {
            ItemStack quiver = findNonFullQuiver(player);

            if (quiver.isEmpty())
            {
                break;
            }

            int count = LGItemQuiver.getArrowCount(quiver);
            int space = LGItemQuiver.getCapacity() - count;
            int amount = Math.min(ammo.getCount(), space);

            if (amount <= 0)
            {
                break;
            }

            LGItemQuiver.setArrowCount(quiver, count + amount);
            quiver.setAnimationsToGo(5);
            ammo.shrink(amount);
            collected += amount;
        }

        if (collected > 0)
        {
            player.inventory.markDirty();
        }

        return collected;
    }
}