plugins {
    id("net.neoforged.moddev") version "2.0.151" apply false
    kotlin("jvm") version "2.5.0" apply false
    id("com.google.devtools.ksp") version "2.3.16" apply false
    alias(ft.plugins.default) apply false
    alias(ft.plugins.fabric) apply false
    alias(ft.plugins.neoforge) apply false
    kotlin("plugin.serialization") version "2.5.0" apply false
}

stonecutter active "1.21.1-neoforge"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Makes version- and loader-specific properties apply from `stonecutter.properties.toml`
    properties {
        tags(version, loader)
    }

    // Adds constants to Stonecutter comments (i.e. for `//? if fabric {...`)
    constants {
        match(loader, "fabric", "neoforge")
    }

    swaps["mod_version"] = "\"${properties["mod.version"]}\";"
    swaps["minecraft"] = "\"${current.version}\";"
}
