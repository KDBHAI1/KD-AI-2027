package com.kdai.assistant.commands

/** Safe calculator. Only numbers and + - * / % ( ) are accepted. */
object Calc {
    private val wordOps = listOf(
        Regex("\\bplus\\b") to "+",
        Regex("\\bminus\\b") to "-",
        Regex("\\b(times|multiplied by|into)\\b") to "*",
        Regex("\\b(divided by|by)\\b") to "/",
        Regex("(?<=\\d)\\s*x\\s*(?=\\d)") to "*"
    )
    private val scriptOps = listOf(
        "\u091c\u092e\u093e" to "+",
        "\u092a\u094d\u0932\u0938" to "+",
        "\u0aaa\u0acd\u0ab2\u0ab8" to "+",
        "\u0a89\u0aae\u0ac7\u0ab0\u0acb" to "+",
        "\u092e\u093e\u0907\u0928\u0938" to "-",
        "\u0918\u091f\u093e" to "-",
        "\u0aae\u0abe\u0a87\u0aa8\u0ab8" to "-",
        "\u0917\u0941\u0923\u093e" to "*",
        "\u0a97\u0ac1\u0aa3\u0abe" to "*",
        "\u0a97\u0ac1\u0aa3" to "*",
        "\u092d\u093e\u0917" to "/", "\u0aad\u0abe\u0a97" to "/"
    )

    fun normalize(s: String): String {
        var r = s.lowercase()
        for ((rx, op) in wordOps) r = rx.replace(r, op)
        for ((w, op) in scriptOps) r = r.replace(w, op)
        return r.replace("\u00d7", "*").replace("\u00f7", "/").replace(Regex("\\s+"), " ").trim()
    }

    fun looksLikeMath(s: String): Boolean {
        val n = normalize(s)
        return Regex("^[0-9.+\\-*/%() ]+$").matches(n) &&
            Regex("[0-9]\\s*[+\\-*/%]\\s*[0-9(]").containsMatchIn(n)
    }

    fun eval(expr: String): Double? = try {
        val p = Parser(normalize(expr))
        val v = p.expr()
        p.skip()
        if (p.i == p.s.length && v.isFinite()) v else null
    } catch (e: Exception) {
        null
    }

    fun format(v: Double): String =
        if (v == Math.floor(v) && Math.abs(v) < 1e15) v.toLong().toString()
        else (Math.round(v * 1e6) / 1e6).toString()

    private class Parser(val s: String) {
        var i = 0
        fun skip() { while (i < s.length && s[i] == ' ') i++ }
        fun expr(): Double {
            var v = term()
            while (true) {
                skip()
                if (i < s.length && (s[i] == '+' || s[i] == '-')) {
                    val op = s[i++]
                    val r = term()
                    v = if (op == '+') v + r else v - r
                } else return v
            }
        }
        fun term(): Double {
            var v = factor()
            while (true) {
                skip()
                if (i < s.length && (s[i] == '*' || s[i] == '/' || s[i] == '%')) {
                    val op = s[i++]
                    val r = factor()
                    v = when (op) { '*' -> v * r; '/' -> v / r; else -> v % r }
                } else return v
            }
        }
        fun factor(): Double {
            skip()
            if (i < s.length && s[i] == '-') { i++; return -factor() }
            if (i < s.length && s[i] == '(') {
                i++
                val v = expr()
                skip()
                if (i < s.length && s[i] == ')') i++ else throw IllegalArgumentException("paren")
                return v
            }
            val st = i
            while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
            if (st == i) throw IllegalArgumentException("number")
            return s.substring(st, i).toDouble()
        }
    }
}
