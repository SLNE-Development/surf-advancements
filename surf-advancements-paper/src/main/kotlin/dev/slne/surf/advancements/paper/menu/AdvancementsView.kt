package dev.slne.surf.advancements.paper.menu

import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.dsl.layout
import dev.slne.surf.api.paper.inventory.framework.dsl.layoutSlot
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.view.*
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.header
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.advancements.api.paper.Advancement
import dev.slne.surf.advancements.api.paper.experience.AdvancementExperience
import dev.slne.surf.advancements.api.paper.i18n.AdvancementsI18n
import dev.slne.surf.advancements.api.paper.manager.AdvancementManager
import dev.slne.surf.advancements.api.paper.advancements.*
import dev.slne.surf.advancements.core.paper.experience.AdvancementExperienceImpl
import dev.slne.surf.advancements.paper.menu.utils.MenuHeads
import it.unimi.dsi.fastutil.objects.ObjectList
import me.devnatan.inventoryframework.context.RenderContext
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.inventory.ItemStack
import java.util.*
import kotlin.reflect.KClass


val advancementsView = surfView("Advancements") {
    val playerUuidState = initialState<UUID>("player_uuid")
    val advancementExperienceState = initialState<ObjectList<AdvancementExperience>>("advancement_progress")

    settings {
        navigateBackOnOutsideClick(false)
    }

    containerDefaults {
        blockRow(1)
        blockRow(2, exemptColumns = intArrayOf(1, 3, 5, 7))
        blockRow(3)
        blockRow(4, exemptColumns = intArrayOf(1, 3, 5, 7))
        blockRow(5)
    }

    onInit {
        layout {
            empty()
            row(" C M W F ")
            empty()
            row(" I E A N ")
            row("    X    ")
        }
    }

    fun <S : Advancement> RenderContext.buildAdvancementItem(
        advancement: S,
    ): Pair<AdvancementExperience, ItemStack> {
        val playerUuid = playerUuidState[this]

        val advancementProgress = advancementExperienceState[this]
        val advancementProgresWithAdvancement =
            advancementProgress.firstOrNull { advancement.javaClass.isInstance(it.advancement) }
                ?: run {
                    AdvancementExperienceImpl(
                        uuid = playerUuid,
                        advancement = advancement,
                        currentExperience = 0
                    )
                }

        return advancementProgresWithAdvancement to advancementProgresWithAdvancement.advancement.displayItemStack(
            advancementProgresWithAdvancement,
            AdvancementsI18n.language(player)
        )
    }

    fun <S : Advancement> RenderContext.renderSlot(
        advancementClass: KClass<S>,
        slot: Char,
    ) {
        val advancement = AdvancementManager.getAdvancement(advancementClass) ?: return
        val advancementItem = buildAdvancementItem(advancement)

        layoutSlot(slot, advancementItem.second)
            .onItemClick {
                openForPlayer(advancementView, mapOf("advancement_progress" to advancementItem.first))
            }
    }

    onOpen {
        val title = AdvancementsI18n.translate(AdvancementsI18n.language(player), "menu.title")

        modifyContainer {
            header(PlainTextComponentSerializer.plainText().serialize(title))
        }
    }

    onFirstRender {
        val closeLabel = AdvancementsI18n.translate(AdvancementsI18n.language(player), "menu.close")

        layoutSlot('X') {
            withItem(MenuHeads.CROSS.apply {
                displayName(closeLabel)
            })
        }

        renderSlot(ExampleAdvancement::class, 'M')

        layoutSlot('X', viewIcon(ViewIconType.CROSS, ViewIconColor.RED) {
            displayName(closeLabel)
        }).onItemClick {
            closeForPlayer()
        }
    }
}