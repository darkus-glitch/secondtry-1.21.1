package com.dk.secondtry.magicMapTable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record MagicMapTableRecipeinput(ItemStack input1,ItemStack input2,ItemStack input3) implements RecipeInput {
    public ItemStack getItem(int slot) {
        ItemStack var10000;
        switch (slot) {
            case 0 -> var10000 = this.input1;
            case 1 -> var10000 = this.input2;
            case 2 -> var10000 = this.input3;
            default -> throw new IllegalArgumentException("Recipe does not contain slot " + slot);
        }

        return var10000;
    }

    public int size() {return 3;}

    public boolean isEmpty() {
        return this.input1.isEmpty() && this.input2.isEmpty() && this.input3.isEmpty();
    }
}
