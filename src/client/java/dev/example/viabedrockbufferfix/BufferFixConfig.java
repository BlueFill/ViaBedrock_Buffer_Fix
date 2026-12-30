package dev.example.viabedrockbufferfix;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BufferFixConfig implements ClientModInitializer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger("ViaBedrockBufferFix");

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final Path FILE =
            FabricLoader.getInstance().getConfigDir()
                    .resolve("viabedrock-buffer-fix.json");

    private static final int DEFAULT_MULTIPLIER = 4;

    private static Settings settings = new Settings();

    public static final class Settings {
        public int multiplier = DEFAULT_MULTIPLIER;
    }

    @Override
    public void onInitializeClient() {
        load();
    }

    public static int scaleLimit(int original) {
        long result = (long) original * settings.multiplier;

        return (int) Math.min(result, Integer.MAX_VALUE);
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) {
                Settings loaded = GSON.fromJson(
                        Files.readString(FILE), Settings.class);

                if (loaded != null) {
                    settings = loaded;
                }
            }

            settings.multiplier =
                    Math.max(1, Math.min(16, settings.multiplier));

            save();

        } catch (Exception e) {
            LOGGER.error("Could not load configuration", e);
        }
    }

    private static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(settings));
        } catch (IOException e) {
            LOGGER.error("Could not save configuration", e);
        }
    }

    public static Screen createScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("ViaBedrock Buffer Fix"));

        ConfigCategory general = builder.getOrCreateCategory(
                Component.literal("General"));

        general.addEntry(builder.entryBuilder()
                .startIntField(
                        Component.literal("Buffer limit multiplier"),
                        settings.multiplier)
                .setDefaultValue(DEFAULT_MULTIPLIER)
                .setMin(1)
                .setMax(16)
                .setTooltip(Component.literal(
                        "Multiplies ViaBedrock's original packet limit. "
                                + "Higher values may require more RAM."))
                .setSaveConsumer(value -> settings.multiplier = value)
                .build());

        builder.setSavingRunnable(BufferFixConfig::save);

        return builder.build();
    }
}
