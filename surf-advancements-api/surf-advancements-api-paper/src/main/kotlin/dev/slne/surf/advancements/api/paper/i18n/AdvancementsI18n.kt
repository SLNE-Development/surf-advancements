package dev.slne.surf.advancements.api.paper.i18n

import dev.slne.surf.api.core.util.logger
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component

/**
 * The texts of surf-advancements, rendered through surf-core's translations.
 *
 * Every key lives in the namespace [NAMESPACE] (`i18n/advancements/<language>.yml` of the plugin jar).
 */
object AdvancementsI18n {
    /** The translation namespace and the first part of every key. */
    const val NAMESPACE = "advancements"

    /** The language consoles and texts without a receiver are rendered in. */
    const val DEFAULT_LANGUAGE = "de"

    private val log = logger()

    /**
     * Registers the texts with surf-core. Call once while the plugin loads.
     *
     * @param classLoader the class loader of the plugin, which ships the text files
     */
    fun register(classLoader: ClassLoader) {
        when (val result = SurfTranslationsApi.registerTranslations(NAMESPACE, classLoader)) {
            is TranslationRegistration.Registered ->
                result.warnings.forEach { log.atWarning().log("Translation problem: %s", it) }

            else -> log.atSevere().log("Translations of %s not registered: %s", NAMESPACE, result)
        }
    }

    /** The language [audience] reads texts in (`de` or `en`). */
    fun language(audience: Audience): String = SurfTranslationsApi.language(audience)

    /**
     * Renders [key] (without the namespace, e.g. `menu.close`) in [language].
     */
    fun translate(language: String, key: String, vararg placeholders: Pair<String, Any?>): Component =
        SurfTranslationsApi.translate(language, "$NAMESPACE.$key", *placeholders)

    /**
     * Renders [key] (without the namespace) in the language of [audience].
     */
    fun translate(audience: Audience, key: String, vararg placeholders: Pair<String, Any?>): Component =
        translate(language(audience), key, *placeholders)
}
