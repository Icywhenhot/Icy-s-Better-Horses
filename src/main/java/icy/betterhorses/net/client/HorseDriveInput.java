package icy.betterhorses.net.client;

import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.mixin.ClientInputAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

public final class HorseDriveInput {

    private HorseDriveInput() {
    }

    public static void onInputUpdate(MovementInputUpdateEvent event) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        Screen screen = client.gui.screen();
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

        ClientInput input = event.getInput();
        Input current = input.keyPresses;
        Vec2 currentMove = input.getMoveVector();
        HorseAutodriveController.Output output = HorseAutodriveController.INSTANCE.tick(
                tick,
                mounted,
                horseId,
                current.forward(),
                current.backward(),
                current.left(),
                current.right(),
                currentMove.y,
                currentMove.x
        );

        boolean forwardDown = output.forwardDown();
        float forwardImpulse = output.forwardImpulse();
        float leftImpulse = output.leftImpulse();
        if (output.active()) {
            HorseGearController.INSTANCE.reset();
        } else if (HorseGearController.INSTANCE
                .tick(mounted, riddenHorse, current.forward(), current.backward())
                .geared()) {
            forwardDown = true;
            forwardImpulse = 1.0F;
        }

        input.keyPresses = new Input(
                forwardDown,
                output.backDown(),
                output.leftDown(),
                output.rightDown(),
                current.jump(),
                current.shift(),
                current.sprint()
        );
        ((ClientInputAccessor) input).bh_setMoveVector(new Vec2(leftImpulse, forwardImpulse));
    }
}
