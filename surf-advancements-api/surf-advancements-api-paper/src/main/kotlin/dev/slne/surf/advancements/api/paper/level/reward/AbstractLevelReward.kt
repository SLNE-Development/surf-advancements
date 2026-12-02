package dev.slne.surf.advancements.api.paper.level.reward

import dev.slne.surf.api.paper.builder.LoreBuilder
import net.kyori.adventure.text.Component

abstract class AbstractLevelReward(
    private val displayName: (language: String) -> Component,
    override val description: LoreBuilder.(language: String) -> Unit
) : LevelReward {
    override fun displayName(language: String) = displayName.invoke(language)
}
