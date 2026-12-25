package com.dk.secondtry;

import com.dk.secondtry.magicMapTable.MagicMapTableCraftingMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, SecondTry.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<MagicMapTableCraftingMenu>> MAP_TABLE_MENU =
            MENUS.register("map_table_menu",
                    () -> new MenuType<>(MagicMapTableCraftingMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
