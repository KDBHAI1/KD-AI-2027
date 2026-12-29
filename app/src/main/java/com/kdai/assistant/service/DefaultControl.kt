package com.kdai.assistant.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import com.kdai.assistant.commands.AssistantControl
import com.kdai.assistant.commands.Reply
import com.kdai.assistant.core.AssistantBus
import com.kdai.assistant.core.Settings

/** Lets voice commands 91-100 control the background assistant. */
class DefaultControl(private val ctx: Context, private val settings: Settings) : AssistantControl {

    private fun hasMic() =
        ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    override fun startBackground(): Reply {
        if (!hasMic()) return Reply("Please allow the microphone permission first.",
            "\u092a\u0939\u0932\u0947 \u092e\u093e\u0907\u0915\u094d\u0930\u094b\u092b\u094b\u0928 " +
                "\u0915\u0940 \u0905\u0928\u0941\u092e\u0924\u093f \u0926\u0940\u091c\u093f\u090f\u0964",
                "\u0aaa\u0ab9\u0ac7\u0ab2\u0abe \u0aae\u0abe\u0a87\u0a95\u0acd\u0ab0\u0acb\u0aab\u0acb\u0aa8" +
                    "\u0aa8\u0ac0" +
                " \u0aaa\u0ab0\u0ab5\u0abe\u0aa8\u0a97\u0ac0 \u0a86\u0aaa\u0acb.")
        settings.setWake(true)
        val s = WakeWordService.instance
        return if (s != null) {
            s.resume()
            Reply("The background assistant is running.",
                "\u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 \u0905\u0938\u093f\u0938\u094d" +
                "\u091f\u0947" +
                    "\u0902\u091f \u091a\u0932 \u0930\u0939\u0940 \u0939\u0948\u0964",
                    "\u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0\u0abe\u0a89\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8" +
                        "\u0acd\u0a9f" +
                    "\u0aa8\u0acd\u0a9f \u0a9a\u0abe\u0ab2\u0ac1 \u0a9b\u0ac7.")
        } else if (AssistantBus.appVisible) {
            WakeWordService.start(ctx)
            Reply("Starting the background assistant.",
                "\u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 \u0905\u0938\u093f\u0938\u094d" +
                "\u091f\u0947" +
                    "\u0902\u091f \u0936\u0941\u0930\u0942 \u0915\u0930 \u0930\u0939\u0940 " +
                        "\u0939\u0942\u0901\u0964",
                        "\u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0\u0abe\u0a89\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8" +
                        "\u0acd\u0a9f" +
                    "\u0aa8\u0acd\u0a9f \u0ab6\u0ab0\u0ac2 \u0a95\u0ab0\u0ac1\u0a82 \u0a9b\u0ac1\u0a82.")
        } else Reply(
            "Android only lets me start the microphone service while KD AI is open. Please " +
                    "open the app and try again.",
            "Android \u092e\u093e\u0907\u0915\u094d\u0930\u094b\u092b\u094b\u0928 \u0938\u0930\u094d\u0935" +
                "\u093f" +
                    "\u0938 \u0938\u093f\u0930\u094d\u092b \u0924\u092c \u0936\u0941\u0930\u0942 " +
                    "\u0915\u0930\u0928\u0947 \u0926\u0947\u0924\u093e \u0939\u0948 \u091c\u092c " +
                    "\u0910\u092a \u0916\u0941\u0932\u093e \u0939\u094b\u0964 \u0915\u0943\u092a\u092f\u093e " +
                    "\u0910\u092a \u0916\u094b\u0932\u0947\u0902\u0964",
            "Android \u0aae\u0abe\u0a87\u0a95\u0acd\u0ab0\u0acb\u0aab\u0acb\u0aa8 \u0ab8\u0ab0\u0acd\u0ab5" +
                "\u0abf" +
                    "\u0ab8 \u0aab\u0a95\u0acd\u0aa4 \u0a8f\u0aaa \u0a96\u0ac1\u0ab2\u0acd\u0ab2\u0ac0 " +
                    "\u0ab9\u0acb\u0aaf \u0aa4\u0acd\u0aaf\u0abe\u0ab0\u0ac7 \u0ab6\u0ab0\u0ac2 " +
                    "\u0a95\u0ab0\u0ab5\u0abe \u0aa6\u0ac7 \u0a9b\u0ac7. \u0a95\u0ac3\u0aaa\u0abe " +
                    "\u0a95\u0ab0\u0ac0\u0aa8\u0ac7 \u0a8f\u0aaa \u0a96\u0acb\u0ab2\u0acb."
        )
    }

    override fun stopBackground(): Reply {
        settings.setWake(false)
        val s = WakeWordService.instance
        if (s == null) return Reply("The background assistant is not running.",
            "\u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 \u0905\u0938\u093f\u0938\u094d" +
            "\u091f\u0947" +
                "\u0902\u091f \u091a\u0932 \u0928\u0939\u0940\u0902 \u0930\u0939\u0940\u0964",
                "\u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0\u0abe\u0a89\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8" +
                    "\u0acd\u0a9f" +
                "\u0aa8\u0acd\u0a9f \u0a9a\u0abe\u0ab2\u0ac1 \u0aa8\u0aa5\u0ac0.")
        s.shutdownAfterSpeech()
        return Reply("Stopping the background assistant. Goodbye.",
            "\u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 \u0905\u0938\u093f\u0938\u094d" +
            "\u091f\u0947" +
                "\u0902\u091f \u092c\u0902\u0926 \u0915\u0930 \u0930\u0939\u0940 \u0939\u0942\u0901\u0964" +
                    " " +
                "\u0905\u0932\u0935\u093f\u0926\u093e\u0964",
                "\u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0\u0abe\u0a89\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8" +
                    "\u0acd\u0a9f" +
                "\u0aa8\u0acd\u0a9f \u0aac\u0a82\u0aa7 \u0a95\u0ab0\u0ac1\u0a82 \u0a9b\u0ac1\u0a82. " +
                "\u0a86\u0ab5\u0a9c\u0acb.")
    }

    override fun setWake(on: Boolean): Reply {
        settings.setWake(on)
        val s = WakeWordService.instance
        return if (on) {
            if (s != null) s.resume()
            else if (AssistantBus.appVisible && hasMic()) WakeWordService.start(ctx)
            Reply("Wake word is on. Say Hey KD or Hello KD.",
                "\u0935\u0947\u0915 \u0935\u0930\u094d\u0921 \u091a\u093e\u0932\u0942\u0964 " +
                    "\u0939\u0947 \u0915\u0947\u0921\u0940 \u092f\u093e \u0939\u0947\u0932\u094b " +
                    "\u0915\u0947\u0921\u0940 \u092c\u094b\u0932\u093f\u090f\u0964",
                    "\u0ab5\u0ac7\u0a95 \u0ab5\u0ab0\u0acd\u0aa1 \u0a9a\u0abe\u0ab2\u0ac1. " +
                        "\u0ab9\u0ac7 " +
                    "\u0a95\u0ac7\u0aa1\u0ac0 \u0a85\u0aa5\u0ab5\u0abe \u0ab9\u0ac7\u0ab2\u0acb " +
                    "\u0a95\u0ac7\u0aa1\u0ac0 \u0aac\u0acb\u0ab2\u0acb.")
        } else {
            s?.pauseAfterSpeech("Wake word is off")
            Reply(
                "Wake word is off.",
                "\u0935\u0947\u0915 \u0935\u0930\u094d\u0921 \u092c\u0902\u0926\u0964",
                "\u0ab5\u0ac7\u0a95 \u0ab5\u0ab0\u0acd\u0aa1 \u0aac\u0a82\u0aa7.")
        }
    }

    override fun setContinuous(on: Boolean): Reply {
        val s = WakeWordService.instance
        if (s == null) return Reply("Continuous listening works while the background assistant is running.",
            "\u0932\u0917\u093e\u0924\u093e\u0930 \u0938\u0941\u0928\u0928\u093e \u0924\u092c " +
                    "\u091a\u0932\u0924\u093e \u0939\u0948 \u091c\u092c \u092c\u0948\u0915\u0917\u094d\u0930\u093e" +
                        "\u0909" +
                    "\u0902\u0921 \u0905\u0938\u093f\u0938\u094d\u091f\u0947\u0902\u091f \u091a\u0932 " +
                    "\u0930\u0939\u0940 \u0939\u094b\u0964",
                    "\u0ab8\u0aa4\u0aa4 \u0ab8\u0abe\u0a82\u0aad\u0ab3\u0ab5\u0ac1\u0a82 \u0aac\u0ac7\u0a95\u0a97" +
                        "\u0acd" +
                    "\u0ab0\u0abe\u0a89\u0aa8\u0acd\u0aa1 \u0a86\u0ab8\u0abf\u0ab8\u0acd\u0a9f\u0aa8\u0acd\u0a9f" +
                        " " +
                    "\u0a9a\u0abe\u0ab2\u0ac1 \u0ab9\u0acb\u0aaf \u0aa4\u0acd\u0aaf\u0abe\u0ab0\u0ac7 " +
                    "\u0a9a\u0abe\u0ab2\u0ac7 \u0a9b\u0ac7.")
        s.setContinuous(on)
        return if (on) Reply("Continuous listening is on. Say stop listening to end it.",
            "\u0932\u0917\u093e\u0924\u093e\u0930 \u0938\u0941\u0928\u0928\u093e \u091a\u093e\u0932\u0942" +
            "\u0964" +
                " \u0930\u094b\u0915\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f \u0938\u0941\u0928\u0928" +
                    "\u093e " +
                "\u092c\u0902\u0926 \u0915\u0930\u094b \u092c\u094b\u0932\u093f\u090f\u0964",
                "\u0ab8\u0aa4\u0aa4 \u0ab8\u0abe\u0a82\u0aad\u0ab3\u0ab5\u0ac1\u0a82 \u0a9a\u0abe\u0ab2\u0ac1" +
                    ". " +
                "\u0aac\u0a82\u0aa7 \u0a95\u0ab0\u0ab5\u0abe \u0ab8\u0abe\u0a82\u0aad\u0ab3\u0ab5\u0abe\u0aa8" +
                    "\u0ac1" +
                "\u0a82 \u0aac\u0a82\u0aa7 \u0a95\u0ab0\u0acb \u0aac\u0acb\u0ab2\u0acb.")
        else Reply(
            "Continuous listening is off.",
            "\u0932\u0917\u093e\u0924\u093e\u0930 \u0938\u0941\u0928\u0928\u093e \u092c\u0902\u0926\u0964",
            "\u0ab8\u0aa4\u0aa4 \u0ab8\u0abe\u0a82\u0aad\u0ab3\u0ab5\u0ac1\u0a82 \u0aac\u0a82\u0aa7.")
    }

    override fun sleep(): Reply {
        val s = WakeWordService.instance
            ?: return Reply("I am not running in the background.",
                "\u092e\u0948\u0902 \u092c\u0948\u0915\u0917\u094d\u0930\u093e\u0909\u0902\u0921 " +
                    "\u092e\u0947\u0902 \u0928\u0939\u0940\u0902 \u091a\u0932 \u0930\u0939\u0940\u0964",
                    "\u0ab9\u0ac1\u0a82 \u0aac\u0ac7\u0a95\u0a97\u0acd\u0ab0\u0abe\u0a89\u0aa8\u0acd\u0aa1\u0aae" +
                        "\u0abe\u0a82" +
                    " \u0a9a\u0abe\u0ab2\u0aa4\u0ac0 \u0aa8\u0aa5\u0ac0.")
        s.pauseAfterSpeech("Sleeping")
        return Reply("Going to sleep. Tap Resume in the notification when you need me.",
            "\u0938\u094b \u0930\u0939\u0940 \u0939\u0942\u0901\u0964 \u091c\u0930\u0942\u0930\u0924 " +
                    "\u0939\u094b \u0924\u094b \u0928\u094b\u091f\u093f\u092b\u093f\u0915\u0947\u0936\u0928 " +
                    "\u092e\u0947\u0902 \u0930\u093f\u091c\u094d\u092f\u0942\u092e \u0926\u092c\u093e\u0907\u090f" +
                        "\u0964",
                        "\u0ab8\u0ac2\u0a88 \u0a9c\u0abe\u0a89\u0a82 \u0a9b\u0ac1\u0a82. \u0a9c\u0ab0\u0ac2\u0ab0" +
                        " " +
                    "\u0ab9\u0acb\u0aaf \u0aa4\u0acb \u0aa8\u0acb\u0a9f\u0abf\u0aab\u0abf\u0a95\u0ac7\u0ab6\u0aa8" +
                        "\u0aae" +
                    "\u0abe\u0a82 \u0ab0\u0abf\u0a9d\u0acd\u0aaf\u0ac1\u0aae \u0aa6\u0aac\u0abe\u0ab5\u0acb.")
    }

    override fun repeatLast(): Reply {
        val t = AssistantBus.lastAnswer
        return if (t.isBlank()) Reply("I have nothing to repeat yet.",
            "\u0926\u094b\u0939\u0930\u093e\u0928\u0947 \u0915\u0947 \u0932\u093f\u090f " +
                "\u0905\u092d\u0940 \u0915\u0941\u091b \u0928\u0939\u0940\u0902 \u0939\u0948\u0964",
                "\u0aab\u0ab0\u0ac0 \u0aac\u0acb\u0ab2\u0ab5\u0abe \u0aae\u0abe\u0a9f\u0ac7 " +
                "\u0ab9\u0a9c\u0ac1 \u0a95\u0a82\u0a88 \u0aa8\u0aa5\u0ac0.")
        else Reply(t, t, t)
    }
}
