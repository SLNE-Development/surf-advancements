package dev.slne.surf.advancements.api.paper.level.reward

import dev.slne.surf.api.paper.builder.LoreBuilder
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

interface LevelReward {
    /** The name of the reward in [language] (`de`, `en`). */
    fun displayName(language: String): Component

    /** Builds the description of the reward in the given language. */
    val description: LoreBuilder.(language: String) -> Unit

    suspend fun grant(player: Player)
}
