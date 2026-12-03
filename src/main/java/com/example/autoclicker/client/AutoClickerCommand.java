package com.example.autoclicker.client;

import com.example.autoclicker.AutoClickerMod;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.List;

/**
 * Registers the client-side {@code /ac} command.
 *
 * <pre>
 * /ac                     show the current settings
 * /ac button [left|right] show or change the emulated mouse button
 * /ac speed [1-500]       show or change the clicks per second
 * </pre>
 */
@EventBusSubscriber(modid = AutoClickerMod.MOD_ID, value = Dist.CLIENT)
public final class AutoClickerCommand {
    private static final List<String> BUTTONS = List.of("left", "right");

    private AutoClickerCommand() {
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("ac")
                .executes(context -> showStatus(context.getSource()))
                .then(Commands.literal("button")
                    .executes(context -> showButton(context.getSource()))
                    .then(Commands.argument("button", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(BUTTONS, builder))
                        .executes(context -> setButton(
                            context.getSource(),
                            StringArgumentType.getString(context, "button")
                        ))))
                .then(Commands.literal("speed")
                    .executes(context -> showSpeed(context.getSource()))
                    .then(Commands.argument("speed",
                            IntegerArgumentType.integer(AutoClickerConfig.MIN_SPEED, AutoClickerConfig.MAX_SPEED))
                        .executes(context -> setSpeed(
                            context.getSource(),
                            IntegerArgumentType.getInteger(context, "speed")
                        ))))
        );
    }

    private static int showStatus(CommandSourceStack source) {
        source.sendSuccess(
            () -> Component.translatable(
                "commands.autoclicker.status",
                AutoClickerConfig.getButton().id(),
                AutoClickerConfig.getSpeed(),
                Component.translatable(AutoClicker.isEnabled() ? "autoclicker.state.on" : "autoclicker.state.off")
            ),
            false
        );
        source.sendSuccess(() -> Component.translatable("commands.autoclicker.usage"), false);
        return 1;
    }

    private static int showButton(CommandSourceStack source) {
        source.sendSuccess(
            () -> Component.translatable("commands.autoclicker.button.current", AutoClickerConfig.getButton().id()),
            false
        );
        return 1;
    }

    private static int setButton(CommandSourceStack source, String name) {
        ClickButton button = ClickButton.byName(name);
        if (button == null) {
            source.sendFailure(Component.translatable("commands.autoclicker.button.invalid", name));
            return 0;
        }

        AutoClickerConfig.setButton(button);
        source.sendSuccess(
            () -> Component.translatable("commands.autoclicker.button.set", button.id()),
            false
        );
        return 1;
    }

    private static int showSpeed(CommandSourceStack source) {
        source.sendSuccess(
            () -> Component.translatable("commands.autoclicker.speed.current", AutoClickerConfig.getSpeed()),
            false
        );
        return 1;
    }

    private static int setSpeed(CommandSourceStack source, int speed) {
        AutoClickerConfig.setSpeed(speed);
        source.sendSuccess(
            () -> Component.translatable("commands.autoclicker.speed.set", AutoClickerConfig.getSpeed()),
            false
        );
        return 1;
    }
}
