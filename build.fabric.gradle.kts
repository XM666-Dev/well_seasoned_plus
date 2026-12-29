plugins {
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin")
    id("maven-publish")
}

val minecraftVersion = stonecutter.current.version
val requiredJava = when {
    stonecutter.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    stonecutter.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    stonecutter.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    stonecutter.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

version = "${property("mod.version")}+$minecraftVersion-fabric"
group = property("mod.group") as String
base.archivesName = property("mod.id") as String

repositories {
    maven("https://maven.syrupstudios.net/releases/")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    modImplementation("net.syrupstudios:syrup_library:${property("deps.syrup_library")}")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")
    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }
    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

java {
    withSourcesJar()
    withJavadocJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

val fabricResourceProperties = mapOf(
    "version" to project.property("mod.version"),
    "mc" to project.property("mod.fabric_mc_range"),
    "packFormat" to project.property("deps.resource_pack_format"),
    "modName" to project.property("mod.name"),
    "modId" to project.property("mod.id"),
    "modDescription" to project.property("mod.description"),
    "authors" to project.property("mod.authors"),
    "homepage" to project.property("mod.homepage"),
    "issues" to project.property("mod.issues"),
    "sources" to project.property("mod.sources"),
    "license" to project.property("mod.license"),
    "fl" to project.property("deps.fabric_loader"),
    "fapi" to project.property("deps.fabric_api"),
    "syrupLibrary" to project.property("deps.syrup_library").toString().substringBefore('+')
)
tasks.processResources {
    val resourceProperties = fabricResourceProperties
    val mixinJava = "JAVA_${requiredJava.majorVersion}"
    inputs.property("targetJavaVersion", requiredJava.majorVersion)
    inputs.properties(resourceProperties)
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml")
    filesMatching("fabric.mod.json") { expand(resourceProperties) }
    filesMatching("pack.mcmeta") { expand(resourceProperties) }

    filesMatching("*.mixins.json") {
        filter { line: String -> line.takeUnless { it.trim() == "\"\${refmap}\": \"\"," } }
        expand("java" to mixinJava)
    }
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    inputs.property("version", project.property("mod.version"))
    from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(requiredJava.majorVersion.toInt())
}

extra["platformArtifact"] = loomx.modJar.flatMap { it.archiveFile }
apply(from = rootProject.file("gradle/platform-publishing.gradle"))
apply(from = rootProject.file("gradle/maven-publishing.gradle.kts"))
