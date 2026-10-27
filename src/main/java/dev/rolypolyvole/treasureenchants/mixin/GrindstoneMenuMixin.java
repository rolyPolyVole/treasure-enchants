package dev.rolypolyvole.treasureenchants.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rolypolyvole.treasureenchants.loot.TreasureTooltips;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {

    @ModifyReturnValue(method = "computeResult", at = @At("RETURN"))
    private ItemStack refreshTreasureTooltip(ItemStack result) {
        return TreasureTooltips.INSTANCE.refresh(result);
    }
}
