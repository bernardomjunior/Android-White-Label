plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("mockResources") {
            id = "whitelabel.mock-resources"
            implementationClass = "com.bernardo.whitelabel.buildlogic.mock.MockResourcesPlugin"
        }
        register("mockGuard") {
            id = "whitelabel.mock-guard"
            implementationClass = "com.bernardo.whitelabel.buildlogic.guard.MockGuardPlugin"
        }
    }
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
