plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization)
    application
}

group = "com.example"
version = "1.0.0"

application {
    mainClass.set("com.example.crmserver.ApplicationKt")
}

// Configuración para ejecución en puerto 8081 por defecto
val ktor_version = "3.0.0"

dependencies {
    implementation("io.ktor:ktor-server-core-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-netty-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-html-builder-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktor_version")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktor_version")
    implementation("ch.qos.logback:logback-classic:1.5.6")
    
    // Supabase
    implementation("io.github.jan-tennert.supabase:storage-kt:3.0.1")
    implementation("io.github.jan-tennert.supabase:postgrest-kt:3.0.1")
    implementation("io.ktor:ktor-client-cio-jvm:3.0.0")
    
    // Odoo Connector
    implementation("org.apache.xmlrpc:xmlrpc-client:3.1.3")
}
