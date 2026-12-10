val annotations = "26.1.0"
val gson = "2.13.2"

dependencies {
    compileOnly("org.jetbrains:annotations:${annotations}")

    implementation("com.google.code.gson:gson:${gson}")
    implementation(project(":utils"))
}