
plugins {
    id("org.jetbrains.kotlin.jvm")
    `maven-publish`
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnit()
}

publishing {
    publications {
        create<MavenPublication>("release") {
            artifactId = "persiandate-core"
            from(components["java"])

            pom {
                name.set("PersianDateNaji Core")
                description.set("Persian calendar and date utilities for Kotlin")
                url.set("https://github.com/AlirezaNajiDev/PersianDateNaji")
            }
        }
    }
}
