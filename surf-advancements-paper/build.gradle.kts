import dev.slne.surf.api.gradle.util.registerRequired
import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin")
}

dependencies {
    api(projects.surfAdvancementsCore.surfAdvancementsCorePaper)
    compileOnly(libs.surf.core.api.paper)

    testImplementation(kotlin("test"))
    testImplementation(libs.surf.core.i18n)
}

surfPaperPluginApi {
    mainClass("dev.slne.surf.advancements.paper.PaperMain")
    foliaSupported(true)
    generateLibraryLoader(false)
    authors.addAll("Ammo", "red")

    serverDependencies {
        registerRequired(
            "surf-enchantment-paper",
            joinClassPath = true,
            loadOrder = PaperPluginDescription.RelativeLoadOrder.BEFORE
        )
        registerRequired("surf-core-paper")
        registerRequired("surf-rabbitmq-paper")
    }
}

sourceSets.test {
    runtimeClasspath += sourceSets.main.get().compileClasspath
}

tasks.test {
    useJUnitPlatform()
}
