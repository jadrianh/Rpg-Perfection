package com.rpg.item.bucket;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public record GoldBucketContents(FluidType fluid, int charges) {

    public static final GoldBucketContents EMPTY = new GoldBucketContents(FluidType.EMPTY, 0);

    public enum FluidType implements StringRepresentable {
        EMPTY("empty"),
        WATER("water"),
        LAVA("lava"),
        MILK("milk"),
        POWDER_SNOW("powder_snow");

        private final String name;

        FluidType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public GoldBucketContents {
        charges = Math.clamp(charges, 0, 3);
        if (charges == 0) {
            fluid = FluidType.EMPTY;
        }
    }

    public boolean isEmpty() {
        return this.fluid == FluidType.EMPTY || this.charges <= 0;
    }

    public boolean isFull() {
        return this.charges >= 3;
    }

    public String asKey() {
        if (isEmpty()) {
            return "empty";
        }
        return this.fluid.getSerializedName() + "_" + this.charges;
    }

    public static GoldBucketContents fromKey(String key) {
        if (key == null || key.isEmpty() || "empty".equalsIgnoreCase(key)) {
            return EMPTY;
        }
        int idx = key.lastIndexOf('_');
        if (idx > 0) {
            String fName = key.substring(0, idx);
            int c = 1;
            try {
                c = Integer.parseInt(key.substring(idx + 1));
            } catch (NumberFormatException ignored) {}
            for (FluidType type : FluidType.values()) {
                if (type.getSerializedName().equalsIgnoreCase(fName)) {
                    return new GoldBucketContents(type, Math.clamp(c, 1, 3));
                }
            }
        }
        return EMPTY;
    }

    public static final Codec<GoldBucketContents> CODEC = Codec.STRING.xmap(
        GoldBucketContents::fromKey,
        GoldBucketContents::asKey
    );

    public static final StreamCodec<ByteBuf, GoldBucketContents> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        GoldBucketContents::asKey,
        GoldBucketContents::fromKey
    );
}
