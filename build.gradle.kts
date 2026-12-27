import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension

// Версии плагинов заданы здесь, чтобы все модули собирались одним и тем же Kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.detekt) apply false
}

allprojects {
    apply(plugin = "dev.detekt")

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        basePath = rootProject.layout.projectDirectory
    }

    dependencies {
        "detektPlugins"(rootProject.libs.detekt.ktlint)
    }

    // Сама задача detekt проверяет только скрипты сборки
    tasks.named<Detekt>("detekt") {
        setSource(fileTree(projectDir) { include("*.gradle.kts") })
    }
}

// Запрет !! и вызовов вроде println виден только вместе с типами, их знают detektMain и detektTest
subprojects {
    tasks.named("detekt") {
        dependsOn("detektMain", "detektTest")
    }
}
