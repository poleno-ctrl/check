pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "PlagiarismCheckProject"
include("api-gateway")
include("file-storage")
include("file-analysis")