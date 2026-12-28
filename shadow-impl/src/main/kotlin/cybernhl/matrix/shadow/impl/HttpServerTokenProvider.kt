/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.impl

import cybernhl.matrix.shadow.api.ServerTokenConfig
import cybernhl.matrix.shadow.api.ServerTokenProvider
import cybernhl.matrix.shadow.api.ServerTokenSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * POSTs the credentials to Sit's server and parses the session it returns.
 *
 * Assumed wire format (TODO(Sit): confirm):
 *   request:  {"username": "...", "password": "..."}
 *   response: {"userId": "...", "deviceId": "...", "accessToken": "...",
 *              "refreshToken": "..."|null, "homeserverUrl": "..."}
 *
 * Uses HttpURLConnection so the same code runs on Android and JVM.
 * Never log the password or tokens.
 */
class HttpServerTokenProvider(
    private val config: ServerTokenConfig,
) : ServerTokenProvider {
    override suspend fun fetchSession(username: String, password: String): Result<ServerTokenSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(config.endpointUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 15_000
                    readTimeout = 15_000
                }
                val body = """{"username":${username.jsonString()},"password":${password.jsonString()}}"""
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(body) }
                val code = connection.responseCode
                val text = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                check(code in 200..299) { "Server token request failed: HTTP $code" }
                ServerTokenSession(
                    userId = text.jsonField("userId") ?: error("Missing userId in server response"),
                    deviceId = text.jsonField("deviceId") ?: error("Missing deviceId in server response"),
                    accessToken = text.jsonField("accessToken") ?: error("Missing accessToken in server response"),
                    refreshToken = text.jsonField("refreshToken"),
                    homeserverUrl = text.jsonField("homeserverUrl") ?: error("Missing homeserverUrl in server response"),
                )
            }
        }

    private fun String.jsonString(): String =
        buildString {
            append('"')
            for (c in this@jsonString) {
                when (c) {
                    '"' -> append("\\\"")
                    '\\' -> append("\\\\")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(c)
                }
            }
            append('"')
        }

    // Minimal field extractor for the assumed flat JSON shape; replace with a
    // real JSON parser once Sit confirms the server format.
    private fun String.jsonField(name: String): String? {
        val match = Regex("\"" + Regex.escape(name) + "\"\\s*:\\s*(\"(?:\\\\.|[^\"\\\\])*\"|null)").find(this)
            ?: return null
        val raw = match.groupValues[1]
        if (raw == "null") return null
        return raw.removeSurrounding("\"")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\/", "/")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
    }
}
