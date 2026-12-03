package com.example.autoclicker.client;

import com.example.autoclicker.AutoClickerMod;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = AutoClickerMod.MOD_ID, value = Dist.CLIENT)
public final class AutoClickerClient {
    private AutoClickerClient() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        while (AutoClickerKeybinds.TOGGLE_KEY.get().consumeClick()) {
            AutoClicker.toggle(minecraft);
        }

        AutoClicker.tick(minecraft);
    }
}
