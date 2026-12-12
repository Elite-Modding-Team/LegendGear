package mod.emt.legendgear.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mod.emt.legendgear.util.QuiverHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemBow.class)
public abstract class ItemBowMixin
{
    @WrapOperation(
            method = {
                    "onItemRightClick",
                    "onPlayerStoppedUsing"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemBow;findAmmo(Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"
            )
    )
    private ItemStack legendgear$findQuiverAmmo(ItemBow bow, EntityPlayer player, Operation<ItemStack> original)
    {
        ItemStack ammo = original.call(bow, player);
        ItemStack quiver = QuiverHelper.findNonEmptyQuiver(player);

        if (quiver.isEmpty())
        {
            return ammo;
        }

        if (ammo.isEmpty())
        {
            return QuiverHelper.findAmmo(player);
        }

        if (ammo == player.getHeldItemOffhand() || ammo == player.getHeldItemMainhand())
        {
            return ammo;
        }

        for (ItemStack stack : player.inventory.mainInventory)
        {
            if (stack == ammo)
            {
                return ammo;
            }

            if (stack == quiver)
            {
                return QuiverHelper.findAmmo(player);
            }
        }

        return ammo;
    }

    @WrapOperation(method = "onPlayerStoppedUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;shrink(I)V"))
    private void legendgear$consumeQuiverAmmo(ItemStack ammo, int amount, Operation<Void> original, ItemStack bow, World world, EntityLivingBase entityLiving, int timeLeft)
    {
        int previousCount = ammo.getCount();
        original.call(ammo, amount);
        int consumed = Math.max(0, previousCount - ammo.getCount());

        if (entityLiving instanceof EntityPlayer)
        {
            QuiverHelper.consumeAmmo((EntityPlayer) entityLiving, ammo, consumed);
        }
    }
}