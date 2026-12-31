package com.dk.secondtry.magicMapTable;

import com.dk.secondtry.ModBlocks;
import com.dk.secondtry.ModMenuTypes;
import com.dk.secondtry.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;


public class MagicMapTableCraftingMenu extends RecipeBookMenu<MagicMapTableRecipeinput, MagicMapTableRecipe> {
    public static final int RESULT_SLOT = 0;
    private static final int CRAFT_SLOT_START = 1;
    private static final int CRAFT_SLOT_END = 4;
    private static final int INV_SLOT_START = 4;
    private static final int INV_SLOT_END = 31;
    private static final int USE_ROW_SLOT_START = 31;
    private static final int USE_ROW_SLOT_END = 40;
    private final CraftingContainer craftSlots;
    private final ResultContainer resultSlots;
    private final ContainerLevelAccess access;
    private final Player player;
    private boolean placingRecipe;

    public MagicMapTableCraftingMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public MagicMapTableCraftingMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenuTypes.MAP_TABLE_MENU.get(), containerId);
        this.craftSlots = new TransientCraftingContainer(this, 3, 1);
        this.resultSlots = new ResultContainer();
        this.access = access;
        this.player = playerInventory.player;
        this.addSlot(new Slot(this.resultSlots, 0, 145, 39) {
            public boolean mayPlace(ItemStack stack) {
                return false; // players can't put items into the output
            }

            public void onTake(Player player, ItemStack stack) {
                fillMap(stack); // turns the blank map into a structure map
                for (int i = 0; i < 3; i++) {
                    craftSlots.removeItem(i, 1); // uses up the ingredients
                }
                super.onTake(player, stack);
            }
        });

        this.addSlot(new Slot(this.craftSlots, 0, 44, 27));
        this.addSlot(new Slot(this.craftSlots, 1, 80, 61));
        this.addSlot(new Slot(this.craftSlots, 2, 80, 27));

        for(int k = 0; k < 3; ++k) {
            for(int i1 = 0; i1 < 9; ++i1) {
                this.addSlot(new Slot(playerInventory, i1 + k * 9 + 9, 8 + i1 * 18, 84 + k * 18));
            }
        }

        for(int l = 0; l < 9; ++l) {
            this.addSlot(new Slot(playerInventory, l, 8 + l * 18, 142));
        }

    }
    private static MagicMapTableRecipeinput createInput(CraftingContainer slots) {
        return new MagicMapTableRecipeinput(
                slots.getItem(0),
                slots.getItem(1),
                slots.getItem(2));
    }

    protected static void slotChangedCraftingGrid(AbstractContainerMenu menu, Level level, Player player, CraftingContainer craftSlots, ResultContainer resultSlots, @Nullable RecipeHolder<MagicMapTableRecipe> recipe) {
        if (level.isClientSide) return;

        MagicMapTableRecipeinput input = createInput(craftSlots);
        ItemStack result = level.getRecipeManager()
                .getRecipeFor(ModRecipes.MAGIC_MAP_TABLE_RECIPE_TYPE.get(), input, level, recipe)
                .map(holder -> holder.value().assemble(input, level.registryAccess()))
                .orElse(ItemStack.EMPTY);

        resultSlots.setItem(0, result);
        menu.setRemoteSlot(0, result);
        ((ServerPlayer) player).connection.send(new ClientboundContainerSetSlotPacket(
                menu.containerId, menu.incrementStateId(), 0, result));
    }
    public void slotsChanged(Container inventory) {
        if (!this.placingRecipe) {
            this.access.execute((p_344363_, p_344364_) -> slotChangedCraftingGrid(this, p_344363_,
                    this.player, this.craftSlots, this.resultSlots, (RecipeHolder)null));
        }

    }
    public void beginPlacingRecipe() {
        this.placingRecipe = true;
    }

    public void finishPlacingRecipe(RecipeHolder<MagicMapTableRecipe> recipe) {
        this.placingRecipe = false;
        this.access.execute((p_344361_, p_344362_) -> slotChangedCraftingGrid(this, p_344361_, this.player, this.craftSlots, this.resultSlots, recipe));
    }

    public void fillCraftSlotsStackedContents(StackedContents itemHelper) {
        this.craftSlots.fillStackedContents(itemHelper);
    }

    public void clearCraftingContent() {
        this.craftSlots.clearContent();
        this.resultSlots.clearContent();
    }

    public boolean recipeMatches(RecipeHolder<MagicMapTableRecipe> recipe) {
        return recipe.value().matches(createInput(this.craftSlots), this.player.level());
    }

    private void fillMap(ItemStack stack) {
        if (stack.isEmpty() || stack.has(DataComponents.MAP_ID)) return;
        if (!(this.player.level() instanceof ServerLevel level)) return;

        level.getRecipeManager()
                .getRecipeFor(ModRecipes.MAGIC_MAP_TABLE_RECIPE_TYPE.get(), createInput(this.craftSlots), level)
                .ifPresent(holder -> stack.applyComponents(MagicMapTableRecipe
                        .createStructureMap(level, this.player.blockPosition(), holder.value().structure())
                        .getComponentsPatch()));
    }

    public void removed(Player player) {
        super.removed(player);
        this.access.execute((p_39371_, p_39372_) -> this.clearContainer(player, this.craftSlots));
    }
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.MAP_SUMMONING_TABLE.get());
    }

    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index == 0) {
                this.access.execute((level, pos) -> itemstack1.getItem().onCraftedBy(itemstack1, level, player));
                if (!this.moveItemStackTo(itemstack1, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(itemstack1, itemstack);
            } else if (index >= 4 && index < 40) {
                if (!this.moveItemStackTo(itemstack1, 1, 4, false)) {
                    if (index < 31) {
                        if (!this.moveItemStackTo(itemstack1, 31, 40, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(itemstack1, 4, 31, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(itemstack1, 4, 40, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemstack1);
            if (index == 0) {
                fillMap(itemstack1);
                player.drop(itemstack1, false);
            }
        }

        return itemstack;
    }
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    public int getResultSlotIndex() {
        return 0;
    }

    public int getGridWidth() {
        return 0;
    }

    public int getGridHeight() {
        return 0;
    }

    public int getSize() {
        return 10;
    }

    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.CRAFTING;
    }

    public boolean shouldMoveToInventory(int slotIndex) {
        return slotIndex != this.getResultSlotIndex();
    }

}
