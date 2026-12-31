package reaperskins;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Spear hit on a mob -> equip elytra -> mace hit. Never targets players. */
public class SpearCombo {
    private static boolean wasDown;
    private static int watching, striking;
    private static LivingEntity target;

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(SpearCombo::tick);
    }

    private static int slot(Minecraft client, Item item) {
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getItem(i).is(item)) return i;
        }
        return -1;
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null || client.screen != null) {
            watching = striking = 0;
            target = null;
            return;
        }
        var inventory = client.player.getInventory();
        boolean down = client.options.keyAttack.isDown();
        String held = BuiltInRegistries.ITEM.getKey(client.player.getMainHandItem().getItem()).getPath();
        if (down && !wasDown && held.endsWith("_spear")) watching = 6;
        wasDown = down;
        if (client.options.keyUse.isDown() && held.endsWith("_spear")) watching = 6; // charge attack
        Vec3 eye = client.player.getEyePosition();

        if (striking > 0) { // waiting for the mob to be within mace reach
            striking--;
            if (!target.isAlive()) {
                striking = 0;
            } else if (target.getBoundingBox().distanceToSqr(eye) <= 9) {
                client.gameMode.attack(client.player, target);
                client.player.swing(InteractionHand.MAIN_HAND);
                striking = 0;
            }
            return;
        }
        if (watching == 0) return;
        watching--;
        Vec3 end = eye.add(client.player.getViewVector(1.0f).scale(6));
        for (var entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity mob) || entity instanceof Player || mob.hurtTime <= 0
                    || mob.getBoundingBox().inflate(0.3).clip(eye, end).isEmpty()) continue;
            int elytra = slot(client, Items.ELYTRA);
            int mace = slot(client, Items.MACE);
            watching = 0;
            if (elytra < 0 || mace < 0) return;
            inventory.setSelectedSlot(elytra);
            client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
            inventory.setSelectedSlot(mace);
            target = mob;
            striking = 10;
            return;
        }
    }
}
