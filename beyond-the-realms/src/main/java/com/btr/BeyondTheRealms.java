package com.btr;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class BeyondTheRealms implements ModInitializer {
    public static final String ID = "btr";

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(ID, name);
    }

    @Override
    public void onInitialize() {
        Content.register();
        Creatures.register();
        Markers.register();
        Ambient.register();
        WorldGen.register();
    }
}
