package com.kdai.assistant.commands

import android.content.Context
import android.provider.Settings as AndroidSettings
import android.view.KeyEvent
import com.kdai.assistant.ai.AiProvider
import com.kdai.assistant.core.NetworkMonitor
import com.kdai.assistant.core.Settings
import com.kdai.assistant.voice.Lang

/**
 * Understands a sentence, asks for confirmation when needed, runs the action.
 * It never runs shell commands and never sends a message or places a call without a "yes".
 */
class CommandEngine(
    private val ctx: Context,
    private val settings: Settings,
    private val control: AssistantControl,
    private val ai: AiProvider?
) {
    private class Pending(val cmd: Cmd, val rest: String, val lang: String)

    private val actions = Actions(ctx.applicationContext)
    @Volatile private var pending: Pending? = null
    private val history = ArrayList<Pair<Boolean, String>>()
    private val needsArgument = setOf(13, 24, 28, 102)

    val hasPending: Boolean get() = pending != null

    suspend fun handle(raw: String): Reply {
        val text = raw.trim()
        val lang = Lang.detect(text)
        val reply = decide(text, lang)
        history.add(true to text)
        history.add(false to reply.en)
        if (history.size > 16) repeat(2) { history.removeAt(0) }
        return reply
    }

    private suspend fun decide(text: String, lang: String): Reply {
        val p = pending
        if (p != null) {
            pending = null
            when (CommandMatcher.yesNo(text)) {
                true -> return run(p.cmd, p.rest, p.lang)
                false -> return Reply(
                    "Cancelled.",
                    "\u0930\u0926\u094d\u0926 \u0915\u093f\u092f\u093e\u0964",
                    "\u0ab0\u0aa6 \u0a95\u0ab0\u0acd\u0aaf\u0ac1\u0a82.")
                null -> { }
            }
        }
        if (Calc.looksLikeMath(text)) return calc(text)
        val m = CommandMatcher.match(text) ?: return askAi(text, lang)
        val c = m.cmd
        if (c.id in needsArgument && m.rest.isBlank()) {
            return Reply("Tell me the number, name or app first.",
                "\u092a\u0939\u0932\u0947 \u0928\u0902\u092c\u0930, \u0928\u093e\u092e " +
                "\u092f\u093e " +
                    "\u0910\u092a \u092c\u0924\u093e\u0907\u090f\u0964",
                    "\u0aaa\u0ab9\u0ac7\u0ab2\u0abe \u0aa8\u0a82\u0aac\u0ab0, \u0aa8\u0abe\u0aae " +
                    "\u0a85\u0aa5\u0ab5\u0abe \u0a8f\u0aaa \u0a95\u0ab9\u0acb.")
        }
        if (c.confirm && settings.confirmSensitive) {
            pending = Pending(c, m.rest, lang)
            return confirmPrompt(c, m.rest)
        }
        return run(c, m.rest, lang)
    }

    private fun confirmPrompt(c: Cmd, rest: String): Reply = when (c.id) {
        13 -> Reply("Call $rest? Say yes or no.",
            "$rest \u0915\u094b \u0915\u0949\u0932 \u0915\u0930\u0942\u0901? \u0939\u093e\u0901 " +
                "\u092f\u093e \u0928\u093e \u092c\u094b\u0932\u093f\u090f\u0964",
                "$rest \u0aa8\u0ac7 \u0a95\u0acb\u0ab2 \u0a95\u0ab0\u0ac1\u0a82? \u0ab9\u0abe " +
                "\u0a95\u0ac7 \u0aa8\u0abe \u0aac\u0acb\u0ab2\u0acb.", true)
        20 -> Reply("Open the dialer with 112? Say yes or no.",
            "112 \u0915\u0947 \u0938\u093e\u0925 \u0921\u093e\u092f\u0932\u0930 \u0916\u094b\u0932\u0942" +
            "\u0901?" +
                " \u0939\u093e\u0901 \u092f\u093e \u0928\u093e\u0964",
                "112 \u0ab8\u0abe\u0aa5\u0ac7 \u0aa1\u0abe\u0aaf\u0ab2\u0ab0 \u0a96\u0acb\u0ab2\u0ac1\u0a82" +
                    "? " +
                "\u0ab9\u0abe \u0a95\u0ac7 \u0aa8\u0abe.", true)
        22 -> Reply("Prepare a WhatsApp message: $rest. Say yes or no.",
            "\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u090f\u092a \u0938\u0902\u0926\u0947\u0936 " +
                "\u0924\u0948\u092f\u093e\u0930 \u0915\u0930\u0942\u0901: $rest? \u0939\u093e\u0901 " +
                "\u092f\u093e \u0928\u093e\u0964",
                "\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa \u0aae\u0ac7\u0ab8\u0ac7\u0a9c " +
                "\u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a95\u0ab0\u0ac1\u0a82: $rest? \u0ab9\u0abe " +
                "\u0a95\u0ac7 \u0aa8\u0abe.", true)
        24 -> Reply("Prepare an SMS: $rest. Say yes or no.",
            "SMS \u0924\u0948\u092f\u093e\u0930 \u0915\u0930\u0942\u0901: $rest? \u0939\u093e\u0901 " +
                "\u092f\u093e \u0928\u093e\u0964",
                "SMS \u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a95\u0ab0\u0ac1\u0a82: $rest? \u0ab9\u0abe " +
                "\u0a95\u0ac7 \u0aa8\u0abe.", true)
        28 -> Reply("Prepare an email: $rest. Say yes or no.",
            "\u0908\u092e\u0947\u0932 \u0924\u0948\u092f\u093e\u0930 \u0915\u0930\u0942\u0901: " +
                "$rest? \u0939\u093e\u0901 \u092f\u093e \u0928\u093e\u0964",
                "\u0a88\u0aae\u0ac7\u0ab2 \u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a95\u0ab0\u0ac1\u0a82: " +
                "$rest? \u0ab9\u0abe \u0a95\u0ac7 \u0aa8\u0abe.", true)
        else -> Reply(
            "${c.name}: $rest. Say yes or no.",
            "${c.name}\u0964 \u0939\u093e\u0901 \u092f\u093e \u0928\u093e?",
            "${c.name}. \u0ab9\u0abe \u0a95\u0ac7 \u0aa8\u0abe?",
            true)
    }

    private fun calc(text: String): Reply {
        val expr = CommandMatcher.normalize(text)
        val v = Calc.eval(expr) ?: return Reply("I could not calculate that.",
            "\u092e\u0948\u0902 \u0907\u0938\u0947 \u0917\u093f\u0928 \u0928\u0939\u0940\u0902 " +
                "\u0938\u0915\u093e\u0964",
                "\u0ab9\u0ac1\u0a82 \u0a86 \u0a97\u0aa3\u0ac0 \u0ab6\u0a95\u0acd\u0aaf\u0acb " +
                "\u0aa8\u0ab9\u0ac0\u0a82.")
        val s = Calc.format(v)
        return Reply(
            "The answer is $s.",
            "\u0909\u0924\u094d\u0924\u0930 $s \u0939\u0948\u0964",
            "\u0a9c\u0ab5\u0abe\u0aac $s \u0a9b\u0ac7.")
    }

    private suspend fun askAi(text: String, lang: String): Reply {
        val online = NetworkMonitor.isOnlineNow(ctx)
        if (ai != null && online && settings.mode != "offline") {
            val answer = ai.ask(text, lang, history)
            if (answer != null) return Reply(answer, answer, answer)
        }
        return if (settings.mode == "offline" || !online) Reply(
            "I do not know that command offline. Say help to hear what I can do.",
            "\u092f\u0939 \u0915\u092e\u093e\u0902\u0921 \u0911\u092b\u0932\u093e\u0907\u0928 " +
                    "\u0928\u0939\u0940\u0902 \u0906\u0924\u0940\u0964 \u092e\u0926\u0926 \u092c\u094b\u0932\u093f" +
                        "\u090f" +
                    "\u0964",
                    "\u0a86 \u0a95\u0aae\u0abe\u0aa8\u0acd\u0aa1 \u0a93\u0aab\u0ab2\u0abe\u0a87\u0aa8 " +
                    "\u0a86\u0ab5\u0aa1\u0aa4\u0ac0 \u0aa8\u0aa5\u0ac0. \u0aae\u0aa6\u0aa6 " +
                        "\u0aac\u0acb\u0ab2\u0acb."
        ) else Reply(
            "I do not know that yet. The AI backend is not set up. Say help to hear what I can do.",
            "\u092f\u0939 \u092e\u0941\u091d\u0947 \u0905\u092d\u0940 \u0928\u0939\u0940\u0902 " +
                    "\u0906\u0924\u093e\u0964 AI \u092c\u0948\u0915\u090f\u0902\u0921 \u0938\u0947\u091f " +
                    "\u0928\u0939\u0940\u0902 \u0939\u0948\u0964 \u092e\u0926\u0926 \u092c\u094b\u0932\u093f\u090f" +
                        "\u0964",
            "\u0a86 \u0aae\u0aa8\u0ac7 \u0ab9\u0a9c\u0ac1 \u0a86\u0ab5\u0aa1\u0aa4\u0ac1\u0a82 " +
                    "\u0aa8\u0aa5\u0ac0. AI \u0aac\u0ac7\u0a95\u0a8f\u0aa8\u0acd\u0aa1 \u0ab8\u0ac7\u0a9f " +
                    "\u0aa8\u0aa5\u0ac0. \u0aae\u0aa6\u0aa6 \u0aac\u0acb\u0ab2\u0acb."
        )
    }

    private suspend fun run(c: Cmd, rest: String, lang: String): Reply = when (c.id) {
        1 -> actions.flashlight(true)
        2 -> actions.flashlight(false)
        3 -> actions.volume("up")
        4 -> actions.volume("down")
        5 -> actions.volume("mute")
        6 -> actions.volume("unmute")
        7 -> actions.volume("max")
        8 -> actions.settingsPage(AndroidSettings.ACTION_DISPLAY_SETTINGS, "Display settings")
        9 -> actions.settingsPage(AndroidSettings.ACTION_WIFI_SETTINGS, "Wi-Fi settings")
        10 -> actions.settingsPage(AndroidSettings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth settings")
        11 -> actions.settingsPage(
            AndroidSettings.ACTION_AIRPLANE_MODE_SETTINGS,
            "Airplane mode settings")
        12 -> actions.settingsPage(
            "android.settings.NOTIFICATION_POLICY_ACCESS_SETTINGS",
            "Do not disturb settings")
        13 -> actions.call(rest)
        14 -> actions.findContact(rest)
        15 -> actions.openApp("phone", "tel:")
        16 -> actions.openApp("contacts")
        17, 19 -> actions.callLog()
        18 -> actions.addContact()
        20 -> actions.emergency()
        21 -> actions.openApp("whatsapp", "https://wa.me/")
        22 -> actions.whatsapp(rest)
        23 -> actions.openApp("whatsapp business")
        24 -> actions.sms(rest)
        25 -> actions.openApp("messages")
        26 -> actions.openApp("telegram", "https://t.me/")
        27 -> actions.openApp("gmail", "https://mail.google.com/")
        28 -> actions.email(rest)
        29 -> actions.camera("photo")
        30 -> actions.camera("photo")
        31 -> actions.camera("video")
        32 -> actions.camera("selfie")
        33 -> actions.gallery()
        34 -> actions.openApp("photos", "https://photos.google.com/")
        35 -> actions.mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY, "play")
        36 -> actions.mediaKey(KeyEvent.KEYCODE_MEDIA_PAUSE, "pause")
        37 -> actions.mediaKey(KeyEvent.KEYCODE_MEDIA_NEXT, "next song")
        38 -> actions.mediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS, "previous song")
        39 -> actions.mediaKey(KeyEvent.KEYCODE_MEDIA_STOP, "stop")
        40 -> actions.openApp("spotify", "https://open.spotify.com/")
        41 -> actions.openApp("youtube music", "https://music.youtube.com/")
        42, 51 -> actions.youtube(rest)
        43 -> actions.openApp("youtube", "https://www.youtube.com/")
        44 -> actions.openApp("jiosaavn", "https://www.jiosaavn.com/")
        45 -> actions.search(rest)
        46 -> actions.openApp("chrome", "https://www.google.com/")
        47 -> actions.website(rest)
        48 -> actions.search("weather $rest")
        49 -> actions.search("latest news $rest")
        50 -> actions.search("cricket live score")
        52 -> actions.translate(rest)
        53 -> actions.search(rest)
        54 -> actions.search("$rest images")
        55 -> askAi(rest.ifBlank { c.name }, lang)
        56 -> actions.joke()
        57 -> Reply("I am KD AI, your personal voice assistant.",
            "\u092e\u0948\u0902 KD AI \u0939\u0942\u0901, \u0906\u092a\u0915\u0940 " +
            "\u092a\u0930\u094d\u0938\u0928" +
                "\u0932 \u0935\u0949\u0907\u0938 \u0905\u0938\u093f\u0938\u094d\u091f\u0947\u0902\u091f\u0964",
                "\u0ab9\u0ac1\u0a82 KD AI \u0a9b\u0ac1\u0a82, \u0aa4\u0aae\u0abe\u0ab0\u0ac0 " +
                "\u0aaa\u0ab0\u0acd\u0ab8\u0aa8\u0ab2 \u0ab5\u0ac9\u0a87\u0ab8 \u0a86\u0ab8\u0abf\u0ab8\u0acd" +
                    "\u0a9f" +
                "\u0aa8\u0acd\u0a9f.")
        58 -> Reply("Hello! How can I help you?",
            "\u0928\u092e\u0938\u094d\u0924\u0947! \u092e\u0948\u0902 \u0906\u092a\u0915\u0940 " +
                "\u0915\u094d\u092f\u093e \u092e\u0926\u0926 \u0915\u0930\u0942\u0901?",
                "\u0aa8\u0aae\u0ab8\u0acd\u0aa4\u0ac7! \u0ab9\u0ac1\u0a82 \u0aa4\u0aae\u0abe\u0ab0\u0ac0 " +
                "\u0ab6\u0ac1\u0a82 \u0aae\u0aa6\u0aa6 \u0a95\u0ab0\u0ac1\u0a82?")
        59 -> Reply("You are welcome.",
            "\u0906\u092a\u0915\u093e \u0938\u094d\u0935\u093e\u0917\u0924 \u0939\u0948\u0964",
            "\u0aa4\u0aae\u0abe\u0ab0\u0ac1\u0a82 \u0ab8\u0acd\u0ab5\u0abe\u0a97\u0aa4 " +
                "\u0a9b\u0ac7.")
        60 -> Reply("I am doing great. How are you?",
            "\u092e\u0948\u0902 \u092c\u0939\u0941\u0924 \u0905\u091a\u094d\u091b\u0940 " +
                "\u0939\u0942\u0901\u0964 \u0906\u092a \u0915\u0948\u0938\u0947 \u0939\u0948\u0902?",
                "\u0ab9\u0ac1\u0a82 \u0aae\u0a9c\u0abe\u0aae\u0abe\u0a82 \u0a9b\u0ac1\u0a82. " +
                "\u0aa4\u0aae\u0ac7 \u0a95\u0ac7\u0aae \u0a9b\u0acb?")
        61 -> actions.time()
        62 -> actions.date()
        63 -> actions.day()
        64 -> actions.event(rest, "Reminder")
        65 -> actions.timer(rest)
        66 -> actions.showTimers()
        67 -> actions.addNote(rest)
        68 -> actions.readNotes()
        69 -> actions.alarm(rest)
        70 -> actions.showAlarms()
        71 -> actions.calendar()
        72 -> actions.event(rest, "New event")
        73 -> actions.dismissAlarm()
        74 -> actions.snooze()
        75 -> actions.battery()
        76 -> actions.charging()
        77 -> actions.storage()
        78 -> actions.deviceInfo()
        79 -> actions.network()
        80 -> actions.settingsPage(AndroidSettings.ACTION_SETTINGS, "Settings")
        81 -> actions.navigate(rest)
        82 -> actions.nearby(rest)
        83 -> actions.openApp("maps", "https://maps.google.com/")
        84 -> actions.myLocation()
        85 -> actions.openApp("calculator")
        86 -> calc(rest)
        87 -> actions.openApp("files")
        88 -> actions.installApp(rest)
        89 -> actions.openApp("play store", "https://play.google.com/store")
        90 -> actions.settingsPage(
            AndroidSettings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            "Developer options")
        91 -> control.startBackground()
        92 -> control.stopBackground()
        93 -> control.setWake(true)
        94 -> control.setWake(false)
        95 -> control.setContinuous(true)
        96 -> control.setContinuous(false)
        97 -> offlineOn()
        98 -> onlineOn()
        99 -> control.repeatLast()
        100 -> control.sleep()
        101 -> actions.openApp(rest)
        102 -> actions.uninstall(rest)
        103 -> actions.appInfo(rest)
        104 -> help()
        else -> Reply("That command is not available.",
            "\u092f\u0939 \u0915\u092e\u093e\u0902\u0921 \u0909\u092a\u0932\u092c\u094d\u0927 " +
                "\u0928\u0939\u0940\u0902 \u0939\u0948\u0964",
                "\u0a86 \u0a95\u0aae\u0abe\u0aa8\u0acd\u0aa1 \u0a89\u0aaa\u0ab2\u0aac\u0acd\u0aa7 " +
                "\u0aa8\u0aa5\u0ac0.")
    }

    private fun offlineOn(): Reply {
        settings.setMode("offline")
        return Reply("Offline mode is on. Only local commands will work.",
            "\u0911\u092b\u0932\u093e\u0907\u0928 \u092e\u094b\u0921 \u091a\u093e\u0932\u0942\u0964 " +
                "\u0938\u093f\u0930\u094d\u092b \u0932\u094b\u0915\u0932 \u0915\u092e\u093e\u0902\u0921 " +
                "\u091a\u0932\u0947\u0902\u0917\u0947\u0964",
                "\u0a93\u0aab\u0ab2\u0abe\u0a87\u0aa8 \u0aae\u0acb\u0aa1 \u0a9a\u0abe\u0ab2\u0ac1. " +
                "\u0aab\u0a95\u0acd\u0aa4 \u0ab2\u0acb\u0a95\u0ab2 \u0a95\u0aae\u0abe\u0aa8\u0acd\u0aa1 " +
                "\u0a9a\u0abe\u0ab2\u0ab6\u0ac7.")
    }

    private fun onlineOn(): Reply {
        settings.setMode("auto")
        return Reply("Online mode is on. I will use the internet when it is available.",
            "\u0911\u0928\u0932\u093e\u0907\u0928 \u092e\u094b\u0921 \u091a\u093e\u0932\u0942\u0964 " +
                "\u0907\u0902\u091f\u0930\u0928\u0947\u091f \u0939\u094b\u0928\u0947 \u092a\u0930 " +
                "\u0909\u092a\u092f\u094b\u0917 \u0915\u0930\u0942\u0901\u0917\u0940\u0964",
                "\u0a93\u0aa8\u0ab2\u0abe\u0a87\u0aa8 \u0aae\u0acb\u0aa1 \u0a9a\u0abe\u0ab2\u0ac1. " +
                "\u0a87\u0aa8\u0acd\u0a9f\u0ab0\u0aa8\u0ac7\u0a9f \u0ab9\u0ab6\u0ac7 \u0aa4\u0acd\u0aaf\u0abe" +
                    "\u0ab0" +
                "\u0ac7 \u0ab5\u0abe\u0aaa\u0ab0\u0ac0\u0ab6.")
    }

    private fun help(): Reply = Reply(
        "I can open any app, call, message, set alarms and timers, search, navigate, control " +
            "the flashlight and volume, take notes, and answer questions. " +
            "Open the Commands screen to see all ${COMMANDS.size} commands.",
        "\u092e\u0948\u0902 \u0915\u094b\u0908 \u092d\u0940 \u0910\u092a \u0916\u094b\u0932 " +
                "\u0938\u0915\u0924\u0940 \u0939\u0942\u0901, \u0915\u0949\u0932, \u092e\u0948\u0938\u0947" +
                    "\u091c, " +
                "\u0905\u0932\u093e\u0930\u094d\u092e, \u0938\u0930\u094d\u091a, \u0928\u0947\u0935\u093f" +
                    "\u0917\u0947" +
                "\u0936\u0928 \u0914\u0930 \u092c\u0939\u0941\u0924 \u0915\u0941\u091b \u0915\u0930 " +
                "\u0938\u0915\u0924\u0940 \u0939\u0942\u0901\u0964 \u0938\u092d\u0940 \u0915\u092e\u093e\u0902" +
                    "\u0921" +
                " \u0915\u092e\u093e\u0902\u0921\u094d\u0938 \u0938\u094d\u0915\u094d\u0930\u0940\u0928 " +
                "\u092e\u0947\u0902 \u0926\u0947\u0916\u0947\u0902\u0964",
        "\u0ab9\u0ac1\u0a82 \u0a95\u0acb\u0a88 \u0aaa\u0aa3 \u0a8f\u0aaa \u0a96\u0acb\u0ab2\u0ac0 " +
                "\u0ab6\u0a95\u0ac1\u0a82, \u0a95\u0acb\u0ab2, \u0aae\u0ac7\u0ab8\u0ac7\u0a9c, " +
                "\u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae, \u0ab8\u0ab0\u0acd\u0a9a, \u0aa8\u0ac7\u0ab5\u0abf" +
                    "\u0a97\u0ac7" +
                "\u0ab6\u0aa8 \u0a85\u0aa8\u0ac7 \u0a98\u0aa3\u0ac1\u0a82 \u0a95\u0ab0\u0ac0 " +
                "\u0ab6\u0a95\u0ac1\u0a82. \u0aac\u0aa7\u0abe \u0a95\u0aae\u0abe\u0aa8\u0acd\u0aa1 " +
                "\u0a95\u0aae\u0abe\u0aa8\u0acd\u0aa1\u0acd\u0ab8 \u0ab8\u0acd\u0a95\u0acd\u0ab0\u0ac0\u0aa8" +
                    "\u0aae\u0abe" +
                "\u0a82 \u0a9c\u0ac1\u0a93."
    )
}
