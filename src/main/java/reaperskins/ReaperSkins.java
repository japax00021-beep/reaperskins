package reaperskins;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReaperSkins implements ClientModInitializer {
    public static final String[] ITEMS = {"REAPER SWORD", "FROST BATTLE-AXE", "THE CANDY CANE", "FESTIVE DISC"};
    public static final String[] ORIGINALS = {"reaper_original", "frost_original", "candy_original", "disc_original"};
    public static final String[][][] SKINS = {
            {{"original", "Original"}, {"ghost", "Ghost Reaper"}, {"dark", "Dark Reaper"}, {"smooth", "Smooth Scythe"}},
            {{"original", "Original"}, {"glacier", "Glacier"}, {"deepfrost", "Deep Frost"}, {"crystal", "Crystal"},
             {"glacier_3d", "Glacier 3D"}, {"deepfrost_3d", "Deep Frost 3D"}, {"crystal_3d", "Crystal 3D"}},
            {{"original", "Original"}, {"peppermint", "Peppermint"}, {"mint", "Frosted Mint"}, {"krampus", "Krampus"},
             {"peppermint_3d", "Peppermint 3D"}, {"mint_3d", "Frosted Mint 3D"}, {"krampus_3d", "Krampus 3D"}, {"legendary_3d", "Legendary 3D"}},
            {{"original", "Original"}, {"ornament_3d", "Ornament Ball 3D"}}};
    public static final String[] selected = {"original", "original", "original", "original"};

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("reaperskins", path);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("reaperskins.txt");
    }

    public static void select(int item, String skin) {
        selected[item] = skin;
        try {
            Files.writeString(file(), String.join("\n", selected));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onInitializeClient() {
        Hail.register();
        AutoMine.register();
        SpearCombo.register();
        Boom.register();
        try {
            if (Files.exists(file())) {
                var lines = Files.readAllLines(file());
                for (int i = 0; i < Math.min(lines.size(), selected.length); i++) selected[i] = lines.get(i).trim();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        DiscThrow.register(category);
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.reaperskins.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT,
                category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.screen == null) client.setScreen(new SkinScreen(-1));
            }
        });
    }
}
