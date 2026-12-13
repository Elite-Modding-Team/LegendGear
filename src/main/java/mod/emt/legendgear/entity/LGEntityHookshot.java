package mod.emt.legendgear.entity;
import io.netty.buffer.ByteBuf;
import mod.emt.legendgear.item.LGItemHookshot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.*;
//import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import org.jetbrains.annotations.NotNull;

// TODO: Disabled entity pulling for now until it can be properly tested with multipart mobs
// TODO: Hook floats when it hits walls but it is at least better than how it was previously
public class LGEntityHookshot extends EntityThrowable implements IEntityAdditionalSpawnData
{
    public static final byte FLYING = 0;
    public static final byte ANCHORED_BLOCK = 1;
    public static final byte ANCHORED_ENTITY = 2;
    public static final byte RETRACTING = 3;

    public static final DataParameter<Byte> STATE = EntityDataManager.createKey(LGEntityHookshot.class, DataSerializers.BYTE);
    public static final DataParameter<Boolean> ANCHORED = EntityDataManager.createKey(LGEntityHookshot.class, DataSerializers.BOOLEAN);
    public static final DataParameter<Integer> TARGET = EntityDataManager.createKey(LGEntityHookshot.class, DataSerializers.VARINT);
    private static final DataParameter<Rotations> HIT_OFFSET = EntityDataManager.createKey(LGEntityHookshot.class, DataSerializers.ROTATIONS);

    public static final float fireSpeed = 2.0F;
    //public static final float impactDamage = 2.0F;
    public static final double pullSpeed = 1.25D;
    public static final double returnSpeed = 2.25D;
    public static final int travelTime = 12;
    public static final int maxTicks = 200;

    public EntityPlayer shooter;
    private int shooterId = -1;
    private int sourceSlot = -1;
    private ItemStack source = ItemStack.EMPTY;

    private BlockPos anchor;
    //private EntityLivingBase target;
    private int age;
    private int stalled;
    private double previousDistance = Double.POSITIVE_INFINITY;
    private boolean loadedFromSave;

    private double clientX;
    private double clientY;
    private double clientZ;
    private int clientSteps;
    private boolean clientPositionReceived;

    public LGEntityHookshot(World world)
    {
        super(world);
        setSize(0.25F, 0.25F);
        noClip = true;
    }

    public LGEntityHookshot(World world, EntityLivingBase thrower)
    {
        this(world);
        if (thrower instanceof EntityPlayer)
        {
            shooter = (EntityPlayer) thrower;
            shooterId = shooter.getEntityId();
            source = shooter.getHeldItemMainhand();
            sourceSlot = shooter.inventory.currentItem;
            setPosition(shooter.posX, shooter.posY + shooter.getEyeHeight() - 0.1D, shooter.posZ);
        }
    }

    @Override
    protected void entityInit()
    {
        super.entityInit();
        dataManager.register(STATE, FLYING);
        dataManager.register(ANCHORED, false);
        dataManager.register(TARGET, -1);
        dataManager.register(HIT_OFFSET, new Rotations(0.0F, 0.0F, 0.0F));
    }

    public byte getHookState()
    {
        return dataManager.get(STATE);
    }

    public boolean ownsStack(ItemStack stack)
    {
        return source == stack;
    }

    private void changeState(byte state)
    {
        dataManager.set(STATE, state);
        dataManager.set(ANCHORED, state == ANCHORED_BLOCK || state == ANCHORED_ENTITY);
        stalled = 0;
        previousDistance = Double.POSITIVE_INFINITY;
    }

    public void shootHookshot(float pitch, float yaw, float speed, float inaccuracy)
    {
        Vec3d direction = Vec3d.fromPitchYaw(pitch, yaw);
        shoot(direction.x, direction.y, direction.z, speed, inaccuracy);
    }

    @Override
    protected float getGravityVelocity()
    {
        return 0.0F;
    }

    private Vec3d handPosition()
    {
        return new Vec3d(shooter.posX, shooter.posY + shooter.getEyeHeight() - 0.1D, shooter.posZ);
    }

    private Vec3d center(Entity entity)
    {
        return new Vec3d(entity.posX, entity.getEntityBoundingBox().minY + entity.height * 0.5D, entity.posZ);
    }

    private void moveHook(Vec3d vec)
    {
        setPosition(vec.x, vec.y, vec.z);
    }

    private void stopHook()
    {
        motionX = motionY = motionZ = 0;
        velocityChanged = true;
    }

    private void stopPull(EntityLivingBase entity)
    {
        if (entity == null || entity.isDead)
        {
            return;
        }

        entity.motionX = entity.motionY = entity.motionZ = 0;
        entity.fallDistance = 0;
        entity.velocityChanged = true;
    }

    private void release()
    {
        if (getHookState() == ANCHORED_BLOCK)
        {
            stopPull(shooter);
        }

        /* if (getHookState() == ANCHORED_ENTITY)
        {
        stopPull(target);
        }

        target = null;
        dataManager.set(TARGET, -1); */

    }

    public void cancel()
    {
        if (world.isRemote || isDead)
        {
            return;
        }

        world.playSound(null, posX, posY, posZ, SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.PLAYERS, 0.8F, 2.0F);
        setDead();
    }

    public void beginRetraction()
    {
        if (world.isRemote || isDead || getHookState() == RETRACTING)
        {
            return;
        }

        release();
        changeState(RETRACTING);
        stopHook();
    }

    @Override
    public void setDead()
    {
        if (isDead)
        {
            return;
        }

        if (!world.isRemote)
        {
            release();
            if (source.getItem() instanceof LGItemHookshot)
            {
                LGItemHookshot.setCast(source, false);
            }
        }

        super.setDead();
    }

    @Override
    public void onUpdate()
    {
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        onEntityUpdate();

        if (isDead)
        {
            return;
        }

        if (world.isRemote)
        {
            if (shooter == null)
            {
                Entity entity = world.getEntityByID(shooterId);
                if (entity instanceof EntityPlayer)
                {
                    shooter = (EntityPlayer) entity;
                }
            }

            if (shooter != null && (!shooter.isEntityAlive() || !(shooter.getHeldItemMainhand().getItem() instanceof LGItemHookshot) || (sourceSlot >= 0 && shooter.inventory.currentItem != sourceSlot)))
            {
                setDead();
                return;
            }

            updateClientPosition();
            return;
        }

        if (loadedFromSave || shooter == null || !shooter.isEntityAlive() || shooter.world != world || shooter.isSpectator())
        {
            setDead();
            return;
        }

        if (++age > maxTicks || getDistance(shooter) > 64.0F)
        {
            setDead();
            return;
        }

        if (shooter.inventory.currentItem != sourceSlot || shooter.getHeldItemMainhand() != source || source.isEmpty() || shooter.isRiding() || !LGItemHookshot.isCast(source))
        {
            cancel();
            return;
        }

        switch (getHookState())
        {
            case FLYING:
                fly();

                if (getHookState() == FLYING && age >= travelTime)
                {
                    beginRetraction();
                }

                break;
            case ANCHORED_BLOCK:
                pullPlayer();
                break;
            case ANCHORED_ENTITY:
                // pullEntity();
                beginRetraction();
                break;
            case RETRACTING:
                retract();
                break;
            default:
                setDead();
                return;
        }

        if (!isDead && age % 2 == 0)
        {
            world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 0.2F, getHookState() == FLYING ? 1.5F : 2.0F);
        }
    }

    /* private Vec3d attachmentPosition(EntityLivingBase entity)
    {
    Rotations offset = dataManager.get(HIT_OFFSET);
    Vec3d local = new Vec3d(offset.getX(), offset.getY(), offset.getZ());
    Vec3d rotated = local.rotateYaw(-entity.renderYawOffset * 0.017453292F);
    return center(entity).add(rotated);
    } */

    @Override
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int increments, boolean teleport)
    {
        if (!world.isRemote || !clientPositionReceived)
        {
            super.setPositionAndRotationDirect(x, y, z, yaw, pitch, increments, teleport);
            clientPositionReceived = true;
            clientSteps = 0;
            return;
        }

        clientX = x;
        clientY = y;
        clientZ = z;
        clientSteps = 2;
        rotationYaw = yaw;
        rotationPitch = pitch;
    }

    private void updateClientPosition()
    {
        /* if (getHookState() == ANCHORED_ENTITY)
        {
        Entity entity = world.getEntityByID(dataManager.get(TARGET));
        if (entity instanceof EntityLivingBase && !entity.isDead)
        {
        moveHook(attachmentPosition((EntityLivingBase) entity));
        clientSteps = 0;
        return;
        }
        } */

        if (clientSteps > 0)
        {
            setPosition(posX + (clientX - posX) / clientSteps, posY + (clientY - posY) / clientSteps, posZ + (clientZ - posZ) / clientSteps);
            clientSteps--;
        }
    }

    private void fly()
    {
        Vec3d start = getPositionVector();
        Vec3d end = start.add(motionX, motionY, motionZ);
        RayTraceResult hit = world.rayTraceBlocks(start, end, false, true, false);
        /* double nearest = hit == null ? start.squareDistanceTo(end) : start.squareDistanceTo(hit.hitVec);
        AxisAlignedBB search = getEntityBoundingBox().expand(motionX, motionY, motionZ).grow(1.0D);

        for (EntityLivingBase entity : world.getEntitiesWithinAABB(EntityLivingBase.class, search))
        {
        if (!canPull(entity))
        {
        continue;
        }

        AxisAlignedBB box = entity.getEntityBoundingBox().grow(0.15D);
        RayTraceResult intercept = box.calculateIntercept(start, end);
        Vec3d point = box.contains(start) ? start : intercept == null ? null : intercept.hitVec;

        if (point == null)
        {
        continue;
        }

        double distance = start.squareDistanceTo(point);
        if (distance < nearest)
        {
        nearest = distance;
        hit = new RayTraceResult(entity, point);
        }
        } */

        if (hit == null)
        {
            moveHook(end);
        }
        else
        {
            moveHook(hit.hitVec);
            onImpact(hit);
        }
    }

    /* private boolean canPull(EntityLivingBase entity)
    {
    return entity != null && entity != shooter && entity.isEntityAlive() && entity.world == world && entity.canBeCollidedWith() && !entity.isRiding() && !(entity instanceof EntityPlayer && ((EntityPlayer) entity).isSpectator());
    } */

    @Override
    protected void onImpact(@NotNull RayTraceResult hit)
    {
        if (world.isRemote || getHookState() != FLYING)
        {
            return;
        }

        if (hit.typeOfHit == RayTraceResult.Type.BLOCK)
        {
            anchor = hit.getBlockPos();
            if (!validAnchor())
            {
                beginRetraction();
                return;
            }

            stopHook();
            changeState(ANCHORED_BLOCK);
            latchSound();
            pullPlayer();
        }
        /* else if (hit.entityHit instanceof EntityLivingBase && canPull((EntityLivingBase) hit.entityHit))
        {
        target = (EntityLivingBase) hit.entityHit;
        AxisAlignedBB bounds = target.getEntityBoundingBox();
        Vec3d point = new Vec3d(MathHelper.clamp(hit.hitVec.x, bounds.minX, bounds.maxX), MathHelper.clamp(hit.hitVec.y, bounds.minY, bounds.maxY), MathHelper.clamp(hit.hitVec.z, bounds.minZ, bounds.maxZ));
        moveHook(point);
        Vec3d offset = point.subtract(center(target)).rotateYaw(target.renderYawOffset * 0.017453292F);
        dataManager.set(HIT_OFFSET, new Rotations((float) offset.x, (float) offset.y, (float) offset.z));
        dataManager.set(TARGET, target.getEntityId());
        stopHook();
        changeState(ANCHORED_ENTITY);
        target.attackEntityFrom(DamageSource.causeThrownDamage(this, shooter), impactDamage);
        latchSound();
        pullEntity();
        } */

    }

    private void latchSound()
    {
        world.playSound(null, posX, posY, posZ, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.8F, 2.0F);
    }

    private boolean validAnchor()
    {
        return anchor != null && world.isBlockLoaded(anchor) && world.getBlockState(anchor).getMaterial().isSolid();
    }

    private boolean stalled(double distance)
    {
        if (distance < previousDistance - 0.025D)
        {
            stalled = 0;
            previousDistance = distance;
        }
        else
        {
            stalled++;
        }

        return stalled >= 6;
    }

    private void pull(EntityLivingBase entity, Vec3d delta)
    {
        double distance = delta.length();
        double speed = Math.min(distance, Math.min(pullSpeed, Math.max(0.35D, distance * 0.65D)));
        Vec3d v = delta.normalize().scale(speed);
        entity.motionX = v.x;
        entity.motionY = v.y;
        entity.motionZ = v.z;
        entity.fallDistance = 0;
        entity.velocityChanged = true;
    }

    private void pullPlayer()
    {
        if (!validAnchor())
        {
            beginRetraction();
            return;
        }

        Vec3d delta = getPositionVector().subtract(center(shooter));
        if (getEntityBoundingBox().grow(0.55D).intersects(shooter.getEntityBoundingBox()) || stalled(delta.length()))
        {
            beginRetraction();
            return;
        }

        pull(shooter, delta);
    }

    /* private void pullEntity()
    {
    if (!canPull(target))
    {
    beginRetraction();
    return;
    }

    moveHook(attachmentPosition(target));

    Vec3d delta = center(shooter).subtract(center(target));
    if (target.getEntityBoundingBox().grow(0.4D).intersects(shooter.getEntityBoundingBox()) || stalled(delta.length()))
    {
    beginRetraction();
    return;
    }

    pull(target, delta);
    } */

    private void retract()
    {
        Vec3d start = getPositionVector();
        Vec3d delta = handPosition().subtract(start);
        double distance = delta.length();
        Vec3d end = start.add(delta.normalize().scale(Math.min(returnSpeed, distance)));
        AxisAlignedBB playerBox = shooter.getEntityBoundingBox().grow(width * 0.5D, height, width * 0.5D);

        if (getEntityBoundingBox().intersects(shooter.getEntityBoundingBox()) || playerBox.contains(start) || playerBox.contains(end) || playerBox.calculateIntercept(start, end) != null || distance <= returnSpeed)
        {
            world.playSound(null, shooter.posX, shooter.posY, shooter.posZ, SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.PLAYERS, 0.8F, 2.0F);
            setDead();
            return;
        }

        Vec3d step = end.subtract(start);
        motionX = step.x;
        motionY = step.y;
        motionZ = step.z;
        moveHook(end);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer)
    {
        buffer.writeInt(shooterId);
        buffer.writeInt(sourceSlot);
    }

    @Override
    public void readSpawnData(ByteBuf buffer)
    {
        shooterId = buffer.readInt();
        sourceSlot = buffer.readInt();
        prevPosX = lastTickPosX = posX;
        prevPosY = lastTickPosY = posY;
        prevPosZ = lastTickPosZ = posZ;
        clientPositionReceived = true;
        clientSteps = 0;

        Entity e = world.getEntityByID(shooterId);
        if (e instanceof EntityPlayer)
        {
            shooter = (EntityPlayer) e;
        }
    }

    @Override
    public void writeEntityToNBT(@NotNull NBTTagCompound tag)
    {
        super.writeEntityToNBT(tag);
    }

    @Override
    public void readEntityFromNBT(@NotNull NBTTagCompound tag)
    {
        super.readEntityFromNBT(tag);
        loadedFromSave = true;
    }
}
