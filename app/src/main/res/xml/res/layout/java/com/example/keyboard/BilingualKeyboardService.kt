package com.example.keyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class BilingualKeyboardService : InputMethodService() {

    private var isSinhalaMode = false
    private val singlishBuffer = StringBuilder()
    private var tvBuffer: TextView? = null
    private var btnMode: Button? = null

    private val rows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    private val singlishMap = mapOf(
        "ama" to "අම",
        "amma" to "අම්මා",
        "ai" to "අයි",
        "aye" to "ආයේ",
        "api" to "අපි",
        "eka" to "එක",
        "oba" to "ඔබ",
        "ka" to "ක",
        "ki" to "කි",
        "ku" to "කු",
        "ko" to "කො",
        "ga" to "ග",
        "ta" to "ත",
        "da" to "ද",
        "na" to "න",
        "pa" to "ප",
        "ba" to "බ",
        "ma" to "ම",
        "ya" to "ය",
        "ra" to "ර",
        "la" to "ල",
        "va" to "ව",
        "wa" to "ව",
        "sa" to "ස",
        "ha" to "හ",
        "a" to "අ",
        "aa" to "ආ",
        "i" to "ඉ",
        "ee" to "ඊ",
        "u" to "උ",
        "oo" to "ඌ",
        "e" to "එ",
        "o" to "ඔ"
    )

    override fun onCreateInputView(): View {
        val root = layoutInflater.inflate(R.layout.keyboard_view, null)
        tvBuffer = root.findViewById(R.id.tvBuffer)
        btnMode = root.findViewById(R.id.btnMode)
        val rowsContainer = root.findViewById<LinearLayout>(R.id.rowsContainer)

        btnMode?.setOnClickListener {
            flushBuffer()
            isSinhalaMode = !isSinhalaMode
            updateModeUi()
        }

        root.findViewById<Button>(R.id.btnBackspace).setOnClickListener {
            if (singlishBuffer.isNotEmpty()) {
                singlishBuffer.deleteCharAt(singlishBuffer.length - 1)
                updateBufferUi()
            } else {
                currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
            }
        }

        root.findViewById<Button>(R.id.btnSpace).setOnClickListener {
            flushBuffer()
            currentInputConnection?.commitText(" ", 1)
        }

        root.findViewById<Button>(R.id.btnEnter).setOnClickListener {
            flushBuffer()
            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }

        buildKeys(rowsContainer)
        updateModeUi()
        return root
    }

    private fun buildKeys(container: LinearLayout) {
        container.removeAllViews()
        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 4
                    bottomMargin = 4
                }
                orientation = LinearLayout.HORIZONTAL
            }

            for (key in row) {
                val button = Button(this).apply {
                    text = key
                    textSize = 15f
                    setTextColor(0xFFFFFFFF.toInt())
                    setBackgroundColor(0xFF444444.toInt())
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1f
                    ).apply {
                        marginStart = 2
                        marginEnd = 2
                    }
                    setOnClickListener { onKeyPressed(key) }
                }
                rowLayout.addView(button)
            }
            container.addView(rowLayout)
        }
    }

    private fun onKeyPressed(key: String) {
        if (!isSinhalaMode) {
            currentInputConnection?.commitText(key, 1)
            return
        }
        singlishBuffer.append(key)
        updateBufferUi()
    }

    private fun flushBuffer() {
        if (singlishBuffer.isEmpty()) return
        val raw = singlishBuffer.toString().lowercase()
        val converted = convertSinglish(raw)
        currentInputConnection?.commitText(converted, 1)
        singlishBuffer.clear()
        updateBufferUi()
    }

    private fun convertSinglish(input: String): String {
        val result = StringBuilder()
        var i = 0
        while (i < input.length) {
            var matched: String? = null
            var matchedLen = 0
            for (len in 4 downTo 1) {
                if (i + len <= input.length) {
                    val sub = input.substring(i, i + len)
                    val mapped = singlishMap[sub]
                    if (mapped != null) {
                        matched = mapped
                        matchedLen = len
                        break
                    }
                }
            }
            if (matched != null) {
                result.append(matched)
                i += matchedLen
            } else {
                result.append(input[i])
                i += 1
            }
        }
        return result.toString()
    }

    private fun updateBufferUi() {
        tvBuffer?.text = singlishBuffer.toString()
    }

    private fun updateModeUi() {
        btnMode?.text = if (isSinhalaMode) "සිං" else "EN"
    }
}
