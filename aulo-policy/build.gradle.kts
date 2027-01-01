import aulo.buildlogic.ModuleRole

// The safety pipeline of spec §7: what decides whether a tool call runs, asks a person or is refused. Pure code: no
// storage, no sandbox and no model, so every rule is a table test.
plugins {
    id("aulo.kmp")
}

aulo {
    role = ModuleRole.LIBRARY
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":aulo-types"))
        }
    }
}
