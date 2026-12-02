package dev.slne.surf.advancements.core.paper

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.core.messages.adventure.sendText
import dev.slne.surf.api.core.util.freeze
import dev.slne.surf.api.core.util.mutableObjectListOf
import dev.slne.surf.api.core.util.objectListOf
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.event.register
import dev.slne.surf.api.paper.extensions.server
import dev.slne.surf.api.paper.util.BukkitSound
import dev.slne.surf.advancements.api.common.InternalAdvancementApi
import dev.slne.surf.advancements.api.paper.Advancement
import dev.slne.surf.advancements.api.paper.AdvancementInstance
import dev.slne.surf.advancements.api.paper.experience.AdvancementExperience
import dev.slne.surf.advancements.api.paper.i18n.AdvancementsI18n
import dev.slne.surf.advancements.api.paper.level.AdvancementLevel
import dev.slne.surf.api.paper.nms.NmsUseWithCaution
import dev.slne.surf.api.paper.nms.SurfPaperNmsBridge
import dev.slne.surf.api.paper.nms.bridges.packets.player.SurfPaperNmsPlayerToastPackets
import dev.slne.surf.api.paper.nms.bridges.packets.player.toast.Toast
import dev.slne.surf.api.paper.nms.bridges.packets.player.toast.toast
import io.papermc.paper.advancement.AdvancementDisplay
import it.unimi.dsi.fastutil.objects.ObjectList
import kotlinx.coroutines.withContext
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.Component
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemType
import java.util.*

@OptIn(InternalAdvancementApi::class)
abstract class AbstractAdvancement(
    override val name: String,
    override val material: ItemType,
    private val displayName: (language: String) -> Component,
    override val lore: LoreBuilder.(language: String) -> Unit,
    override val active: Boolean = true,
    listeners: ObjectList<Listener> = objectListOf(),
) : Advancement {
    private val _listeners = mutableObjectListOf<Listener>(listeners)
    override val listeners get() = _listeners.freeze()

    val maxLevel: Int get() = getLevels().size

    open fun getExtraLevels(): ObjectList<AdvancementLevel> {
        return objectListOf()
    }

    override suspend fun awardLevelUpRewards(uuid: UUID, level: Int) {
        val player = server.getPlayer(uuid) ?: return
        val levelRewards = getLevels().firstOrNull { it.level == level }?.rewards ?: objectListOf()

        val language = AdvancementsI18n.language(player)
        val displayName = displayName(language)

        player.sendText {
            appendInfoPrefix()
            append(AdvancementsI18n.translate(language, "level-up.banner"))

            appendNewInfoPrefixedLine()

            appendNewInfoPrefixedLine()
            append(
                AdvancementsI18n.translate(
                    language,
                    "level-up.reached",
                    "level" to level,
                    "advancement" to displayName
                )
            )

            if (levelRewards.isNotEmpty()) {
                appendNewInfoPrefixedLine()
                appendNewInfoPrefixedLine()
                append(AdvancementsI18n.translate(language, "level-up.rewards"))

                levelRewards.forEach { reward ->
                    appendNewInfoPrefixedLine()
                    append(
                        AdvancementsI18n.translate(
                            language,
                            "level-up.reward",
                            "reward" to reward.displayName(language)
                        )
                    )
                }
            }

            appendNewInfoPrefixedLine()

            appendNewInfoPrefixedLine()
            append(AdvancementsI18n.translate(language, "level-up.banner"))
        }

        player.playSound(true) {
            type(BukkitSound.ENTITY_PLAYER_LEVELUP)
            source(Sound.Source.AMBIENT)
            volume(.5f)
            pitch(.25f)
        }

        player.playSound(true) {
            type(BukkitSound.ENTITY_FIREWORK_ROCKET_BLAST)
            source(Sound.Source.AMBIENT)
            volume(.5f)
        }

        player.playSound(true) {
            type(BukkitSound.ENTITY_FIREWORK_ROCKET_TWINKLE)
            source(Sound.Source.AMBIENT)
            volume(.5f)
        }

        val toast = toast {
            icon(material)
            title {
                append(displayName)
                appendNewline()
                append(AdvancementsI18n.translate(language, "level-up.toast-level", "level" to level))
            }

            frame(AdvancementDisplay.Frame.TASK)
        }

        @OptIn(NmsUseWithCaution::class)
        toast.createOperation().execute(player)

        if (levelRewards.isEmpty()) {
            return
        }

        withContext(AdvancementInstance.entityDispatcher(player)) {
            levelRewards.forEach { it.grant(player) }
        }
    }

    override fun getLevels(): ObjectList<AdvancementLevel> = getExtraLevels()

    override fun displayName(language: String) = displayName.invoke(language)

    override fun displayItemStack(progress: AdvancementExperience, language: String) = buildItem(material) {
        displayName(this@AbstractAdvancement.displayName(language))

        val currentLevel = progress.currentLevel

        buildLore {
            this@AbstractAdvancement.lore(this, language)
            emptyLine()

            line {
                append(AdvancementsI18n.translate(language, "item.level", "level" to currentLevel))
            }

            if (!active) {
                emptyLine()
                line {
                    append(AdvancementsI18n.translate(language, "item.unavailable"))
                }
            }
        }
    }

    override fun registerListeners() {
        _listeners.forEach { it.register() }
    }

    override fun asComponent() = displayName(AdvancementsI18n.DEFAULT_LANGUAGE)
}