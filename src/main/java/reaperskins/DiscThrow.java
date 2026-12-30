package reaperskins;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;
import org.lwjgl.glfw.GLFW;

/** Left Alt: switch to FESTIVE DISC, right-click once, switch back. No messages. */
public class DiscThrow {
    private static int previous = -1;

    static void register(KeyMapping.Category category) {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.reaperskins.disc", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean pressed = false;
            while (key.consumeClick()) pressed = true;
            if (client.player == null || client.gameMode == null) {
                previous = -1;
                return;
            }
            var inventory = client.player.getInventory();
            if (previous >= 0) { // one tick after the throw
                inventory.setSelectedSlot(previous);
                previous = -1;
                return;
            }
            if (!pressed || client.screen != null) return;
            for (int slot = 0; slot < 9; slot++) {
                if (inventory.getItem(slot).getHoverName().getString().trim().equals("FESTIVE DISC")) {
                    previous = inventory.getSelectedSlot();
                    inventory.setSelectedSlot(slot);
                    client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
                    return;
                }
            }
        });
    }
}
