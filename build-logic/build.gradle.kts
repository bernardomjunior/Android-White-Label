plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("mockResources") {
            id = "whitelabel.mock-resources"
            implementationClass = "com.bernardo.whitelabel.buildlogic.mock.MockResourcesPlugin"
        }
    }
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
