package mod.emt.legendgear.item;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;
import mod.emt.legendgear.client.particle.LGParticleHandler;
import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.init.LGSoundEvents;
import mod.emt.legendgear.util.TooltipHelper;
import org.jetbrains.annotations.NotNull;

public class LGItemStarPiece extends Item
{
    // The amount of experience levels required to infuse our star piece here
    private static final int INFUSE_LEVEL = 3;

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(@NotNull World world, @NotNull EntityPlayer player, @NotNull EnumHand hand)
    {
        // Have the correct amount of levels? Start infusing the star piece
        if (this.equals(LGItems.STAR_PIECE) && player.experienceLevel >= INFUSE_LEVEL)
        {
            player.setActiveHand(hand);

            // Already infused? Play alternate sound and spawn sparkle particles
        }
        else if (this.equals(LGItems.INFUSED_STAR_PIECE))
        {
            if (world.isRemote)
            {
                spawnStarSparkle(player, hand, -0.2D, true, true);
            }
            world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_STAR_PIECE_SPARKLE.getSoundEvent(), SoundCategory.PLAYERS, 1.0F, 1.0F + world.rand.nextFloat() * 0.2F);

            // If insufficient levels, warn the player
        }
        else if (player.experienceLevel < INFUSE_LEVEL)
        {
            player.sendStatusMessage(new TextComponentTranslation("message.legendgear.no_levels"), true);
            world.playSound(null, player.getPosition(), LGSoundEvents.RANDOM_MYSTERY_SPARKLE.getSoundEvent(), SoundCategory.PLAYERS, 1.0F, 1.0F + world.rand.nextFloat() * 0.2F);
        }

        return new ActionResult<>(EnumActionResult.FAIL, player.getHeldItem(hand));
    }

    @Override
    public @NotNull ItemStack onItemUseFinish(@NotNull ItemStack stack, @NotNull World world, @NotNull EntityLivingBase entity)
    {
        if (entity instanceof EntityPlayer)
        {
            EntityPlayer player = (EntityPlayer) entity;

            // Give us our infused star piece!
            if (this.equals(LGItems.STAR_PIECE) && player.experienceLevel >= INFUSE_LEVEL)
            {
                if (!world.isRemote)
                {
                    stack.shrink(1);
                    world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_STAR_PIECE_CHARGE_END.getSoundEvent(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                    player.addExperienceLevel(-INFUSE_LEVEL);

                    // Convert to infused star piece otherwise just add it to the inventory if the star pieces are stacked
                    if (stack.getCount() <= 0)
                    {
                        player.getCooldownTracker().setCooldown(this, 20);
                        return new ItemStack(LGItems.INFUSED_STAR_PIECE);
                    }
                    else
                    {
                        player.getCooldownTracker().setCooldown(this, 20);
                        player.addItemStackToInventory(new ItemStack(LGItems.INFUSED_STAR_PIECE));
                    }
                }
                else
                {
                    for (int i = 0; i < 20; ++i)
                    {
                        spawnStarSparkle(player, player.getActiveHand(), -0.3D, false, true);
                    }
                }
            }
        }

        return stack;
    }

    @Override
    public int getMaxItemUseDuration(@NotNull ItemStack stack)
    {
        return 64;
    }

    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, @NotNull ITooltipFlag flags)
    {
        if (this.equals(LGItems.STAR_PIECE))
        {
            TooltipHelper.addWrappedTooltip(tooltip, TextFormatting.GRAY, I18n.format("tooltip.legendgear.star_piece", INFUSE_LEVEL));
        }
        else if (this.equals(LGItems.INFUSED_STAR_PIECE))
        {
            TooltipHelper.addWrappedTooltip(tooltip, TextFormatting.GRAY, I18n.format("tooltip.legendgear.infused_star_piece"));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(@NotNull ItemStack stack)
    {
        return this.equals(LGItems.INFUSED_STAR_PIECE);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumRarity getRarity(@NotNull ItemStack stack)
    {
        return this.equals(LGItems.INFUSED_STAR_PIECE) ? EnumRarity.EPIC : EnumRarity.RARE;
    }

    @Override
    public void onUsingTick(@NotNull ItemStack stack, EntityLivingBase player, int count)
    {
        // Start charging, play sound at the start and start sparkle particles
        if (!player.world.isRemote)
        {
            if (count == 56)
            {
                player.world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_STAR_PIECE_CHARGE_START.getSoundEvent(), SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
        }
        else if (count <= 56 && player instanceof EntityPlayer)
        {
            spawnStarSparkle((EntityPlayer) player, player.getActiveHand(), -0.2D, true, false);
        }
    }

    // It could look better but it'll do for now
    @SideOnly(Side.CLIENT)
    private void spawnStarSparkle(EntityPlayer player, EnumHand hand, double yOffset, boolean spread, boolean burst)
    {
        Random rand = player.world.rand;
        Vec3d forward = player.getLookVec();
        float yaw = player.rotationYaw * 0.017453292F;
        Vec3d right = new Vec3d(-MathHelper.cos(yaw), 0.0D, -MathHelper.sin(yaw));
        Vec3d up = right.crossProduct(forward).normalize();
        boolean firstPerson = Minecraft.getMinecraft().gameSettings.thirdPersonView == 0 && player == Minecraft.getMinecraft().player;
        float fs = firstPerson ? 0.3F : 0.45F;
        float rs = firstPerson ? 0.5F : 0.35F;
        float rands = 0.1F;

        if ((hand == EnumHand.MAIN_HAND) != (player.getPrimaryHand() == EnumHandSide.RIGHT))
        {
            rs = -rs;
        }

        double x;
        double y;
        double z;

        if (firstPerson)
        {
            x = player.posX + fs * forward.x + rs * right.x;
            y = player.posY + player.getEyeHeight() + fs * forward.y + yOffset - 0.5D;
            z = player.posZ + fs * forward.z + rs * right.z;
        }
        else
        {
            double vertical = yOffset - 0.45D;
            x = player.posX + fs * forward.x + rs * right.x + vertical * up.x;
            y = player.posY + player.getEyeHeight() + fs * forward.y + rs * right.y + vertical * up.y - 0.5D;
            z = player.posZ + fs * forward.z + rs * right.z + vertical * up.z;
        }

        if (spread)
        {
            x += rands * rand.nextGaussian();
            z += rands * rand.nextGaussian();
        }

        double motionX = burst ? rands * rand.nextGaussian() : 0.0D;
        double motionY = burst ? rands * rand.nextGaussian() : 0.05D;
        double motionZ = burst ? rands * rand.nextGaussian() : 0.0D;
        LGParticleHandler.spawnAttachedSparkleFX(player, x, y, z, motionX, motionY, motionZ, 1.0F);
    }
}
