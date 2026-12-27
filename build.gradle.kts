plugins {
    java
    alias(libs.plugins.shadow)
    alias(libs.plugins.run.paper)
}

group = "com.balugaq.slimefunaccelerator"
version = providers.gradleProperty("version").get()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    compileOnly(libs.spigot.api)
    compileOnly(libs.slimefun4)
    compileOnly(libs.guizhan.lib.plugin)

    implementation(libs.bstats.bukkit)
    implementation(libs.jetbrains.annotations)
    implementation(libs.byte.buddy)
    implementation(libs.byte.buddy.agent)

    compileOnly(libs.findbugs.annotations) {
        exclude("net.jcip", "jcip-annotations")
        exclude("com.google.code.findbugs", "jsr305")
    }
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
}

tasks.withType<JavaExec>().configureEach {
    systemProperty("file.encoding", "UTF-8")
    systemProperty("sun.stdout.encoding", "UTF-8")
    systemProperty("sun.stderr.encoding", "UTF-8")
}

tasks {
    compileJava {
        options.release = 21
    }

    processResources {
        filesMatching("plugin.yml") {
            expand("version" to project.version.toString())
        }
    }

    shadowJar {
        archiveBaseName.set("SlimefunAccelerator")
        archiveVersion.set(project.version.toString())
        archiveClassifier.set("")

        minimize()

        relocate("net.wesjd.anvilgui", "com.balugaq.jeg.libraries.anvilgui")

        exclude("META-INF/*")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }

    runServer {
        dependsOn(shadowJar)
        runDirectory.set(file(providers.gradleProperty("server.run.dir").orElse("run")))

        doFirst {
            val runDir = runDirectory.get().asFile
            runDir.resolve("eula.txt").writeText("eula=true")
            val plugins = runDir.resolve("plugins")
            plugins.mkdirs()
            copy {
                from(projectDir.resolve("build/libs")) {
                    include("${name}-${version}.jar")
                }
                into(plugins)
            }
        }

        minecraftVersion("1.20.1")
    }
}

defaultTasks("clean", "build")
