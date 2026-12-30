package reaperskins;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Visual only: hail around you when you right-click the Frost Battle-Axe. */
public class Hail {
    private static final int COOLDOWN = 30 * 20; // ticks
    private static final int STORM = 3 * 20;
    private static final Random RANDOM = new Random();
    private static final List<double[]> STONES = new ArrayList<>(); // x, y, z, ground
    private static int cooldown, storm;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Hail::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            STONES.clear();
            storm = 0;
            return;
        }
        if (client.isPaused()) return;
        if (cooldown > 0) cooldown--;
        if (ReaperSkins.selected[3].equals("ornament_3d") && RANDOM.nextInt(6) == 0
                && client.player.getMainHandItem().getHoverName().getString().trim().equals("FESTIVE DISC")) {
            client.level.addParticle(ParticleTypes.SNOWFLAKE, client.player.getX() + RANDOM.nextGaussian() * 0.5,
                    client.player.getY() + 0.8 + RANDOM.nextDouble(), client.player.getZ() + RANDOM.nextGaussian() * 0.5,
                    0, 0, 0);
        }
        if (ReaperSkins.selected[2].equals("legendary_3d") && RANDOM.nextInt(6) == 0
                && client.player.getMainHandItem().getHoverName().getString().trim().equals("THE CANDY CANE")) {
            client.level.addParticle(ParticleTypes.SNOWFLAKE, client.player.getX() + RANDOM.nextGaussian() * 0.5,
                    client.player.getY() + 0.8 + RANDOM.nextDouble(), client.player.getZ() + RANDOM.nextGaussian() * 0.5,
                    0, 0, 0);
        }
        if (cooldown == 0 && client.screen == null && client.options.keyUse.isDown()
                && client.player.getMainHandItem().getHoverName().getString().trim().equals("FROST BATTLE-AXE")) {
            cooldown = COOLDOWN;
            storm = STORM;
        }
        if (storm > 0) {
            storm--;
            for (int i = 0; i < 3; i++) {
                double angle = RANDOM.nextDouble() * Math.PI * 2;
                double radius = 1.5 + RANDOM.nextDouble() * 7;
                double ground = client.player.getY();
                STONES.add(new double[]{client.player.getX() + Math.cos(angle) * radius, ground + 12,
                        client.player.getZ() + Math.sin(angle) * radius, ground});
            }
        }
        BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());
        STONES.removeIf(s -> {
            s[1] -= 0.8;
            for (int i = 0; i < 4; i++) {
                client.level.addParticle(ice, s[0] + RANDOM.nextGaussian() * 0.08, s[1] + i * 0.2,
                        s[2] + RANDOM.nextGaussian() * 0.08, 0, 0, 0);
            }
            client.level.addParticle(ParticleTypes.SNOWFLAKE, s[0], s[1] + 0.8, s[2], 0, -0.05, 0);
            if (s[1] > s[3]) return false;
            for (int i = 0; i < 8; i++) {
                client.level.addParticle(ParticleTypes.ITEM_SNOWBALL, s[0], s[3] + 0.1, s[2], 0, 0, 0);
            }
            if (RANDOM.nextInt(5) == 0) {
                client.level.playLocalSound(s[0], s[3], s[2], SoundEvents.GLASS_BREAK,
                        SoundSource.PLAYERS, 0.4f, 1.4f, false);
            }
            return true;
        });
    }
}
