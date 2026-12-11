package mod.emt.legendgear.client.particle;

import net.minecraft.client.particle.ParticlePortal;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class LGParticleEndFX extends ParticlePortal
{
    public LGParticleEndFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed)
    {
        super(world, xCoord, yCoord, zCoord, xSpeed, ySpeed, zSpeed);
        this.particleMaxAge = 6 + this.rand.nextInt(5);
        this.particleRed = 144.0F / 255.0F;
        this.particleGreen = 64.0F / 255.0F;
        this.particleBlue = 1.0F;
    }

    @Override
    public int getBrightnessForRender(float partialTick)
    {
        return 15728880;
    }
}