package mod.emt.legendgear.block;

import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;
import mod.emt.legendgear.client.particle.LGParticleHandler;
import mod.emt.legendgear.entity.LGEntityGrindRail;
import org.jetbrains.annotations.NotNull;

public class LGBlockStarbeamTorch extends BlockTorch
{
    public LGBlockStarbeamTorch()
    {
        super();
        this.setLightLevel(1.0F);
    }

    @Override
    public boolean canPlaceBlockOnSide(@NotNull World world, @NotNull BlockPos pos, @NotNull EnumFacing side)
    {
        return side == EnumFacing.UP && world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP);
    }

    @Override
    public void onEntityCollision(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull Entity entity)
    {
        if (entity instanceof EntityPlayer)
        {
            EntityPlayer player = (EntityPlayer) entity;

            if (!world.isRemote && player.fallDistance > 0.1D && player.getRidingEntity() == null)
            {
                LGEntityGrindRail rail = LGEntityGrindRail.tryMakingRail(world, pos.getX(), pos.getY(), pos.getZ(), player);

                if (rail != null)
                {
                    world.spawnEntity(rail);
                    player.startRiding(rail);
                }
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, @NotNull World world, BlockPos pos, @NotNull Random rand)
    {
        EnumFacing facing = state.getValue(FACING);
        double posX = pos.getX() + 0.5D;
        double posY = pos.getY() + 0.7D - 0.5D;
        double posZ = pos.getZ() + 0.5D;

        if (facing != EnumFacing.UP)
        {
            posX -= facing.getXOffset() * 0.27D;
            posY += 0.22D;
            posZ -= facing.getZOffset() * 0.27D;
        }

        double ox = rand.nextGaussian() * 0.08D;
        double oy = rand.nextGaussian() * 0.08D - 0.04D;
        double oz = rand.nextGaussian() * 0.08D;
        LGParticleHandler.spawnSparkleFX(world, posX + ox, posY + oy, posZ + oz, 0.0D, 0.0D, 0.0D, 0.5F);
    }
}
