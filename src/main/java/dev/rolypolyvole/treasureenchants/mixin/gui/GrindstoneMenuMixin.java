package dev.rolypolyvole.treasureenchants.mixin.gui;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.rolypolyvole.treasureenchants.loot.TreasureBooks;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {

    @ModifyReturnValue(method = "computeResult", at = @At("RETURN"))
    private ItemStack refreshTreasureRarity(ItemStack result) {
        return TreasureBooks.INSTANCE.updateRarity(result);
    }
}
