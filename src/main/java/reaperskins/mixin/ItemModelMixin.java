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
        if (stack.isEmpty() || ReaperSkins.selected.equals("original")
                || !stack.getHoverName().getString().trim().equals(ReaperSkins.ITEM_NAME)) {
            return stack;
        }
        ItemStack copy = stack.copy();
        copy.set(DataComponents.ITEM_MODEL, ReaperSkins.id(ReaperSkins.selected));
        return copy;
    }
}
