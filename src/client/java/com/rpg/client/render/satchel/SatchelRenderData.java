package com.rpg.client.render.satchel;

public record SatchelRenderData(
    boolean visible,
    int dyeColor
) {
    public static final SatchelRenderData EMPTY = new SatchelRenderData(false, 0);
}
