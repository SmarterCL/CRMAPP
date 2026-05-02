package com.example.crmserver

import org.apache.xmlrpc.client.XmlRpcClient
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl
import java.net.URL

class OdooService(
    private val url: String,
    private val db: String,
    private val user: String,
    private val pass: String
) {
    private var uid: Int = -1

    fun connect(): Boolean {
        return try {
            val config = XmlRpcClientConfigImpl().apply {
                serverURL = URL("$url/xmlrpc/2/common")
            }
            val client = XmlRpcClient().apply {
                setConfig(config)
            }
            val params = listOf(db, user, pass, emptyMap<String, Any>())
            uid = client.execute("authenticate", params) as Int
            uid != -1
        } catch (e: Exception) {
            println("Odoo Connection Error: ${e.message}")
            false
        }
    }

    fun createLead(name: String, email: String?, phone: String?): Int {
        if (uid == -1 && !connect()) return -1
        return try {
            val config = XmlRpcClientConfigImpl().apply {
                serverURL = URL("$url/xmlrpc/2/object")
            }
            val client = XmlRpcClient().apply {
                setConfig(config)
            }
            
            val leadData = mutableMapOf(
                "name" to name,
                "email_from" to (email ?: ""),
                "phone" to (phone ?: "")
            )
            
            val params = listOf(db, uid, pass, "crm.lead", "create", listOf(leadData))
            val result = client.execute("execute_kw", params)
            if (result is Int) result else -1
        } catch (e: Exception) {
            println("Odoo Lead Creation Error: ${e.message}")
            -1
        }
    }
}
