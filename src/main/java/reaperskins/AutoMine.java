package reaperskins;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Mines diamond ore you look at, using the pickaxe in hotbar slot 1. */
public class AutoMine {
    private static boolean mining;
    private static int grace; // ticks left since diamond ore was last seen

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AutoMine::tick);
    }

    private static void tick(Minecraft client) {
        boolean want = false;
        if (client.player != null && client.level != null && client.screen == null
                && client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            var state = client.level.getBlockState(hit.getBlockPos());
            want = (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE))
                    && client.player.getInventory().getItem(0).is(ItemTags.PICKAXES);
        }
        if (client.player == null || client.screen != null
                || !client.player.getInventory().getItem(0).is(ItemTags.PICKAXES)) {
            grace = 0;
        } else if (want) {
            grace = 20; // 1 second
        } else if (grace > 0) {
            grace--;
        }
        if (grace > 0) {
            client.player.getInventory().setSelectedSlot(0);
            client.options.keyAttack.setDown(true);
            mining = true;
        } else if (mining) {
            client.options.keyAttack.setDown(false);
            mining = false;
        }
    }
}
