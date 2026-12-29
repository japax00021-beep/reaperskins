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
    public static final String ITEM_NAME = "REAPER SWORD";
    public static String selected = "original";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("reaperskins", path);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("reaperskins.txt");
    }

    public static void select(String skin) {
        selected = skin;
        try {
            Files.writeString(file(), skin);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onInitializeClient() {
        try {
            if (Files.exists(file())) selected = Files.readString(file()).trim();
        } catch (IOException e) {
            e.printStackTrace();
        }
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.reaperskins.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT,
                KeyMapping.Category.register(id("main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                if (client.screen == null) client.setScreen(new SkinScreen(false));
            }
        });
    }
}
