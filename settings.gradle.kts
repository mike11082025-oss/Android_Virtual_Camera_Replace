pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        maven { setUrl("https://jitpack.io") }
        maven {
            //url "https://api.xposed.info/"
            setUrl("https://api.xposed.info/")
        }
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            //url "https://api.xposed.info/"
            setUrl("https://api.xposed.info/")
        }
    }
}

rootProject.name = "Virtual Camera"
include(":app")
