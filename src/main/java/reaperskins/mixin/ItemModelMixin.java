package reaperskins.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import reaperskins.ReaperSkins;

/** Changes only how the item is drawn. The real item is never edited. */
@Mixin(ItemModelResolver.class)
public class ItemModelMixin {
    @ModifyVariable(method = "appendItemLayers", at = @At("HEAD"), argsOnly = true)
    private ItemStack reaperskins$swapModel(ItemStack stack) {
        if (stack.isEmpty()) return stack;
        String name = stack.getHoverName().getString().trim();
        for (int i = 0; i < ReaperSkins.ITEMS.length; i++) {
            if (name.equals(ReaperSkins.ITEMS[i]) && !ReaperSkins.selected[i].equals("original")) {
                ItemStack copy = stack.copy();
                copy.set(DataComponents.ITEM_MODEL, ReaperSkins.id(ReaperSkins.selected[i]));
                return copy;
            }
        }
        return stack;
    }
}
