package com.example.brokenbones;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BrokenBones.MODID)
public class CommonEvents {

    // Counts from the fall itself, so armor, absorption or protections cannot zero it
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;

        // Same base formula as vanilla fall damage
        int damage = (int) Math.ceil((event.getDistance() - 3.0F) * event.getDamageMultiplier());
        if (damage <= 0) return;

        int broken = damage * BoneData.getMultiplier(player);
        BoneData.setBones(player, BoneData.getBones(player) + broken);

        Network.impact(player, broken, damage);
        ImpactEffects.play(player, damage);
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
