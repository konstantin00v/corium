plugins {
    kotlin("jvm") version "2.2.0" apply false
    kotlin("plugin.serialization") version "2.2.0" apply false
}

allprojects {
    group = "dev.corium"
    version = "0.1.0"

    repositories {
        mavenCentral()
    }
}