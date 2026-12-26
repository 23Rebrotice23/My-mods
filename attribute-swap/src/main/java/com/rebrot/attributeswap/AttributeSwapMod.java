package com.rebrot.attributeswap;

import net.fabricmc.api.ClientModInitializer;

public final class AttributeSwapMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AttributeSwap.register();
    }
}
