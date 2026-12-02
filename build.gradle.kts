import gg.meza.stonecraft.mod

plugins {
    id("gg.meza.stonecraft")
}

modSettings {
    clientOptions {
        fov = 90
        guiScale = 3
        narrator = false
        darkBackground = true
        musicVolume = 0.0
    }

    accessWidenerLocation =
        rootProject.layout.projectDirectory.file(
            if (stonecutter.current.parsed <= "1.21.11") {
                "src/main/resources/nailonglaugh.mapped.accesswidener"
            } else {
                "src/main/resources/nailonglaugh.accesswidener"
            },
        )

    val parsedVersion = stonecutter.current.parsed

    variableReplacements =
        mapOf(
            "minecraftVersionVirtual" to stonecutter.current.version,
            "mixinCompatibilityLevel" to
                when {
                    parsedVersion >= "26.1" -> "JAVA_25"
                    parsedVersion >= "1.21.1" -> "JAVA_21"
                    else -> "JAVA_17"
                },
            "minecraftVersionRange" to
                when {
                    parsedVersion >= "26.3" -> ">=26.3 <26.4"
                    parsedVersion >= "26.2" -> ">=26.2 <26.3"
                    parsedVersion >= "26.1" -> ">=26.1 <26.2"
                    parsedVersion >= "1.21.1" -> ">=1.21.1 <1.21.2"
                    else -> ">=1.20.1 <1.20.2"
                },
            "forgeLoaderVersion" to
                if (project.mod.isForge) {
                    project.mod
                        .prop("forge_version")
                        .substringAfter("-")
                        .substringBefore(".")
                } else {
                    ""
                },
        )
}

tasks.withType<org.gradle.language.jvm.tasks.ProcessResources>().configureEach {
    filteringCharset = "UTF-8"
}

if (project.mod.isForge) {
    loom {
        forge {
            mixinConfigs("${project.mod.id}.mixins.json")
        }
    }
}

publishMods {
    modrinth {
        if (mod.isFabric) requires("fabric-api")
        environment.set(CLIENT_ONLY)
    }

    curseforge {
        client = true
        server = false
        if (mod.isFabric) requires("fabric-api")
    }
}
