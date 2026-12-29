package reaperskins;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Page 1 lists the sections. Page 2 (inside = true) lists the Reaper Sword skins. */
public class SkinScreen extends Screen {
    private static final String[][] SKINS = {
            {"original", "Original"}, {"ghost", "Ghost Reaper"},
            {"dark", "Dark Reaper"}, {"smooth", "Smooth Scythe"}};
    private final boolean inside;

    public SkinScreen(boolean inside) {
        super(Component.literal(inside ? "REAPER SWORD SKINS" : "CUSTOM SKINS"));
        this.inside = inside;
    }

    @Override
    protected void init() {
        int x = width / 2 - 50;
        if (!inside) {
            addRenderableWidget(Button.builder(Component.literal(ReaperSkins.ITEM_NAME),
                    b -> minecraft.setScreen(new SkinScreen(true))).bounds(x, 60, 130, 20).build());
            return;
        }
        for (int i = 0; i < SKINS.length; i++) {
            String skin = SKINS[i][0];
            String label = SKINS[i][1] + (skin.equals(ReaperSkins.selected) ? " (on)" : "");
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                ReaperSkins.select(skin);
                rebuildWidgets();
            }).bounds(x, 50 + i * 36, 130, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Back"),
                b -> minecraft.setScreen(new SkinScreen(false))).bounds(x, 50 + SKINS.length * 36, 130, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 25, 0xFFC99CFF);
        for (int i = 0; i < (inside ? SKINS.length : 1); i++) {
            String skin = inside ? SKINS[i][0] : "original";
            Identifier texture = ReaperSkins.id(skin.equals("original")
                    ? "textures/gui/reaper_original.png" : "textures/item/" + skin + ".png");
            int y = (inside ? 44 : 54) + i * 36;
            int w = skin.equals("original") ? 36 : 32;
            g.blit(RenderPipelines.GUI_TEXTURED, texture, width / 2 - 92, y, 0, 0, w, 32, w, 32);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
