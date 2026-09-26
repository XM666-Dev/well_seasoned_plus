import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

// SPDX-License-Identifier: MIT
// Copyright (c) 2020 MidnightDust
// See buildSrc/LICENSE.
// This prevents NeoForge from recompiling Minecraft on multiple versions at once.
interface NeoForgeMutex : BuildService<BuildServiceParameters.None>

val mutex = gradle.sharedServices.registerIfAbsent("createMinecraftArtifactsMutex", NeoForgeMutex::class.java) {
    maxParallelUsages.set(1)
}

tasks.named { it == "createMinecraftArtifacts" }.configureEach {
    usesService(mutex)
}
