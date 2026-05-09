package hu.jgj52.blockstop;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Blockstop implements ModInitializer {
    public static final File config = new File(
            new File(FabricLoader.getInstance().getConfigDir().toUri()),
            "blockstop.json"
    );

    @Override
    public void onInitialize() {
        if (!config.exists()) {
            try (FileOutputStream fos = new FileOutputStream(config)) {
                fos.write(
                        new Gson().toJson(
                                new JsonArray()
                        ).getBytes()
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
