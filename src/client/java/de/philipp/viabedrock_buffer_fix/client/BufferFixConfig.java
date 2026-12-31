package de.philipp.viabedrock_buffer_fix.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import de.philipp.viabedrock_buffer_fix.ViaBedrock_Buffer_Fix;

public final class BufferFixConfig {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final Path FILE =
            FabricLoader.getInstance().getConfigDir()
                    .resolve("viabedrock_buffer_fix.json");

    private static final int DEFAULT_MAX_PACKETS = 40_000;
    private static final int DEFAULT_BUFFER_MIB = 256;

    private static volatile int maxPackets = DEFAULT_MAX_PACKETS;
    private static volatile int maxBufferMiB = DEFAULT_BUFFER_MIB;

    private BufferFixConfig() {}

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());

            if (Files.exists(FILE)) {
                ConfigData data = GSON.fromJson(
                        Files.readString(FILE), ConfigData.class);

                if (data != null) {
                    maxPackets = clamp(data.maxPackets, 1, 1_000_000);
                    maxBufferMiB = clamp(data.maxBufferMiB, 1, 2047);
                }
            }

            save();

        } catch (Exception e) {
            ViaBedrock_Buffer_Fix.LOGGER.error(
                    "Could not load buffer configuration", e);
        }
    }

    public static int maxPackets() {
        return maxPackets;
    }

    public static int maxBytes() {
        return maxBufferMiB * 1024 * 1024;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());

            ConfigData data = new ConfigData();
            data.maxPackets = maxPackets;
            data.maxBufferMiB = maxBufferMiB;

            Files.writeString(FILE, GSON.toJson(data));

        } catch (IOException e) {
            ViaBedrock_Buffer_Fix.LOGGER.error(
                    "Could not save buffer configuration", e);
        }
    }

    public static Screen createScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("ViaBedrock Buffer Fix"));

        ConfigCategory general = builder.getOrCreateCategory(
                Component.literal("Buffer limits"));

        var entries = builder.entryBuilder();

        general.addEntry(entries.startIntField(
                        Component.literal("Maximum packets"),
                        maxPackets)
                .setDefaultValue(DEFAULT_MAX_PACKETS)
                .setMin(1)
                .setMax(1_000_000)
                .setTooltip(Component.literal(
                        "Maximum number of buffered packets."))
                .setSaveConsumer(value -> maxPackets = value)
                .build());

        general.addEntry(entries.startIntField(
                        Component.literal("Maximum buffer (MiB)"),
                        maxBufferMiB)
                .setDefaultValue(DEFAULT_BUFFER_MIB)
                .setMin(1)
                .setMax(2047)
                .setTooltip(Component.literal(
                        "Maximum buffered payload size in MiB."))
                .setSaveConsumer(value -> maxBufferMiB = value)
                .build());

        builder.setSavingRunnable(BufferFixConfig::save);

        return builder.build();
    }

    private static final class ConfigData {
        private int maxPackets = DEFAULT_MAX_PACKETS;
        private int maxBufferMiB = DEFAULT_BUFFER_MIB;
    }
}
