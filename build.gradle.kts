plugins {
    kotlin("jvm") version "2.5.0"
    id("net.fabricmc.fabric-loom") version "1.20-SNAPSHOT"
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}

version = providers.exec {
    commandLine("git", "describe", "--tags", "--always", "--dirty")
    isIgnoreExitValue = true
}.standardOutput.asText.get().trim().ifEmpty { "unknown" } + "+${project.property("minecraft_version")}"

base {
    archivesName.set(project.property("archives_base_name") as String)
}

kotlin {
    jvmToolchain(25)
}

loom {
    runs {
        named("client") {
            programArgs(listOf("--username", "rolyPolyVole"))
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${project.property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${project.property("loader_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${project.property("kotlin_loader_version")}")

    implementation("net.fabricmc.fabric-api:fabric-api:${project.property("fabric_version")}")
}

tasks.processResources {
    val properties = mapOf(
        "version" to project.version,
        "minecraft_version" to project.property("minecraft_version"),
        "loader_version" to project.property("loader_version"),
        "kotlin_loader_version" to project.property("kotlin_loader_version")
    )

    inputs.properties(properties)
    filesMatching("fabric.mod.json") { expand(properties) }
}

tasks.jar {
    from("LICENSE.txt") {
        rename { "${it}_${project.base.archivesName.get()}" }
    }
}

val supportedMinecraftVersions = listOf("26.4", "26.4.1")

publishMods {
    file.set(tasks.jar.flatMap { it.archiveFile })
    changelog.set(providers.gradleProperty("changelog"))
    type.set(STABLE)
    modLoaders.add("fabric")
    dryRun.set(!providers.gradleProperty("modrinth_token").isPresent || !providers.gradleProperty("curseforge_token").isPresent)

    modrinth {
        projectId.set("hPeJKA4P")
        accessToken.set(providers.gradleProperty("modrinth_token"))
        displayName.set("Treasure Enchants ${project.version.toString().substringBefore("+")}")
        projectDescription.set(providers.fileContents(layout.projectDirectory.file("README.md")).asText)
        minecraftVersions.addAll(supportedMinecraftVersions)
        requires("fabric-api")
        requires("fabric-language-kotlin")
    }

    curseforge {
        projectId.set("1790392")
        accessToken.set(providers.gradleProperty("curseforge_token"))
        displayName.set(file.map { it.asFile.name })
        minecraftVersions.addAll(supportedMinecraftVersions)
        client.set(true)
        server.set(true)
        requires("fabric-api", "fabric-language-kotlin")
    }
}
