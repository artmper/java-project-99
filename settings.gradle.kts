pluginManagement {
    repositories {
        mavenCentral {
            content {
                includeGroup("io.sentry.jvm.gradle")
                includeGroup("io.sentry")
            }
        }
        gradlePluginPortal()
    }
}

rootProject.name = "app"
