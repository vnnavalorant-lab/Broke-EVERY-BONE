package com.example.brokenbones;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BrokenBones.MODID, value = Dist.CLIENT)
public class CameraEffects {

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        float duration = 500 + 900 * ClientData.strength;
        float left = ClientData.fade(duration);
        if (left <= 0) return;

        // Follows the "Distortion Effects" accessibility slider
        float power = ClientData.strength
                * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float t = ClientData.age() / 1000F;
        float decay = left * left;

        // Knees buckle (quick dip and recovery), head tilts, then a damped shake
        float dip = (float) Math.sin(Math.min(1, t / 0.45F) * Math.PI) * 14 * power;
        float shakeX = (float) (Math.sin(t * 47) + 0.5 * Math.sin(t * 83)) * 2.5F * decay * power;
        float shakeY = (float) (Math.cos(t * 59) + 0.5 * Math.sin(t * 97)) * 2.0F * decay * power;

        event.setPitch(event.getPitch() + dip + shakeY);
        event.setYaw(event.getYaw() + shakeX);
        event.setRoll(event.getRoll() + ClientData.side * 9 * power * decay + shakeX);
    }
}
