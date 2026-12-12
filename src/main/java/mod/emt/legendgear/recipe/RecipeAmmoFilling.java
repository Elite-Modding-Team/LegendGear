package mod.emt.legendgear.recipe;

import java.util.function.IntSupplier;

import mod.emt.legendgear.config.LGConfig;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;
import org.jetbrains.annotations.NotNull;

public class RecipeAmmoFilling extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe
{
    private final Item container;
    private final Item ammunition;
    private final IntSupplier capacity;

    public RecipeAmmoFilling(Item container, Item ammunition, IntSupplier capacity)
    {
        this.container = container;
        this.ammunition = ammunition;
        this.capacity = capacity;
    }

    private ItemStack findContainer(InventoryCrafting inventory)
    {
        ItemStack result = ItemStack.EMPTY;

        for (int i = 0; i < inventory.getSizeInventory(); i++)
        {
            ItemStack stack = inventory.getStackInSlot(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (stack.getItem() == container)
            {
                if (!result.isEmpty())
                {
                    return ItemStack.EMPTY;
                }

                result = stack;
            }
            else if (stack.getItem() != ammunition)
            {
                return ItemStack.EMPTY;
            }
        }

        return result;
    }

    private int getAmmoCount(InventoryCrafting inventory)
    {
        int count = 0;

        for (int i = 0; i < inventory.getSizeInventory(); i++)
        {
            ItemStack stack = inventory.getStackInSlot(i);

            if (!stack.isEmpty() && stack.getItem() == ammunition)
            {
                count++;
            }
        }

        return count;
    }

    @Override
    public boolean matches(@NotNull InventoryCrafting inventory, @NotNull World world)
    {
        if (!LGConfig.GENERAL_SETTINGS.enableFillRecipes)
        {
            return false;
        }

        ItemStack stack = findContainer(inventory);
        if (stack.isEmpty())
        {
            return false;
        }

        int count = getAmmoCount(inventory);
        return count > 0 && stack.getMetadata() + count <= capacity.getAsInt();
    }

    @Override
    public @NotNull ItemStack getCraftingResult(@NotNull InventoryCrafting inventory)
    {
        ItemStack stack = findContainer(inventory);
        if (stack.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        int count = getAmmoCount(inventory);
        if (count <= 0 || stack.getMetadata() + count > capacity.getAsInt())
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = stack.copy();
        result.setCount(1);
        result.setItemDamage(stack.getMetadata() + count);
        return result;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(InventoryCrafting inventory)
    {
        return NonNullList.withSize(inventory.getSizeInventory(), ItemStack.EMPTY);
    }

    @Override
    public boolean canFit(int width, int height)
    {
        return width * height >= 2;
    }

    @Override
    public @NotNull ItemStack getRecipeOutput()
    {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isDynamic()
    {
        return true;
    }
}