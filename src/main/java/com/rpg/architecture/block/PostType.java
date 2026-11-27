package com.rpg.architecture.block;

import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

public enum PostType implements StringRepresentable {
    POST("post"),
    WALL("wall");

    private final String name;

    PostType(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public static PostType get(BlockState state) {
        if (state.is(BlockTags.WALLS)) {
            return WALL;
        }
        if (state.is(BlockTags.FENCES)) {
            return POST;
        }
        return null;
    }
}
