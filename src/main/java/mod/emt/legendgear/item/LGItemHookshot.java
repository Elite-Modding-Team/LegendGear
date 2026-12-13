package mod.emt.legendgear.item;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.entity.LGEntityHookshot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

public class LGItemHookshot extends Item
{
    private static final String NBT_CAST = "cast";
    private static final ResourceLocation RL_CAST = new ResourceLocation(LegendGear.MOD_ID, NBT_CAST);
    public static boolean isCast(ItemStack stack)
    {
        NBTTagCompound nbt = stack.getTagCompound();
        return nbt != null && !stack.isEmpty() && stack.hasTagCompound() && nbt.getBoolean(NBT_CAST);
    }

    public static void setCast(ItemStack stack, boolean cast)
    {
        if (stack.isEmpty() || !(stack.getItem() instanceof LGItemHookshot))
        {
            return;
        }

        NBTTagCompound tag = stack.getTagCompound();
        if (cast)
        {
            if (tag == null)
            {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }

            tag.setBoolean(NBT_CAST, true);
        }
        else if (tag != null)
        {
            tag.removeTag(NBT_CAST);
            if (tag.isEmpty())
            {
                stack.setTagCompound(null);
            }
        }
    }

    public LGItemHookshot()
    {
        setMaxDamage(256);
        setMaxStackSize(1);
        setFull3D();
        addPropertyOverride(RL_CAST, (stack, world, entity) -> isCast(stack) ? 1.0F : 0.0F);
    }

    private LGEntityHookshot findHook(World world, EntityPlayer player)
    {
        for (Entity e : world.loadedEntityList)
        {
            if (e instanceof LGEntityHookshot && !e.isDead && ((LGEntityHookshot) e).shooter == player)
            {
                return (LGEntityHookshot) e;
            }
        }

        return null;
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(@NotNull World world, EntityPlayer player, @NotNull EnumHand hand)
    {
        ItemStack stack = player.getHeldItem(hand);
        if (hand != EnumHand.MAIN_HAND)
        {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }

        LGEntityHookshot active = findHook(world, player);
        if (active != null || (world.isRemote && isCast(stack)))
        {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }

        if (player.isRiding() || player.isSpectator())
        {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }

        if (world.isRemote)
        {
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }

        setCast(stack, false);

        LGEntityHookshot hook = new LGEntityHookshot(world, player);
        hook.shootHookshot(player.rotationPitch, player.rotationYaw, LGEntityHookshot.fireSpeed, 0.0F);
        if (world.spawnEntity(hook))
        {
            stack.damageItem(1, player);
            if (stack.isEmpty())
            {
                hook.setDead();
            }
            else
            {
                setCast(stack, true);
            }

            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1.0F, 0.25F);
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public void onUpdate(@NotNull ItemStack stack, @NotNull World world, @NotNull Entity entity, int slot, boolean selected)
    {
        super.onUpdate(stack, world, entity, slot, selected);
        if (world.isRemote || !isCast(stack))
        {
            return;
        }

        if (!(entity instanceof EntityPlayer))
        {
            setCast(stack, false);
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        LGEntityHookshot hook = findHook(world, player);

        if (!selected || player.getHeldItemMainhand() != stack || hook == null || !hook.ownsStack(stack))
        {
            if (hook != null && hook.ownsStack(stack) && (!selected || player.getHeldItemMainhand() != stack))
            {
                hook.cancel();
            }

            setCast(stack, false);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isFull3D()
    {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldRotateAroundWhenRendering()
    {
        return true;
    }
}
