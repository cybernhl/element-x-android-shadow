/*
 * Copyright (c) 2026 cybernhl.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package cybernhl.matrix.shadow.api

/**
 * Session handed back by Sit's own server after it logged in to the Matrix
 * server with the user's credentials. The app stores this session and uses it
 * directly; Sit's server can block/delete the token to invalidate the app.
 *
 * Field shape mirrors what Element X needs to build a stored session.
 * TODO(Sit): confirm the exact server response format.
 */
data class ServerTokenSession(
    val userId: String,
    val deviceId: String,
    val accessToken: String,
    val refreshToken: String?,
    val homeserverUrl: String,
)

/**
 * Where and how to ask Sit's server for a session. Injected by the caller;
 * no address is hardcoded in shadow.
 */
data class ServerTokenConfig(
    /** Full endpoint URL on Sit's server that exchanges credentials for a session. */
    val endpointUrl: String,
)

/**
 * The function Sit added in the Classic era, as an interface: go to Sit's
 * server first, get the token/session it prepared, then log in with it.
 */
interface ServerTokenProvider {
    suspend fun fetchSession(username: String, password: String): Result<ServerTokenSession>
}
