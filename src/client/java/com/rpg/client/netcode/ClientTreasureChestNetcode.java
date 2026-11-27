package com.rpg.client.netcode;

import com.rpg.treasure.TreasureChestVariant;
import com.rpg.treasure.block.TreasureChestBlock;
import com.rpg.treasure.block.entity.TreasureChestBlockEntity;
import com.rpg.treasure.network.TreasureChestOpenPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Receptor S2C y partículas ambientales locales para el cofre de tesoro.
 */
@Environment(EnvType.CLIENT)
public final class ClientTreasureChestNetcode {

    private ClientTreasureChestNetcode() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(TreasureChestOpenPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = context.client();
                if (mc.level == null || mc.player == null) {
                    return;
                }
                BlockEntity be = mc.level.getBlockEntity(payload.pos());
                if (be instanceof TreasureChestBlockEntity chest) {
                    chest.markOpenedOnClient(mc.player.getUUID());
                }
            });
        });

        TreasureChestBlockEntity.clientAmbientParticleCallback = ClientTreasureChestNetcode::emitAmbientParticles;
    }

    private static void emitAmbientParticles(
        Level level,
        BlockPos pos,
        BlockState state,
        TreasureChestBlockEntity chest,
        RandomSource random
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || chest.hasPlayerOpened(mc.player.getUUID())) {
            return;
        }
        if (random.nextInt(3) != 0) {
            return;
        }

        TreasureChestVariant variant = state.hasProperty(TreasureChestBlock.VARIANT)
            ? state.getValue(TreasureChestBlock.VARIANT)
            : TreasureChestVariant.WOODEN;

        double px = pos.getX() + 0.15 + random.nextDouble() * 0.7;
        double py = pos.getY() + 0.25 + random.nextDouble() * 0.65;
        double pz = pos.getZ() + 0.15 + random.nextDouble() * 0.7;

        switch (variant) {
            case WOODEN -> level.addParticle(ParticleTypes.WAX_ON, px, py, pz, 0.0, 0.015, 0.0);
            case FANCY -> level.addParticle(ParticleTypes.ENCHANT, px, py + 0.1, pz, 0.0, 0.025, 0.0);
            case OBSIDIAN -> level.addParticle(ParticleTypes.PORTAL, px, py + 0.1, pz, (random.nextDouble() - 0.5) * 0.1, 0.03, (random.nextDouble() - 0.5) * 0.1);
        }
    }
}
