package com.example.brokenbones;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class Network {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BrokenBones.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public record SyncPacket(int bones, int multiplier) {}

    public record ImpactPacket(int broken, float damage) {}

    public static void register() {
        CHANNEL.messageBuilder(ImpactPacket.class, 1)
                .encoder((ImpactPacket msg, FriendlyByteBuf buf) -> {
                    buf.writeInt(msg.broken());
                    buf.writeFloat(msg.damage());
                })
                .decoder(buf -> new ImpactPacket(buf.readInt(), buf.readFloat()))
                .consumerMainThread((msg, context) -> ClientData.impact(msg.broken(), msg.damage()))
                .add();

        CHANNEL.messageBuilder(SyncPacket.class, 0)
                .encoder((SyncPacket msg, FriendlyByteBuf buf) -> {
                    buf.writeInt(msg.bones());
                    buf.writeInt(msg.multiplier());
                })
                .decoder(buf -> new SyncPacket(buf.readInt(), buf.readInt()))
                .consumerMainThread((msg, context) -> {
                    ClientData.bones = msg.bones();
                    ClientData.multiplier = msg.multiplier();
                })
                .add();
    }

    public static void impact(ServerPlayer player, int broken, float damage) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ImpactPacket(broken, damage));
    }

    public static void sync(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SyncPacket(BoneData.getBones(player), BoneData.getMultiplier(player)));
    }
}
