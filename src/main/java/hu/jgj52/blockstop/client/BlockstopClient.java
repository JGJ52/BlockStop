package hu.jgj52.blockstop.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import hu.jgj52.blockstop.Blockstop;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class BlockstopClient implements ClientModInitializer {
    public static JsonArray blocks;

    @Override
    public void onInitializeClient() {
        try (FileInputStream fis = new FileInputStream(Blockstop.config)) {
            blocks = new Gson().fromJson(new InputStreamReader(fis), JsonArray.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            BlockState block = world.getBlockState(pos);
            List<String> blocks = BlockstopClient.blocks.asList().stream()
                    .map(JsonElement::getAsString)
                    .toList();
            if (blocks.contains(block.getBlock().getDescriptionId())) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }
}
