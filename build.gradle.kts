// The type-safe `libs` accessor only resolves on the root project, so capture it here.
val catalog = libs

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "checkstyle")
    group = "io.github.noahhhx.toolleprechaun"

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = 11
    }

    extensions.configure<CheckstyleExtension> {
        toolVersion = catalog.versions.checkstyle.get()
        maxWarnings = 0
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        // Plugins keep their RuneLite launcher in src/test, which holds no tests.
        failOnNoDiscoveredTests = false
    }

    dependencies {
        "compileOnly"(catalog.runelite.client)
        "compileOnly"(catalog.lombok)
        "annotationProcessor"(catalog.lombok)

        "testImplementation"(catalog.runelite.client)
        "testImplementation"(catalog.runelite.jshell)
        "testImplementation"(platform(catalog.junit.bom))
        "testImplementation"(catalog.junit.jupiter)
        "testImplementation"(catalog.mockito)
        "testRuntimeOnly"(catalog.junit.launcher)
    }

    // RuneLite gives each sideloaded JAR its own class loader, so a plugin JAR
    // must carry the shared code it uses.
    if (name != "common") {
        tasks.named<Jar>("jar") {
            val runtimeClasspath = configurations.named("runtimeClasspath")
            dependsOn(runtimeClasspath)
            from(runtimeClasspath.map { files -> files.map { zipTree(it) } })
            duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        }
    }
}
