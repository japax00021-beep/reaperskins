package reaperskins;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Page 1 lists the sections. Page 2 (inside = true) lists the Reaper Sword skins. */
public class SkinScreen extends Screen {
    private final int item; // -1 = list of sections

    public SkinScreen(int item) {
        super(Component.literal(item < 0 ? "CUSTOM SKINS" : ReaperSkins.ITEMS[item] + " SKINS"));
        this.item = item;
    }

    private int step() { // shrinks the rows so long lists fit the screen
        int rows = item < 0 ? ReaperSkins.ITEMS.length : ReaperSkins.SKINS[item].length;
        return Math.min(36, (height - 50) / (rows + 1));
    }

    private void button(String label, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(width / 2 - 50, y, 140, 20).build());
    }

    @Override
    protected void init() {
        if (item < 0) {
            for (int i = 0; i < ReaperSkins.ITEMS.length; i++) {
                int section = i;
                button(ReaperSkins.ITEMS[i], 50 + i * step(), () -> minecraft.setScreen(new SkinScreen(section)));
            }
            return;
        }
        String[][] skins = ReaperSkins.SKINS[item];
        for (int i = 0; i < skins.length; i++) {
            String skin = skins[i][0];
            String on = skin.equals(ReaperSkins.selected[item]) ? " (on)" : "";
            button(skins[i][1] + on, 50 + i * step(), () -> {
                ReaperSkins.select(item, skin);
                rebuildWidgets();
            });
        }
        button("Back", 50 + skins.length * step(), () -> minecraft.setScreen(new SkinScreen(-1)));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 25, 0xFFC99CFF);
        int rows = item < 0 ? ReaperSkins.ITEMS.length : ReaperSkins.SKINS[item].length;
        for (int i = 0; i < rows; i++) {
            String skin = item < 0 ? "original" : ReaperSkins.SKINS[item][i][0];
            int owner = item < 0 ? i : item;
            Identifier texture = ReaperSkins.id(skin.equals("original")
                    ? "textures/gui/" + ReaperSkins.ORIGINALS[owner] + ".png" : "textures/item/" + skin.replace("_3d", "") + ".png");
            int size = Math.min(32, step() - 2);
            g.blit(RenderPipelines.GUI_TEXTURED, texture, width / 2 - 90, 50 + i * step() - (size - 20) / 2, 0, 0, size, size, size, size);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
