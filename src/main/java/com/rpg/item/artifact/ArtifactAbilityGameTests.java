package com.rpg.item.artifact;

import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.RpgItems;
import com.rpg.registry.ModDataComponents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Pose;

public class ArtifactAbilityGameTests {

    @GameTest
    public void syrupRemovesRandomHarmfulEffectsAccordingToRarity(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BottleOfMappleSyrupItem syrup = (BottleOfMappleSyrupItem) RpgItems.BOTTLE_OF_MAPPLE_SYRUP;
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 1200));
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 1200));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200));

        ItemStack common = new ItemStack(syrup);
        common.set(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        IArtifactHolder holder = (IArtifactHolder) player;
        holder.rpg$getArtifactInventory().setItem(0, common);
        syrup.onKeyTriggered(common, player, 0);

        boolean poisonRemains = player.hasEffect(MobEffects.POISON);
        boolean slownessRemains = player.hasEffect(MobEffects.SLOWNESS);
        helper.assertTrue(poisonRemains != slownessRemains, "Common syrup should remove exactly one harmful effect");
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "Syrup removed a beneficial effect");
        helper.assertTrue(holder.rpg$getArtifactInventory().isCoolingDown(0), "Successful cleansing did not start cooldown");

        ItemStack unique = new ItemStack(syrup);
        unique.set(ModDataComponents.RARITY, ArtifactRarity.UNIQUE);
        holder.rpg$getArtifactInventory().setItem(1, unique);
        syrup.onKeyTriggered(unique, player, 1);
        helper.assertTrue(!player.hasEffect(MobEffects.POISON) && !player.hasEffect(MobEffects.SLOWNESS),
            "Unique syrup should remove every harmful effect");
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "Unique syrup removed a beneficial effect");
        helper.succeed();
    }

    @GameTest
    public void chiselBoostsOnlySneakingPickaxeMining(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        float baseSpeed = player.getDestroySpeed(Blocks.STONE.defaultBlockState());
        IArtifactHolder holder = (IArtifactHolder) player;
        holder.rpg$getArtifactInventory().setItem(0, new ItemStack(RpgItems.LOST_SHAFT_CHISEL));
        float boostedSpeed = player.getDestroySpeed(Blocks.STONE.defaultBlockState());
        helper.assertTrue(Math.abs(boostedSpeed - baseSpeed * 1.15F) < 0.001F,
            "Sneaking with a pickaxe should receive the 15% mining speed bonus (base="
                + baseSpeed + ", boosted=" + boostedSpeed + ")");

        player.setShiftKeyDown(false);
        player.setPose(Pose.STANDING);
        helper.assertTrue(player.getDestroySpeed(Blocks.STONE.defaultBlockState()) < boostedSpeed,
            "Mining speed bonus remained active while not sneaking");
        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertTrue(player.getDestroySpeed(Blocks.STONE.defaultBlockState()) < boostedSpeed,
            "Mining speed bonus applied without a pickaxe");
        helper.succeed();
    }
}
