package com.kdai.assistant.commands

import android.content.Context
import android.content.Intent

/** Finds any launchable app on the phone by its name. */
object Apps {
    class AppInfo(val label: String, val pkg: String, val intent: Intent)

    private val alias = mapOf(
        "\u0935\u0949\u091f\u094d\u0938\u0910\u092a" to "whatsapp",
        "\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u090f\u092a" to "whatsapp",
        "\u0935\u094d\u0939\u093e\u091f\u094d\u0938\u0910\u092a" to "whatsapp",
        "\u0ab5\u0acb\u0a9f\u0acd\u0ab8\u0a8f\u0aaa" to "whatsapp",
        "\u092f\u0942\u091f\u094d\u092f\u0942\u092c" to "youtube",
        "\u0aaf\u0ac1\u0a9f\u0acd\u0aaf\u0ac1\u0aac" to "youtube",
        "\u0907\u0902\u0938\u094d\u091f\u093e\u0917\u094d\u0930\u093e\u092e" to "instagram",
        "\u0a87\u0aa8\u0acd\u0ab8\u0acd\u0a9f\u0abe\u0a97\u0acd\u0ab0\u0abe\u0aae" to "instagram",
        "\u092b\u0947\u0938\u092c\u0941\u0915" to "facebook",
        "\u0aab\u0ac7\u0ab8\u0aac\u0ac1\u0a95" to "facebook",
        "\u091f\u0947\u0932\u0940\u0917\u094d\u0930\u093e\u092e" to "telegram",
        "\u091c\u0940\u092e\u0947\u0932" to "gmail",
        "\u0a9c\u0ac0\u0aae\u0ac7\u0ab2" to "gmail",
        "\u0915\u094d\u0930\u094b\u092e" to "chrome",
        "\u0a95\u0acd\u0ab0\u0acb\u0aae" to "chrome",
        "\u0915\u0948\u092e\u0930\u093e" to "camera",
        "\u0a95\u0ac7\u0aae\u0ac7\u0ab0\u0abe" to "camera",
        "\u0917\u0948\u0932\u0930\u0940" to "gallery",
        "\u0a97\u0ac7\u0ab2\u0ac7\u0ab0\u0ac0" to "gallery",
        "\u092e\u0948\u092a" to "maps",
        "\u0aae\u0ac7\u0aaa" to "maps",
        "\u0938\u094d\u092a\u0949\u091f\u093f\u092b\u093e\u0907" to "spotify",
        "\u092a\u0947\u091f\u0940\u090f\u092e" to "paytm",
        "\u092b\u094b\u0928\u092a\u0947" to "phonepe",
        "\u0905\u092e\u0947\u091c\u093c\u0928" to "amazon",
        "\u0905\u092e\u0947\u091c\u093c\u0949\u0928" to "amazon",
        "\u092b\u094d\u0932\u093f\u092a\u0915\u093e\u0930\u094d\u091f" to "flipkart",
        "\u0928\u0947\u091f\u092b\u094d\u0932\u093f\u0915\u094d\u0938" to "netflix",
        "\u0938\u094d\u0928\u0948\u092a\u091a\u0948\u091f" to "snapchat",
        "\u0915\u0948\u0932\u0915\u0941\u0932\u0947\u091f\u0930" to "calculator",
        "\u0918\u0921\u093c\u0940" to "clock"
    )

    fun resolveAlias(q: String): String {
        val s = q.trim().lowercase()
        return alias[s] ?: s
    }

    @Suppress("DEPRECATION")
    fun find(ctx: Context, query: String): AppInfo? {
        val q = resolveAlias(query).replace(" ", "")
        if (q.isEmpty()) return null
        val pm = ctx.packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        var best: AppInfo? = null
        var bestScore = 0
        for (ri in pm.queryIntentActivities(main, 0)) {
            val label = ri.loadLabel(pm).toString()
            val l = label.lowercase().replace(" ", "")
            val score = when {
                l == q -> 100
                l.startsWith(q) -> 80
                l.contains(q) -> 60
                q.contains(l) && l.length >= 4 -> 40
                else -> 0
            }
            if (score > bestScore) {
                val launch = pm.getLaunchIntentForPackage(ri.activityInfo.packageName) ?: continue
                bestScore = score
                best = AppInfo(label, ri.activityInfo.packageName, launch)
            }
        }
        return best
    }
}
