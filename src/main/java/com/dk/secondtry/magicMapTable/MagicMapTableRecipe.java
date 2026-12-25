package com.dk.secondtry.magicMapTable;

import com.dk.secondtry.ModRecipes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public record MagicMapTableRecipe(Ingredient inputItem1,Ingredient inputItem2,Ingredient inputItem3, ItemStack output, TagKey<Structure> structure) implements Recipe<MagicMapTableRecipeinput> {

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, inputItem1, inputItem2, inputItem3);
    }

    @Override
    public boolean matches(MagicMapTableRecipeinput input, Level level) {
        if (level.isClientSide()){
            return false;
        }
        return inputItem1.test(input.getItem(0))
                && inputItem2.test(input.getItem(1))
                && inputItem3.test(input.getItem(2));
    }

    @Override
    public ItemStack assemble(MagicMapTableRecipeinput input, HolderLookup.Provider provider) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int i, int i1) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MAGIC_MAP_TABLE_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.MAGIC_MAP_TABLE_RECIPE_TYPE.get();
    }

    public static ItemStack createStructureMap(ServerLevel level, BlockPos origin, TagKey<Structure> structure) {
        BlockPos target = level.findNearestMapStructure(structure, origin, 100, true);
        if (target == null) return ItemStack.EMPTY;

        ItemStack map = MapItem.create(level, target.getX(), target.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, target, "+", MapDecorationTypes.RED_X);
        return map;
    }
    public static class Serialiser implements RecipeSerializer<MagicMapTableRecipe> {
        public static final MapCodec<MagicMapTableRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient1").forGetter(MagicMapTableRecipe::inputItem1),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient2").forGetter(MagicMapTableRecipe::inputItem2),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient3").forGetter(MagicMapTableRecipe::inputItem3),
                ItemStack.CODEC.fieldOf("result").forGetter(MagicMapTableRecipe::output),
                TagKey.codec(Registries.STRUCTURE).fieldOf("structure").forGetter(MagicMapTableRecipe::structure)
        ).apply(inst, MagicMapTableRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, MagicMapTableRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, MagicMapTableRecipe::inputItem1,
                        Ingredient.CONTENTS_STREAM_CODEC, MagicMapTableRecipe::inputItem2,
                        Ingredient.CONTENTS_STREAM_CODEC, MagicMapTableRecipe::inputItem3,
                        ItemStack.STREAM_CODEC, MagicMapTableRecipe::output,
                        ResourceLocation.STREAM_CODEC.map(
                                id -> TagKey.create(Registries.STRUCTURE, id), TagKey::location),
                        MagicMapTableRecipe::structure,
                        MagicMapTableRecipe::new);

        @Override
        public MapCodec<MagicMapTableRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MagicMapTableRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
