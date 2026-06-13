plugins {
    kotlin("jvm") version "2.3.21"
    application
}

group = "run.mic.rio"
version = "0.0.1"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.graylog2:syslog4j:0.9.63")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("run.mic.rio.MainKt")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes["Main-Class"] = application.mainClass.get()
    }

    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")

    from({
        configurations.runtimeClasspath.get().map { dependency ->
            if (dependency.isDirectory) {
                dependency
            } else {
                zipTree(dependency)
            }
        }
    })
}

tasks.test {
    useJUnitPlatform()
}
