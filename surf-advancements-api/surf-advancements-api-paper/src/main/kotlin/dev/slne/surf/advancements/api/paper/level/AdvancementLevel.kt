package dev.slne.surf.advancements.api.paper.level

import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.advancements.api.paper.Advancement
import dev.slne.surf.advancements.api.paper.experience.AdvancementExperience
import dev.slne.surf.advancements.api.paper.level.reward.LevelReward
import it.unimi.dsi.fastutil.objects.ObjectList
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.jetbrains.annotations.Unmodifiable

interface AdvancementLevel {
    val advancement: Advancement
    val level: Int
    val requiredExperience: Int

    /** Builds the description of the level in the given language. */
    val description: (LoreBuilder.(language: String) -> Unit)?

    /** The lore of the level's menu item for [experience], with its texts in [language]. */
    fun buildLore(experience: AdvancementExperience, language: String): ObjectList<Component>

    val rewards: @Unmodifiable ObjectList<LevelReward>

    suspend fun grantRewards(player: Player)
}
