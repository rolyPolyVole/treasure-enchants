package dev.rolypolyvole.treasureenchants.loot

import dev.rolypolyvole.treasureenchants.TreasureEnchantsMod
import dev.rolypolyvole.treasureenchants.config.ModConfig
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemLore
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.enchantment.Enchantment

@Suppress("UselessCallOnNotNull")
object TreasureBooks {
    private const val MARKER = "${TreasureEnchantsMod.MOD_ID}:book"

    val marker: CustomData = CustomData.of(CompoundTag().apply { putBoolean(MARKER, true) })
    val tooltipDisplay: TooltipDisplay = TooltipDisplay.DEFAULT.withHidden(DataComponents.STORED_ENCHANTMENTS, true)

    fun name(): Component {
        return Component.translatable(Items.ENCHANTED_BOOK.descriptionId).withColor(color(ModConfig.config.bookNameColor, TextColor.fromRgb(0xFF55FF)))
    }

    fun lore(enchantments: Map<out Holder<Enchantment>, Int>): ItemLore {
        val color = color(ModConfig.config.bookEnchantmentColor, TextColor.fromRgb(0xFF5555))

        return ItemLore(enchantments.map { (enchantment, level) ->
            Enchantment.getFullname(enchantment, level).copy().withStyle { it.withColor(color).withItalic(false) }
        })
    }

    fun refresh(stack: ItemStack): ItemStack {
        if (stack.get(DataComponents.CUSTOM_DATA)?.copyTag()?.contains(MARKER) != true) return stack

        val enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS)

        if (stack.`is`(Items.ENCHANTED_BOOK) && enchantments != null && !enchantments.isEmpty) {
            stack.set(DataComponents.LORE, lore(enchantments.entrySet().associate { it.key to it.intValue }))
        } else {
            CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.remove(MARKER) }
            stack.reset(DataComponents.ITEM_NAME)
            stack.reset(DataComponents.LORE)
            stack.reset(DataComponents.TOOLTIP_DISPLAY)
        }

        return stack
    }

    private fun <T : Any> ItemStack.reset(type: DataComponentType<T>) {
        set(type, prototype.get(type))
    }

    private fun color(value: String, fallback: TextColor): TextColor {
        return TextColor.parseColor(value.orEmpty()).result().orElse(fallback)
    }
}
