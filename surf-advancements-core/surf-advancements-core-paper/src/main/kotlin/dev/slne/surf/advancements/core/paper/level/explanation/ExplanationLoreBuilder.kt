package dev.slne.surf.advancements.core.paper.level.explanation

import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.advancements.api.paper.experience.AdvancementExperience
import dev.slne.surf.advancements.api.paper.i18n.AdvancementsI18n

interface ExplanationLoreBuilder {
    fun LoreBuilder.buildExplanation(
        experience: AdvancementExperience,
        level: Int,
        amountOfBars: Int,
        language: String
    )

    fun LoreBuilder.appendExperienceLine(
        current: Int,
        max: Int,
        language: String
    ) {
        line {
            append(AdvancementsI18n.translate(language, "level.experience", "current" to current, "max" to max))
        }
    }

    fun LoreBuilder.appendProgressBar(
        barsFilled: Int,
        percent: Int,
        amountOfBars: Int
    ) {
        line {
            for (i in 1..amountOfBars) {
                when {
                    i <= barsFilled -> success("|")
                    else -> error("|")
                }
            }
            appendSpace()
            spacer("($percent%)")
        }
    }

    companion object {
        const val AMOUNT_OF_BARS = 50
    }
}
