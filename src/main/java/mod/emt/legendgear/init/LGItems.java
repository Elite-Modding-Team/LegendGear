package mod.emt.legendgear.init;

import javax.annotation.Nonnull;

import mod.emt.legendgear.block.LGBlockDungeonLock;
import mod.emt.legendgear.spell.LGSpellRegistry;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;

import mod.emt.legendgear.LegendGear;
import mod.emt.legendgear.block.LGBlockStarstone;
import mod.emt.legendgear.item.*;
import mod.emt.legendgear.item.base.*;

@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = LegendGear.MOD_ID)
@GameRegistry.ObjectHolder(LegendGear.MOD_ID)
public class LGItems
{
    public static final LGItemAeroAmulet AERO_AMULET = null;
    public static final LGItemBase AZURITE = null;
    public static final LGItemCharm BLAST_CHARM = null;
    public static final LGItemBomb BOMB = null;
    public static final LGItemBombBag BOMB_BAG = null;
    public static final LGItemRockCandy CHORUS_FRUIT_ROCK_CANDY = null;
    public static final LGItemRockCandy DIAMOND_ROCK_CANDY = null;
    public static final LGItemDimensionalCatalyst DIMENSIONAL_CATALYST = null;
    public static final LGItemDungeonKey DUNGEON_KEY = null;
    public static final LGItemEarthMedallion EARTH_MEDALLION = null;
    public static final LGItemEmeraldPiece EMERALD_PIECE = null;
    public static final LGItemEnderMedallion ENDER_MEDALLION = null;
    public static final LGItemSpellTome ENDER_TOME = null;
    public static final LGItemRockCandy EMERALD_ROCK_CANDY = null;
    public static final LGItemEmeraldShard EMERALD_SHARD = null;
    public static final LGItemCharm FEATHER_CHARM = null;
    public static final LGItemFireMedallion FIRE_MEDALLION = null;
    public static final LGItemSpellTome FIRE_TOME = null;
    public static final LGItemFortuneCookie FORTUNE_COOKIE = null;
    public static final LGItemBase FULGURITE = null;
    public static final LGItemGeoAmulet GEO_AMULET = null;
    public static final LGItemRockCandy GLOWSTONE_ROCK_CANDY = null;
    public static final LGItemHookshot HOOKSHOT = null;
    public static final LGItemSpellTome ICE_TOME = null;
    public static final LGItemStardust INFUSED_STARDUST = null;
    public static final LGItemStarPiece INFUSED_STAR_PIECE = null;
    public static final LGItemBlockSpecial INFUSED_STARSTONE = null;
    public static final LGItemRockCandy LAPIS_LAZULI_ROCK_CANDY = null;
    public static final LGItemSpellTome LIGHTNING_TOME = null;
    public static final LGItemMagicBoomerang MAGIC_BOOMERANG = null;
    public static final LGItemMagicMirror MAGIC_MIRROR = null;
    public static final LGItemMagicPowder MAGIC_POWDER = null;
    public static final LGItemFood MILK_CHOCOLATE = null;
    public static final LGItemBase NULL_MEDALLION = null;
    public static final LGItemMysticSeed MYSTIC_SEED = null;
    public static final LGItemCharm PHOENIX_CHARM = null;
    public static final LGItemSpellTome PHOENIX_TOME = null;
    public static final LGItemPhoenixFeather PHOENIX_FEATHER = null;
    public static final LGItemPyroAmulet PYRO_AMULET = null;
    public static final LGItemQuiver QUIVER = null;
    public static final LGItemRockCandy QUARTZ_ROCK_CANDY = null;
    public static final LGItemRecord RECORD_DRAGONDOT = null;
    public static final LGItemRockCandy REDSTONE_ROCK_CANDY = null;
    public static final LGItemReedPipes REED_PIPES = null;
    public static final LGItemRecoveryHeart RECOVERY_HEART = null;
    public static final LGItemSlimeSword SLIME_SWORD = null;
    public static final LGItemSpellTome SPIRIT_TOME = null;
    public static final LGItemSpottingScope SPOTTING_SCOPE = null;
    public static final LGItemStardust STARDUST = null;
    public static final LGItemBase STARGLASS_INGOT = null;
    public static final LGItemSword STARGLASS_SWORD = null;
    public static final LGItemStarPiece STAR_PIECE = null;
    public static final LGItemBlockSpecial STARSTONE = null;
    public static final LGItemBase STARSTEEL_INGOT = null;
    public static final LGItemSpellTome STELLAR_TOME = null;
    public static final LGItemTitanBand TITAN_BAND = null;
    public static final LGItemMagicBoomerang TRAINING_BOOMERANG = null;
    public static final LGItemValorHeadband VALOR_HEADBAND = null;
    public static final LGItemWhirlwindBoots WHIRLWIND_BOOTS = null;
    public static final LGItemWindMedallion WIND_MEDALLION = null;
    public static final LGItemSpellTome WIND_TOME = null;

    @SubscribeEvent
    public static void onRegisterItemsEvent(@Nonnull final RegistryEvent.Register<Item> event)
    {
        LegendGear.LOGGER.info("Registering items...");

        final IForgeRegistry<Item> registry = event.getRegistry();

        // ITEMS
        registry.registerAll
            (
                // LegendGear 1
                LGRegistry.setup(new LGItemMagicMirror(), "magic_mirror").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemEmeraldShard(), "emerald_shard").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemEmeraldPiece(), "emerald_piece").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemQuiver(), "quiver").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRecoveryHeart(), "recovery_heart").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemPhoenixFeather(), "phoenix_feather").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemMysticSeed(LGBlocks.MYSTIC_SHRUB, Blocks.GRASS), "mystic_seed").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemEarthMedallion(), "earth_medallion").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemWindMedallion(), "wind_medallion").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemFireMedallion(), "fire_medallion").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemEnderMedallion(), "ender_medallion").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBase(EnumRarity.RARE, "tooltip.legendgear.null_medallion"), "null_medallion").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemAeroAmulet(), "aero_amulet").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemGeoAmulet(), "geo_amulet").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemPyroAmulet(), "pyro_amulet").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemTitanBand(), "titan_band").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemMagicBoomerang(400, 5, 0.8F, LGItems.INFUSED_STARDUST, false), "training_boomerang").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemMagicBoomerang(1500, 10, 1.5F, LGItems.INFUSED_STARDUST, true), "magic_boomerang").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "redstone_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "emerald_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "lapis_lazuli_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "diamond_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "chorus_fruit_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "glowstone_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRockCandy(), "quartz_rock_candy").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemHookshot(), "hookshot").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemFood(2, 0.3F, false), "milk_chocolate").setAlwaysEdible().setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBomb(), "bomb").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBombBag(), "bomb_bag").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemStardust(), "stardust").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemStardust(), "infused_stardust").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemStarPiece(), "star_piece").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemStarPiece(), "infused_star_piece").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBlockSpecial(LGBlocks.STARSTONE_BLOCK, EnumRarity.RARE), "starstone").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBlockSpecial(LGBlocks.INFUSED_STARSTONE_BLOCK, EnumRarity.EPIC), "infused_starstone").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemMagicPowder(), "magic_powder").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemReedPipes(), "reed_pipes").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemSlimeSword(), "slime_sword").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemValorHeadband(LGMaterials.ARMOR_SPECIAL, 0), "valor_headband").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemWhirlwindBoots(LGMaterials.ARMOR_SPECIAL, 0), "whirlwind_boots").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemDungeonKey(), "dungeon_key").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemDungeonLock(LGBlocks.DUNGEON_LOCK), LGBlocks.DUNGEON_LOCK.getRegistryName()),
                // LegendGear 2
                LGRegistry.setup(new LGItemBase(EnumRarity.UNCOMMON, ""), "starglass_ingot").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBase(EnumRarity.UNCOMMON, ""), "starsteel_ingot").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBase(EnumRarity.RARE, "tooltip.legendgear.fulgurite"), "fulgurite").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemDimensionalCatalyst(), "dimensional_catalyst").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemCharm(), "phoenix_charm").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemCharm(), "blast_charm").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemCharm(), "feather_charm").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBase(EnumRarity.UNCOMMON, ""), "azurite").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemRecord("dragondot", LGSoundEvents.RECORD_DRAGONDOT.getSoundEvent(), EnumRarity.EPIC), "record_dragondot").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemFortuneCookie(), "fortune_cookie").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemSpottingScope(), "spotting_scope").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemBestBow(), "best_bow").setCreativeTab(LegendGear.TAB),
                LGRegistry.setup(new LGItemSword(LGMaterials.TOOL_STARGLASS, EnumRarity.RARE), "starglass_sword").setCreativeTab(LegendGear.TAB)
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.FIRE), "fire_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.ICE), "ice_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.LIGHTNING), "lightning_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.STELLAR), "stellar_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.ENDER), "ender_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.WIND), "wind_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.EPIC, LGSpellRegistry.PHOENIX), "phoenix_tome").setCreativeTab(LegendGear.TAB),
                //LGRegistry.setup(new LGItemSpellTome(EnumRarity.RARE, LGSpellRegistry.SPIRIT), "spirit_tome").setCreativeTab(LegendGear.TAB)
            );

        // ITEM BLOCKS
        ForgeRegistries.BLOCKS.getValues().stream()
            .filter(block -> block.getRegistryName().getNamespace().equals(LegendGear.MOD_ID))
            .filter(block -> !(block instanceof LGBlockDungeonLock))
            .filter(block -> !(block instanceof LGBlockStarstone))
            .forEach(block -> registry.register(LGRegistry.setup(new ItemBlock(block), block.getRegistryName())));
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onRegisterModelsEvent(@Nonnull final ModelRegistryEvent event)
    {
        LegendGear.LOGGER.info("Registering item models...");

        // ITEM MODELS
        for (final Item item : ForgeRegistries.ITEMS.getValues())
        {
            if (item.getRegistryName().getNamespace().equals(LegendGear.MOD_ID))
            {
                if (item == Item.getItemFromBlock(LGBlocks.DUNGEON_LOCK))
                {
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.IRON.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=iron"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.GOLD.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=gold"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.DIAMOND.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=diamond"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.EMERALD.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=emerald"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.OBSIDIAN.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=obsidian"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.BOSS.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=boss"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.UNLOCKING_IRON.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=unlocking_iron"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.UNLOCKING_GOLD.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=unlocking_gold"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.UNLOCKING_DIAMOND.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=unlocking_diamond"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.UNLOCKING_EMERALD.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=unlocking_emerald"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.UNLOCKING_OBSIDIAN.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=unlocking_obsidian"));
                    ModelLoader.setCustomModelResourceLocation(item, LGBlockDungeonLock.LockType.UNLOCKING_BOSS.ordinal(), new ModelResourceLocation("legendgear:dungeon_lock", "lock=unlocking_boss"));
                }
                else if (item == DUNGEON_KEY)
                {
                    ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation("legendgear:iron_dungeon_key", "inventory"));
                    ModelLoader.setCustomModelResourceLocation(item, 1, new ModelResourceLocation("legendgear:golden_dungeon_key", "inventory"));
                    ModelLoader.setCustomModelResourceLocation(item, 2, new ModelResourceLocation("legendgear:diamond_dungeon_key", "inventory"));
                    ModelLoader.setCustomModelResourceLocation(item, 3, new ModelResourceLocation("legendgear:emerald_dungeon_key", "inventory"));
                    ModelLoader.setCustomModelResourceLocation(item, 4, new ModelResourceLocation("legendgear:obsidian_dungeon_key", "inventory"));
                    ModelLoader.setCustomModelResourceLocation(item, 5, new ModelResourceLocation("legendgear:boss_dungeon_key", "inventory"));
                }
                else if (item == BOMB_BAG || item == QUIVER)
                {
                    ModelResourceLocation location = new ModelResourceLocation(item.getRegistryName(), "inventory");
                    ModelLoader.setCustomMeshDefinition(item, stack -> location);
                    ModelBakery.registerItemVariants(item, location);
                }
                else
                {
                    ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
                }
            }
        }
    }
}
