repositories {
    mavenCentral()
    maven("https://repo.viaversion.com")
    maven("https://maven.lenni0451.net/everything")
    maven("https://maven.terraformersmc.com/releases")
    maven("https://maven.fabricmc.net/")
    maven("https://jitpack.io") {
        content {
            includeGroup("com.github.oryxel1")
        }
    }
}

dependencies {
    compileOnly("com.viaversion:viafabricplus:4.4.8")
}

plugins {
    id("net.labymod.labygradle")
    id("net.labymod.labygradle.addon")
}

val versions = providers.gradleProperty("net.labymod.minecraft-versions").get().split(";")

group = "dev.xqedii"
version = providers.environmentVariable("VERSION").getOrElse("3.0.0")

labyMod {
    defaultPackageName = "dev.xqedii"

    minecraft {
        registerVersion(versions.toTypedArray()) {
            runs {
                getByName("client") {
                }
            }
        }
    }

    addonInfo {
        namespace = "xqedii"
        displayName = "LabyViaFabric+"
        author = "Xqedii"
        description = "Allows you to change the LabyMod version in-game using ViaFabricPlus."
        minecraftVersion = "*"
        version = rootProject.version.toString()
    }
}

subprojects {
    plugins.apply("net.labymod.labygradle")
    plugins.apply("net.labymod.labygradle.addon")

    group = rootProject.group
    version = rootProject.version

    repositories {
        mavenCentral()
        maven("https://repo.viaversion.com")
        maven("https://maven.lenni0451.net/everything")
        maven("https://maven.terraformersmc.com/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://jitpack.io") {
            content {
                includeGroup("com.github.oryxel1")
            }
        }
    }

    dependencies {
        compileOnly("com.viaversion:viafabricplus:4.4.8")
    }
}