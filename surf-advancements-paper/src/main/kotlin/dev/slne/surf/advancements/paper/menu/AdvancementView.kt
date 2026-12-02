@file:Suppress("UnstableApiUsage")

package dev.slne.surf.advancements.paper.menu

import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.dsl.layout
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.withItem
import dev.slne.surf.api.paper.inventory.framework.view.*
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.header
import dev.slne.surf.api.paper.inventory.framework.view.pagination.pagination
import dev.slne.surf.api.paper.inventory.framework.view.settings.PaginationViewRows
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.advancements.api.paper.experience.AdvancementExperience
import dev.slne.surf.advancements.api.paper.i18n.AdvancementsI18n
import io.papermc.paper.datacomponent.DataComponentTypes
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer

val advancementView = paginatedSurfView("aaa") {
    val advancementExperienceState = initialState<AdvancementExperience>("advancement_progress")

    layoutTarget('L')

    pagination {
        lazySource { ctx ->
            val state = advancementExperienceState[ctx]

            state.advancement.getLevels()
        }

        elementFactory { context, builder, _, level ->
            val state = advancementExperienceState[context]
            val levelState = state.checkLevel(level.level)
            val language = AdvancementsI18n.language(context.player)

            builder.withItem(levelState.itemType, level.level) {
                displayName(AdvancementsI18n.translate(language, "menu.level", "level" to level.level))

                lore(level.buildLore(state, language))

                setData(DataComponentTypes.MAX_STACK_SIZE, state.advancement.getLevels().size.coerceAtLeast(1))
            }.onItemClick {
                // OPEN LEVEL INFO PAGE
            }
        }
    }

    settings {
        paginationViewRows(PaginationViewRows.TWO)
    }

    onInit {
        layout {
            empty()
            row("  LLLLL  ")
            row("  LLLLL  ")
            empty()
        }
    }

    onOpen {
        val language = AdvancementsI18n.language(player)

        modifyContainer {
            val displayName = advancementExperienceState[this].advancement.displayName(language)
            header(PlainTextComponentSerializer.plainText().serialize(displayName))
        }
    }
}