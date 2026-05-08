package hu.jgj52.blockstop.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;

public class BlockstopClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            BlockState block = world.getBlockState(pos);

            return InteractionResult.FAIL;
        });
    }
}
