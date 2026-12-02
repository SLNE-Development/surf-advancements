package dev.slne.surf.advancements.core.paper.advancements

import com.google.auto.service.AutoService
import dev.slne.surf.api.core.util.objectListOf
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.advancements.api.paper.advancements.ExampleAdvancement
import dev.slne.surf.advancements.api.paper.i18n.AdvancementsI18n
import dev.slne.surf.advancements.api.paper.level.AdvancementLevel
import dev.slne.surf.advancements.api.paper.level.reward.rewards.LevelItemRewards
import dev.slne.surf.advancements.core.paper.AbstractAdvancement
import dev.slne.surf.advancements.core.paper.level.advancementLevel
import it.unimi.dsi.fastutil.objects.ObjectList
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType

@AutoService(ExampleAdvancement::class)
object ExampleAdvancementImpl : AbstractAdvancement(
    name = "mining",
    material = ItemType.IRON_PICKAXE,
    displayName = { language -> AdvancementsI18n.translate(language, "mining.name") },
    lore = { language ->
        line { append(AdvancementsI18n.translate(language, "mining.lore")) }
    },
), ExampleAdvancement {

    override fun getExtraLevels(): ObjectList<AdvancementLevel> = objectListOf(

        // Level 1 — Einsteiger (kein XP benötigt)
        advancementLevel(
            advancement = this,
            level = 1,
            requiredExperience = 0,
            description = levelDescription(1)
        ),

        // Level 2 — Lehrling: 250 XP → 5× Iron Ingot
        advancementLevel(
            advancement = this,
            level = 2,
            requiredExperience = 250,
            description = levelDescription(2),
            rewards = {
                add(LevelItemRewards(objectListOf(ItemStack.of(Material.IRON_INGOT, 5))))
            }
        ),

        // Level 3 — Geselle: 750 XP → 3× Gold Ingot + 1× Iron Pickaxe
        advancementLevel(
            advancement = this,
            level = 3,
            requiredExperience = 750,
            description = levelDescription(3),
            rewards = {
                add(
                    LevelItemRewards(
                        objectListOf(
                            ItemStack.of(Material.GOLD_INGOT, 3),
                            ItemStack.of(Material.IRON_PICKAXE)
                        )
                    )
                )
            }
        ),

        // Level 4 — Experte: 2000 XP → 2× Diamond
        advancementLevel(
            advancement = this,
            level = 4,
            requiredExperience = 2_000,
            description = levelDescription(4),
            rewards = {
                add(LevelItemRewards(objectListOf(ItemStack.of(Material.DIAMOND, 2))))
            }
        ),

        // Level 5 — Meister: 5000 XP → 1× Netherite Ingot + 5× Diamond + 1× Diamond Pickaxe
        advancementLevel(
            advancement = this,
            level = 5,
            requiredExperience = 5_000,
            description = levelDescription(5),
            rewards = {
                add(
                    LevelItemRewards(
                        objectListOf(
                            ItemStack.of(Material.NETHERITE_INGOT),
                            ItemStack.of(Material.DIAMOND, 5),
                            ItemStack.of(Material.DIAMOND_PICKAXE)
                        )
                    )
                )
            }
        )
    )

    private fun levelDescription(level: Int): LoreBuilder.(String) -> Unit = { language ->
        line { append(AdvancementsI18n.translate(language, "mining.level-$level")) }
    }
}
