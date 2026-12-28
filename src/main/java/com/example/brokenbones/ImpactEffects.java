package com.example.brokenbones;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Particles and sounds, visible and audible to everyone nearby. */
public class ImpactEffects {

    public static void play(ServerPlayer player, float damage) {
        ServerLevel level = player.serverLevel();
        double x = player.getX(), y = player.getY(), z = player.getZ();
        int power = (int) Math.min(20, Math.ceil(damage));

        // Bone shards
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BONE)),
                x, y + 0.6, z, 6 + power * 2, 0.2, 0.3, 0.2, 0.12 + power * 0.008);
        // Debris from the ground that was hit
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(player.blockPosition().below())),
                x, y + 0.1, z, 20 + power * 5, 0.5, 0.05, 0.5, 0.2);

        // Dust shockwave: a count of 0 makes the offsets act as velocity
        int points = 16 + power * 2;
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            level.sendParticles(ParticleTypes.CLOUD, x, y + 0.1, z, 0,
                    Math.cos(angle), 0.02, Math.sin(angle), 0.15 + power * 0.01);
        }

        sound(player, SoundEvents.BONE_BLOCK_BREAK, 1.2F, 0.6F);
        sound(player, SoundEvents.SKELETON_HURT, 0.8F, 0.8F);
        if (power >= 8) sound(player, SoundEvents.PLAYER_BIG_FALL, 1.5F, 0.5F);
    }

    // Random pitch so two falls never sound the same
    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS,
                volume, pitch + player.getRandom().nextFloat() * 0.3F);
    }
}
