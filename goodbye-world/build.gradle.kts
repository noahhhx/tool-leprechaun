dependencies {
    implementation(project(":common"))
}

tasks.register<JavaExec>("run") {
    group = "application"
    description = "Starts RuneLite with this plugin loaded."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass = "io.github.noahhhx.toolleprechaun.goodbyeworld.GoodbyeWorldPluginTest"
    jvmArgs("-ea")
    args("--developer-mode")
}
