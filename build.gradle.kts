plugins {
    `java-library`
    `maven-publish`
}

group = "cash.asher"
version = "0.1.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenCentral()
}

dependencies {
    // Sole runtime dependency: JSON (de)serialization. Instant/date handling and
    // snake_case<->camelCase mapping are implemented via custom (de)serializers in
    // AsherJson rather than pulling in jackson-datatype-jsr310, to keep the SDK's
    // dependency footprint to exactly this one artifact (jackson-core and
    // jackson-annotations come along transitively as part of jackson-databind itself).
    api("com.fasterxml.jackson.core:jackson-databind:2.17.2")

    testImplementation(platform("org.junit:junit-bom:5.10.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-serial"))
}

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        addStringOption("Xdoclint:none", "-quiet")
        encoding = "UTF-8"
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = "cash.asher"
            artifactId = "asher-java"
            version = project.version.toString()
            from(components["java"])

            pom {
                name.set("Asher Java SDK")
                description.set("Official Java/Kotlin SDK for the Asher crypto-to-fiat payments API")
                url.set("https://github.com/asher-cash/asher-java")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
            }
        }
    }
}
