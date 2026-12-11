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
public class LGParticleSparkleFX extends Particle
{
    double hue;
    float baseScale;
    private EntityPlayer attachedPlayer;
    private Vec3d localOffset;
    private Vec3d localMotion = Vec3d.ZERO;
    private Vec3d prevLocalOffset;

    public LGParticleSparkleFX(World world, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, float scale)
    {
        super(world, xCoord, yCoord, zCoord, xSpeed, ySpeed, zSpeed);
        this.motionX = xSpeed;
        this.motionY = ySpeed;
        this.motionZ = zSpeed;
        this.posX = xCoord;
        this.posY = yCoord;
        this.posZ = zCoord;

        this.setParticleTextureIndex(149);

        this.canCollide = false;
        this.particleMaxAge = 6;
        this.particleAge = 0;
        this.particleScale = 1.5F;
        this.baseScale = scale;
        this.hue = Math.random() * Math.PI * 2.0D;
        this.onUpdate();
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
        }

        if (this.attachedPlayer != null)
        {
            this.prevLocalOffset = this.localOffset;
            this.localOffset = this.localOffset.add(this.localMotion);
        }
        else
        {
            this.move(this.motionX, this.motionY, this.motionZ);
        }

        this.hue += 0.3D;
        float freshness = 1.0F - (float) this.particleAge / (float) this.particleMaxAge;

        this.particleAlpha = 1.0F;
        this.particleRed = 1.0F;
        this.particleGreen = 1.0F;
        this.particleBlue = freshness;
        this.particleScale = freshness * this.baseScale;
    }

    public LGParticleSparkleFX attachTo(EntityPlayer player)
    {
        this.attachedPlayer = player;
        this.localOffset = new Vec3d(this.posX - player.posX, this.posY - player.posY - player.getEyeHeight(), this.posZ - player.posZ).rotateYaw(player.rotationYaw * 0.017453292F).rotatePitch(player.rotationPitch * 0.017453292F);
        this.prevLocalOffset = this.localOffset;
        this.localMotion = new Vec3d(this.motionX, this.motionY, this.motionZ).rotateYaw((float) Math.toRadians(player.rotationYaw)).rotatePitch((float) Math.toRadians(player.rotationPitch));
        return this;
    }

    @Override
    public void renderParticle(@NotNull BufferBuilder buffer, @NotNull Entity entity, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ)
    {
        if (attachedPlayer != null)
        {
            Vec3d offset = this.prevLocalOffset.add(this.localOffset.subtract(this.prevLocalOffset).scale(partialTicks)).rotatePitch((float) -Math.toRadians(attachedPlayer.rotationPitch)).rotateYaw((float) -Math.toRadians(attachedPlayer.rotationYaw));
            double x = attachedPlayer.lastTickPosX + (attachedPlayer.posX - attachedPlayer.lastTickPosX) * partialTicks;
            double y = attachedPlayer.lastTickPosY + (attachedPlayer.posY - attachedPlayer.lastTickPosY) * partialTicks;
            double z = attachedPlayer.lastTickPosZ + (attachedPlayer.posZ - attachedPlayer.lastTickPosZ) * partialTicks;
            this.setPosition(x + offset.x, y + attachedPlayer.getEyeHeight() + offset.y, z + offset.z);
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
        }

        super.renderParticle(buffer, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
    }

    @Override
    public int getBrightnessForRender(float partialTick)
    {
        return 15728880;
    }
}
