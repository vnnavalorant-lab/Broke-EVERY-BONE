package com.example.brokenbones;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BrokenBones.MODID)
public class CommonEvents {

    // LOWEST: gets the damage after armor, Feather Falling, etc.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!event.getSource().is(DamageTypeTags.IS_FALL) || event.getAmount() <= 0) return;

        // 1 bone per damage point (half a heart), times the multiplier
        int broken = (int) Math.ceil(event.getAmount()) * BoneData.getMultiplier(player);
        BoneData.setBones(player, BoneData.getBones(player) + broken);

        Network.impact(player, broken, event.getAmount());
        ImpactEffects.play(player, event.getAmount());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        BonesCommand.register(event.getDispatcher());
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) Network.sync(serverPlayer);
    }
}
