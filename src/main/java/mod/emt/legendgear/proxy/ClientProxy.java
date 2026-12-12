package mod.emt.legendgear.proxy;

import mod.emt.legendgear.client.render.LGRenderSpellReticle;
import mod.emt.legendgear.init.LGItems;
import mod.emt.legendgear.item.LGItemBombBag;
import mod.emt.legendgear.item.LGItemQuiver;
import mod.emt.legendgear.util.DigitHelper;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    public void preInit()
    {
        super.preInit();
    }

    public void init()
    {
        super.init();
        MinecraftForge.EVENT_BUS.register(new LGRenderSpellReticle());

        Minecraft.getMinecraft().getItemColors().registerItemColorHandler((stack, tintIndex) -> DigitHelper.getDigitColor(LGItemBombBag.getBombCount(stack), LGItemBombBag.getCapacity(), tintIndex), LGItems.BOMB_BAG);
        Minecraft.getMinecraft().getItemColors().registerItemColorHandler((stack, tintIndex) -> DigitHelper.getDigitColor(LGItemQuiver.getArrowCount(stack), LGItemQuiver.getCapacity(), tintIndex), LGItems.QUIVER);
    }

    public void postInit()
    {
        super.postInit();
    }
}
