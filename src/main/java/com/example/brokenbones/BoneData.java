package com.example.brokenbones;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Data saved on the player. The PlayerPersisted tag survives death. */
public final class BoneData {
    private static final String BONES = "brokenbones_count";
    private static final String MULTIPLIER = "brokenbones_multiplier";

    private static CompoundTag tag(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    public static int getBones(Player player) {
        return tag(player).getInt(BONES);
    }

    public static int getMultiplier(Player player) {
        return Math.max(1, tag(player).getInt(MULTIPLIER));
    }

    public static void setBones(ServerPlayer player, int value) {
        tag(player).putInt(BONES, value);
        Network.sync(player);
    }

    public static void setMultiplier(ServerPlayer player, int value) {
        tag(player).putInt(MULTIPLIER, value);
        Network.sync(player);
    }
}
