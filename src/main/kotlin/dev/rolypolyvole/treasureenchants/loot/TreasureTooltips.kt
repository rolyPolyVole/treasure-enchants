package dev.rolypolyvole.treasureenchants.loot

import dev.rolypolyvole.treasureenchants.TreasureEnchantsMod
import dev.rolypolyvole.treasureenchants.config.ModConfig
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.TextColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemLore
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments

@Suppress("UselessCallOnNotNull")
object TreasureTooltips {
    private const val MARKER = "${TreasureEnchantsMod.MOD_ID}:styled"

    val marker: CustomData = CustomData.of(CompoundTag().apply { putBoolean(MARKER, true) })

    fun tooltipDisplay(type: DataComponentType<ItemEnchantments>): TooltipDisplay {
        return TooltipDisplay.DEFAULT.withHidden(type, true)
    }

    fun hasTreasure(enchantments: Map<out Holder<Enchantment>, Int>): Boolean {
        return enchantments.any { (enchantment, level) -> isTreasure(enchantment, level, enchantments.keys) }
    }

    fun lore(enchantments: Map<out Holder<Enchantment>, Int>): ItemLore {
        val color = TextColor.parseColor(ModConfig.config.treasureEnchantmentColor.orEmpty()).result().orElse(TextColor.fromRgb(0xFF5555))

        return ItemLore(enchantments.map { (enchantment, level) ->
            val line = Enchantment.getFullname(enchantment, level).copy().withStyle { it.withItalic(false) }
            if (isTreasure(enchantment, level, enchantments.keys)) line.withStyle { it.withColor(color) } else line
        })
    }

    fun refresh(stack: ItemStack): ItemStack {
        val type = if (stack.`is`(Items.ENCHANTED_BOOK)) DataComponents.STORED_ENCHANTMENTS else DataComponents.ENCHANTMENTS
        val enchantments = stack.getOrDefault(type, ItemEnchantments.EMPTY).entrySet().associate { it.key to it.intValue }

        if (hasTreasure(enchantments)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.putBoolean(MARKER, true) }
            stack.set(DataComponents.TOOLTIP_DISPLAY, tooltipDisplay(type))
            stack.set(DataComponents.LORE, lore(enchantments))
            if (stack.`is`(Items.ENCHANTED_BOOK)) stack.set(DataComponents.RARITY, Rarity.EPIC)
        } else if (stack.get(DataComponents.CUSTOM_DATA)?.copyTag()?.contains(MARKER) == true) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.remove(MARKER) }
            stack.reset(DataComponents.TOOLTIP_DISPLAY)
            stack.reset(DataComponents.LORE)
            stack.reset(DataComponents.RARITY)
        }

        return stack
    }

    private fun isTreasure(enchantment: Holder<Enchantment>, level: Int, all: Collection<Holder<Enchantment>>): Boolean {
        return level > enchantment.value().maxLevel || all.any { it != enchantment && !Enchantment.areCompatible(enchantment, it) }
    }

    private fun <T : Any> ItemStack.reset(type: DataComponentType<T>) {
        set(type, prototype.get(type))
    }
}
