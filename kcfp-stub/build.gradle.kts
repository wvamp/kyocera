plugins {
    `java-library`
    `maven-publish`
}

group = "xyz.wvlab"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "kcfp-stub"
        }
    }
}
