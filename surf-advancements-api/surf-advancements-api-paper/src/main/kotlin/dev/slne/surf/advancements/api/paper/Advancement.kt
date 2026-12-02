package dev.slne.surf.advancements.api.paper

import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.advancements.api.common.InternalAdvancementApi
import dev.slne.surf.advancements.api.paper.experience.AdvancementExperience
import dev.slne.surf.advancements.api.paper.level.AdvancementLevel
import it.unimi.dsi.fastutil.objects.ObjectList
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType
import org.jetbrains.annotations.Unmodifiable
import java.util.*

interface Advancement : ComponentLike {
    val name: String
    val material: ItemType

    /** The name of the advancement in [language] (`de`, `en`). */
    fun displayName(language: String): Component

    /** Builds the lore of the advancement's menu item in the given language. */
    val lore: LoreBuilder.(language: String) -> Unit

    val active: Boolean

    fun getLevels(): ObjectList<AdvancementLevel>

    /** The menu item of the advancement for [progress], with its texts in [language]. */
    fun displayItemStack(progress: AdvancementExperience, language: String): ItemStack

    suspend fun awardLevelUpRewards(uuid: UUID, level: Int)

    @InternalAdvancementApi
    val listeners: @Unmodifiable ObjectList<Listener>

    @InternalAdvancementApi
    fun registerListeners()
}
