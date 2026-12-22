package com.example.nametag;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomNametagMod implements ClientModInitializer {
    public static final String MOD_ID = "customnametag";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Identifier MEDIA_BADGE = Identifier.of(MOD_ID, "textures/gui/media_badge.png");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Custom Nametag Mod initialized!");
    }
}
