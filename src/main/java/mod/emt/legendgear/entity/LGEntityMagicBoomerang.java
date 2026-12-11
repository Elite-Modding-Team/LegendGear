package mod.emt.legendgear.entity;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketCollectItem;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

import io.netty.buffer.ByteBuf;
import java.util.List;
import mod.emt.legendgear.block.LGBlockMysticShrub;
import mod.emt.legendgear.config.LGConfig;
import mod.emt.legendgear.init.LGSoundEvents;
import org.jetbrains.annotations.NotNull;

public class LGEntityMagicBoomerang extends EntityThrowable implements IEntityAdditionalSpawnData
{
    private static final DataParameter<ItemStack> ITEM = EntityDataManager.createKey(LGEntityMagicBoomerang.class, DataSerializers.ITEM_STACK);

    public int thrownFromSlot;
    private boolean launched;
    private int maxThrowTime;
    private boolean multiPickup;
    private float speed;
    private int returnTime;
    private ItemStack boomerangItem = ItemStack.EMPTY;

    public LGEntityMagicBoomerang(World world, EntityLivingBase entity, ItemStack boomerangThrown, int maxThrowTime, float speed, boolean multiPickup)
    {
        super(world, entity);
        this.maxThrowTime = maxThrowTime;
        this.speed = speed;
        this.returnTime = maxThrowTime;
        this.boomerangItem = boomerangThrown;
        this.multiPickup = multiPickup;
        this.noClip = false;
        this.setItem(boomerangThrown);
    }

    public LGEntityMagicBoomerang(World world)
    {
        super(world);
    }

    @Override
    public void writeSpawnData(ByteBuf data)
    {
        data.writeInt(thrower != null ? thrower.getEntityId() : -1);
    }

    @Override
    public void readSpawnData(ByteBuf data)
    {
        Entity entity = world.getEntityByID(data.readInt());

        if (entity instanceof EntityLivingBase)
        {
            this.thrower = (EntityLivingBase) entity;
        }
    }

    @Override
    protected void entityInit()
    {
        this.dataManager.register(ITEM, ItemStack.EMPTY);
    }

    public void setItem(ItemStack stack)
    {
        this.dataManager.set(ITEM, stack);
    }

    public ItemStack getItem()
    {
        return this.dataManager.get(ITEM);
    }

    @Override
    public void onUpdate()
    {
        if (!world.isRemote)
        {
            EntityPlayer thrower = getThrower() instanceof EntityPlayer ? (EntityPlayer) getThrower() : null;
            if (thrower != null && thrower.isEntityAlive())
            {
                if (!launched)
                {
                    launched = true;

                    if (thrower.capabilities.isCreativeMode)
                    {
                        ItemStack stack = thrower.inventory.getStackInSlot(thrownFromSlot);
                        if (boomerangItem.isItemEqual(stack))
                        {
                            thrower.inventory.setInventorySlotContents(thrownFromSlot, ItemStack.EMPTY);
                        }
                    }

                    int offhandSlot = thrower.inventory.mainInventory.size() + thrower.inventory.armorInventory.size();
                    thrower.swingArm(thrownFromSlot == offhandSlot ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
                    shoot(thrower, thrower.rotationPitch, thrower.rotationYaw, 0.0F, speed, 0.0F);
                }
                if (returnTime % 3 == 0)
                {
                    world.playSound(null, getPosition(), LGSoundEvents.ENTITY_MAGIC_BOOMERANG_FLY.getSoundEvent(), SoundCategory.PLAYERS, 2.0F, 1.0F + 1.0F / (1.0F + getDistance(thrower) / 16));
                }
                if (--returnTime <= 0)
                {
                    float currentHeading = (float) Math.atan2(motionZ, motionX);
                    float headingToThrower = (float) Math.atan2(thrower.posZ - posZ, thrower.posX - posX);
                    float curveScale = -returnTime * 0.007f;
                    float newHeading = updateRotationRadians(currentHeading, headingToThrower, curveScale);
                    double currentPitch = Math.atan2(motionY, Math.sqrt(motionX * motionX + motionZ * motionZ));
                    double targetPitch = Math.atan2(thrower.posY + (double) thrower.getEyeHeight() - posY, Math.sqrt((thrower.posX - posX) * (thrower.posX - posX) + (thrower.posZ - posZ) * (thrower.posZ - posZ)));
                    float newPitch = updateRotationRadians((float) currentPitch, (float) targetPitch, curveScale * 0.3F);
                    motionX = Math.cos(newHeading) * Math.cos(newPitch);
                    motionZ = Math.sin(newHeading) * Math.cos(newPitch);
                    motionY = Math.sin(newPitch);
                    shoot(motionX, motionY, motionZ, speed, 0.0F);
                }
            } else
            {
                --returnTime;
            }
            if (multiPickup || !isBeingRidden())
            {
                List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(this, getEntityBoundingBox().grow(1.0D, 1.0D, 1.0D));
                for (Entity e : entities)
                {
                    if (e instanceof EntityItem && !e.isRiding() && !e.isDead)
                    {
                        if (e.startRiding(this))
                        {
                            break;
                        }
                    }
                }
            }
            if (returnTime < -100)
            {
                world.spawnEntity(new EntityItem(world, posX, posY, posZ, boomerangItem));
                setDead();
                return;
            }
        }
        else
        {
            for (int i = 0; i < 4; i++)
            {
                world.spawnParticle(EnumParticleTypes.CRIT, posX + motionX * (double) i / 4.0D, posY + motionY * (double) i / 4.0D, posZ + motionZ * (double) i / 4.0D, -motionX, -motionY + 0.2D, -motionZ);
            }
        }
        super.onUpdate();
    }

    @Override
    protected float getGravityVelocity()
    {
        return 0.0F;
    }

    @Override
    protected void onImpact(@NotNull RayTraceResult result)
    {
        if (world.isRemote || isDead) return;
        if (result.typeOfHit == RayTraceResult.Type.ENTITY && result.entityHit instanceof EntityLivingBase)
        {
            if (result.entityHit == getThrower() && returnTime <= 0 && result.entityHit instanceof EntityPlayer)
            { //caught by thrower
                EntityPlayer ep = (EntityPlayer) result.entityHit;
                ItemStack crowdedItem = ep.inventory.getStackInSlot(thrownFromSlot);
                ep.inventory.setInventorySlotContents(thrownFromSlot, boomerangItem);
                if (!crowdedItem.isEmpty() && !ep.inventory.addItemStackToInventory(crowdedItem))
                {
                    ep.dropItem(crowdedItem, true);
                }
                for (Entity passenger : getPassengers())
                {
                    passenger.dismountRidingEntity();
                    passenger.setPosition(ep.posX, ep.posY, ep.posZ);
                }
                if (!isDead)
                {
                    playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                    EntityTracker entitytracker = ((WorldServer) world).getEntityTracker();
                    entitytracker.sendToTracking(this, new SPacketCollectItem(getEntityId(), getThrower().getEntityId(), 1));
                }
                setDead();
            }
            if (result.entityHit != getThrower() && getThrower() != null)
            {
                EntityLivingBase el = (EntityLivingBase) result.entityHit;
                boomerangItem.damageItem(1, getThrower());
                if (boomerangItem.getCount() == 0)
                {
                    world.playSound(null, getPosition(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1.0F, 0.8F);
                    setDead();
                }
                el.attackEntityFrom(DamageSource.causeThrownDamage(this, getThrower()), (float) LGConfig.GENERAL_SETTINGS.magicBoomerangDamage);
            }
        }
        else if (result.typeOfHit == RayTraceResult.Type.BLOCK)
        {
            BlockPos blockPos = result.getBlockPos();
            if (blockPos == null) return;
            IBlockState blockState = world.getBlockState(blockPos);
            Material mat = blockState.getMaterial();
            boolean solid = blockState.getCollisionBoundingBox(world, blockPos) != null;
            if (blockState.getBlockHardness(world, blockPos) == 0.0F && (mat == Material.PLANTS || mat == Material.GLASS || mat == Material.VINE))
            {
                if (blockState.getBlock() instanceof LGBlockMysticShrub && getThrower() instanceof EntityPlayer)
                {
                    blockState.getBlock().harvestBlock(world, (EntityPlayer) getThrower(), blockPos, blockState, null, boomerangItem);
                    world.destroyBlock(blockPos, false);
                    world.setBlockState(blockPos, blockState.withProperty(LGBlockMysticShrub.TYPE, LGBlockMysticShrub.EnumType.CUT), 2);
                }
                else world.destroyBlock(blockPos, true);
                if (getThrower() != null && boomerangItem.getCount() == 0)
                {
                    world.playSound(null, getPosition(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1.0F, 0.8F);
                    setDead();
                }
            }
            else if (!noClip && solid)
            {
                returnTime = Math.min(returnTime, 0);
                noClip = true;
                motionX *= -1;
                motionY *= -1;
                motionZ *= -1;
            }
        }
    }

    @Override
    protected boolean canFitPassenger(@NotNull Entity passenger)
    {
        return passenger instanceof EntityItem && (multiPickup || !isBeingRidden());
    }

    @Override
    public void writeEntityToNBT(@NotNull NBTTagCompound tagCompound)
    {
        super.writeEntityToNBT(tagCompound);
        tagCompound.setTag("Item", boomerangItem.writeToNBT(new NBTTagCompound()));
        tagCompound.setBoolean("Launched", launched);
        tagCompound.setInteger("ThrownFromSlot", thrownFromSlot);
        tagCompound.setInteger("MaxThrowTime", maxThrowTime);
        tagCompound.setBoolean("MultiPickup", multiPickup);
        tagCompound.setInteger("ReturnTime", returnTime);
        tagCompound.setFloat("Speed", speed);
        tagCompound.setBoolean("NoClip", noClip);
    }

    @Override
    public void readEntityFromNBT(@NotNull NBTTagCompound tagCompound)
    {
        super.readEntityFromNBT(tagCompound);
        boomerangItem = new ItemStack(tagCompound.getCompoundTag("Item"));
        launched = tagCompound.getBoolean("Launched");
        thrownFromSlot = tagCompound.getInteger("ThrownFromSlot");
        maxThrowTime = tagCompound.getInteger("MaxThrowTime");
        multiPickup = tagCompound.getBoolean("MultiPickup");
        returnTime = tagCompound.getInteger("ReturnTime");
        speed = tagCompound.getFloat("Speed");
        noClip = tagCompound.getBoolean("NoClip");
        setItem(boomerangItem);
    }

    private float updateRotationRadians(float par1, float par2, float par3)
    {
        float var4 = (par2 - par1);
        var4 %= (float) Math.PI * 2;
        if (var4 >= Math.PI) var4 -= (float) Math.PI * 2;
        if (var4 < -Math.PI) var4 += (float) Math.PI * 2;
        if (var4 > par3) var4 = par3;
        if (var4 < -par3) var4 = -par3;
        return par1 + var4;
    }
}
