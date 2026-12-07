package mod.emt.legendgear.block;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import mod.emt.legendgear.init.LGRegistry;
import mod.emt.legendgear.init.LGSoundEvents;
import org.jetbrains.annotations.NotNull;

public class LGBlockCaltrops extends Block
{
    private static final AxisAlignedBB CALTROPS_AABB = new AxisAlignedBB(0.1875D, 0.0D, 0.1875D, 0.8125D, 0.1875D, 0.8125D);

    public LGBlockCaltrops()
    {
        super(Material.CIRCUITS);
        this.setHardness(0.0F);
        this.setSoundType(LGRegistry.CALTROPS);
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullCube(@NotNull IBlockState state)
    {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull AxisAlignedBB getBoundingBox(@NotNull IBlockState state, @NotNull IBlockAccess source, @NotNull BlockPos pos)
    {
        return CALTROPS_AABB;
    }

    @SuppressWarnings("deprecation")
    @Override
    @Nullable
    public AxisAlignedBB getCollisionBoundingBox(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos)
    {
        return NULL_AABB;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isOpaqueCube(@NotNull IBlockState state)
    {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void neighborChanged(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos)
    {
        if (!canPlaceBlockAt(world, pos))
        {
            world.destroyBlock(pos, true);
            world.playSound(null, pos, LGSoundEvents.BLOCK_CALTROPS_HIT.getSoundEvent(), SoundCategory.BLOCKS, 2.0F, 0.8F + world.rand.nextFloat() * 0.4F);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public @NotNull BlockRenderLayer getRenderLayer()
    {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos)
    {
        return world.isSideSolid(pos.down(), EnumFacing.UP);
    }

    @Override
    public void onEntityCollision(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull Entity entity)
    {
        if (entity instanceof EntityLivingBase && entity.onGround && !entity.isSneaking())
        {
            EntityLivingBase living = (EntityLivingBase) entity;
            if (living.attackEntityFrom(DamageSource.CACTUS, 4.0F))
            {
                living.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 2, false, true));
                living.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 100, -3, false, true));
                if (world.rand.nextDouble() < 0.25D)
                {
                    world.destroyBlock(new BlockPos(pos), world.rand.nextBoolean());
                    world.playSound(null, pos, LGSoundEvents.BLOCK_CALTROPS_HIT.getSoundEvent(), SoundCategory.BLOCKS, 2.0F, 0.8F + world.rand.nextFloat() * 0.4F);
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state, @NotNull BlockPos pos, @NotNull EnumFacing face)
    {
        return BlockFaceShape.UNDEFINED;
    }
}
