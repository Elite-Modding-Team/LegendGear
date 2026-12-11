package mod.emt.legendgear.util;

import net.minecraft.util.math.MathHelper;

public class Rainbow
{
    public static float r(float phase)
    {
        return getChannel(phase, 0);
    }

    public static float g(float phase)
    {
        return getChannel(phase, 1);
    }

    public static float b(float phase)
    {
        return getChannel(phase, 2);
    }

    private static float getChannel(float phase, int channel)
    {
        phase = (float) (phase * Math.PI * 2.0D);
        float r = (MathHelper.sin(phase) + 1.0F) * 0.5F;
        float g = (MathHelper.sin(phase + 2.0943952F) + 1.0F) * 0.5F;
        float b = (MathHelper.sin(phase + 4.1887903F) + 1.0F) * 0.5F;
        float min = Math.min(r, Math.min(g, b));
        r -= min;
        g -= min;
        b -= min;
        float scaler = 1.0F / Math.max(r, Math.max(g, b));

        switch (channel)
        {
            case 0:
                return Math.min(scaler * r, 1.0F);
            case 1:
                return Math.min(scaler * g * 0.5F + 0.5F, 1.0F);
            case 2:
                return Math.min(scaler * b * 0.5F + 0.5F, 1.0F);
            default:
                return 0.0F;
        }
    }

    public static int getColor(float phase)
    {
        phase = (float) (phase * Math.PI * 2.0D);
        float r = (MathHelper.sin(phase) + 1.0F) * 0.5F;
        float g = (MathHelper.sin(phase + 2.0943952F) + 1.0F) * 0.5F;
        float b = (MathHelper.sin(phase + 4.1887903F) + 1.0F) * 0.5F;
        float min = Math.min(r, Math.min(g, b));
        r -= min;
        g -= min;
        b -= min;
        float scaler = 1.0F / Math.max(r, Math.max(g, b));
        int red = (int) (Math.min(scaler * r, 1.0F) * 255.0F);
        int green = (int) (Math.min(scaler * g * 0.5F + 0.5F, 1.0F) * 255.0F);
        int blue = (int) (Math.min(scaler * b * 0.5F + 0.5F, 1.0F) * 255.0F);
        return (red << 16) | (green << 8) | blue;
    }
}