import org.jreleaser.model.Active

plugins {
    id("java-library")
    id("maven-publish")
    id("signing")
    id("me.champeau.jmh") version "0.7.2"
    id("org.jreleaser") version "1.21.0"
}

group = "io.github.pillowawa"
version = "1.0.1"
base.archivesBaseName = "concurrent"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(11))
    }
    withJavadocJar()
    withSourcesJar()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(platform("org.apache.logging.log4j:log4j-bom:2.26.1"))
    testImplementation("org.apache.logging.log4j:log4j-api")
    testImplementation("org.apache.logging.log4j:log4j-slf4j2-impl")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<Javadoc> {
    isFailOnError = false
    (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:none", "-quiet")
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            pom {
                name.set("ConcurrentFramework")
                description.set("A Package that provides new features which don't exist in native Java, by pillow_awa")
                url.set("https://github.com/pillowawa/Concurrent-Framework")
                licenses {
                    license {
                        name.set("The MIT License")
                        url.set("https://mit-license.org")
                    }
                }
                developers {
                    developer {
                        id.set("pillowawa")
                        name.set("pillow_awa")
                        email.set("2491436635@qq.com")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/pillowawa/Concurrent-Framework.git")
                    developerConnection.set("scm:git:ssh://github.com/pillowawa/Concurrent-Framework.git")
                    url.set("https://github.com/pillowawa/Concurrent-Framework")
                }
            }
        }
    }
    repositories {
        maven {
            name = "staging"
            url = uri(layout.buildDirectory.dir("staging-deploy"))
        }
    }
}

signing {
    useGpgCmd()
    sign(publishing.publications["mavenJava"])
}

jmh {
    jmhVersion = "1.37"
}

jreleaser {
    gitRootSearch.set(true)
    project {
        description.set("A package that contains concurrency-related features, can be seen as the extra supplies of native Java.")
        authors.set(listOf("pillow_awa"))
        license.set("MIT")
        inceptionYear.set("2026")
        links {
            homepage.set("https://github.com/pillowawa/Concurrent-Framework")
            bugTracker.set("https://github.com/pillowawa/Concurrent-Framework/issues")
        }
    }

    release {
        github {
            skipRelease.set(false)
        }
    }

    signing {
        active.set(Active.ALWAYS)
        armored.set(true)
    }

    deploy {
        maven {
            mavenCentral {
                register("portal") {
                    active.set(Active.ALWAYS)
                    url.set("https://central.sonatype.com/api/v1/publisher")
                    stagingRepository("build/staging-deploy")
                    applyMavenCentralRules.set(true)
                }
            }
        }
    }
}
