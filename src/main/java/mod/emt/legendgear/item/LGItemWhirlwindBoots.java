package mod.emt.legendgear.item;

import javax.annotation.Nullable;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.util.List;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.init.LGSoundEvents;
import mod.emt.legendgear.util.TooltipHelper;
import org.jetbrains.annotations.NotNull;

// TODO: Instead of durability and being able to break, it will recharge with extra wind medallions
public class LGItemWhirlwindBoots extends ItemArmor
{
    protected static final String TEXTURE = new ResourceLocation(LegendGear.MOD_ID, "textures/models/armor/whirlwind_boots.png").toString();

    public LGItemWhirlwindBoots(ArmorMaterial material, int renderIndex)
    {
        super(material, renderIndex, EntityEquipmentSlot.FEET);
        this.setMaxDamage(6000);
    }

    @Override
    public boolean isDamageable()
    {
        return false;
    }

    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, @NotNull ITooltipFlag flags)
    {
        TooltipHelper.addWrappedTooltip(tooltip, TextFormatting.GRAY, I18n.format("tooltip.legendgear.whirlwind_boots"));
    }

    @Override
    public void onArmorTick(@NotNull World world, @NotNull EntityPlayer player, @NotNull ItemStack stack)
    {
        super.onArmorTick(world, player, stack);

        if (player.isSprinting())
        {
            player.moveRelative(player.moveStrafing, 0.0F, player.moveForward, player.onGround ? 0.13F : 0.026F);
            final int dashTicks = player.getEntityData().getInteger("dashTicks");

            if (!world.isRemote && world.rand.nextInt(99) == 0)
            {
                stack.damageItem(1, player);
            }

            if (player.onGround)
            {
                if (world.isRemote)
                {
                    world.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, player.posX, player.posY - player.getYOffset(), player.posZ, 0.0D, 0.0D, 0.0D);
                }
                else if (dashTicks % 3 == 0)
                {
                    world.playSound(null, player.getPosition(), LGSoundEvents.RANDOM_DASH.getSoundEvent(), SoundCategory.PLAYERS, 0.2F, 0.9F + world.rand.nextFloat() * 0.2F);
                }
            }

            player.getEntityData().setInteger("dashTicks", dashTicks + 1);
        }
        else
        {
            player.getEntityData().setInteger("dashTicks", 0);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumRarity getRarity(@NotNull ItemStack stack)
    {
        return EnumRarity.RARE;
    }

    @Override
    public String getArmorTexture(@NotNull ItemStack stack, @NotNull Entity entity, @NotNull EntityEquipmentSlot slot, @NotNull String type)
    {
        return TEXTURE;
    }
}
