package com.bernardo.whitelabel.buildlogic.guard

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

/** Fails release and distribution builds when `USE_MOCK_NETWORK=true`. */
abstract class GuardMockReleaseTask : DefaultTask() {

    @get:Input
    abstract val useMockNetwork: Property<Boolean>

    @TaskAction
    fun check() {
        if (useMockNetwork.get()) {
            throw GradleException(
                "USE_MOCK_NETWORK=true is not allowed for release or distribution builds. " +
                    "Unset the variable, stop the Gradle daemon (./gradlew --stop) and build again.",
            )
        }
    }
}
