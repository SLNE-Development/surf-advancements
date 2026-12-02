plugins {
    id("dev.slne.surf.api.gradle.paper-raw")
}

dependencies {
    api(projects.surfAdvancementsApi.surfAdvancementsApiCommon)
    compileOnly(libs.surf.core.api.paper)
}
