package com.example.brokenbones;

import net.minecraft.Util;

/** Client copy of the values, plus the state of the last impact. */
public class ClientData {
    public static int bones = 0;
    public static int multiplier = 1;

    public static long impactTime = -100000;
    public static int impactBones = 0;
    public static float strength = 0; // 0..1, based on damage
    public static float side = 1;     // which way the head tilts
    public static float shownBones = 0;

    public static void impact(int broken, float damage) {
        impactTime = Util.getMillis();
        impactBones = broken;
        strength = Math.min(1.0F, 0.25F + damage / 16.0F);
        side = Math.random() < 0.5 ? -1 : 1;
    }

    /** Milliseconds since the last impact. */
    public static float age() {
        return Util.getMillis() - impactTime;
    }

    /** Goes from 1 to 0 over the given duration. */
    public static float fade(float duration) {
        return Math.max(0, 1 - age() / duration);
    }
}
