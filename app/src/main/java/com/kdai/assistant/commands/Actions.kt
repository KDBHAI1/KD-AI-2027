package com.kdai.assistant.commands

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import com.kdai.assistant.core.NetworkMonitor
import com.kdai.assistant.core.Notes
import com.kdai.assistant.service.Launcher
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

/** Everything KD AI can do on the phone. Each function returns what to say. */
class Actions(private val ctx: Context) {
    private val am: AudioManager = ctx.getSystemService(AudioManager::class.java)
    private val notes = Notes(ctx)

    // ---------- helpers ----------
    private fun go(i: Intent, label: String, en: String, hi: String, gu: String): Reply =
        when (Launcher.launch(ctx, i, label)) {
            Launcher.Result.STARTED -> Reply(en, hi, gu)
            Launcher.Result.NEEDS_TAP -> Reply(
                "Tap the notification to open $label. Android blocks opening apps from the " +
                    "background. Allow Display over other apps to do it automatically.",
                "$label \u0916\u094b\u0932\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f " +
                    "\u0928\u094b\u091f\u093f\u092b" +
                        "\u093f\u0915\u0947\u0936\u0928 \u092a\u0930 \u091f\u0948\u092a \u0915\u0930\u0947\u0902\u0964",
                "$label \u0a96\u0acb\u0ab2\u0ab5\u0abe \u0aae\u0abe\u0a9f\u0ac7 \u0aa8\u0acb\u0a9f\u0abf\u0aab" +
                    "\u0abf" +
                        "\u0a95\u0ac7\u0ab6\u0aa8 \u0aaa\u0ab0 \u0a9f\u0ac7\u0aaa \u0a95\u0ab0\u0acb."
            )
            Launcher.Result.NOT_FOUND -> Reply(
                "I could not open $label on this phone.",
                "\u092e\u0948\u0902 \u0907\u0938 \u092b\u094b\u0928 \u092a\u0930 $label " +
                    "\u0928\u0939\u0940\u0902 " +
                        "\u0916\u094b\u0932 \u0938\u0915\u093e\u0964",
                "\u0ab9\u0ac1\u0a82 \u0a86 \u0aab\u0acb\u0aa8 \u0aaa\u0ab0 $label \u0a96\u0acb\u0ab2\u0ac0" +
                    " " +
                        "\u0ab6\u0a95\u0acd\u0aaf\u0acb \u0aa8\u0ab9\u0ac0\u0a82."
            )
        }

    private fun view(url: String) = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    private fun enc(s: String): String = Uri.encode(s)
    private fun has(p: String) = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

    private fun web(url: String, label: String, say: String): Reply =
        go(view(url), label, say, say, say)

    private fun need(what: String) = Reply(
        "Please tell me $what.",
        "\u0915\u0943\u092a\u092f\u093e \u092c\u0924\u093e\u0907\u090f: $what",
        "\u0aae\u0aa8\u0ac7 \u0a95\u0ab9\u0acb: $what"
    )

    // ---------- apps ----------
    fun openApp(query: String, fallbackUrl: String? = null): Reply {
        val q = query.trim()
        if (q.isEmpty()) return need("which app to open")
        val app = Apps.find(ctx, q)
        if (app != null) {
            return go(
                app.intent, app.label,
                "Opening ${app.label}.",
                "${app.label} \u0916\u094b\u0932 \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
                "${app.label} \u0a96\u0acb\u0ab2\u0ac0 \u0ab0\u0ab9\u0acd\u0aaf\u0acb \u0a9b\u0ac1\u0a82."
            )
        }
        if (fallbackUrl != null) return go(
            view(fallbackUrl),
            q,
            "Opening $q.",
            "$q \u0916\u094b\u0932 \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
            "$q \u0a96\u0acb\u0ab2\u0ac0 \u0ab0\u0ab9\u0acd\u0aaf\u0acb \u0a9b\u0ac1\u0a82.")
        return Reply(
            "I could not find an app called $q on this phone.",
            "\u0907\u0938 \u092b\u094b\u0928 \u092a\u0930 $q \u0928\u093e\u092e \u0915\u093e " +
                    "\u0910\u092a \u0928\u0939\u0940\u0902 \u092e\u093f\u0932\u093e\u0964",
            "\u0a86 \u0aab\u0acb\u0aa8 \u0aaa\u0ab0 $q \u0aa8\u0abe\u0aae\u0aa8\u0ac0 \u0a8f\u0aaa " +
                    "\u0aae\u0ab3\u0ac0 \u0aa8\u0ab9\u0ac0\u0a82."
        )
    }

    fun settingsPage(action: String, label: String): Reply =
        go(
            Intent(action),
            label,
            "Opening $label.",
            "$label \u0916\u094b\u0932 \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
            "$label \u0a96\u0acb\u0ab2\u0ac0 \u0ab0\u0ab9\u0acd\u0aaf\u0acb \u0a9b\u0ac1\u0a82.")

    fun appInfo(query: String): Reply {
        val app = Apps.find(ctx, query) ?: return need("which app")
        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + app.pkg))
        return go(
            i,
            app.label,
            "Opening ${app.label} app info.",
            "${app.label} \u0915\u0940 \u091c\u093e\u0928\u0915\u093e\u0930\u0940\u0964",
            "${app.label} \u0aa8\u0ac0 \u0aae\u0abe\u0ab9\u0abf\u0aa4\u0ac0.")
    }

    fun uninstall(query: String): Reply {
        val app = Apps.find(ctx, query) ?: return need("which app")
        val i = Intent(Intent.ACTION_DELETE, Uri.parse("package:" + app.pkg))
        return go(i, app.label, "Android will ask you to confirm removing ${app.label}.",
            "${app.label} \u0939\u091f\u093e\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f " +
                    "Android \u0906\u092a\u0938\u0947 \u092a\u0941\u0937\u094d\u091f\u093f " +
                        "\u092a\u0942\u091b\u0947\u0917" +
                    "\u093e\u0964",
                    "${app.label} \u0a95\u0abe\u0aa2\u0ab5\u0abe Android \u0aa4\u0aae\u0aa8\u0ac7 " +
                    "\u0aaa\u0ac2\u0a9b\u0ab6\u0ac7.")
    }

    fun installApp(query: String): Reply {
        if (query.isBlank()) return need("which app to install")
        return go(view("market://search?q=" + enc(query)), "Play Store",
            "Searching the Play Store for $query.",
            "\u092a\u094d\u0932\u0947 \u0938\u094d\u091f\u094b\u0930 \u092e\u0947\u0902 " +
                    "$query \u0916\u094b\u091c \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
                    "\u0aaa\u0acd\u0ab2\u0ac7 \u0ab8\u0acd\u0a9f\u0acb\u0ab0\u0aae\u0abe\u0a82 " +
                    "$query \u0ab6\u0acb\u0aa7\u0ac0 \u0ab0\u0ab9\u0acd\u0aaf\u0acb \u0a9b\u0ac1\u0a82.")
    }

    // ---------- phone controls ----------
    fun flashlight(on: Boolean): Reply = try {
        val cm = ctx.getSystemService(CameraManager::class.java)
        val id = cm.cameraIdList.firstOrNull {
            cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        if (id == null) Reply("This phone has no flashlight.",
            "\u0907\u0938 \u092b\u094b\u0928 \u092e\u0947\u0902 \u092b\u094d\u0932\u0948\u0936\u0932\u093e" +
            "\u0907" +
                "\u091f \u0928\u0939\u0940\u0902 \u0939\u0948\u0964",
                "\u0a86 \u0aab\u0acb\u0aa8\u0aae\u0abe\u0a82 \u0aab\u0acd\u0ab2\u0ac7\u0ab6\u0ab2\u0abe\u0a87" +
                    "\u0a9f" +
                " \u0aa8\u0aa5\u0ac0.")
        else {
            cm.setTorchMode(id, on)
            if (on) Reply(
                "Flashlight on.",
                "\u092b\u094d\u0932\u0948\u0936\u0932\u093e\u0907\u091f \u091a\u093e\u0932\u0942\u0964",
                "\u0aab\u0acd\u0ab2\u0ac7\u0ab6\u0ab2\u0abe\u0a87\u0a9f \u0a9a\u0abe\u0ab2\u0ac1.")
            else Reply(
                "Flashlight off.",
                "\u092b\u094d\u0932\u0948\u0936\u0932\u093e\u0907\u091f \u092c\u0902\u0926\u0964",
                "\u0aab\u0acd\u0ab2\u0ac7\u0ab6\u0ab2\u0abe\u0a87\u0a9f \u0aac\u0a82\u0aa7.")
        }
    } catch (e: Exception) {
        Reply("I could not control the flashlight right now (the camera may be in use).",
            "\u0905\u092d\u0940 \u092b\u094d\u0932\u0948\u0936\u0932\u093e\u0907\u091f " +
                    "\u0928\u0939\u0940\u0902 \u091a\u0932 \u0938\u0915\u0940 (\u0915\u0948\u092e\u0930\u093e" +
                        " " +
                    "\u0909\u092a\u092f\u094b\u0917 \u092e\u0947\u0902 \u0939\u094b \u0938\u0915\u0924\u093e " +
                    "\u0939\u0948)\u0964",
            "\u0ab9\u0aae\u0aa3\u0abe\u0a82 \u0aab\u0acd\u0ab2\u0ac7\u0ab6\u0ab2\u0abe\u0a87\u0a9f " +
                    "\u0a9a\u0abe\u0ab2\u0ac0 \u0aa8\u0ab9\u0ac0\u0a82 (\u0a95\u0ac7\u0aae\u0ac7\u0ab0\u0abe " +
                    "\u0ab5\u0aaa\u0ab0\u0abe\u0aa4\u0acb \u0ab9\u0acb\u0a88 \u0ab6\u0a95\u0ac7).")
    }

    fun volume(kind: String): Reply = try {
        when (kind) {
            "up" -> am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_RAISE,
                AudioManager.FLAG_SHOW_UI)
            "down" -> am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI)
            "mute" -> am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_MUTE,
                AudioManager.FLAG_SHOW_UI)
            "unmute" -> am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_UNMUTE,
                AudioManager.FLAG_SHOW_UI)
            else -> am.setStreamVolume(
                AudioManager.STREAM_MUSIC,
                am.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
                AudioManager.FLAG_SHOW_UI)
        }
        val v = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val m = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        Reply("Media volume is now $v of $m.",
            "\u092e\u0940\u0921\u093f\u092f\u093e \u0935\u0949\u0932\u094d\u092f\u0942\u092e " +
                "\u0905\u092c $v/$m \u0939\u0948\u0964",
                "\u0aae\u0ac0\u0aa1\u0abf\u0aaf\u0abe \u0ab5\u0acb\u0ab2\u0acd\u0aaf\u0ac1\u0aae " +
                "\u0ab9\u0ab5\u0ac7 $v/$m \u0a9b\u0ac7.")
    } catch (e: Exception) {
        Reply("Android did not allow the volume change.",
            "Android \u0928\u0947 \u0935\u0949\u0932\u094d\u092f\u0942\u092e \u092c\u0926\u0932\u0928" +
            "\u0947 " +
                "\u0928\u0939\u0940\u0902 \u0926\u093f\u092f\u093e\u0964",
                "Android \u0a8f \u0ab5\u0acb\u0ab2\u0acd\u0aaf\u0ac1\u0aae \u0aac\u0aa6\u0ab2\u0ab5\u0abe" +
                    " " +
                "\u0aa6\u0ac0\u0aa7\u0ac1\u0a82 \u0aa8\u0ab9\u0ac0\u0a82.")
    }

    fun mediaKey(code: Int, en: String): Reply = try {
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
        Reply("Sent $en to your music app. It works if a music app is open or recently played.",
            "\u092e\u094d\u092f\u0942\u091c\u093f\u0915 \u0910\u092a \u0915\u094b $en " +
                "\u092d\u0947\u091c " +
                    "\u0926\u093f\u092f\u093e\u0964",
                    "\u0aae\u0acd\u0aaf\u0ac1\u0a9d\u0abf\u0a95 \u0a8f\u0aaa\u0aa8\u0ac7 $en " +
                        "\u0aae\u0acb\u0a95\u0ab2\u0acd" +
                    "\u0aaf\u0ac1\u0a82.")
    } catch (e: Exception) {
        Reply("I could not reach a music app.",
            "\u092e\u094d\u092f\u0942\u091c\u093f\u0915 \u0910\u092a \u0924\u0915 \u0928\u0939\u0940\u0902" +
            " " +
                "\u092a\u0939\u0941\u0901\u091a \u0938\u0915\u093e\u0964",
                "\u0aae\u0acd\u0aaf\u0ac1\u0a9d\u0abf\u0a95 \u0a8f\u0aaa \u0ab8\u0ac1\u0aa7\u0ac0 " +
                "\u0aaa\u0ab9\u0acb\u0a82\u0a9a\u0ac0 \u0ab6\u0a95\u0acd\u0aaf\u0acb \u0aa8\u0ab9\u0ac0\u0a82" +
                    ".")
    }

    // ---------- calling and messaging ----------
    private fun numberFrom(text: String): String? {
        val m = Regex("\\+?\\d[\\d ]{6,}\\d").find(text) ?: return null
        return m.value.replace(" ", "")
    }

    private fun contactNumber(name: String): String? {
        if (!has(Manifest.permission.READ_CONTACTS) || name.isBlank()) return null
        val c = ctx.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?",
            arrayOf("%$name%"), null
        ) ?: return null
        c.use { return if (it.moveToFirst()) it.getString(0) else null }
    }

    fun call(rest: String): Reply {
        val number = numberFrom(rest) ?: contactNumber(rest)
        if (number == null) {
            return if (!has(Manifest.permission.READ_CONTACTS)) Reply(
                "I need a phone number, or allow Contacts permission so I can find $rest.",
                "\u092b\u094b\u0928 \u0928\u0902\u092c\u0930 \u092c\u0924\u093e\u0907\u090f " +
                        "\u092f\u093e \u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f\u094d\u0938 " +
                        "\u0915\u0940 \u0905\u0928\u0941\u092e\u0924\u093f \u0926\u0940\u091c\u093f\u090f\u0964",
                        "\u0aab\u0acb\u0aa8 \u0aa8\u0a82\u0aac\u0ab0 \u0a95\u0ab9\u0acb \u0a85\u0aa5\u0ab5\u0abe " +
                        "\u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f\u0acd\u0ab8\u0aa8\u0ac0 " +
                        "\u0aaa\u0ab0\u0ab5\u0abe\u0aa8\u0a97\u0ac0 \u0a86\u0aaa\u0acb."
            ) else Reply("I could not find $rest in your contacts.",
            "$rest \u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f\u094d\u0938 " +
                "\u092e\u0947\u0902 " +
                    "\u0928\u0939\u0940\u0902 \u092e\u093f\u0932\u093e\u0964",
                    "$rest \u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f\u0acd\u0ab8\u0aae\u0abe\u0a82" +
                        " " +
                    "\u0aae\u0ab3\u0acd\u0aaf\u0ac1\u0a82 \u0aa8\u0ab9\u0ac0\u0a82.")
        }
        val direct = has(Manifest.permission.CALL_PHONE)
        val i = Intent(
            if (direct) Intent.ACTION_CALL else Intent.ACTION_DIAL,
            Uri.parse("tel:" + enc(number)))
        return go(i,
            "Phone",
            "Calling $number.",
            "$number \u092a\u0930 \u0915\u0949\u0932 \u0915\u0930 \u0930\u0939\u093e " +
            "\u0939\u0942\u0901\u0964",
            "$number \u0aaa\u0ab0 \u0a95\u0acb\u0ab2 \u0a95\u0ab0\u0ac0 \u0ab0\u0ab9\u0acd\u0aaf\u0acb" +
            " " +
                "\u0a9b\u0ac1\u0a82.")
    }

    fun emergency(): Reply =
        go(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")),
            "Phone",
            "Opening the dialer with 112. Press call.",
            "112 \u0915\u0947 \u0938\u093e\u0925 \u0921\u093e\u092f\u0932\u0930 \u0916\u094b\u0932 " +
                    "\u0930\u0939\u093e \u0939\u0942\u0901\u0964 \u0915\u0949\u0932 \u0926\u092c\u093e\u0907\u090f" +
                        "\u0964",
                        "112 \u0ab8\u0abe\u0aa5\u0ac7 \u0aa1\u0abe\u0aaf\u0ab2\u0ab0 \u0a96\u0acb\u0ab2\u0ac1\u0a82" +
                        " " +
                    "\u0a9b\u0ac1\u0a82. \u0a95\u0acb\u0ab2 \u0aa6\u0aac\u0abe\u0ab5\u0acb.")

    fun findContact(name: String): Reply {
        if (name.isBlank()) return need("the contact name")
        val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_FILTER_URI, Uri.encode(name))
        return go(Intent(Intent.ACTION_VIEW, uri),
            "Contacts",
            "Searching contacts for $name.",
            "\u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f\u094d\u0938 \u092e\u0947\u0902 " +
                "$name \u0916\u094b\u091c \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
                "\u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f\u0acd\u0ab8\u0aae\u0abe\u0a82 " +
                "$name \u0ab6\u0acb\u0aa7\u0ac1\u0a82 \u0a9b\u0ac1\u0a82.")
    }

    fun addContact(): Reply {
        val i = Intent(ContactsContract.Intents.Insert.ACTION).setType(ContactsContract.RawContacts.CONTENT_TYPE)
        return go(i,
            "Contacts",
            "Opening a new contact form.",
            "\u0928\u092f\u093e \u0915\u0949\u0928\u094d\u091f\u0948\u0915\u094d\u091f " +
                "\u092b\u0949\u0930\u094d\u092e \u0916\u094b\u0932 \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
                "\u0aa8\u0ab5\u0acb \u0a95\u0acb\u0aa8\u0acd\u0a9f\u0ac7\u0a95\u0acd\u0a9f " +
                "\u0aab\u0acb\u0ab0\u0acd\u0aae \u0a96\u0acb\u0ab2\u0ac1\u0a82 \u0a9b\u0ac1\u0a82.")
    }

    fun callLog(): Reply = go(Intent(Intent.ACTION_VIEW).setType("vnd.android.cursor.dir/calls"),
        "Call log",
        "Opening your call history.",
        "\u0915\u0949\u0932 \u0939\u093f\u0938\u094d\u091f\u094d\u0930\u0940 \u0916\u094b\u0932 " +
                "\u0930\u0939\u093e \u0939\u0942\u0901\u0964",
                "\u0a95\u0acb\u0ab2 \u0ab9\u0abf\u0ab8\u0acd\u0a9f\u0acd\u0ab0\u0ac0 \u0a96\u0acb\u0ab2\u0ac1" +
                    "\u0a82" +
                " \u0a9b\u0ac1\u0a82.")

    private fun split(rest: String): Pair<String, String> {
        val num = numberFrom(rest)
        if (num != null) {
            val raw = Regex("\\+?\\d[\\d ]{6,}\\d").find(rest)!!.value
            return num to rest.replace(raw, " ").trim()
        }
        val parts = rest.split(" ", limit = 2)
        val who = parts.firstOrNull().orEmpty()
        val msg = if (parts.size > 1) parts[1] else ""
        return (contactNumber(who) ?: "") to msg
    }

    fun sms(rest: String): Reply {
        val (num, msg) = split(rest)
        if (num.isEmpty()) return need("the phone number and the message")
        val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + enc(num))).putExtra("sms_body", msg)
        return go(i, "Messages", "SMS to $num is ready. Please press send yourself.",
            "$num \u0915\u094b SMS \u0924\u0948\u092f\u093e\u0930 \u0939\u0948\u0964 " +
                "\u092d\u0947\u091c\u0928\u093e" +
                    " \u0906\u092a \u0926\u092c\u093e\u0907\u090f\u0964",
                    "$num \u0aa8\u0ac7 SMS \u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a9b\u0ac7. \u0aae\u0acb\u0a95\u0ab2" +
                        "\u0ab5\u0abe" +
                    "\u0aa8\u0ac1\u0a82 \u0aa4\u0aae\u0ac7 \u0aa6\u0aac\u0abe\u0ab5\u0acb.")
    }

    fun whatsapp(rest: String): Reply {
        val (num0, msg) = split(rest)
        val digits = num0.replace("+", "")
        val num = if (digits.length == 10) "91$digits" else digits
        val url = if (num.isEmpty()) "https://wa.me/?text=" + enc(rest) else "https://wa.me/$num?text=" + enc(msg)
        return go(view(url), "WhatsApp", "WhatsApp message is ready. Please press send yourself.",
            "\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u090f\u092a \u0938\u0902\u0926\u0947\u0936 " +
                    "\u0924\u0948\u092f\u093e\u0930 \u0939\u0948\u0964 \u092d\u0947\u091c\u0928\u093e " +
                    "\u0906\u092a \u0926\u092c\u093e\u0907\u090f\u0964",
                    "\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa \u0aae\u0ac7\u0ab8\u0ac7\u0a9c " +
                    "\u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a9b\u0ac7. \u0aae\u0acb\u0a95\u0ab2\u0ab5\u0abe\u0aa8\u0ac1" +
                        "\u0a82" +
                    " \u0aa4\u0aae\u0ac7 \u0aa6\u0aac\u0abe\u0ab5\u0acb.")
    }

    fun email(rest: String): Reply {
        val m = Regex("\\S+@\\S+").find(rest) ?: return need("the email address")
        val body = rest.replace(m.value, " ").trim()
        val i = Intent(
            Intent.ACTION_SENDTO,
            Uri.parse("mailto:" + m.value)).putExtra(Intent.EXTRA_TEXT, body)
        return go(i,
            "Email",
            "Email is ready. Please press send yourself.",
            "\u0908\u092e\u0947\u0932 \u0924\u0948\u092f\u093e\u0930 \u0939\u0948\u0964 " +
                "\u092d\u0947\u091c\u0928\u093e \u0906\u092a \u0926\u092c\u093e\u0907\u090f\u0964",
                "\u0a88\u0aae\u0ac7\u0ab2 \u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a9b\u0ac7. " +
                    "\u0aae\u0acb\u0a95\u0ab2\u0ab5" +
                "\u0abe\u0aa8\u0ac1\u0a82 \u0aa4\u0aae\u0ac7 \u0aa6\u0aac\u0abe\u0ab5\u0acb.")
    }

    // ---------- camera ----------
    fun camera(kind: String): Reply {
        val i = when (kind) {
            "video" -> Intent(MediaStore.INTENT_ACTION_VIDEO_CAMERA)
            "selfie" -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                .putExtra("android.intent.extras.CAMERA_FACING", 1)
                .putExtra("android.intent.extra.USE_FRONT_CAMERA", true)
            else -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        }
        return go(i,
            "Camera",
            "Camera is open. Tap the shutter to take it.",
            "\u0915\u0948\u092e\u0930\u093e \u0916\u0941\u0932 \u0917\u092f\u093e\u0964 " +
                "\u092b\u094b\u091f\u094b \u0932\u0947\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f " +
                "\u0936\u091f\u0930 \u0926\u092c\u093e\u0907\u090f\u0964",
                "\u0a95\u0ac7\u0aae\u0ac7\u0ab0\u0abe \u0a96\u0ac1\u0ab2\u0acd\u0aaf\u0acb. " +
                "\u0aab\u0acb\u0a9f\u0acb \u0ab2\u0ac7\u0ab5\u0abe \u0ab6\u0a9f\u0ab0 \u0aa6\u0aac\u0abe\u0ab5" +
                    "\u0acb" +
                ".")
    }

    fun gallery(): Reply {
        val i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)
        return go(
            i,
            "Gallery",
            "Opening the gallery.",
            "\u0917\u0948\u0932\u0930\u0940 \u0916\u094b\u0932 \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
            "\u0a97\u0ac7\u0ab2\u0ac7\u0ab0\u0ac0 \u0a96\u0acb\u0ab2\u0ac1\u0a82 \u0a9b\u0ac1\u0a82.")
    }

    // ---------- internet ----------
    fun search(q: String): Reply {
        if (q.isBlank()) return need("what to search for")
        return web("https://www.google.com/search?q=" + enc(q), "Google", "Searching Google for $q.")
    }

    fun youtube(q: String): Reply {
        if (q.isBlank()) return need("what to play")
        return web(
            "https://www.youtube.com/results?search_query=" + enc(q),
            "YouTube",
            "Searching YouTube for $q.")
    }

    fun website(q: String): Reply {
        if (q.isBlank()) return need("the website")
        val url = if (q.startsWith("http")) q else "https://" + q.replace(" ", "")
        return web(url, "Browser", "Opening $q.")
    }

    fun translate(q: String): Reply {
        if (q.isBlank()) return need("what to translate")
        return web(
            "https://translate.google.com/?sl=auto&tl=en&text=" + enc(q) + "&op=translate",
            "Translate",
            "Opening Google Translate.")
    }

    fun nearby(q: String): Reply {
        if (q.isBlank()) return need("what place to look for")
        return web(
            "https://www.google.com/maps/search/?api=1&query=" + enc("$q near me"),
            "Maps",
            "Looking for $q near you.")
    }

    fun navigate(q: String): Reply {
        if (q.isBlank()) return need("where to go")
        val i = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + enc(q)))
        return go(i,
            "Maps",
            "Starting directions to $q.",
            "$q \u0915\u0947 \u0932\u093f\u090f \u0930\u093e\u0938\u094d\u0924\u093e " +
            "\u0936\u0941\u0930\u0942 " +
                "\u0915\u0930 \u0930\u0939\u093e \u0939\u0942\u0901\u0964",
                "$q \u0aae\u0abe\u0a9f\u0ac7 \u0ab0\u0ab8\u0acd\u0aa4\u0acb \u0ab6\u0ab0\u0ac2 " +
                "\u0a95\u0ab0\u0ac1\u0a82 \u0a9b\u0ac1\u0a82.")
    }

    fun myLocation(): Reply =
        web(
            "https://www.google.com/maps/@?api=1&map_action=map",
            "Maps",
            "Opening Maps. It shows where you are.")

    // ---------- time, alarms, calendar, notes ----------
    fun time(): Reply {
        val t = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
        return Reply(
            "It is $t.",
            "\u0905\u092d\u0940 $t \u0939\u0941\u090f \u0939\u0948\u0902\u0964",
            "\u0a85\u0aa4\u0acd\u0aaf\u0abe\u0ab0\u0ac7 $t \u0aa5\u0aaf\u0abe \u0a9b\u0ac7.")
    }

    fun date(): Reply {
        val d = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH))
        return Reply(
            "Today is $d.",
            "\u0906\u091c $d \u0939\u0948\u0964",
            "\u0a86\u0a9c\u0ac7 $d \u0a9b\u0ac7.")
    }

    fun day(): Reply {
        val d = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH))
        return Reply(
            "Today is $d.",
            "\u0906\u091c $d \u0939\u0948\u0964",
            "\u0a86\u0a9c\u0ac7 $d \u0a9b\u0ac7.")
    }

    fun alarm(rest: String): Reply {
        val t = TimeParse.clockTime(rest) ?: return Reply(
            "For what time? Say for example: set alarm 7 am.",
            "\u0915\u093f\u0938 \u0938\u092e\u092f \u0915\u0947 \u0932\u093f\u090f? " +
                "\u091c\u0948\u0938\u0947: " +
                    "\u0905\u0932\u093e\u0930\u094d\u092e 7 am\u0964",
                    "\u0a95\u0aaf\u0abe \u0ab8\u0aae\u0aaf \u0aae\u0abe\u0a9f\u0ac7? \u0a9c\u0ac7\u0aae " +
                    "\u0a95\u0ac7: \u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae 7 am."
        )
        val i = Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, t.first)
            .putExtra(AlarmClock.EXTRA_MINUTES, t.second)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        val hhmm = String.format(Locale.ENGLISH, "%02d:%02d", t.first, t.second)
        return go(i,
            "Clock",
            "Asked the Clock app to set an alarm for $hhmm. Please check the Clock app.",
            "$hhmm \u0915\u093e \u0905\u0932\u093e\u0930\u094d\u092e \u0915\u094d\u0932\u0949\u0915 " +
                    "\u0910\u092a \u0938\u0947 \u0932\u0917\u0935\u093e\u092f\u093e\u0964 \u0915\u0943\u092a\u092f" +
                        "\u093e" +
                    " \u0915\u094d\u0932\u0949\u0915 \u0910\u092a \u0926\u0947\u0916\u0947\u0902\u0964",
                    "$hhmm \u0aa8\u0acb \u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae \u0a95\u0acd\u0ab2\u0acb\u0a95 " +
                    "\u0a8f\u0aaa \u0aaa\u0abe\u0ab8\u0ac7 \u0aae\u0ac2\u0a95\u0abe\u0ab5\u0acd\u0aaf\u0acb. " +
                    "\u0a95\u0acd\u0ab2\u0acb\u0a95 \u0a8f\u0aaa \u0aa4\u0aaa\u0abe\u0ab8\u0acb.")
    }

    fun timer(rest: String): Reply {
        val s = TimeParse.seconds(rest) ?: return Reply("For how long? Say for example: set timer 5 minutes.",
            "\u0915\u093f\u0924\u0928\u0940 \u0926\u0947\u0930 \u0915\u0947 \u0932\u093f\u090f? " +
                    "\u091c\u0948\u0938\u0947: \u091f\u093e\u0907\u092e\u0930 5 \u092e\u093f\u0928\u091f\u0964",
                    "\u0a95\u0ac7\u0a9f\u0ab2\u0abe \u0ab8\u0aae\u0aaf \u0aae\u0abe\u0a9f\u0ac7? " +
                    "\u0a9c\u0ac7\u0aae \u0a95\u0ac7: \u0a9f\u0abe\u0a87\u0aae\u0ab0 5 \u0aae\u0abf\u0aa8\u0abf" +
                        "\u0a9f.")
        val i = Intent(AlarmClock.ACTION_SET_TIMER).putExtra(AlarmClock.EXTRA_LENGTH, s).putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        return go(i, "Clock", "Asked the Clock app to start a ${s / 60} minute ${s % 60} second timer.",
            "\u0915\u094d\u0932\u0949\u0915 \u0910\u092a \u0938\u0947 \u091f\u093e\u0907\u092e\u0930 " +
                    "\u0936\u0941\u0930\u0942 \u0915\u0930\u0935\u093e\u092f\u093e\u0964",
                    "\u0a95\u0acd\u0ab2\u0acb\u0a95 \u0a8f\u0aaa \u0aaa\u0abe\u0ab8\u0ac7 \u0a9f\u0abe\u0a87\u0aae" +
                        "\u0ab0" +
                    " \u0ab6\u0ab0\u0ac2 \u0a95\u0ab0\u0abe\u0ab5\u0acd\u0aaf\u0acb.")
    }

    fun showAlarms(): Reply = go(Intent(AlarmClock.ACTION_SHOW_ALARMS),
        "Clock",
        "Opening your alarms.",
        "\u0906\u092a\u0915\u0947 \u0905\u0932\u093e\u0930\u094d\u092e \u0916\u094b\u0932 " +
            "\u0930\u0939\u093e \u0939\u0942\u0901\u0964",
            "\u0aa4\u0aae\u0abe\u0ab0\u0abe \u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae \u0a96\u0acb\u0ab2\u0ac1" +
                "\u0a82" +
            " \u0a9b\u0ac1\u0a82.")
    fun showTimers(): Reply = go(Intent(AlarmClock.ACTION_SHOW_TIMERS),
        "Clock",
        "Opening your timers.",
        "\u0906\u092a\u0915\u0947 \u091f\u093e\u0907\u092e\u0930 \u0916\u094b\u0932 " +
            "\u0930\u0939\u093e \u0939\u0942\u0901\u0964",
            "\u0aa4\u0aae\u0abe\u0ab0\u0abe \u0a9f\u0abe\u0a87\u0aae\u0ab0 \u0a96\u0acb\u0ab2\u0ac1\u0a82" +
                " " +
            "\u0a9b\u0ac1\u0a82.")

    fun dismissAlarm(): Reply {
        val i = Intent(AlarmClock.ACTION_DISMISS_ALARM)
            .putExtra(AlarmClock.EXTRA_ALARM_SEARCH_MODE, AlarmClock.ALARM_SEARCH_MODE_NEXT)
        return go(i,
            "Clock",
            "Asked the Clock app to dismiss the next alarm.",
            "\u0905\u0917\u0932\u093e \u0905\u0932\u093e\u0930\u094d\u092e \u092c\u0902\u0926 " +
                "\u0915\u0930\u0928\u0947 \u0915\u094b \u0915\u0939\u093e\u0964",
                "\u0a86\u0a97\u0ab3\u0aa8\u0acb \u0a85\u0ab2\u0abe\u0ab0\u0acd\u0aae \u0aac\u0a82\u0aa7 " +
                "\u0a95\u0ab0\u0ab5\u0abe \u0a95\u0ab9\u0acd\u0aaf\u0ac1\u0a82.")
    }

    fun snooze(): Reply = go(Intent(AlarmClock.ACTION_SNOOZE_ALARM),
        "Clock",
        "Asked the Clock app to snooze.",
        "\u0915\u094d\u0932\u0949\u0915 \u0910\u092a \u0915\u094b \u0938\u094d\u0928\u0942\u091c\u093c" +
        " " +
            "\u0915\u0930\u0928\u0947 \u0915\u094b \u0915\u0939\u093e\u0964",
            "\u0a95\u0acd\u0ab2\u0acb\u0a95 \u0a8f\u0aaa\u0aa8\u0ac7 \u0ab8\u0acd\u0aa8\u0ac2\u0a9d " +
            "\u0a95\u0ab0\u0ab5\u0abe \u0a95\u0ab9\u0acd\u0aaf\u0ac1\u0a82.")

    fun calendar(): Reply =
        go(Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/" + System.currentTimeMillis())),
            "Calendar",
            "Opening your calendar.",
            "\u0915\u0948\u0932\u0947\u0902\u0921\u0930 \u0916\u094b\u0932 \u0930\u0939\u093e " +
                    "\u0939\u0942\u0901\u0964",
                    "\u0a95\u0ac7\u0ab2\u0ac7\u0aa8\u0acd\u0aa1\u0ab0 \u0a96\u0acb\u0ab2\u0ac1\u0a82 " +
                    "\u0a9b\u0ac1\u0a82.")

    fun event(rest: String, title: String): Reply {
        val i = Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, rest.ifBlank { title })
        val t = TimeParse.clockTime(rest)
        if (t != null) {
            val c = Calendar.getInstance()
            c.set(Calendar.HOUR_OF_DAY, t.first); c.set(Calendar.MINUTE, t.second); c.set(Calendar.SECOND, 0)
            if (c.timeInMillis < System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
            i.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, c.timeInMillis)
            i.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, c.timeInMillis + 3600000L)
        }
        return go(i,
            "Calendar",
            "The calendar entry is ready. Please press save.",
            "\u0915\u0948\u0932\u0947\u0902\u0921\u0930 \u090f\u0902\u091f\u094d\u0930\u0940 " +
                "\u0924\u0948\u092f\u093e\u0930 \u0939\u0948\u0964 \u0938\u0947\u0935 \u0926\u092c\u093e\u0907" +
                    "\u090f" +
                "\u0964",
                "\u0a95\u0ac7\u0ab2\u0ac7\u0aa8\u0acd\u0aa1\u0ab0 \u0a8f\u0aa8\u0acd\u0a9f\u0acd\u0ab0\u0ac0" +
                    " " +
                "\u0aa4\u0ac8\u0aaf\u0abe\u0ab0 \u0a9b\u0ac7. \u0ab8\u0ac7\u0ab5 \u0aa6\u0aac\u0abe\u0ab5" +
                    "\u0acb.")
    }

    fun addNote(text: String): Reply {
        if (text.isBlank()) return need("what to note down")
        notes.add(text)
        return Reply(
            "Saved your note: $text",
            "\u0928\u094b\u091f \u0938\u0947\u0935 \u0915\u093f\u092f\u093e: $text",
            "\u0aa8\u0acb\u0a82\u0aa7 \u0ab8\u0abe\u0a9a\u0ab5\u0ac0: $text")
    }

    fun readNotes(): Reply {
        val n = notes.all()
        if (n.isEmpty()) return Reply("You have no notes yet.",
            "\u0905\u092d\u0940 \u0915\u094b\u0908 \u0928\u094b\u091f \u0928\u0939\u0940\u0902 " +
                "\u0939\u0948\u0964",
                "\u0ab9\u0a9c\u0ac1 \u0a95\u0acb\u0a88 \u0aa8\u0acb\u0a82\u0aa7 \u0aa8\u0aa5\u0ac0.")
        val text = n.takeLast(5).joinToString(". ")
        return Reply("Your latest notes: $text",
            "\u0906\u092a\u0915\u0947 \u0924\u093e\u091c\u093c\u093e \u0928\u094b\u091f: " +
            "$text",
            "\u0aa4\u0aae\u0abe\u0ab0\u0ac0 \u0aa4\u0abe\u0a9c\u0ac0 \u0aa8\u0acb\u0a82\u0aa7\u0acb: " +
                "$text")
    }

    // ---------- device ----------
    fun battery(): Reply {
        val bm = ctx.getSystemService(BatteryManager::class.java)
        val p = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return Reply("Battery is at $p percent.",
            "\u092c\u0948\u091f\u0930\u0940 $p \u092a\u094d\u0930\u0924\u093f\u0936\u0924 " +
                "\u0939\u0948\u0964",
                "\u0aac\u0ac7\u0a9f\u0ab0\u0ac0 $p \u0a9f\u0a95\u0abe \u0a9b\u0ac7.")
    }

    fun charging(): Reply {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val st = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val on = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
        return if (on) Reply("Yes, the phone is charging.",
            "\u0939\u093e\u0901, \u092b\u094b\u0928 \u091a\u093e\u0930\u094d\u091c " +
            "\u0939\u094b " +
                "\u0930\u0939\u093e \u0939\u0948\u0964",
                "\u0ab9\u0abe, \u0aab\u0acb\u0aa8 \u0a9a\u0abe\u0ab0\u0acd\u0a9c \u0aa5\u0a88 " +
                "\u0ab0\u0ab9\u0acd\u0aaf\u0acb \u0a9b\u0ac7.")
        else Reply("No, the phone is not charging.",
            "\u0928\u0939\u0940\u0902, \u092b\u094b\u0928 \u091a\u093e\u0930\u094d\u091c " +
                "\u0928\u0939\u0940\u0902 \u0939\u094b \u0930\u0939\u093e\u0964",
                "\u0aa8\u0abe, \u0aab\u0acb\u0aa8 \u0a9a\u0abe\u0ab0\u0acd\u0a9c \u0aa5\u0aa4\u0acb " +
                "\u0aa8\u0aa5\u0ac0.")
    }

    fun storage(): Reply {
        val s = StatFs(Environment.getDataDirectory().path)
        val free = String.format(Locale.ENGLISH, "%.1f", s.availableBytes / 1e9)
        val total = String.format(Locale.ENGLISH, "%.1f", s.totalBytes / 1e9)
        return Reply("$free GB free of $total GB.",
            "$total GB \u092e\u0947\u0902 \u0938\u0947 $free GB \u0916\u093e\u0932\u0940 " +
                "\u0939\u0948\u0964",
                "$total GB \u0aae\u0abe\u0a82\u0aa5\u0ac0 $free GB \u0a96\u0abe\u0ab2\u0ac0 " +
                "\u0a9b\u0ac7.")
    }

    fun deviceInfo(): Reply {
        val m = Build.MANUFACTURER + " " + Build.MODEL
        val v = Build.VERSION.RELEASE
        return Reply(
            "This is a $m running Android $v.",
            "\u092f\u0939 $m \u0939\u0948, Android $v \u092a\u0930\u0964",
            "\u0a86 $m \u0a9b\u0ac7, Android $v \u0aaa\u0ab0.")
    }

    fun network(): Reply {
        val on = NetworkMonitor.isOnlineNow(ctx)
        return if (on) Reply(
            "You are online.",
            "\u0906\u092a \u0911\u0928\u0932\u093e\u0907\u0928 \u0939\u0948\u0902\u0964",
            "\u0aa4\u0aae\u0ac7 \u0a93\u0aa8\u0ab2\u0abe\u0a87\u0aa8 \u0a9b\u0acb.")
        else Reply(
            "You are offline.",
            "\u0906\u092a \u0911\u092b\u0932\u093e\u0907\u0928 \u0939\u0948\u0902\u0964",
            "\u0aa4\u0aae\u0ac7 \u0a93\u0aab\u0ab2\u0abe\u0a87\u0aa8 \u0a9b\u0acb.")
    }

    // ---------- chat ----------
    fun joke(): Reply = listOf(
        Reply("Why did the phone go to school? To get smarter."),
        Reply("I told my phone a joke. It did not laugh, but it did hang."),
        Reply("Why was the math book sad? It had too many problems.")
    ).random()
}
