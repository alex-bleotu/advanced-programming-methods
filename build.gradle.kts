plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.7")
}

javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml")
}

java {
    modularity.inferModulePath.set(true)
}

application {
    mainModule.set("socialnetwork")
    mainClass.set("gui.StartApplication")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
