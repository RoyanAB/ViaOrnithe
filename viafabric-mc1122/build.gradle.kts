dependencies {
    minecraft("com.mojang:minecraft:${rootProject.extra["minecraft_version"]}")
    mappings(ploceus.mcpMappings("stable", "1.12", "39"))

    modImplementation("com.terraformersmc:modmenu:0.3.1+mc1.12.2")
    ploceus.dependOsl("${rootProject.extra["osl_version"]}")
}
