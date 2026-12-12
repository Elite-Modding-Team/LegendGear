package mod.emt.legendgear.init;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.client.model.LGDigitItemModel;
import mod.emt.legendgear.item.LGItemBombBag;
import mod.emt.legendgear.item.LGItemQuiver;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Objects;
import java.util.function.ToIntFunction;

@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID, value = Side.CLIENT)
public class LGItemModels
{
    @SubscribeEvent
    public static void onModelBake(ModelBakeEvent event)
    {
        registerDigitModel(event, LGItems.BOMB_BAG, "items/bomb_bag", LGItemBombBag::getBombCount, true);
        registerDigitModel(event, LGItems.QUIVER, "items/quiver", LGItemQuiver::getArrowCount, true);
    }

    private static void registerDigitModel(ModelBakeEvent event, Item item, String texture, ToIntFunction<ItemStack> countFunction, boolean guiOnly)
    {
        ModelResourceLocation location = new ModelResourceLocation(Objects.requireNonNull(item.getRegistryName()), "inventory");
        IBakedModel originalModel = event.getModelRegistry().getObject(location);

        if (originalModel != null)
        {
            event.getModelRegistry().putObject(location, new LGDigitItemModel(originalModel, new ResourceLocation(LegendGear.MOD_ID, texture), countFunction, guiOnly));
        }
    }
}