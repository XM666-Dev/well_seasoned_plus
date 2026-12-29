plugins {
    id("net.neoforged.moddev.legacyforge")
    id("neoforge-mutex")
    id("me.modmuss50.mod-publish-plugin")
    id("maven-publish")
}

val mcVersionValue = stonecutter.current.version
val forgeVersionValue = property("deps.forge_version") as String
val targetJavaVersion = 17
val requiredJava = JavaVersion.VERSION_17
val modId = property("mod.id") as String

version = "${property("mod.version")}+$mcVersionValue-forge"
group = property("mod.group") as String
base.archivesName = property("mod.id") as String

repositories {
    maven("https://maven.syrupstudios.net/releases/")
}

legacyForge {
    setVersion("$mcVersionValue-$forgeVersionValue")
    runs {
        create("client") {
            client()
            gameDirectory = rootProject.file("run")
        }
        create("server") {
            server()
            gameDirectory = rootProject.file("run")
            programArgument("--nogui")
        }
    }
    mods.create(modId) { sourceSet(sourceSets.main.get()) }
}

sourceSets.main {
    java.exclude("net/syrupstudios/wellseasoned/loaders/fabric/**")
}

dependencies {
    implementation("net.syrupstudios:syrup_library:${property("deps.syrup_library")}")
    annotationProcessor("org.spongepowered:mixin:${property("deps.mixin_processor")}:processor")
}

mixin {
    add(sourceSets.main.get(), "$modId.refmap.json")
    config("$modId.mixins.json")
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(targetJavaVersion)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJavaVersion)
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod.version"),
        "mc" to project.property("mod.forge_mc_range"),
        "packFormat" to project.property("deps.resource_pack_format"),
        "forge" to forgeVersionValue,
        "modName" to project.property("mod.name"),
        "modId" to project.property("mod.id"),
        "modDescription" to project.property("mod.description"),
        "authors" to project.property("mod.authors"),
        "contributors" to project.property("mod.contributors"),
        "license" to project.property("mod.license"),
        "homepage" to project.property("mod.homepage"),
        "issues" to project.property("mod.issues"),
        "sources" to project.property("mod.sources"),
        "syrupLibrary" to project.property("deps.syrup_library").toString().substringBefore('+')
    )
    inputs.properties(props)
    filesMatching("META-INF/mods.toml") { expand(props) }
    filesMatching("pack.mcmeta") { expand(props) }
    val mixinJava = "JAVA_$targetJavaVersion"
    val mixinRefmap = "\"refmap\": \"$modId.refmap.json\""
    inputs.property("targetJavaVersion", targetJavaVersion)
    filesMatching("*.mixins.json") {
        filter { line: String -> line.replace("\"\${refmap}\": \"\"", mixinRefmap) }
        expand("java" to mixinJava)
    }
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")
}

tasks.jar {
    manifest.attributes["MixinConfigs"] = "$modId.mixins.json"
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    from(
        tasks.named<Jar>("reobfJar").flatMap { it.archiveFile },
        tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
}

extra["platformArtifact"] = tasks.named<Jar>("reobfJar").flatMap { it.archiveFile }
apply(from = rootProject.file("gradle/platform-publishing.gradle"))
apply(from = rootProject.file("gradle/maven-publishing.gradle.kts"))
