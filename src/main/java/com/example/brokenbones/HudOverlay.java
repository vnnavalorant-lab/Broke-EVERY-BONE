package com.example.brokenbones;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BrokenBones.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class HudOverlay {

    private static final ResourceLocation ICON =
            new ResourceLocation(BrokenBones.MODID, "textures/gui/broken_bones.png");

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("counter", (gui, graphics, partialTick, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.options.renderDebug) return;

            float hit = ClientData.fade(600);
            float power = ClientData.strength;

            // Red edges that pulse like a heartbeat
            float flash = ClientData.fade(1200) * power;
            if (flash > 0) {
                float beat = 0.75F + 0.25F * (float) Math.sin(ClientData.age() / 70F);
                for (int i = 0; i < 24; i++) {
                    int alpha = (int) (flash * beat * 110 * (1 - i / 24F));
                    int color = (alpha << 24) | 0x8A0000;
                    int d = i * 3;
                    graphics.fill(d, d, width - d, d + 3, color);
                    graphics.fill(d, height - d - 3, width - d, height - d, color);
                    graphics.fill(d, d + 3, d + 3, height - d - 3, color);
                    graphics.fill(width - d - 3, d + 3, width - d, height - d - 3, color);
                }
            }

            // Counter rolls up instead of jumping
            float gap = ClientData.bones - ClientData.shownBones;
            if (gap < 0 || gap < 0.5F) ClientData.shownBones = ClientData.bones;
            else ClientData.shownBones += gap * Math.min(1, mc.getDeltaFrameTime() * 0.2F);

            Component bones = Component.translatable("hud.brokenbones.bones", Math.round(ClientData.shownBones));
            Component multi = Component.translatable("hud.brokenbones.multiplier", ClientData.multiplier);
            int boxWidth = 44 + Math.max(mc.font.width(bones), mc.font.width(multi));

            float shake = hit * hit * 6 * power;
            graphics.pose().pushPose();
            graphics.pose().translate(Math.sin(ClientData.age() / 17F) * shake,
                    Math.cos(ClientData.age() / 23F) * shake, 0);

            graphics.fill(8, 8, 8 + boxWidth, 42, 0xB0000000);

            // Icon pops on impact
            float pop = 1 + 0.6F * ClientData.fade(350);
            graphics.pose().pushPose();
            graphics.pose().translate(28, 25, 0);
            graphics.pose().scale(pop, pop, 1);
            graphics.blit(ICON, -16, -16, 0, 0, 32, 32, 32, 32);
            graphics.pose().popPose();

            graphics.drawString(mc.font, bones, 48, 14, 0xFF5555);
            graphics.drawString(mc.font, multi, 48, 28, 0xFFFF55);
            graphics.pose().popPose();

            // "+N" rising from the crosshair
            float text = ClientData.fade(1400);
            if (text > 0) {
                int alpha = Math.max(8, (int) (255 * Math.min(1, text * 2)));
                float scale = 2 + power + 1.5F * ClientData.fade(200);
                graphics.pose().pushPose();
                graphics.pose().translate(width / 2F, height / 2F - 25 - (1 - text) * 35, 0);
                graphics.pose().scale(scale, scale, 1);
                graphics.drawCenteredString(mc.font, "+" + ClientData.impactBones, 0, -4,
                        (alpha << 24) | 0xFF4040);
                graphics.pose().popPose();
            }
        });
    }
}
