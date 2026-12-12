package mod.emt.legendgear.util;

import mod.emt.legendgear.LegendGear;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID, value = Side.CLIENT)
public final class DigitHelper
{
    private static final ResourceLocation[] ONES = new ResourceLocation[10];
    private static final ResourceLocation[] TENS = new ResourceLocation[10];
    private static final ResourceLocation[] HUNDREDS = new ResourceLocation[10];

    static
    {
        for (int i = 0; i < 10; i++)
        {
            ONES[i] = new ResourceLocation(LegendGear.MOD_ID, "digits/ones/0" + i);
            TENS[i] = new ResourceLocation(LegendGear.MOD_ID, "digits/tens/1" + i);
            HUNDREDS[i] = new ResourceLocation(LegendGear.MOD_ID, "digits/hundreds/10" + i);
        }
    }

    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event)
    {
        for (int i = 0; i < 10; i++)
        {
            event.getMap().registerSprite(ONES[i]);
            event.getMap().registerSprite(TENS[i]);
            event.getMap().registerSprite(HUNDREDS[i]);
        }
    }

    public static ResourceLocation getOnes(int count)
    {
        return ONES[count % 10];
    }

    public static ResourceLocation getTens(int count)
    {
        return TENS[count / 10 % 10];
    }

    public static ResourceLocation getHundreds(int count)
    {
        return HUNDREDS[count / 100 % 10];
    }

    public static int getDigitColor(int count, int capacity, int tintIndex)
    {
        if (tintIndex == 1 && count == 0)
        {
            return 0xAAAAAA;
        }

        if (tintIndex > 0 && count >= capacity)
        {
            return 0xFFFF55;
        }

        return 0xFFFFFF;
    }
}