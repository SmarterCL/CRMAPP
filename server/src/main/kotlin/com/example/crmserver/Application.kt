package com.example.crmserver

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.json as serverJson
import io.ktor.server.html.*
import kotlinx.html.*
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.server.request.*
import io.ktor.server.http.content.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation as ClientContentNegotiation
import io.ktor.serialization.kotlinx.json.json as clientJson
import kotlinx.coroutines.launch
import java.io.File
import kotlin.time.Duration.Companion.minutes

// Configuración centralizada de Supabase
val SUPABASE_URL = System.getenv("SUPABASE_URL") ?: "https://rjfcmmzjlguiititkmyh.supabase.co"
val SUPABASE_KEY = System.getenv("SUPABASE_KEY") ?: "TU_SERVICE_ROLE_KEY"

val supabase = createSupabaseClient(
    supabaseUrl = SUPABASE_URL,
    supabaseKey = SUPABASE_KEY
) {
    install(Storage)
    install(Postgrest)
}

// Odoo Service
val odooService = OdooService(
    url = System.getenv("ODOO_URL") ?: "https://tu-instancia.odoo.com",
    db = System.getenv("ODOO_DB") ?: "database",
    user = System.getenv("ODOO_USER") ?: "admin",
    pass = System.getenv("ODOO_PASS") ?: "password"
)

// Configuración Chatwoot
val CHATWOOT_WEBHOOK_URL = "https://api.chatwoot.smarterbot.cl/api/v1/accounts/3/callback/whatsapp"
val httpClient = HttpClient(CIO) {
    install(ClientContentNegotiation) {
        clientJson()
    }
}

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8081
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        serverJson()
    }
    routing {
        
        /**
         * WEB APP: Dashboard de Estado y Descarga de APK
         */
        get("/") {
            call.respondHtml {
                head {
                    title { +"SmarterOS CRM Gateway" }
                    style {
                        +"body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7f6; margin: 0; display: flex; align-items: center; justify-content: center; height: 100vh; }"
                        +".container { background: white; padding: 40px; border-radius: 24px; box-shadow: 0 10px 25px rgba(0,0,0,0.05); text-align: center; max-width: 400px; width: 90%; }"
                        +"h1 { color: #6750A4; font-size: 28px; margin-bottom: 10px; }"
                        +".status { display: inline-block; padding: 5px 15px; border-radius: 20px; background: #e8f5e9; color: #2e7d32; font-size: 14px; font-weight: bold; margin-bottom: 30px; }"
                        +".btn { display: block; background: #6750A4; color: white; text-decoration: none; padding: 15px; border-radius: 12px; font-weight: bold; margin-top: 20px; transition: opacity 0.2s; }"
                        +".btn:hover { opacity: 0.9; }"
                        +".footer { margin-top: 40px; color: #888; font-size: 12px; }"
                    }
                }
                body {
                    div("container") {
                        h1 { +"SmarterOS CRM" }
                        div("status") { +"● SISTEMA ONLINE" }
                        
                        p { +"Bienvenido al motor central de SmarterOS. Tu aplicación móvil está lista para ser activada." }
                        
                        a(href = "/api/apk/download", classes = "btn") {
                            +"Descargar App Android 🚀"
                        }
                        
                        div("footer") {
                            +"Powered by Kotlin Ktor & Supabase"
                            br()
                            +"v1.0.0 - SaaS Edition"
                        }
                    }
                }
            }
        }

        /**
         * Health Check
         */
        get("/api/health") {
            call.respond(mapOf("status" to "up", "service" to "smarteros-engine", "version" to "1.0.0"))
        }

        /**
         * BYA Entry Point: Asíncrono
         */
        post("/api/webhooks/whatsapp") {
            val body = call.receive<Map<String, String>>()
            val phone = body["phone"] ?: return@post call.respond(HttpStatusCode.BadRequest, "Phone missing")
            val sku = body["sku"] ?: "2616"
            val code = (100000..999999).random().toString()
            
            try {
                supabase.postgrest["activations"].upsert(ActivationRecord(phone, code, sku))

                launch {
                    try {
                        odooService.createLead("SmarterOS Lead: $phone", null, phone)
                        httpClient.post(CHATWOOT_WEBHOOK_URL) {
                            contentType(ContentType.Application.Json)
                            setBody(mapOf(
                                "event" to "message_created",
                                "content" to "Nueva compra SKU: $sku. Cliente: $phone. OTP: $code",
                                "sender" to mapOf("phone_number" to phone)
                            ))
                        }
                    } catch (e: Exception) { println("Orchestration Error: ${e.message}") }
                }

                call.respond(mapOf("ok" to true, "otp" to code, "apk_url" to "/api/apk/download"))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
            }
        }

        /**
         * Artifact Delivery
         */
        get("/api/apk/download") {
            val file = File("app/build/outputs/apk/debug/app-debug.apk")
            if (file.exists()) {
                call.response.header(HttpHeaders.ContentDisposition, 
                    ContentDisposition.Attachment.withParameter(ContentDisposition.Parameters.FileName, "SmarterOS-CRM.apk").toString())
                call.respondFile(file)
            } else {
                call.respond(HttpStatusCode.NotFound, "Artifact not found")
            }
        }
    }
}
