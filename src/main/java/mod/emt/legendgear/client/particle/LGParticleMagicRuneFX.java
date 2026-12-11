package mod.emt.legendgear.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

@SideOnly(Side.CLIENT)
public class LGParticleMagicRuneFX extends Particle
{
    private EntityPlayer attachedPlayer;
    private Vec3d localOffset;
    double hue;
    private Vec3d prevLocalOffset;

    public LGParticleMagicRuneFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        super(world, xCoord, yCoord, zCoord, xSpeed, ySpeed, zSpeed);
        this.motionX = xSpeed;
        this.motionY = ySpeed;
        this.motionZ = zSpeed;
        this.posX = xCoord;
        this.posY = yCoord;
        this.posZ = zCoord;

        this.setParticleTextureIndex((int) (Math.random() * 26.0D + 1.0D + 224.0D));

        this.canCollide = false;
        this.particleMaxAge = 30;
        this.particleAge = 0;
        this.particleScale = scale;
        this.hue = Math.random() * Math.PI * 2.0D;
    }

    public LGParticleMagicRuneFX attachTo(EntityPlayer player)
    {
        this.attachedPlayer = player;
        this.localOffset = new Vec3d(this.posX - player.posX, this.posY - player.posY, this.posZ - player.posZ);
        this.prevLocalOffset = this.localOffset;
        return this;
    }

    @Override
    public void onUpdate()
    {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        if (this.particleAge++ >= this.particleMaxAge)
        {
            this.setExpired();
            return;
        }

        if (this.attachedPlayer != null)
        {
            this.prevLocalOffset = this.localOffset;
            this.localOffset = this.localOffset.add(this.motionX, this.motionY, this.motionZ);
        }
        else
        {
            this.move(this.motionX, this.motionY, this.motionZ);
        }

        this.hue += 0.3D;
        float r = (float) Math.sin(this.hue) / 2.0F + 0.5F;
        float g = (float) Math.sin(this.hue + 2.0943951023931953D) / 2.0F + 0.5F;
        float b = (float) Math.sin(this.hue - 2.0943951023931953D) / 2.0F + 0.5F;
        float freshness = Math.max(1.0F - (float) this.particleAge / this.particleMaxAge, 0.0F);

        this.setAlphaF(freshness);
        this.particleRed = freshness + (1.0F - freshness) * r;
        this.particleGreen = freshness + (1.0F - freshness) * g;
        this.particleBlue = freshness + (1.0F - freshness) * b;
    }

    @Override
    public void renderParticle(@NotNull BufferBuilder buffer, @NotNull Entity entity, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ)
    {
        if (attachedPlayer != null)
        {
            double x = attachedPlayer.lastTickPosX + (attachedPlayer.posX - attachedPlayer.lastTickPosX) * partialTicks;
            double y = attachedPlayer.lastTickPosY + (attachedPlayer.posY - attachedPlayer.lastTickPosY) * partialTicks;
            double z = attachedPlayer.lastTickPosZ + (attachedPlayer.posZ - attachedPlayer.lastTickPosZ) * partialTicks;
            Vec3d offset = this.prevLocalOffset.add(this.localOffset.subtract(this.prevLocalOffset).scale(partialTicks));
            this.setPosition(x + offset.x, y + offset.y, z + offset.z);
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
        }

        super.renderParticle(buffer, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
    }

    @Override
    public int getBrightnessForRender(float partialTick)
    {
        return 240;
    }
}
