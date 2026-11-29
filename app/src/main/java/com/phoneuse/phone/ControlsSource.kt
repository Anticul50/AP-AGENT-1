package com.phoneuse.phone

import android.view.KeyEvent

/** A volume the user can set: [id] is the tool argument, [label] its name in replies. */
enum class VolumeStream(val id: String, val label: String) {
    MEDIA("media", "미디어"),
    RING("ring", "벨소리"),
    ALARM("alarm", "알람"),
    CALL("call", "통화"),
    ;

    companion object {
        fun of(id: String): VolumeStream? = entries.firstOrNull { it.id == id }
    }
}

enum class RingerMode(val id: String, val label: String) {
    SOUND("sound", "소리"),
    VIBRATE("vibrate", "진동"),
    SILENT("silent", "무음"),
    ;

    companion object {
        fun of(id: String): RingerMode? = entries.firstOrNull { it.id == id }
    }
}

/** A media button: [keyCode] is its KeyEvent code, [phrase] what the reply says was asked for. */
enum class MediaAction(val id: String, val keyCode: Int, val phrase: String) {
    PLAY("play", KeyEvent.KEYCODE_MEDIA_PLAY, "재생을"),
    PAUSE("pause", KeyEvent.KEYCODE_MEDIA_PAUSE, "일시정지를"),
    TOGGLE("toggle", KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, "재생/일시정지 전환을"),
    NEXT("next", KeyEvent.KEYCODE_MEDIA_NEXT, "다음 곡을"),
    PREVIOUS("previous", KeyEvent.KEYCODE_MEDIA_PREVIOUS, "이전 곡을"),
    STOP("stop", KeyEvent.KEYCODE_MEDIA_STOP, "정지를"),
    ;

    companion object {
        fun of(id: String): MediaAction? = entries.firstOrNull { it.id == id }
    }
}

/** What became of a torch change. */
enum class TorchResult { DONE, NO_FLASH, IN_USE, FAILED }

data class BatteryLevel(val percent: Int, val charging: Boolean)

/**
 * The phone's quick controls and state, through public APIs that need no runtime permission; Android's is
 * [AndroidControlsSource]. A status read may throw or answer null: the tool then leaves that field out.
 */
interface ControlsSource {
    /** Turns the back camera's flash on or off. */
    fun torch(on: Boolean): TorchResult

    /** True when the device has one fixed volume (a TV, some tablets): nothing below can change. */
    fun volumeFixed(): Boolean

    fun maxVolume(stream: VolumeStream): Int

    fun volume(stream: VolumeStream): Int

    /** Throws [SecurityException] when the change would switch Do Not Disturb (the app has no policy access). */
    fun setVolume(stream: VolumeStream, level: Int)

    fun ringer(): RingerMode?

    /** Throws [SecurityException] like [setVolume]. */
    fun setRinger(mode: RingerMode)

    /** Presses and releases a media button; whichever player holds the media session gets it. */
    fun mediaKey(keyCode: Int)

    fun musicActive(): Boolean

    fun battery(): BatteryLevel?

    fun doNotDisturb(): Boolean?

    fun airplaneMode(): Boolean

    /** "wifi", "cellular", "other" (connected some other way) or "none". */
    fun network(): String

    fun freeStorageBytes(): Long
}

