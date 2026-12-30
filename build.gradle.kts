import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsExec
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ktor) apply false
}

val isolateNodeModules = layout.projectDirectory.file("gradle/isolate-node-modules.cjs").asFile.absolutePath

subprojects {
    tasks.withType<KotlinWebpack>().configureEach {
        nodeArgs.addAll(listOf("--require", isolateNodeModules))
    }
    tasks.withType<NodeJsExec>().configureEach {
        nodeArgs.addAll(listOf("--require", isolateNodeModules))
    }
}
