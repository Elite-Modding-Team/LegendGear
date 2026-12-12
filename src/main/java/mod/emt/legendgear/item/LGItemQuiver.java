package mod.emt.legendgear.item;

import javax.annotation.Nullable;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.util.List;

import mod.emt.legendgear.config.LGConfig;
import mod.emt.legendgear.util.TooltipHelper;
import org.jetbrains.annotations.NotNull;

// TODO: Config list for additional bows to put?
public class LGItemQuiver extends Item
{
    public LGItemQuiver()
    {
        super();
        setMaxStackSize(1);
        setMaxDamage(0);
        setHasSubtypes(true);
    }

    public static int getCapacity()
    {
        return LGConfig.GENERAL_SETTINGS.quiverCapacity;
    }

    public static int getArrowCount(ItemStack stack)
    {
        return Math.max(0, Math.min(stack.getMetadata(), getCapacity()));
    }

    public static void setArrowCount(ItemStack stack, int count)
    {
        stack.setItemDamage(Math.max(0, Math.min(count, getCapacity())));
    }

    @Override
    public int getMetadata(int damage)
    {
        return damage;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, @NotNull EnumHand hand)
    {
        ItemStack quiverStack = player.getHeldItem(hand);

        if (world.isRemote)
        {
            return new ActionResult<>(EnumActionResult.SUCCESS, quiverStack);
        }

        int count = getArrowCount(quiverStack);
        if (!player.isSneaking())
        {
            int space = getCapacity() - count;

            if (space <= 0)
            {
                return new ActionResult<>(EnumActionResult.PASS, quiverStack);
            }

            NonNullList<ItemStack> inventory = player.inventory.mainInventory;
            for (int i = 0; i < inventory.size(); i++)
            {
                ItemStack stack = inventory.get(i);
                if (!stack.isEmpty() && stack.getItem() == Items.ARROW && !stack.hasTagCompound())
                {
                    int amount = Math.min(stack.getCount(), space);

                    setArrowCount(quiverStack, count + amount);
                    stack.shrink(amount);

                    if (stack.isEmpty())
                    {
                        inventory.set(i, ItemStack.EMPTY);
                    }

                    quiverStack.setAnimationsToGo(5);
                    player.inventory.markDirty();

                    return new ActionResult<>(EnumActionResult.SUCCESS, quiverStack);
                }
            }
        }
        else
        {
            int amount = Math.min(count, Items.ARROW.getItemStackLimit());
            if (amount > 0)
            {
                ItemStack arrows = new ItemStack(Items.ARROW, amount);
                player.inventory.addItemStackToInventory(arrows);
                int inserted = amount - arrows.getCount();

                if (inserted > 0)
                {
                    setArrowCount(quiverStack, count - inserted);
                    quiverStack.setAnimationsToGo(5);
                    player.inventory.markDirty();
                    world.playSound(null, player.getPosition(), SoundEvents.ENTITY_IRONGOLEM_ATTACK, SoundCategory.PLAYERS, 0.4F, 0.9F + player.getRNG().nextFloat() / 2.0F);
                    world.playSound(null, player.getPosition(), SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.PLAYERS, 0.4F, 0.1F + player.getRNG().nextFloat() / 2.0F);
                    return new ActionResult<>(EnumActionResult.SUCCESS, quiverStack);
                }
            }
        }

        return new ActionResult<>(EnumActionResult.PASS, quiverStack);
    }

    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, @NotNull ITooltipFlag flag)
    {
        TooltipHelper.addWrappedTooltip(tooltip, TextFormatting.GRAY, I18n.format("tooltip.legendgear.quiver"));
        tooltip.add("");
        tooltip.add(I18n.format("tooltip.legendgear.arrows") + ": " + getArrowCount(stack) + " / " + getCapacity());
    }

    @Override
    public void getSubItems(@NotNull CreativeTabs tab, @NotNull NonNullList<ItemStack> items)
    {
        if (isInCreativeTab(tab))
        {
            items.add(new ItemStack(this, 1, 0));
            items.add(new ItemStack(this, 1, getCapacity()));
        }
    }
}