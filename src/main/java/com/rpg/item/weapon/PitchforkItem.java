package com.rpg.item.weapon;

import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.RarityTagTooltipData;
import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.Optional;
import java.util.function.Consumer;

public class PitchforkItem extends Item {

    public PitchforkItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return Component.translatable(this.getDescriptionId()).withColor(rarity.getColor());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return Optional.of(new RarityTagTooltipData(rarity));
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        if (attacker.level() instanceof ServerLevel serverLevel) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
            serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.rpg-perfection.pitchfork.perk").withStyle(ChatFormatting.DARK_AQUA));
    }
}
