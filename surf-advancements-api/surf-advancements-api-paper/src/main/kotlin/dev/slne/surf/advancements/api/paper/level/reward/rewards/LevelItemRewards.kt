package dev.slne.surf.advancements.api.paper.level.reward.rewards

import dev.slne.surf.api.core.messages.Colors
import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.core.util.mutableObjectListOf
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.advancements.api.paper.i18n.AdvancementsI18n
import dev.slne.surf.advancements.api.paper.level.reward.AbstractLevelReward
import it.unimi.dsi.fastutil.objects.ObjectList
import net.kyori.adventure.sound.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.Sound as BukkitSound

class LevelItemRewards(
    val itemStacks: ObjectList<ItemStack>
) : AbstractLevelReward(
    displayName = { language -> AdvancementsI18n.translate(language, "reward.items") },
    description = { language ->
        buildItemDescription(itemStacks, language)
    }
) {
    override suspend fun grant(player: Player) {
        val notAddedItemStacks = mutableObjectListOf<ItemStack>()

        itemStacks.forEach {
            val notAdded = player.inventory.addItem(it)

            if (notAdded.isNotEmpty()) {
                notAddedItemStacks.addAll(notAdded.values)
            }
        }

        notAddedItemStacks.forEach { notAdded ->
            player.world.dropItem(player.location, notAdded) { item ->
                item.isInvulnerable = true
                item.pickupDelay = 0
                item.owner = player.uniqueId
            }
        }

        if (notAddedItemStacks.isNotEmpty()) {
            player.sendMessage(AdvancementsI18n.translate(player, "reward.inventory-full"))

            player.playSound(true) {
                type(BukkitSound.ENTITY_VILLAGER_HURT)
                volume(0.5f)
                source(Sound.Source.MASTER)
            }
        }
    }

    companion object {
        private fun LoreBuilder.buildItemDescription(itemStacks: ObjectList<ItemStack>, language: String) {
            itemStacks.forEach { buildItemStackDescription(it, language) }
        }

        private fun LoreBuilder.buildItemStackDescription(itemStack: ItemStack, language: String) {
            val itemStackDisplayName = itemStack.displayName()
            val itemMeta = itemStack.itemMeta
            val lore = itemMeta.lore() ?: emptyList()

            line {
                spacer("- ")
                append(itemStackDisplayName)
            }

            if (lore.isNotEmpty()) {
                lore.forEach {
                    line {
                        spacer("  - ")
                        append(it)
                    }
                }
            }

            if (itemMeta is EnchantmentStorageMeta) {
                val enchantments = itemMeta.storedEnchants

                if (enchantments.isNotEmpty()) {
                    line {
                        spacer("  - ")
                        append(AdvancementsI18n.translate(language, "reward.enchantments"))
                    }

                    line {
                        spacer("    - ")
                        append(enchantments.map { it.key.displayName(it.value) }).color(Colors.SPACER)
                    }
                }
            }
        }
    }
}