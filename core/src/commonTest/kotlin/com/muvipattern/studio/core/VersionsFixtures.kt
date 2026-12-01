package com.muvipattern.studio.core

import com.muvipattern.studio.core.json.JsonArray
import com.muvipattern.studio.core.json.JsonBool
import com.muvipattern.studio.core.json.JsonNumber
import com.muvipattern.studio.core.json.JsonObject
import com.muvipattern.studio.core.json.JsonString
import com.muvipattern.studio.core.json.JsonValue
import com.muvipattern.studio.core.versions.Channel
import com.muvipattern.studio.core.versions.Platform
import com.muvipattern.studio.core.versions.Releases

// fixtures/engine/versions: see SCHEMA.md there.

private fun JsonObject.string(key: String): String? = (members[key] as? JsonString)?.value

internal fun versionsHandler(input: JsonObject): JsonValue {
    return when (val op = input.string("op")) {
        "compare" -> jnum(Releases.compare(input.string("a")!!, input.string("b")!!))
        "pick" -> {
            val versions = (input.members.getValue("versions") as JsonArray).items.map { (it as JsonString).value }
            jstr(Releases.pick(versions, Channel.of(input.string("channel")), input.string("current")!!))
        }
        "whatsNewDue" -> JsonBool(Releases.whatsNewDue(input.string("seen"), input.string("current")!!))
        "valid" -> JsonBool(Releases.isValid(input.string("value")!!))
        "highlights" -> {
            val limit = (input.members["limit"] as? JsonNumber)?.value?.toInt() ?: 3
            arr(Releases.highlights(input.string("notes"), Platform.of(input.string("platform")), limit).map { jstr(it) })
        }
        else -> error("unknown versions op $op")
    }
}
