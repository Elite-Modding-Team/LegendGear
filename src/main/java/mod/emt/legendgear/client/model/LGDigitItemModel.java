package mod.emt.legendgear.client.model;

import com.google.common.collect.ImmutableList;
import mod.emt.legendgear.util.DigitHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.common.model.TRSRTransformation;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

public class LGDigitItemModel implements IBakedModel
{
    private final IBakedModel baseModel;
    private final ResourceLocation baseTexture;
    private final ToIntFunction<ItemStack> countFunction;
    private final boolean guiOnly;
    private final Map<Integer, IBakedModel> cache = new HashMap<>();
    private final ItemOverrideList overrides = new ItemOverrideList(Collections.emptyList())
    {
        @Override
        public @NotNull IBakedModel handleItemState(@NotNull IBakedModel originalModel, @NotNull ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity)
        {
            int count = Math.max(0, countFunction.applyAsInt(stack));
            count %= 1000;
            return cache.computeIfAbsent(count, LGDigitItemModel.this::bakeDigitModel);
        }
    };

    public LGDigitItemModel(IBakedModel baseModel, ResourceLocation baseTexture, ToIntFunction<ItemStack> countFunction, boolean guiOnly)
    {
        this.baseModel = baseModel;
        this.baseTexture = baseTexture;
        this.countFunction = countFunction;
        this.guiOnly = guiOnly;
    }

    private IBakedModel bakeDigitModel(int count)
    {
        ImmutableList.Builder<ResourceLocation> textures = ImmutableList.builder();
        textures.add(baseTexture);
        textures.add(DigitHelper.getOnes(count));

        if (count >= 10)
        {
            textures.add(DigitHelper.getTens(count));
        }

        if (count >= 100)
        {
            textures.add(DigitHelper.getHundreds(count));
        }

        ItemLayerModel model = new ItemLayerModel(textures.build());
        IBakedModel bakedModel = model.bake(TRSRTransformation.identity(), DefaultVertexFormats.ITEM, location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString()));

        return new LGDigitItemModel(baseModel, baseTexture, countFunction, guiOnly)
        {
            @Override
            public @NotNull List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand)
            {
                return bakedModel.getQuads(state, side, rand);
            }

            @Override
            public @NotNull ItemOverrideList getOverrides()
            {
                return ItemOverrideList.NONE;
            }
        };
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand)
    {
        return baseModel.getQuads(state, side, rand);
    }

    @Override
    public boolean isAmbientOcclusion()
    {
        return baseModel.isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d()
    {
        return baseModel.isGui3d();
    }

    @Override
    public boolean isBuiltInRenderer()
    {
        return false;
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleTexture()
    {
        return baseModel.getParticleTexture();
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull ItemCameraTransforms getItemCameraTransforms()
    {
        return baseModel.getItemCameraTransforms();
    }

    @Override
    public @NotNull ItemOverrideList getOverrides()
    {
        return overrides;
    }

    @Override
    public @NotNull Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.@NotNull TransformType cameraTransformType)
    {
        if (guiOnly && cameraTransformType != ItemCameraTransforms.TransformType.GUI)
        {
            return baseModel.handlePerspective(cameraTransformType);
        }

        return Pair.of(this, baseModel.handlePerspective(cameraTransformType).getRight());
    }
}