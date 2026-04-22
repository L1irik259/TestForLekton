plugins {
    application
    id("org.springframework.boot") version "3.2.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.guava)
    implementation(libs.springBoot)
    implementation(libs.slf4j)
    implementation(libs.tarantool)

    // Testing dependencies
    testImplementation(libs.springBootStarterTest)
    testImplementation(libs.mockitoCore)
    testImplementation(libs.mockitoJunitJupiter)
    testImplementation(libs.junit4)
}

testing {
    suites {
        val test by getting(JvmTestSuite::class) {
            useJUnit("4.13.2")
        }
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

application {
    mainClass = "org.example.MainApplication"
    applicationDefaultJvmArgs = listOf(
        "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED"
    )
}

tasks.named<Test>("test") {
    useJUnit()
}

tasks.withType<JavaExec>().configureEach {
    jvmArgs("--add-exports=java.base/sun.nio.ch=ALL-UNNAMED")
    standardInput = System.`in`
}