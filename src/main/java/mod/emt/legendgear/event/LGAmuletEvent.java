package mod.emt.legendgear.event;

import mod.emt.legendgear.network.LGPacketAeroActivation;
import mod.emt.legendgear.network.LGPacketHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import baubles.api.cap.BaublesCapabilities;
import baubles.api.inv.BaublesInventoryWrapper;
import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.client.particle.LGParticleHandler;
import mod.emt.legendgear.entity.LGEntityQuake;
import mod.emt.legendgear.init.LGSoundEvents;
import mod.emt.legendgear.item.LGItemAeroAmulet;
import mod.emt.legendgear.item.LGItemGeoAmulet;
import mod.emt.legendgear.item.LGItemPyroAmulet;
import net.minecraftforge.fml.common.network.NetworkRegistry;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
public class LGAmuletEvent
{
    public static final String AERO_PARTICLE_TIMER = "LGAeroParticleTimer";
    public static final int AERO_PARTICLE_DURATION = 120;
    private static final int AERO_PARTICLE_FADE = 30;

    @SubscribeEvent
    public static void onAeroAmuletTick(TickEvent.PlayerTickEvent event)
    {
        EntityPlayer player = event.player;
        World world = player.world;

        if (event.phase != TickEvent.Phase.END || world.isRemote || !player.isEntityAlive())
        {
            return;
        }

        if (!player.hasCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null))
        {
            return;
        }

        BaublesInventoryWrapper inv = new BaublesInventoryWrapper(player.getCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null));
        ItemStack stack = inv.getStackInSlot(0);
        if (!(stack.getItem() instanceof LGItemAeroAmulet))
        {
            return;
        }

        for (EntityArrow arrow : world.getEntitiesWithinAABB(EntityArrow.class, player.getEntityBoundingBox().grow(2.0D)))
        {
            if (stack.isEmpty())
            {
                break;
            }

            if (arrow.isDead || arrow.shootingEntity == player)
            {
                continue;
            }

            double dx = arrow.posX - arrow.prevPosX;
            double dy = arrow.posY - arrow.prevPosY;
            double dz = arrow.posZ - arrow.prevPosZ;
            if (dx * dx + dy * dy + dz * dz <= 0.01D)
            {
                continue;
            }

            arrow.motionX *= -1.0D;
            arrow.motionY *= -1.0D;
            arrow.motionZ *= -1.0D;

            double horizontalSpeed = Math.sqrt(arrow.motionX * arrow.motionX + arrow.motionZ * arrow.motionZ);

            arrow.rotationYaw = (float) Math.toDegrees(Math.atan2(arrow.motionX, arrow.motionZ));
            arrow.rotationPitch = (float) Math.toDegrees(Math.atan2(arrow.motionY, horizontalSpeed));
            arrow.prevRotationYaw = arrow.rotationYaw;
            arrow.prevRotationPitch = arrow.rotationPitch;
            arrow.shootingEntity = player;
            arrow.velocityChanged = true;

            if (world instanceof WorldServer)
            {
                ((WorldServer) world).getEntityTracker().sendToTracking(arrow, new SPacketEntityVelocity(arrow));
            }

            double power = arrow.getDamage();
            stack.damageItem((int) power, player);
            arrow.setDamage(power * 1.5D);
            arrow.setIsCritical(true);
            world.playSound(null, arrow.getPosition(), LGSoundEvents.ITEM_AMULET_REPEL.getSoundEvent(), SoundCategory.PLAYERS, 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
            LGPacketHandler.INSTANCE.sendToAllAround(new LGPacketAeroActivation(player.getEntityId(), arrow.posX, arrow.posY, arrow.posZ, arrow.motionX, arrow.motionY, arrow.motionZ),
                    new NetworkRegistry.TargetPoint(world.provider.getDimension(), player.posX, player.posY, player.posZ, 64.0D));
        }
    }

    @SubscribeEvent
    public static void onAeroParticleTick(TickEvent.PlayerTickEvent event)
    {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || !player.world.isRemote)
        {
            return;
        }

        int timer = player.getEntityData().getInteger(AERO_PARTICLE_TIMER);
        if (timer <= 0)
        {
            return;
        }

        double fade = Math.min(timer / (double) AERO_PARTICLE_FADE, 1.0D);
        int count = -player.ticksExisted;

        for (int j = 0; j < 3; j++)
        {
            if (player.getRNG().nextDouble() > fade)
            {
                continue;
            }

            double azimuth = count * 0.3D + j * Math.PI * 2.0D / 3.0D;
            double r = 2.0D;
            double elevation = Math.sin(count * 0.13D + j * Math.PI * 2.0D / 3.0D);
            double y = Math.sin(elevation) * r + player.posY;
            double out = Math.cos(elevation);
            double x = Math.sin(azimuth) * out * r + player.posX;
            double z = Math.cos(azimuth) * out * r + player.posZ;
            LGParticleHandler.spawnAttachedMagicRuneFX(player, x, y, z, player.getRNG().nextGaussian() * 0.002D, player.getRNG().nextGaussian() * 0.002D, player.getRNG().nextGaussian() * 0.002D, 1.0F);
        }

        player.getEntityData().setInteger(AERO_PARTICLE_TIMER, timer - 1);
    }

    @SubscribeEvent
    public static void onAmuletEffectHurt(LivingHurtEvent event)
    {
        if (event.getEntityLiving() instanceof EntityPlayer)
        {
            DamageSource source = event.getSource();
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            World world = player.getEntityWorld();
            BaublesInventoryWrapper inv = new BaublesInventoryWrapper(player.getCapability(BaublesCapabilities.CAPABILITY_BAUBLES, null));
            ItemStack stack = inv.getStackInSlot(0);
            if (stack.getItem() instanceof LGItemGeoAmulet && source == DamageSource.FALL)
            {
                if (!world.isRemote)
                {
                    stack.damageItem((int) event.getAmount(), event.getEntityLiving());
                    float scale = Math.min(event.getAmount() / 20.0F, 1.0F);
                    double radius = 3.0D + 12.0D * scale;
                    LGEntityQuake quake = new LGEntityQuake(world, player.posX, player.posY, player.posZ, player, true, radius);
                    quake.damage_per_hit = (int) event.getAmount();
                    world.spawnEntity(quake);
                    world.playSound(null, quake.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.4F + 3.0F * scale, 1.2F - scale * 0.8F);
                }
                event.setCanceled(true);
            }
            else if (stack.getItem() instanceof LGItemPyroAmulet && source.isFireDamage())
            {
                if (!world.isRemote)
                {
                    stack.damageItem((int) event.getAmount(), event.getEntityLiving());
                    player.heal(event.getAmount());
                    world.playSound(null, player.getPosition(), LGSoundEvents.ITEM_RECOVERY_HEART_PICKUP.getSoundEvent(), SoundCategory.PLAYERS, 0.2F, 1.0F);
                    player.hurtResistantTime = player.maxHurtResistantTime;
                    player.extinguish();
                }
                event.setCanceled(true);
            }
        }
    }
}