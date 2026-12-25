import org.gradle.api.tasks.compile.JavaCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.roborazzi) apply false
}

subprojects {
    tasks.withType<JavaCompile>().configureEach {
        doFirst {
            val root = layout.buildDirectory.asFile.get()
            if (!root.exists()) return@doFirst
            root.walkTopDown()
                .filter { it.isFile && (it.name.contains(" 2.") || it.name.contains(" 3.")) }
                .forEach { it.delete() }
        }
    }
}
