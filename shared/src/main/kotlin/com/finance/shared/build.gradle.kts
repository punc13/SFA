plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}

group = "com.finance"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
}