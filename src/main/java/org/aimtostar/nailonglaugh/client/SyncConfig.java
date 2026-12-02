package org.aimtostar.nailonglaugh.client;

import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
/*? if fabric {*/
import net.fabricmc.loader.api.FabricLoader;
/*?}*/
import org.aimtostar.nailonglaugh.NailongLaugh;

public final class SyncConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean syncEnabled = true;

    private SyncConfig() {
    }

    public static void load() {
        Path path = path();
        try {
            if (Files.exists(path)) {
                JsonObject json = GSON.fromJson(Files.readString(path), JsonObject.class);
                if (json != null && json.has("syncEnabled")) {
                    syncEnabled = json.get("syncEnabled").getAsBoolean();
                }
            } else {
                save(path);
            }
        } catch (Exception exception) {
            NailongLaugh.LOGGER.warn("Failed to load client config", exception);
        }
    }

    private static void save(final Path path) {
        JsonObject json = new JsonObject();
        json.addProperty("syncEnabled", syncEnabled);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(json));
        } catch (Exception exception) {
            NailongLaugh.LOGGER.warn("Failed to save client config", exception);
        }
    }

    private static Path path() {
        /*? if fabric {*/
        return FabricLoader.getInstance().getConfigDir().resolve(NailongLaugh.MOD_ID + ".json");
        /*?}*/
        /*? if neoforge {*/
        /*return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve(NailongLaugh.MOD_ID + ".json");*/
        /*?}*/
        /*? if forge {*/
        /*return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().resolve(NailongLaugh.MOD_ID + ".json");*/
        /*?}*/
    }

    public static boolean syncEnabled() {
        return syncEnabled;
    }
}
