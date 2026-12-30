package de.philipp.viabedrock_buffer_fix.client;

import net.fabricmc.api.ClientModInitializer;

public class ViaBedrock_Buffer_FixClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BufferFixConfig.load();
    }
}
