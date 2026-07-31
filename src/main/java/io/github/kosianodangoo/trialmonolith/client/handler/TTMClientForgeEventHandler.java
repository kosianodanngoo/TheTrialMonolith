package io.github.kosianodangoo.trialmonolith.client.handler;

import io.github.kosianodangoo.trialmonolith.TheTrialMonolith;
import io.github.kosianodangoo.trialmonolith.common.helper.EntityHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheTrialMonolith.MOD_ID, value = Dist.CLIENT)
public class TTMClientForgeEventHandler {


    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void beforeRenderScreen(ScreenEvent.Render.Pre event) {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer != null && EntityHelper.getSoulDamage(localPlayer) >= 1 && event.getScreen() instanceof DeathScreen && localPlayer.isDeadOrDying()) {
            event.setCanceled(false);
        }
    }
}
