// SPDX-FileCopyrightText: 2026 Oleh Yurkov
// SPDX-License-Identifier: Apache-2.0

package dev.pushport.sdk

import org.json.JSONObject

/**
 * Public application content selected by the project owner.
 * @property id Stable identifier, including `default` for the built-in profile.
 * @property name Display name chosen in the project console.
 * @property parameters Optional public string values keyed by case-sensitive project-defined names.
 * @property value Public routing value interpreted by the host application.
 */
public data class AppProfile(
    public val id: String = "default",
    public val name: String = "Основной",
    public val value: String = "",
    public val parameters: Map<String, String> = emptyMap(),
) {
    // Keep the 0.1.x constructor and copy signatures for already compiled clients.
    public constructor(id: String = "default", name: String = "Основной", value: String = "") :
        this(id, name, value, emptyMap())

    /** Copies the profile while retaining its configured parameters. */
    public fun copy(
        id: String = this.id,
        name: String = this.name,
        value: String = this.value,
    ): AppProfile = AppProfile(id, name, value, parameters)
}

internal fun JSONObject?.readAppProfile(): AppProfile {
    if (this == null || optString("id").isBlank() || optString("name").isBlank()) return AppProfile()
    val fields = optJSONObject("parameters")
    val parameters =
        buildMap {
            if (fields == null) return@buildMap
            for (key in fields.keys()) {
                (fields.opt(key) as? String)?.let { put(key, it) }
            }
        }
    return AppProfile(getString("id"), getString("name"), optString("value"), parameters)
}

internal fun AppProfile.toJson(): JSONObject =
    JSONObject()
        .put("id", id)
        .put("name", name)
        .put("value", value)
        .put("parameters", JSONObject(parameters))
