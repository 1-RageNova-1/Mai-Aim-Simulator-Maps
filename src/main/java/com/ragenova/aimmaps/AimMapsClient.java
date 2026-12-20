package com.ragenova.aimmaps;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AimMapsClient implements ClientModInitializer {
    public static final String MOD_ID = "mai_aim_simulator_maps";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String CATALOG_URL = "https://raw.githubusercontent.com/1-RageNova-1/Mai-Aim-Simulator-Maps/main/catalog/maps.json";

    @Override
    public void onInitializeClient() {
        LOGGER.info("Mai Aim Simulator Maps loaded. Catalogue: {}", CATALOG_URL);
    }
}
