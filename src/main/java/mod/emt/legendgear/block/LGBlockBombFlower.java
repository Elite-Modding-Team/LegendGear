package mod.emt.legendgear.block;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import mod.emt.legendgear.entity.LGEntityBomb;
import org.jetbrains.annotations.NotNull;

public class LGBlockBombFlower extends Block implements IShearable
{
    public static final PropertyEnum<EnumType> TYPE = PropertyEnum.create("type", EnumType.class);
    public static final AxisAlignedBB BOMB_FLOWER_NORMAL_AABB = new AxisAlignedBB(0.0F, 0.0F, 0.0F, 1.0F, 0.875F, 1.0F);
    public static final AxisAlignedBB BOMB_FLOWER_CUT_AABB = new AxisAlignedBB(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);

    public LGBlockBombFlower()
    {
        super(Material.PLANTS);
        this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, EnumType.NORMAL));
        this.setTickRandomly(true);
        this.setSoundType(SoundType.PLANT);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull IBlockState getStateFromMeta(int meta)
    {
        return getDefaultState().withProperty(TYPE, EnumType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state)
    {
        return state.getValue(TYPE).getMeta();
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullCube(@NotNull IBlockState state)
    {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public float getBlockHardness(IBlockState blockState, @NotNull World world, @NotNull BlockPos pos)
    {
        if (blockState.getValue(TYPE) == EnumType.CUT) return 1.0F;
        return 0.0F;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull AxisAlignedBB getBoundingBox(IBlockState state, @NotNull IBlockAccess source, @NotNull BlockPos pos)
    {
        return state.getValue(TYPE) == EnumType.CUT ? BOMB_FLOWER_CUT_AABB : BOMB_FLOWER_NORMAL_AABB;
    }

    @SuppressWarnings("deprecation")
    @Override
    @Nullable
    public AxisAlignedBB getCollisionBoundingBox(@NotNull IBlockState blockState, @NotNull IBlockAccess world, @NotNull BlockPos pos)
    {
        return NULL_AABB;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isOpaqueCube(@NotNull IBlockState state)
    {
        return false;
    }

    @Override
    public void updateTick(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, Random rand)
    {
        checkFlowerChange(world, pos);
        if (rand.nextInt(5) == 0 && state.getValue(TYPE) == EnumType.CUT)
            world.setBlockState(pos, state.withProperty(TYPE, EnumType.NORMAL), 2);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void neighborChanged(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos)
    {
        super.neighborChanged(state, world, pos, block, fromPos);
        checkFlowerChange(world, pos);
    }

    @Override
    public @NotNull Item getItemDropped(@NotNull IBlockState state, @NotNull Random rand, int fortune)
    {
        return null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public @NotNull BlockRenderLayer getRenderLayer()
    {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean canPlaceBlockAt(@NotNull World world, @NotNull BlockPos pos)
    {
        return super.canPlaceBlockAt(world, pos) && canBlockStay(world, pos);
    }

    @Override
    public @NotNull BlockStateContainer createBlockState()
    {
        return new BlockStateContainer(this, TYPE);
    }

    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World world, List<String> tooltip, @NotNull ITooltipFlag flags)
    {
        tooltip.add(TextFormatting.GRAY + I18n.format("tooltip.legendgear.bomb_flower"));
    }

    @Override
    public boolean removedByPlayer(IBlockState state, @NotNull World world, @NotNull BlockPos pos, @NotNull EntityPlayer player, boolean willHarvest)
    {
        if (state.getValue(TYPE) == EnumType.NORMAL)
        {
            world.setBlockState(pos, state.withProperty(TYPE, EnumType.CUT), 2);
            spawnBomb(world, pos);
            return true;
        }
        return super.removedByPlayer(state, world, pos, player, willHarvest);
    }

    @Override
    public void onBlockExploded(World world, @NotNull BlockPos pos, @NotNull Explosion explosion)
    {
        if (world.getBlockState(pos).getValue(TYPE) == EnumType.NORMAL)
        {
            world.setBlockState(pos, getDefaultState().withProperty(TYPE, EnumType.CUT), 2);
            spawnBomb(world, pos);
        }
    }

    public boolean canBlockStay(World world, BlockPos pos)
    {
        int radius = 1;
        boolean hasSurface = false;
        boolean hasLava = false;
        boolean hasAir = true;
        if (world.getBlockState(pos.down()).getBlock() instanceof BlockStone || world.getBlockState(pos.down()).getBlock() instanceof BlockNetherrack)
            hasSurface = true;
        if (!(world.getBlockState(pos.up()).getBlock() instanceof BlockAir)) hasAir = false;
        for (int x = pos.getX() - radius; x <= pos.getX() + radius; x++)
        {
            for (int z = pos.getZ() - radius; z <= pos.getZ() + radius; z++)
            {
                if (world.getBlockState(new BlockPos(x, pos.down().getY(), z)).getBlock() == Blocks.LAVA)
                    hasLava = true;
            }
        }
        return hasSurface && hasLava && hasAir;
    }

    @Override
    public boolean isShearable(@Nonnull ItemStack item, IBlockAccess world, BlockPos pos)
    {
        return item.getItem() instanceof ItemShears && world.getBlockState(pos).getValue(TYPE) == EnumType.NORMAL;
    }

    @Override
    public @NotNull List<ItemStack> onSheared(@Nonnull ItemStack item, IBlockAccess world, BlockPos pos, int fortune)
    {
        ArrayList<ItemStack> stacks = new ArrayList<>();
        stacks.add(new ItemStack(this));
        return stacks;
    }

    public void checkFlowerChange(World world, BlockPos pos)
    {
        if (!canBlockStay(world, pos))
        {
            if (world.getBlockState(pos).getValue(TYPE) == EnumType.NORMAL) spawnBomb(world, pos);
            world.setBlockToAir(pos);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state, @NotNull BlockPos pos, @NotNull EnumFacing face)
    {
        return BlockFaceShape.UNDEFINED;
    }

    public void spawnBomb(World world, BlockPos pos)
    {
        if (!world.isRemote)
        {
            LGEntityBomb eb = new LGEntityBomb(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 80);
            eb.fuse -= world.rand.nextInt(5);
            eb.motionY = 0.1D;
            world.spawnEntity(eb);
        }
    }

    public enum EnumType implements IStringSerializable
    {
        NORMAL(0, "normal"), CUT(1, "cut");

        private static final EnumType[] META_LOOKUP = new EnumType[values().length];

        static
        {
            for (EnumType type : values())
            {
                META_LOOKUP[type.getMeta()] = type;
            }
        }

        public static EnumType byMetadata(int meta)
        {
            if (meta < 0 || meta >= META_LOOKUP.length) meta = 0;
            return META_LOOKUP[meta];
        }

        private final int meta;
        private final String name;

        EnumType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        public String toString()
        {
            return this.name;
        }

        public @NotNull String getName()
        {
            return this.name;
        }
    }
}
