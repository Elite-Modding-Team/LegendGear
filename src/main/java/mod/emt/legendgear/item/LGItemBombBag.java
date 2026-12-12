package mod.emt.legendgear.item;

import javax.annotation.Nullable;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.util.List;

import mod.emt.legendgear.config.LGConfig;
import mod.emt.legendgear.entity.LGEntityBomb;
import mod.emt.legendgear.util.TooltipHelper;
import org.jetbrains.annotations.NotNull;

public class LGItemBombBag extends Item
{
    public LGItemBombBag()
    {
        super();
        setMaxStackSize(1);
        setMaxDamage(0);
        setHasSubtypes(true);
    }

    public static int getCapacity()
    {
        return LGConfig.GENERAL_SETTINGS.bombBagCapacity;
    }

    public static int getBombCount(ItemStack stack)
    {
        return Math.max(0, Math.min(stack.getMetadata(), getCapacity()));
    }

    public static void setBombCount(ItemStack stack, int count)
    {
        stack.setItemDamage(Math.max(0, Math.min(count, getCapacity())));
    }

    @Override
    public int getMetadata(int damage)
    {
        return damage;
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(@NotNull World world, EntityPlayer player, @NotNull EnumHand hand)
    {
        ItemStack bombBagStack = player.getHeldItem(hand);
        int count = getBombCount(bombBagStack);

        if (count <= 0)
        {
            return new ActionResult<>(EnumActionResult.PASS, bombBagStack);
        }

        if (!world.isRemote)
        {
            LGEntityBomb eb = new LGEntityBomb(world, player, 80);

            if (!world.spawnEntity(eb))
            {
                return new ActionResult<>(EnumActionResult.FAIL, bombBagStack);
            }

            if (!player.capabilities.isCreativeMode)
            {
                setBombCount(bombBagStack, count - 1);
            }
        }

        world.playSound(player, player.getPosition(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        player.swingArm(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, bombBagStack);
    }

    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, @NotNull ITooltipFlag flag)
    {
        TooltipHelper.addWrappedTooltip(tooltip, TextFormatting.GRAY, I18n.format("tooltip.legendgear.bomb_bag"));
        tooltip.add("");
        tooltip.add(I18n.format("tooltip.legendgear.bombs") + ": " + getBombCount(stack) + " / " + getCapacity());
    }

    @Override
    public boolean onLeftClickEntity(@NotNull ItemStack stack, @NotNull EntityPlayer player, @NotNull Entity entity)
    {
        if (entity instanceof LGEntityBomb)
        {
            ((LGEntityBomb) entity).fizzle();
            return true;
        }
        return super.onLeftClickEntity(stack, player, entity);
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