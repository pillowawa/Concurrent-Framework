plugins {
    id("java-library")
    id("maven-publish")
    id("signing")
    id("me.champeau.jmh") version "0.7.2"
}

group = "io.github.pillowawa.concurrent"
version = "1.0.0"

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
            name = "CentralPortal"
            url = uri("https://central.sonatype.com/api/v1/publisher/")
            credentials {
                username = "pillow_awa"
                password = "pillow_QAQ_1"
            }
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
