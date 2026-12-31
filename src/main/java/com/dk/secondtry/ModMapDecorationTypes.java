package com.dk.secondtry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMapDecorationTypes {
    public static final DeferredRegister<MapDecorationType> DECORATIONS =
        DeferredRegister.create(Registries.MAP_DECORATION_TYPE, SecondTry.MODID);

    public static final DeferredHolder<MapDecorationType, MapDecorationType> SIGN =
            DECORATIONS.register("sign", () -> new MapDecorationType(
                    ResourceLocation.fromNamespaceAndPath(SecondTry.MODID, "sign"), // icon
                    true, 0x8B5A2B, true, false));
    public static void register(IEventBus eventBus) {
        DECORATIONS.register(eventBus);
    }
}
