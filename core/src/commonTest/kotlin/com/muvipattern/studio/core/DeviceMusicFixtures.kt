package com.muvipattern.studio.core

import com.muvipattern.studio.core.devicemusic.DeviceAudioRow
import com.muvipattern.studio.core.devicemusic.DeviceMusic
import com.muvipattern.studio.core.json.JsonArray
import com.muvipattern.studio.core.json.JsonBool
import com.muvipattern.studio.core.json.JsonNumber
import com.muvipattern.studio.core.json.JsonObject
import com.muvipattern.studio.core.json.JsonString
import com.muvipattern.studio.core.json.JsonValue

// fixtures/engine/devicemusic: see SCHEMA.md there.

internal fun deviceMusicHandler(input: JsonObject): JsonValue {
    if ("volume" in input.members) return obj("id" to jstr(DeviceMusic.idOf((input.members.getValue("volume") as JsonString).value, (input.members.getValue("key") as JsonString).value)))
    val row = input.members.getValue("row") as JsonObject
    fun flag(name: String) = (row.members[name] as? JsonBool)?.value ?: false
    val leftOut = (input.members["leftOut"] as? JsonArray)?.items?.map { (it as JsonString).value } ?: emptyList()
    val r = DeviceAudioRow(
        (row.members.getValue("relativePath") as JsonString).value,
        (row.members.getValue("displayName") as JsonString).value,
        (row.members.getValue("durationMs") as JsonNumber).value.toLong(),
        (row.members.getValue("mime") as JsonString).value,
        flag("isMusic"), flag("isRingtone"), flag("isNotification"), flag("isAlarm"), flag("isRecording"), flag("isPodcast"), flag("isAudiobook"),
    )
    return obj("include" to JsonBool(DeviceMusic.include(r, leftOut)))
}
