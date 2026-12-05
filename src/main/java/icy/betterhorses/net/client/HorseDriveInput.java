package icy.betterhorses.net.client;

import icy.betterhorses.net.BhHorseKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

public final class HorseDriveInput {

    private HorseDriveInput() {
    }

    public static void onInputUpdate(MovementInputUpdateEvent event) {
        if (!(event.getInput() instanceof KeyboardInput)) {
            return;
        }
        Input input = event.getInput();
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        Screen screen = client.screen;

        boolean mounted = false;
        int horseId = 0;
        long tick = 0L;
        AbstractHorse riddenHorse = null;

        if (client.level != null && player != null) {
            Entity vehicle = player.getControlledVehicle();
            if (vehicle instanceof AbstractHorse horse && BhHorseKind.managed(horse)
                    && horse.getControllingPassenger() == player) {
                mounted = true;
                horseId = horse.getId();
                riddenHorse = horse;
                tick = client.level.getGameTime();
            }
        }
        boolean eligible = mounted && screen == null;

        HorseFreeLookController.INSTANCE.tick(eligible ? riddenHorse : null);

        HorseAutodriveController.Output output = HorseAutodriveController.INSTANCE.tick(
                tick,
                mounted,
                horseId,
                input.up,
                input.down,
                input.left,
                input.right,
                input.forwardImpulse,
                input.leftImpulse
        );

        boolean held = input.up;
        boolean forwardDown = output.forwardDown();
        float forwardImpulse = output.forwardImpulse();
        float leftImpulse = output.leftImpulse();
        boolean geared = false;
        if (output.active()) {
            HorseGearController.INSTANCE.reset();
        } else if (HorseGearController.INSTANCE
                .tick(mounted, riddenHorse, input.up, input.down)
                .geared()) {
            geared = true;
            forwardDown = true;
            forwardImpulse = 1.0F;
        }
        HccThrottle.tick(riddenHorse, output.active() || geared, held);
        HorseGearController.INSTANCE.driving(output.active() || geared ? forwardImpulse : Float.NaN);

        input.up = forwardDown;
        input.down = output.backDown();
        input.left = output.leftDown();
        input.right = output.rightDown();
        input.leftImpulse = leftImpulse;
        input.forwardImpulse = forwardImpulse;
    }
}
