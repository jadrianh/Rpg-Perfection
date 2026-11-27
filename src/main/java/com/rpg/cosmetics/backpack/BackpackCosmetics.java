package com.rpg.cosmetics.backpack;

import com.rpg.RpgPerfection;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Set;

public final class BackpackCosmetics {

    private BackpackCosmetics() {}

    public static final Identifier CLASSIC = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "classic");
    public static final Identifier BAMBOO_BASKET = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bamboo_basket");
    public static final Identifier CARDBOARD_BOX = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cardboard_box");
    public static final Identifier COGWHEEL = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cogwheel");
    public static final Identifier END_CRYSTAL = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "end_crystal");
    public static final Identifier HONEY_JAR = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "honey_jar");
    public static final Identifier MINI_CHEST = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mini_chest");
    public static final Identifier PIGLIN_PACK = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "piglin_pack");
    public static final Identifier ROCKET = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rocket");
    public static final Identifier SHEEP_PLUSH = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sheep_plush");
    public static final Identifier STANDARD = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "standard");
    public static final Identifier TRASH_CAN = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "trash_can");
    public static final Identifier TURTLE_SHELL = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "turtle_shell");
    public static final Identifier VINTAGE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "vintage");
    public static final Identifier WANDERING_BAG = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "wandering_bag");

    public static final List<Identifier> ALL = List.of(
        CLASSIC,
        STANDARD,
        VINTAGE,
        BAMBOO_BASKET,
        CARDBOARD_BOX,
        COGWHEEL,
        END_CRYSTAL,
        HONEY_JAR,
        MINI_CHEST,
        PIGLIN_PACK,
        ROCKET,
        SHEEP_PLUSH,
        TRASH_CAN,
        TURTLE_SHELL,
        WANDERING_BAG
    );

    public static final Set<Identifier> DEFAULT_UNLOCKED = Set.of(
        CLASSIC,
        STANDARD,
        VINTAGE
    );

    public static boolean isDefaultUnlocked(Identifier cosmetic) {
        Identifier norm = normalize(cosmetic);
        return DEFAULT_UNLOCKED.contains(norm);
    }

    public static Identifier normalize(Identifier cosmetic) {
        if (cosmetic == null) {
            return CLASSIC;
        }
        for (Identifier id : ALL) {
            if (id.equals(cosmetic) || id.getPath().equals(cosmetic.getPath())) {
                return id;
            }
        }
        return CLASSIC;
    }

    public static Component getDisplayName(Identifier cosmetic) {
        Identifier normalized = normalize(cosmetic);
        return Component.translatable("backpack." + normalized.getNamespace() + "." + normalized.getPath());
    }

    public static Component getUnlockDescription(Identifier cosmetic) {
        Identifier normalized = normalize(cosmetic);
        return Component.translatable("backpack." + normalized.getNamespace() + "." + normalized.getPath() + ".unlock");
    }

    public static ItemStack getIconStack(Identifier cosmetic) {
        ItemStack stack = new ItemStack(ModItems.BACKPACK);
        stack.set(ModDataComponents.BACKPACK_COSMETIC, normalize(cosmetic));
        return stack;
    }

    public static void unlock(Player player, Identifier cosmetic) {
        if (player == null || cosmetic == null) {
            return;
        }
        Identifier normalized = normalize(cosmetic);
        if (player instanceof IArtifactHolder holder) {
            if (!holder.rpg$isCosmeticUnlocked(normalized)) {
                holder.rpg$unlockCosmetic(normalized);
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.translatable("backpack.rpg-perfection.unlocked_announcement", getDisplayName(normalized)).withStyle(ChatFormatting.GOLD));
                    serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0f, 1.0f);
                }
            }
        }
    }
}
