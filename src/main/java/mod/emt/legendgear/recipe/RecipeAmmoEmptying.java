package mod.emt.legendgear.recipe;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;
import org.jetbrains.annotations.NotNull;

public class RecipeAmmoEmptying extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe
{
    private final Item container;
    private final Item ammunition;

    public RecipeAmmoEmptying(Item container, Item ammunition)
    {
        this.container = container;
        this.ammunition = ammunition;
    }

    private int findContainerSlot(InventoryCrafting inventory)
    {
        int slot = -1;

        for (int i = 0; i < inventory.getSizeInventory(); i++)
        {
            ItemStack stack = inventory.getStackInSlot(i);

            if (stack.isEmpty())
            {
                continue;
            }

            if (stack.getItem() != container || slot != -1)
            {
                return -1;
            }

            slot = i;
        }

        return slot;
    }

    @Override
    public boolean matches(@NotNull InventoryCrafting inventory, @NotNull World world)
    {
        int slot = findContainerSlot(inventory);
        return slot != -1 && inventory.getStackInSlot(slot).getMetadata() > 0;
    }

    @Override
    public @NotNull ItemStack getCraftingResult(@NotNull InventoryCrafting inventory)
    {
        int slot = findContainerSlot(inventory);

        if (slot == -1)
        {
            return ItemStack.EMPTY;
        }

        ItemStack stack = inventory.getStackInSlot(slot);
        return stack.getMetadata() > 0 ? new ItemStack(ammunition, 1) : ItemStack.EMPTY;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(InventoryCrafting inventory)
    {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inventory.getSizeInventory(), ItemStack.EMPTY);
        int slot = findContainerSlot(inventory);

        if (slot != -1)
        {
            ItemStack stack = inventory.getStackInSlot(slot);
            ItemStack result = stack.copy();
            result.setCount(1);
            result.setItemDamage(Math.max(stack.getMetadata() - 1, 0));
            remaining.set(slot, result);
        }

        return remaining;
    }

    @Override
    public boolean canFit(int width, int height)
    {
        return width * height >= 1;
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