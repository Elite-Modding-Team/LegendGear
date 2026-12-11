package mod.emt.legendgear.event;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.item.LGItemWhirlwindBoots;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.world.GetCollisionBoxesEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGWhirlwindBootsEvent
{
    @SubscribeEvent
    public static void onGetCollisionBoxes(GetCollisionBoxesEvent event)
    {
        if (!(event.getEntity() instanceof EntityPlayer))
        {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.getEntity();
        ItemStack boots = player.getItemStackFromSlot(EntityEquipmentSlot.FEET);

        if (!(boots.getItem() instanceof LGItemWhirlwindBoots) || !player.isSprinting() || player.isSneaking())
        {
            return;
        }

        World world = event.getWorld();
        AxisAlignedBB box = event.getAabb();
        double feetY = player.getEntityBoundingBox().minY;
        int minX = MathHelper.floor(box.minX);
        int maxX = MathHelper.ceil(box.maxX);
        int minY = MathHelper.floor(box.minY) - 1;
        int maxY = MathHelper.ceil(box.maxY);
        int minZ = MathHelper.floor(box.minZ);
        int maxZ = MathHelper.ceil(box.maxZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x < maxX; x++)
        {
            for (int y = minY; y < maxY; y++)
            {
                for (int z = minZ; z < maxZ; z++)
                {
                    pos.setPos(x, y, z);
                    double surfaceY = y + 1.0D;

                    if (!world.isBlockLoaded(pos) || !world.getBlockState(pos).getMaterial().isLiquid() || world.getBlockState(pos.up()).getMaterial().isLiquid() || feetY < surfaceY - 0.0001D)
                    {
                        continue;
                    }

                    AxisAlignedBB liquidBox = new AxisAlignedBB(x, y, z, x + 1.0D, surfaceY, z + 1.0D);
                    if (box.intersects(liquidBox))
                    {
                        event.getCollisionBoxesList().add(liquidBox);
                    }
                }
            }
        }
    }
}