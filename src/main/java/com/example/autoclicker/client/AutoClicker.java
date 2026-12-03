package com.example.autoclicker.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Runs the actual clicking. Clicks are scheduled in real time (not per tick) so
 * the configured CPS stays accurate even if the client tick rate fluctuates.
 */
public final class AutoClicker {
    /**
     * Maximum number of clicks we are willing to perform in a single client tick.
     * At 500 CPS and 20 client ticks per second, 25 clicks per tick are needed.
     */
    private static final int MAX_CLICKS_PER_TICK = 50;

    private static boolean enabled;
    private static long nextClickNanos;

    private AutoClicker() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle(Minecraft minecraft) {
        enabled = !enabled;
        // Click right away when enabling; wait one interval after a GUI pause.
        nextClickNanos = enabled ? System.nanoTime() : 0L;

        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(
                Component.translatable(enabled ? "autoclicker.toggle.on" : "autoclicker.toggle.off"),
                true
            );
        }
    }

    public static void tick(Minecraft minecraft) {
        if (!enabled) {
            return;
        }

        // Stop cleanly when leaving the world; never click in loading screens.
        if (minecraft.player == null || minecraft.level == null || minecraft.gameMode == null) {
            enabled = false;
            return;
        }

        // Do not click while a GUI is open. Autoclicking resumes after closing it.
        if (minecraft.screen != null) {
            nextClickNanos = 0L;
            return;
        }

        long now = System.nanoTime();
        long interval = 1_000_000_000L / AutoClickerConfig.getSpeed();

        if (nextClickNanos == 0L) {
            nextClickNanos = now + interval;
        }

        int performed = 0;
        while (now >= nextClickNanos && performed < MAX_CLICKS_PER_TICK) {
            performClick(minecraft);
            nextClickNanos += interval;
            performed++;
        }

        // After a long freeze, start over instead of firing a burst of clicks.
        if (now - nextClickNanos > interval) {
            nextClickNanos = now + interval;
        }
    }

    private static void performClick(Minecraft minecraft) {
        if (AutoClickerConfig.getButton() == ClickButton.LEFT) {
            // Performs exactly one vanilla left click (attack / block hit / swing).
            minecraft.startAttack();
        } else {
            // Performs exactly one vanilla right click (use item / interact).
            minecraft.startUseItem();
        }
    }
}
