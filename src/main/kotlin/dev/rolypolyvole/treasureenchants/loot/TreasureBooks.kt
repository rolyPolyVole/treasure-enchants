package dev.rolypolyvole.treasureenchants.loot

import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments

object TreasureBooks {
    fun isTreasure(enchantments: Map<out Holder<Enchantment>, Int>): Boolean {
        return enchantments.any { (enchantment, level) ->
            level > enchantment.value().maxLevel || enchantments.keys.any { it != enchantment && !Enchantment.areCompatible(enchantment, it) }
        }
    }

    fun refreshRarity(stack: ItemStack): ItemStack {
        if (!stack.`is`(Items.ENCHANTED_BOOK) && !stack.`is`(Items.BOOK)) return stack

        val enchantments = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet().associate { it.key to it.intValue }

        if (isTreasure(enchantments)) {
            stack.set(DataComponents.RARITY, Rarity.EPIC)
        } else if (stack.get(DataComponents.RARITY) == Rarity.EPIC) {
            stack.set(DataComponents.RARITY, stack.prototype.get(DataComponents.RARITY))
        }

        return stack
    }
}
