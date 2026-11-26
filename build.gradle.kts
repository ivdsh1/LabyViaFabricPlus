plugins {
    id("net.labymod.labygradle")
    id("net.labymod.labygradle.addon")
}

val versions = providers.gradleProperty("net.labymod.minecraft-versions").get().split(";")

group = "dev.xqedii"
version = providers.environmentVariable("VERSION").getOrElse("3.1.0-experimental.1")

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
        description = "Select server protocols using the installed ViaFabricPlus mod."
        minecraftVersion = if (versions.size == 1) versions.single() else "*"
        version = rootProject.version.toString()
    }
}

subprojects {
    plugins.apply("net.labymod.labygradle")
    plugins.apply("net.labymod.labygradle.addon")

    group = rootProject.group
    version = rootProject.version

    extensions.findByType(JavaPluginExtension::class.java)?.apply {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
