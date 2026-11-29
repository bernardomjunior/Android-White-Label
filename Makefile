# Common project commands. Run `make <target>` from the project root.
#
#   make run desktop   Run the Desktop app (Windows / Linux)
#   make run android   Install and launch the Android app on a connected device or emulator
#   make test          Run all unit tests (JVM and Android host)

# Gradle wrapper that matches the OS.
ifeq ($(OS),Windows_NT)
GRADLE := gradlew.bat
else
GRADLE := ./gradlew
endif

# Android launch settings. Override on the command line if they change, for example:
#   make run android APP_ID=com.example.app
ADB ?= adb
APP_ID ?= com.bernardo.whitelabel
MAIN_ACTIVITY ?= .MainActivity

# `make run desktop` is parsed by make as two goals: `run` and `desktop`.
# The platform word is read from the goals and `desktop` / `android` do nothing on their own.
PLATFORM := $(firstword $(filter desktop android,$(MAKECMDGOALS)))

.PHONY: run desktop android test

run:
ifeq ($(PLATFORM),desktop)
	$(GRADLE) :desktopApp:run
else ifeq ($(PLATFORM),android)
	$(GRADLE) :app:installDebug
	$(ADB) shell am start -n $(APP_ID)/$(MAIN_ACTIVITY)
else
	@echo "Usage: make run desktop | make run android"
	@exit 1
endif

desktop android:
	@$(if $(filter run,$(MAKECMDGOALS)),:,echo "Usage: make run $@"; exit 1)

test:
	$(GRADLE) jvmTest testAndroidHostTest :build-logic:test
