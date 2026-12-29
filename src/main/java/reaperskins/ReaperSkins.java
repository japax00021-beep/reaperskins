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
    public static final String[] ITEMS = {"REAPER SWORD", "FROST BATTLE-AXE"};
    public static final String[] ORIGINALS = {"reaper_original", "frost_original"};
    public static final String[][][] SKINS = {
            {{"original", "Original"}, {"ghost", "Ghost Reaper"}, {"dark", "Dark Reaper"}, {"smooth", "Smooth Scythe"}},
            {{"original", "Original"}, {"glacier", "Glacier"}, {"deepfrost", "Deep Frost"}, {"crystal", "Crystal"}}};
    public static final String[] selected = {"original", "original"};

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
        try {
            if (Files.exists(file())) {
                var lines = Files.readAllLines(file());
                for (int i = 0; i < Math.min(lines.size(), selected.length); i++) selected[i] = lines.get(i).trim();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.reaperskins.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT,
                KeyMapping.Category.register(id("main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.screen == null) client.setScreen(new SkinScreen(-1));
            }
        });
    }
}
