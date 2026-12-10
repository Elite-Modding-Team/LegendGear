package mod.emt.legendgear.event;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Arrays;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.config.LGConfig;
import mod.emt.legendgear.entity.LGEntityFallingStar;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGFallingStarEvent
{
    @SubscribeEvent
    public static void fallingStarSpawn(LivingEvent.LivingUpdateEvent event)
    {
        EntityLivingBase entity = event.getEntityLiving();
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        World world = player.getEntityWorld();
        if (!world.isRemote && world.getTotalWorldTime() % 20 == 0 && !world.isDaytime() && world.provider.hasSkyLight())
        {
            double chance = world.getCurrentMoonPhaseFactor() == 1 ? LGConfig.GENERAL_SETTINGS.starfallRarity * 2 : LGConfig.GENERAL_SETTINGS.starfallRarity;
            if (world.rand.nextDouble() < chance && Arrays.asList(LGConfig.GENERAL_SETTINGS.starfallDimensions).contains(world.provider.getDimension()))
            {
                world.spawnEntity(new LGEntityFallingStar(player));
            }
        }
    }
}
