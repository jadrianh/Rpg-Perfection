package com.rpg.claim;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ClaimFlags(
    boolean allowNpcInteract,
    boolean allowContainerInteract,
    boolean allowBlockInteract,
    boolean allowPvp
) {
    public static final ClaimFlags DEFAULT = new ClaimFlags(true, true, true, false);

    public static final Codec<ClaimFlags> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.BOOL.optionalFieldOf("allowNpcInteract", true).forGetter(ClaimFlags::allowNpcInteract),
            Codec.BOOL.optionalFieldOf("allowContainerInteract", true).forGetter(ClaimFlags::allowContainerInteract),
            Codec.BOOL.optionalFieldOf("allowBlockInteract", true).forGetter(ClaimFlags::allowBlockInteract),
            Codec.BOOL.optionalFieldOf("allowPvp", false).forGetter(ClaimFlags::allowPvp)
        ).apply(instance, ClaimFlags::new)
    );

    public ClaimFlags with(String flagName, boolean value) {
        return switch (flagName.toLowerCase()) {
            case "allownpcinteract" -> new ClaimFlags(value, allowContainerInteract, allowBlockInteract, allowPvp);
            case "allowcontainerinteract" -> new ClaimFlags(allowNpcInteract, value, allowBlockInteract, allowPvp);
            case "allowblockinteract" -> new ClaimFlags(allowNpcInteract, allowContainerInteract, value, allowPvp);
            case "allowpvp" -> new ClaimFlags(allowNpcInteract, allowContainerInteract, allowBlockInteract, value);
            default -> this;
        };
    }
}
