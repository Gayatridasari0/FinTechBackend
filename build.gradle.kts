plugins {
    id("java")
    id("application")
}

group = "com.bank"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
}

val vertxVersion = "4.5.13"

dependencies {
    implementation("io.vertx:vertx-core:$vertxVersion")
    implementation("io.vertx:vertx-web:$vertxVersion")
    implementation("io.vertx:vertx-web-validation:$vertxVersion")
    implementation("io.vertx:vertx-auth-jwt:$vertxVersion")
    implementation("io.vertx:vertx-auth-oauth2:$vertxVersion")
    implementation("io.vertx:vertx-sql-client:$vertxVersion")
    implementation("io.vertx:vertx-pg-client:$vertxVersion")
    implementation("io.vertx:vertx-kafka-client:$vertxVersion")
    implementation("io.vertx:vertx-hazelcast:$vertxVersion")
    implementation("io.vertx:vertx-circuit-breaker:4.5.10")

    // SCRAM support
    implementation("com.ongres.scram:client:2.1")
    implementation("com.ongres.scram:common:2.1")

    // Service proxy runtime
    implementation("io.vertx:vertx-service-proxy:$vertxVersion")
    annotationProcessor("io.vertx:vertx-service-proxy:$vertxVersion")

    // Codegen
    compileOnly("io.vertx:vertx-codegen:$vertxVersion")
    annotationProcessor("io.vertx:vertx-codegen:$vertxVersion:processor")

    testImplementation("io.vertx:vertx-junit5:$vertxVersion")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.testcontainers:postgresql:1.19.7")
    testImplementation("org.testcontainers:junit-jupiter:1.19.7")
    testImplementation("org.mockito:mockito-core:5.10.0")
}

application {
    mainClass.set("com.bank.app.MainLauncher")
}

tasks.test {
    useJUnitPlatform()
}

val generatedDir = file("$projectDir/src/main/generated")
generatedDir.mkdirs()

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-Avertx.codegen.output=$generatedDir")
}

sourceSets {
    named("main") {
        java {
            srcDir(generatedDir)
        }
    }
}
