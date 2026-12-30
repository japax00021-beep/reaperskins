package reaperskins;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Visual only: five sonic booms from the sky at your crosshair (Candy Cane right-click). */
public class Boom {
    private static final int COOLDOWN = 30 * 20; // ticks
    private static final int GAP = 14;           // 0.7 seconds
    private static final int SHOTS = 5;
    private static int cooldown, left, wait;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Boom::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            left = 0;
            return;
        }
        if (client.isPaused()) return;
        if (cooldown > 0) cooldown--;
        if (cooldown == 0 && client.screen == null && client.options.keyUse.isDown()
                && client.player.getMainHandItem().getHoverName().getString().trim().equals("THE CANDY CANE")) {
            cooldown = COOLDOWN;
            left = SHOTS;
            wait = 0;
        }
        if (left == 0) return;
        if (wait > 0) {
            wait--;
            return;
        }
        left--;
        wait = GAP - 1;
        strike(client, client.player.pick(64, 1.0f, false).getLocation());
    }

    private static void strike(Minecraft client, Vec3 target) {
        for (double height = 20; height >= 0; height -= 1.2) {
            client.level.addParticle(ParticleTypes.SONIC_BOOM, target.x, target.y + height, target.z, 0, 0, 0);
        }
        client.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, target.x, target.y, target.z, 0, 0, 0);
        client.level.playLocalSound(target.x, target.y, target.z, SoundEvents.WARDEN_SONIC_BOOM,
                SoundSource.PLAYERS, 2.0f, 1.0f, false);
    }
}
