package mod.emt.legendgear.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

import io.netty.buffer.ByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LGEntityQuake extends Entity implements IEntityAdditionalSpawnData
{
    public static final int MAX_LIFESPAN = 60;
    public static final int PULSE_INTERVAL = 7;
    public static final double FIRST_PULSE_RADIUS = 1.0D;
    public static final double RADIUS_PER_TICK = 0.2D;
    public double verticalLaunch = 0.5D;
    public double horizontalLaunch = 0.3D;
    public Entity thrower;
    public double damage_per_hit = 7.0D;
    public boolean noFF;
    public int lifetime;
    public boolean oneshot = false;
    public double oneshot_radius = 5.0D;

    public LGEntityQuake(World par1World, double par2, double par4, double par6, Entity responsible, boolean safeToUser, double radius)
    {
        this(par1World, par2, par4, par6, responsible, safeToUser);
        oneshot = true;
        oneshot_radius = radius;
    }

    public LGEntityQuake(World par1World, double par2, double par4, double par6, Entity responsible, boolean safeToUser)
    {
        super(par1World);
        noFF = safeToUser;
        setSize(0.0F, 0.0F);
        setPosition(par2, par4, par6);
        noClip = true;
        lifetime = 0;
        this.thrower = responsible;
    }

    public LGEntityQuake(World par1World, double par2, double par4, double par6, Entity responsible, double damage, double verticalLaunch, double horizontalLaunch)
    {
        this(par1World, par2, par4, par6, responsible, false);
        damage_per_hit = damage;
        this.verticalLaunch = verticalLaunch;
        this.horizontalLaunch = horizontalLaunch;
    }

    public LGEntityQuake(World par1World)
    {
        super(par1World);
        setSize(0.25F, 0.25F);
        noClip = true;
        lifetime = 0;
    }

    public void doPulse(double radius)
    {
        if (world.isRemote)
        {
            spawnParticles(radius);
        }
        else
        {
            AxisAlignedBB area = new AxisAlignedBB(posX - radius, posY - 1.0D, posZ - radius, posX + radius, posY + 2.0D, posZ + radius);
            List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(this, area);
            for (Entity entity : entities)
            {
                if (entity instanceof EntityLiving)
                {
                    EntityLiving el = (EntityLiving) entity;
                    if (el.onGround || el.getDistance(this) <= radius) if (!el.equals(thrower) || !noFF)
                    {
                        DamageSource damage = DamageSource.causeIndirectMagicDamage(this, thrower);
                        el.attackEntityFrom(damage, (float) damage_per_hit);
                        double dx = el.posX - posX;
                        double dz = el.posZ - posZ;
                        double len = Math.sqrt(dx * dx + dz * dz);
                        if (len > 0.001D)
                        {
                            dx /= len;
                            dz /= len;
                            el.addVelocity(dx * horizontalLaunch, verticalLaunch, dz * horizontalLaunch);
                        }
                        world.playSound(null, el.getPosition(), SoundEvents.ENTITY_IRONGOLEM_ATTACK, SoundCategory.NEUTRAL, 1.0F, 0.2F);
                    }
                }
            }
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer)
    {
        buffer.writeBoolean(oneshot);
        buffer.writeDouble(oneshot_radius);
    }

    @Override
    public void readSpawnData(ByteBuf additionalData)
    {
        oneshot = additionalData.readBoolean();
        oneshot_radius = additionalData.readDouble();
    }

    @Override
    protected void entityInit()
    {
    }

    @Override
    public void onUpdate()
    {
        super.onUpdate();
        if (oneshot)
        {
            doPulse(oneshot_radius);
            setDead();
        }
        else
        {
            if (lifetime % PULSE_INTERVAL == 0) doPulse(FIRST_PULSE_RADIUS + RADIUS_PER_TICK * lifetime);
            lifetime++;
            if (lifetime > MAX_LIFESPAN) setDead();
        }
    }

    @Override
    protected void readEntityFromNBT(@NotNull NBTTagCompound var1)
    {
    }

    @Override
    protected void writeEntityToNBT(@NotNull NBTTagCompound var1)
    {
    }

    private void spawnParticles(double radius)
    {
        if (world.isRemote)
        {
            for (int i = 0; i < 12; i++)
            {
                double th = i * Math.PI * 2.0D / 12.0D;
                double vx = Math.cos(th);
                double vz = Math.sin(th);
                world.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, posX + vx * radius, posY, posZ + vz * radius, vx * 0.05D, 0.2D, vz * 0.05D);
            }
        }
    }
}
