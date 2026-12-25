package com.dk.secondtry;

import com.dk.secondtry.magicMapTable.MagicMapTableRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALISERS=
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, SecondTry.MODID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, SecondTry.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MagicMapTableRecipe>> MAGIC_MAP_TABLE_RECIPE_SERIALIZER =
            SERIALISERS.register("magic_map_table_crafting", MagicMapTableRecipe.Serialiser::new);
    public static final DeferredHolder<RecipeType<?>, RecipeType<MagicMapTableRecipe>> MAGIC_MAP_TABLE_RECIPE_TYPE =
            TYPES.register("magic_map_table_crafting", ()-> new RecipeType<MagicMapTableRecipe>() {
                @Override
                public String toString() {
                    return "magic_map_table";
                }
            });

    public static void register(IEventBus eventBus){
        SERIALISERS.register(eventBus);
        TYPES.register(eventBus);
    }

}
