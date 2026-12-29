plugins {
    id("net.neoforged.moddev")
    id("neoforge-mutex")
    id("me.modmuss50.mod-publish-plugin")
    id("maven-publish")
}

val minecraftVersion = stonecutter.current.version
val neoForgeVersion = property("deps.neoforge_version") as String
val requiredJava: JavaVersion = when {
    stonecutter.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    stonecutter.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    stonecutter.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    stonecutter.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

version = "${property("mod.version")}+$minecraftVersion-neoforge"
group = property("mod.group") as String
base.archivesName = property("mod.id") as String

dependencies {
    implementation("net.syrupstudios:syrup_library:${property("deps.syrup_library")}")
}

repositories {
    maven("https://maven.syrupstudios.net/releases/")
}

neoForge {
    version = neoForgeVersion
    runs {
        create("client") { client(); gameDirectory = rootProject.file("run") }
        create("server") {
            server()
            gameDirectory = rootProject.file("run")
            programArgument("--nogui")
        }
    }
    mods.create(property("mod.id") as String) { sourceSet(sourceSets.main.get()) }
}

sourceSets.main {
    java.exclude("net/syrupstudios/wellseasoned/loaders/fabric/**")
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(requiredJava.majorVersion.toInt())
}

tasks.processResources {
    val props = mapOf(
        "version" to project.property("mod.version"),
        "mc" to project.property("mod.neoforge_mc_range"),
        "packFormat" to project.property("deps.resource_pack_format"),
        "neoforge" to neoForgeVersion,
        "modName" to project.property("mod.name"),
        "modId" to project.property("mod.id"),
        "modDescription" to project.property("mod.description"),
        "authors" to project.property("mod.authors"),
        "contributors" to project.property("mod.contributors"),
        "license" to project.property("mod.license"),
        "homepage" to project.property("mod.homepage"),
        "issues" to project.property("mod.issues"),
        "sources" to project.property("mod.sources"),
        "syrupLibrary" to project.property("deps.syrup_library").toString().substringBefore('+'),
        "mixinConfig" to "[[mixins]]\nconfig=\"${project.property("mod.id")}.mixins.json\""
    )
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
    filesMatching("pack.mcmeta") { expand(props) }
    val mixinJava = "JAVA_${requiredJava.majorVersion}"
    inputs.property("targetJavaVersion", requiredJava.majorVersion)
    filesMatching("*.mixins.json") {
        filter { line: String -> line.takeUnless { it.trim() == "\"\${refmap}\": \"\"," } }
        expand("java" to mixinJava)
    }
    exclude("fabric.mod.json", "META-INF/mods.toml")
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    from(tasks.named<Jar>("jar").flatMap { it.archiveFile }, tasks.named<Jar>("sourcesJar").flatMap { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
}

extra["platformArtifact"] = tasks.named<Jar>("jar").flatMap { it.archiveFile }
apply(from = rootProject.file("gradle/platform-publishing.gradle"))
apply(from = rootProject.file("gradle/maven-publishing.gradle.kts"))
