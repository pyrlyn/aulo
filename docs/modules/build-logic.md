---
title: build-logic
tags:
  - aulo
  - module
---

# build-logic

The included Gradle build with the convention plugins every module applies. It is build
code, not a module of the product.

## Entry points

- [aulo.kmp.gradle.kts](../../build-logic/src/main/kotlin/aulo.kmp.gradle.kts): the targets
  (`macosArm64`, `linuxX64`, `linuxArm64`, `mingwX64`), warnings as errors and ktlint.
- [aulo.conan.gradle.kts](../../build-logic/src/main/kotlin/aulo.conan.gradle.kts) and
  `Conan.kt`: install C libraries with Conan and bind them with cinterop.
- [aulo.graph.gradle.kts](../../build-logic/src/main/kotlin/aulo.graph.gradle.kts),
  `ModuleGraph.kt`, `ModuleGraphTasks.kt`: the module roles and `checkModuleGraph`.
- `GrpcTables.kt`: the Wire schema handler that writes `grpcHandlers()` and the reflection
  descriptors for [[aulo-server]].
- `EmbedFilesTask.kt`: embeds files (the default config, SQL migrations) in generated
  Kotlin source. `KonanToolchain.kt`: reads the compiler and sysroot Kotlin/Native uses
  for a target, so Conan builds C libraries with the same ones.

## Notes

The module role rules are described in [[Architecture#Module roles]]; the Conan workflow is
in [[Build#C libraries]].
