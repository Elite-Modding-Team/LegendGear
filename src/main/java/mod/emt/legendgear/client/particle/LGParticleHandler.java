package mod.emt.legendgear.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;

public class LGParticleHandler
{
    public static void spawnEndFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleEndFX(world, xCoord, yCoord, zCoord, xSpeed, ySpeed, zSpeed));
        }
    }

    public static void spawnFireSwirlFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleFireSwirlFX(world, xCoord, yCoord + 0.5D, zCoord, xSpeed, ySpeed, zSpeed, scale));
        }
    }

    public static void spawnMagicRuneFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleMagicRuneFX(world, xCoord, yCoord + 0.5D, zCoord, xSpeed, ySpeed, zSpeed, scale));
        }
    }

    public static void spawnMagicScrambleFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleMagicScrambleFX(world, xCoord, yCoord + 0.5D, zCoord, xSpeed, ySpeed, zSpeed, scale));
        }
    }

    public static void spawnAttachedMagicRuneFX(EntityPlayer player, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleMagicRuneFX(player.world, xCoord, yCoord + 0.5D, zCoord, xSpeed, ySpeed, zSpeed, scale).attachTo(player));
        }
    }

    public static void spawnSparkleFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleSparkleFX(world, xCoord, yCoord + 0.5D, zCoord, xSpeed, ySpeed, zSpeed, scale));
        }
    }

    public static void spawnAttachedSparkleFX(EntityPlayer player, double xCoord, double yCoord, double zCoord, float scale)
    {
        if (FMLLaunchHandler.side().isClient())
        {
            Minecraft.getMinecraft().effectRenderer.addEffect(new LGParticleSparkleFX(player.world, xCoord, yCoord + 0.5D, zCoord, 0.0D, 0.0D, 0.0D, scale).attachTo(player));
        }
    }

    public static void spawnAttachedSparkleFX(EntityPlayer player, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        if (player.world.isRemote)
        {
            LGParticleSparkleFX particle = new LGParticleSparkleFX(player.world, xCoord, yCoord + 0.5D, zCoord, xSpeed, ySpeed, zSpeed, scale);
            particle.attachTo(player);
            Minecraft.getMinecraft().effectRenderer.addEffect(particle);
        }
    }
}
