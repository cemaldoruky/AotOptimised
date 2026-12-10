package com.doruk.aotmod.titan;

public enum TitanType {
    NONE("none", 1.0f, 0xFFFFFF, 0),
    ATTACK("attack", 3.2f, 0x8B2500, 1200),
    ARMORED("armored", 3.3f, 0xC2A378, 1200),
    COLOSSAL("colossal", 8.5f, 0xB22222, 900),
    FEMALE("female", 3.0f, 0xE6B89C, 1200),
    BEAST("beast", 3.6f, 0x5C4033, 1200),
    JAW("jaw", 1.8f, 0xA89F91, 1400),
    CART("cart", 1.6f, 0xD2B48C, 2400),
    WARHAMMER("warhammer", 3.2f, 0xE0E5EC, 1200),
    FOUNDING("founding", 4.5f, 0x9B59B6, 1500);

    public final String id;
    public final float scale;
    public final int color;
    public final int durationTicks;

    TitanType(String id, float scale, int color, int durationTicks) {
        this.id = id;
        this.scale = scale;
        this.color = color;
        this.durationTicks = durationTicks;
    }

    public static TitanType fromId(String id) {
        for (TitanType t : values()) {
            if (t.id.equals(id)) return t;
        }
        return NONE;
    }
}
