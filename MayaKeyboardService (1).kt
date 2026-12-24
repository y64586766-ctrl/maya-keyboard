package com.maya.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MayaKeyboardService : InputMethodService() {
    private enum class Panel { KEYS, NUMBERS, EMOJI, THEMES }

    private lateinit var root: LinearLayout
    private lateinit var toolbar: LinearLayout
    private lateinit var content: LinearLayout
    private var panel = Panel.KEYS
    private var language = "EN"
    private var lastBase: Char? = null
    private var emojiPage = 0
    private var emojiCategory = "All"
    private var themeCategory = "All"
    private var shift = false
    private var keyTextScale = 1.0f
    private var keyHeightScale = 1.0f
    private var activeTheme = ThemeCatalog.all.first()
    private val prefs by lazy { getSharedPreferences("maya_keyboard", MODE_PRIVATE) }
    private val favorites: MutableList<String> by lazy {
        prefs.getString("favorites", "😀,😂,🥰,😍,🙏,❤️,🔥,✨,👍,🥳")!!
            .split(",").filter { it.isNotBlank() }.take(10).toMutableList()
    }
    private val emojis: List<String> by lazy {
        runCatching { assets.open("emojis.txt").bufferedReader().use { it.readLines().filter { line -> line.isNotBlank() } } }
            .getOrElse { listOf("😀", "😂", "🥰", "😍", "🙏", "❤️", "🔥", "✨", "👍", "🥳") }
    }

    override fun onCreateInputView(): View {
        loadTheme()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(7))
            minimumHeight = dp(270)
        }
        toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(toolbar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(42)))
        root.addView(content, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        renderAll()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lastBase = null
        if (::root.isInitialized) renderAll()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    private fun loadTheme() {
        val id = prefs.getString("theme", "nature_1")
        activeTheme = ThemeCatalog.all.firstOrNull { it.id == id } ?: ThemeCatalog.all.first()
        keyTextScale = prefs.getFloat("key_text_scale", 1.0f).coerceIn(0.8f, 1.35f)
        keyHeightScale = prefs.getFloat("key_height_scale", 1.0f).coerceIn(0.85f, 1.2f)
    }

    private fun saveTheme(theme: KeyboardTheme) {
        activeTheme = theme
        prefs.edit().putString("theme", theme.id).apply()
        renderAll()
    }

    private fun renderAll() {
        val wallpaper = activeTheme.wallpaperRes
        root.background = if (wallpaper != null) getDrawable(wallpaper)
            else shape(activeTheme.background, activeTheme.accent, 0)
        renderToolbar()
        content.removeAllViews()
        when (panel) {
            Panel.KEYS -> renderKeys()
            Panel.NUMBERS -> renderNumbers()
            Panel.EMOJI -> renderEmoji()
            Panel.THEMES -> renderThemes()
        }
    }

    private fun renderToolbar() {
        toolbar.removeAllViews()
        toolbar.addView(tool("MAYA", false) { panel = Panel.KEYS; renderAll() }, weightParams(1.1f))
        toolbar.addView(tool(language, true) {
            language = if (language == "EN") "AM" else "EN"
            panel = Panel.KEYS
            shift = false
            renderAll()
        }, weightParams(0.8f))
        toolbar.addView(tool("☺", panel == Panel.EMOJI) { panel = if (panel == Panel.EMOJI) Panel.KEYS else Panel.EMOJI; renderAll() }, weightParams(0.8f))
        toolbar.addView(tool("123", panel == Panel.NUMBERS) { panel = if (panel == Panel.NUMBERS) Panel.KEYS else Panel.NUMBERS; renderAll() }, weightParams(0.8f))
        toolbar.addView(tool("🎨", panel == Panel.THEMES) { panel = if (panel == Panel.THEMES) Panel.KEYS else Panel.THEMES; renderAll() }, weightParams(0.8f))
    }

    private fun tool(label: String, selected: Boolean, action: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = if (label == "MAYA") 12f else 15f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(if (selected) Color.BLACK else activeTheme.text)
        background = shape(if (selected) activeTheme.accent else activeTheme.key, activeTheme.accent, 10)
        isClickable = true
        isFocusable = true
        setOnClickListener { action() }
        contentDescription = label
    }

    private fun renderKeys() {
        if (language == "EN") {
            addKeyRow("1234567890".map { it.toString() })
            letterRow("qwertyuiop", listOf("@", "#", "€", "\\", "^", "&", "*", "(", ")", "!"))
            letterRow("asdfghjkl", listOf("`", "[", "]", "{", "}", "<", ">", "^", "¡"), side = 0.5f)
            val third = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            addKey(third, "⇧", 1.5f) { shift = !shift; renderAll() }
            val hints = listOf(";", "%", "$", "~", "+", "-", "=")
            "zxcvbnm".forEachIndexed { i, ch -> addLetter(third, ch, hints[i]) }
            addKey(third, "⌫", 1.5f) { pressKey("⌫") }
            addRow(third)
            bottomRow(listOf("?123", "ሀለ", ",", "English", ".", "↵"), listOf(1.3f, 1.1f, 0.9f, 3.6f, 0.9f, 1.6f))
        } else {
            val base = lastBase
            if (base == null) {
                addKeyRow(listOf("፡", "።", "፣", "፤", "፥", "፦", "፧", "፨", "?"))
            } else {
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                forms(base).forEach { form ->
                    addKey(row, form.toString(), 1f, accent = true) {
                        currentInputConnection?.deleteSurroundingText(1, 0)
                        currentInputConnection?.commitText(form.toString(), 1)
                        lastBase = null
                        renderAll()
                    }
                }
                addRow(row)
            }
            fidelRow("ሀለሐመሠረሰሸቀበቨ")
            fidelRow("ተቸየነኘአከኸወዘዠ")
            val fourth = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            addKey(fourth, "።", 1.2f) { pressKey("።") }
            "ደጀገጠጨጰጸፈ".forEach { addFidel(fourth, it) }
            addKey(fourth, "⌫", 1.5f) { pressKey("⌫") }
            addRow(fourth)
            val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            addKey(bottom, "?123", 1.4f) { pressKey("?123") }
            addKey(bottom, "AB", 1.1f) { pressKey("EN") }
            addFidel(bottom, 'ፀ')
            addFidel(bottom, 'ፐ')
            addKey(bottom, "አማርኛ", 3f) { pressKey("Space") }
            addFidel(bottom, 'ዐ')
            addFidel(bottom, 'ኀ')
            addKey(bottom, "↵", 1.5f) { pressKey("↵") }
            addRow(bottom)
        }
    }

    private fun renderNumbers() {
        val quick = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        favorites.take(9).forEach { emoji -> addKey(quick, emoji, 1f) { pressKey(emoji) } }
        addKey(quick, "☺", 1f) { pressKey("☺") }
        addRow(quick)
        addKeyRow(listOf("#", "(", ")", "-", "_", "1", "2", "3", "?"))
        addKeyRow(listOf("@", "&", "$", "=", "+", "4", "5", "6", "!"))
        addKeyRow(listOf("%", "'", ";", ":", "/", "7", "8", "9", "⌫"))
        bottomRow(listOf("ABC", "\"", "Space", "*", ",", "0", ".", "↵"), listOf(1f, 1f, 2f, 1f, 1f, 1f, 1f, 1f))
    }

    private fun forms(base: Char): List<Char> {
        val list = (0..6).map { base + it }.toMutableList()
        val labial = when (base) { 'ቀ' -> 'ቈ'; 'ከ' -> 'ኰ'; 'ገ' -> 'ጐ'; 'ኀ' -> 'ኈ'; else -> null }
        if (labial != null) listOf(0, 2, 3, 4, 5).forEach { list.add(labial + it) }
        else if (Character.isLetter(base + 7)) list.add(base + 7)
        return list
    }

    private fun renderEmoji() {
        val favoritesTitle = TextView(this).apply {
            text = "★ FAVORITES  •  Long-press an emoji to save it (max 10)"
            textSize = 11f
            setTextColor(activeTheme.accent)
            setPadding(dp(5), dp(5), dp(5), dp(4))
        }
        content.addView(favoritesTitle)
        val favScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val favRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        favorites.forEach { emoji -> favRow.addView(emojiButton(emoji, 0.82f), LinearLayout.LayoutParams(dp(39), dp(42))) }
        favScroll.addView(favRow)
        content.addView(favScroll, LinearLayout.LayoutParams(-1, dp(46)))

        val categoryScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("All", "Smileys", "Nature", "Food", "Sport", "Travel", "Objects", "Flags").forEach { category ->
            categoryRow.addView(tool(category, emojiCategory == category) {
                emojiCategory = category
                emojiPage = 0
                renderAll()
            }, LinearLayout.LayoutParams(dp(76), dp(31)).apply { setMargins(dp(2), dp(1), dp(2), dp(1)) })
        }
        categoryScroll.addView(categoryRow)
        content.addView(categoryScroll, LinearLayout.LayoutParams(-1, dp(34)))

        val filteredEmojis = filterEmojis(emojis)
        val pageSize = 96
        val totalPages = ((filteredEmojis.size + pageSize - 1) / pageSize).coerceAtLeast(1)
        emojiPage = emojiPage.coerceIn(0, totalPages - 1)
        val start = emojiPage * pageSize
        val current = filteredEmojis.drop(start).take(pageSize)
        val gridScroll = ScrollView(this).apply { isFillViewport = false }
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        current.chunked(8).forEach { rowItems ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            rowItems.forEach { emoji -> row.addView(emojiButton(emoji, 1f), weightParams(1f).apply { height = dp(37) }) }
            while (row.childCount < 8) row.addView(TextView(this), weightParams(1f))
            grid.addView(row, LinearLayout.LayoutParams(-1, dp(39)))
        }
        gridScroll.addView(grid)
        content.addView(gridScroll, LinearLayout.LayoutParams(-1, dp(140)))

        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        nav.addView(tool("◀", false) { emojiPage = (emojiPage - 1).coerceAtLeast(0); renderAll() }, weightParams(1f))
        nav.addView(TextView(this).apply {
            text = "${emojiPage + 1} / $totalPages   •   ${filteredEmojis.size} emoji"
            gravity = Gravity.CENTER
            setTextColor(activeTheme.text)
            textSize = 12f
        }, weightParams(3f))
        nav.addView(tool("▶", false) { emojiPage = (emojiPage + 1).coerceAtMost(totalPages - 1); renderAll() }, weightParams(1f))
        content.addView(nav, LinearLayout.LayoutParams(-1, dp(34)))
        bottomRow(listOf("ABC", "Space", "↵", "⌫"), listOf(1.2f, 4f, 1.2f, 1.2f))
    }

    private fun filterEmojis(source: List<String>): List<String> {
        if (emojiCategory == "All") return source
        return source.filter { emoji ->
            val cp = emoji.codePointAt(0)
            when (emojiCategory) {
                "Smileys" -> cp in 0x1F600..0x1F64F || cp in 0x1F910..0x1F92F || cp in 0x1F970..0x1F97A || cp in 0x1FAE0..0x1FAE8
                "Nature" -> cp in 0x1F300..0x1F32C || cp in 0x1F330..0x1F335 || cp in 0x1F337..0x1F349 || cp in 0x1F400..0x1F43F || cp in 0x1F980..0x1F9AE
                "Food" -> cp in 0x1F32D..0x1F37F || cp in 0x1F950..0x1F96B || cp in 0x1FAD0..0x1FAD9
                "Sport" -> cp in 0x1F3A0..0x1F3FF || cp in 0x1F947..0x1F94F || cp in 0x1F9E4..0x1F9ED
                "Travel" -> cp in 0x1F680..0x1F6FF || cp in 0x1F3D0..0x1F3DF
                "Objects" -> cp in 0x1F4A0..0x1F5FF || cp in 0x1F9F0..0x1F9FF || cp in 0x1FA70..0x1FAFF
                "Flags" -> cp in 0x1F1E6..0x1F1FF || cp in 0x1F3F4..0x1F3F4
                else -> true
            }
        }
    }

    private fun emojiButton(emoji: String, scale: Float): TextView = TextView(this).apply {
        text = emoji
        textSize = 24f * scale
        gravity = Gravity.CENTER
        setTextColor(activeTheme.text)
        background = shape(activeTheme.key, activeTheme.background, 8)
        isClickable = true
        setOnClickListener { currentInputConnection?.commitText(emoji, 1) }
        setOnLongClickListener {
            if (emoji in favorites) favorites.remove(emoji)
            else if (favorites.size < 10) favorites.add(0, emoji)
            else {
                favorites.removeAt(favorites.lastIndex)
                favorites.add(0, emoji)
            }
            prefs.edit().putString("favorites", favorites.joinToString(",")).apply()
            renderAll()
            true
        }
        contentDescription = "Emoji $emoji. Long press to add to favorites"
    }

    private fun renderThemes() {
        val title = TextView(this).apply {
            text = "105 THEMES  •  Choose your style"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(activeTheme.accent)
            setPadding(dp(5), dp(5), dp(5), dp(7))
        }
        content.addView(title)
        val sizeControls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        sizeControls.addView(tool("A−", false) { keyTextScale = (keyTextScale - 0.1f).coerceAtLeast(0.8f); prefs.edit().putFloat("key_text_scale", keyTextScale).apply(); renderAll() }, weightParams(1f))
        sizeControls.addView(TextView(this).apply { text = "Font"; gravity = Gravity.CENTER; setTextColor(activeTheme.text); textSize = 11f }, weightParams(1f))
        sizeControls.addView(tool("A+", false) { keyTextScale = (keyTextScale + 0.1f).coerceAtMost(1.35f); prefs.edit().putFloat("key_text_scale", keyTextScale).apply(); renderAll() }, weightParams(1f))
        sizeControls.addView(tool("−", false) { keyHeightScale = (keyHeightScale - 0.05f).coerceAtLeast(0.85f); prefs.edit().putFloat("key_height_scale", keyHeightScale).apply(); renderAll() }, weightParams(1f))
        sizeControls.addView(TextView(this).apply { text = "Key size"; gravity = Gravity.CENTER; setTextColor(activeTheme.text); textSize = 11f }, weightParams(1.3f))
        sizeControls.addView(tool("+", false) { keyHeightScale = (keyHeightScale + 0.05f).coerceAtMost(1.2f); prefs.edit().putFloat("key_height_scale", keyHeightScale).apply(); renderAll() }, weightParams(1f))
        content.addView(sizeControls, LinearLayout.LayoutParams(-1, dp(34)))
        val categories = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("All", "Nature", "Cars", "Football", "Extra").forEach { category ->
            categories.addView(tool(category, themeCategory == category) { themeCategory = category; renderAll() }, weightParams(1f))
        }
        content.addView(categories, LinearLayout.LayoutParams(-1, dp(37)))

        val filtered = if (themeCategory == "All") ThemeCatalog.all else ThemeCatalog.all.filter { it.category == themeCategory }
        val scroller = ScrollView(this)
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        filtered.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { theme ->
                val card = TextView(this).apply {
                    text = "${theme.icon}  ${theme.name}\nMAYA KEYBOARD"
                    textSize = 12f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(theme.text)
                    background = theme.wallpaperRes?.let { getDrawable(it) } ?: shape(theme.key, theme.accent, 13)
                    setShadowLayer(3f, 1f, 1f, Color.BLACK)
                    setPadding(dp(6), dp(5), dp(6), dp(5))
                    isClickable = true
                    setOnClickListener { panel = Panel.KEYS; saveTheme(theme) }
                }
                row.addView(card, LinearLayout.LayoutParams(0, dp(63), 1f).apply {
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                })
            }
            if (pair.size == 1) row.addView(TextView(this), LinearLayout.LayoutParams(0, dp(63), 1f))
            rows.addView(row)
        }
        scroller.addView(rows)
        content.addView(scroller, LinearLayout.LayoutParams(-1, dp(190)))
        content.addView(TextView(this).apply {
            text = "Selected: ${activeTheme.name}   •   ${ThemeCatalog.all.size} themes"
            textSize = 11f
            setTextColor(activeTheme.text)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }, LinearLayout.LayoutParams(-1, dp(23)))
    }

    private fun addKeyRow(labels: List<String>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        labels.forEach { label -> addKey(row, label, 1f) { pressKey(label) } }
        addRow(row)
    }

    private fun bottomRow(labels: List<String>, weights: List<Float>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        labels.forEachIndexed { i, label -> addKey(row, label, weights[i]) { pressKey(label) } }
        addRow(row)
    }

    private fun letterRow(letters: String, hints: List<String>, side: Float = 0f) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        if (side > 0f) row.addView(View(this), LinearLayout.LayoutParams(0, 1, side))
        letters.forEachIndexed { i, ch -> addLetter(row, ch, hints[i]) }
        if (side > 0f) row.addView(View(this), LinearLayout.LayoutParams(0, 1, side))
        addRow(row)
    }

    private fun addLetter(row: LinearLayout, ch: Char, hint: String) {
        val shown = if (shift) ch.uppercaseChar().toString() else ch.toString()
        val key = addKey(row, shown, 1f) { pressKey(ch.toString()) }
        val label = SpannableString(hint + "\n" + shown)
        label.setSpan(RelativeSizeSpan(0.5f), 0, hint.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        key.text = label
        key.setLineSpacing(0f, 0.85f)
        key.setOnLongClickListener { currentInputConnection?.commitText(hint, 1); true }
    }

    private fun fidelRow(letters: String) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        letters.forEach { addFidel(row, it) }
        addRow(row)
    }

    private fun addFidel(row: LinearLayout, ch: Char) {
        addKey(row, ch.toString(), 1f) {
            currentInputConnection?.commitText(ch.toString(), 1)
            lastBase = ch
            renderAll()
        }
    }

    private fun addKey(row: LinearLayout, label: String, weight: Float, accent: Boolean = false, action: () -> Unit): TextView {
        val key = TextView(this).apply {
            text = label
            textSize = if (label.length > 2) 12f * keyTextScale else 19f * keyTextScale
            gravity = Gravity.CENTER
            includeFontPadding = false
            setTextColor(if (accent || label in listOf("↵", "?123", "⌫", "⇧", "ABC", "AB", "ሀለ")) activeTheme.accent else activeTheme.text)
            background = shape(activeTheme.key, activeTheme.background, 7)
            isClickable = true
            setOnClickListener { action() }
        }
        if (label == "⌫") {
            val repeat = object : Runnable {
                override fun run() {
                    if (!key.isPressed || !key.isAttachedToWindow) return
                    pressDelete()
                    key.postDelayed(this, 60)
                }
            }
            key.setOnLongClickListener { key.post(repeat); true }
        }
        row.addView(key, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, weight).apply {
            setMargins(dp(2), dp(2), dp(2), dp(2))
        })
        return key
    }

    private fun addRow(row: LinearLayout) {
        content.addView(row, LinearLayout.LayoutParams(-1, dp((50 * keyHeightScale).toInt())))
    }

    private fun pressDelete() {
        if (android.os.Build.VERSION.SDK_INT >= 24) currentInputConnection?.deleteSurroundingTextInCodePoints(1, 0)
        else currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun pressKey(label: String) {
        val hadForms = lastBase != null
        lastBase = null
        when (label) {
            "⌫" -> {
                val selected = currentInputConnection?.getSelectedText(0)
                if (selected.isNullOrEmpty()) pressDelete() else currentInputConnection?.commitText("", 1)
            }
            "↵" -> {
                currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "Space", "English" -> currentInputConnection?.commitText(" ", 1)
            "?123" -> { panel = Panel.NUMBERS; renderAll(); return }
            "ABC" -> { panel = Panel.KEYS; renderAll(); return }
            "ሀለ" -> { language = "AM"; panel = Panel.KEYS; renderAll(); return }
            "EN" -> { language = "EN"; panel = Panel.KEYS; renderAll(); return }
            "☺" -> { panel = Panel.EMOJI; renderAll(); return }
            else -> {
                val output = if (shift && label.length == 1 && label[0] in 'a'..'z') label.uppercase() else label
                currentInputConnection?.commitText(output, 1)
                if (shift && panel == Panel.KEYS && language == "EN") { shift = false; renderAll() }
            }
        }
        if (hadForms && panel == Panel.KEYS) renderAll()
    }

    private fun shape(fill: Int, stroke: Int, radius: Int): GradientDrawable = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun weightParams(weight: Float) = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, weight).apply {
        setMargins(dp(2), dp(2), dp(2), dp(2))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
