package mod.emt.legendgear.augment;

import java.util.HashMap;
import java.util.Map;

import mod.emt.legendgear.util.MedallionAugmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;

public class MedallionAugmentRegistry
{
    private static final Map<String, IMedallionAugment> AUGMENTS = new HashMap<>();
    private static final Map<String, ResourceLocation> AUGMENT_ICONS = new HashMap<>();

    public static void register(String key, IMedallionAugment ability)
    {
        register(key, ability, null);
    }

    public static void register(String key, IMedallionAugment ability, ResourceLocation icon)
    {
        AUGMENTS.put(key, ability);

        if (icon != null)
        {
            AUGMENT_ICONS.put(key, icon);
        } else
        {
            AUGMENT_ICONS.remove(key);
        }
    }

    public static IMedallionAugment get(String key)
    {
        return AUGMENTS.get(key);
    }

    public static ResourceLocation getAugmentIcon(String key)
    {
        return AUGMENT_ICONS.get(key);
    }

    public static void trigger(EntityPlayer player, EnumHand hand, ItemStack tool)
    {
        String medallionKey = MedallionAugmentHelper.getAugment(tool);
        if (medallionKey != null)
        {
            IMedallionAugment ability = get(medallionKey);
            if (ability != null)
            {
                ability.executeAbility(player, hand, tool);
            }
        }
    }
}