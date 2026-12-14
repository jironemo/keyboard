package com.onebutton.keyboard

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/**
 * Companion setup, sandbox test pad, and preferences for the 1-button keyboard.
 */
class MainActivity : Activity() {

    private lateinit var enabledStatusBadge: TextView
    private lateinit var activeStatusBadge: TextView
    private lateinit var sandboxEditText: EditText

    private var config: KeyboardConfig = KeyboardConfig()
    private var suppressListeners = false

    private lateinit var appendSpaceSwitch: Switch
    private lateinit var hapticsSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        config = KeyboardPrefs.load(this)
        setContentView(buildContentView())
        bindConfigToUi()
        refreshImeStatuses()
    }

    override fun onResume() {
        super.onResume()
        refreshImeStatuses()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            refreshImeStatuses()
        }
    }

    private fun buildContentView(): View {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(0xFF0B0E14.toInt())
            isFillViewport = true
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(24), dp(16), dp(36))
        }
        scroll.setOnApplyWindowInsetsListener { _, insets ->
            val (topInset, bottomInset) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                bars.top to bars.bottom
            } else {
                @Suppress("DEPRECATION")
                insets.systemWindowInsetTop to insets.systemWindowInsetBottom
            }
            container.setPadding(dp(16), dp(16) + topInset, dp(16), dp(24) + bottomInset)
            insets
        }

        container.addView(TextView(this).apply {
            text = "OneButton Keyboard"
            textSize = 26f
            setTextColor(0xFFF8FAFC.toInt())
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        })
        container.addView(TextView(this).apply {
            text = "1 button (\"${KeyboardConfig.BUTTON_LABEL}\"). Types \"${KeyboardConfig.PHRASE}\"."
            textSize = 14f
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, dp(4), 0, dp(16))
        })

        // 1. Setup Card
        val setupCard = createCard()
        setupCard.addView(sectionTitle("1. Enable & Select Keyboard"))

        enabledStatusBadge = statusRow(setupCard, "System Keyboard Enabled:")
        setupCard.addView(primaryButton("Open Android Keyboard Settings") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })

        activeStatusBadge = statusRow(setupCard, "Currently Active Keyboard:")
        setupCard.addView(secondaryButton("Switch Active Keyboard") {
            val imm = getSystemService(InputMethodManager::class.java)
            imm?.showInputMethodPicker()
        })
        container.addView(setupCard, cardLayoutParams())

        // 2. Sandbox Test Pad
        val testCard = createCard()
        testCard.addView(sectionTitle("2. Test Sandbox"))
        testCard.addView(TextView(this).apply {
            text = "Tap the field below after selecting OneButton Keyboard to test the 1-button keyboard."
            textSize = 12.5f
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, 0, 0, dp(8))
        })
        sandboxEditText = EditText(this).apply {
            hint = "Tap here to type ${KeyboardConfig.PHRASE}..."
            setHintTextColor(0xFF64748B.toInt())
            setTextColor(0xFFF1F5F9.toInt())
            textSize = 15f
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            background = roundedBox(0xFF0E131D.toInt(), 0xFF2B3A55.toInt(), 12)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        testCard.addView(sandboxEditText)
        testCard.addView(secondaryButton("Clear Test Box") {
            sandboxEditText.setText("")
        }.apply {
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = dp(8)
            layoutParams = lp
        })
        container.addView(testCard, cardLayoutParams())

        // 3. Preferences Card
        val settingsCard = createCard()
        settingsCard.addView(sectionTitle("3. Options"))

        appendSpaceSwitch = addSwitch(settingsCard, "Append space after typing") { checked ->
            updateConfig(config.copy(appendSpace = checked))
        }
        hapticsSwitch = addSwitch(settingsCard, "Haptic feedback on press") { checked ->
            updateConfig(config.copy(hapticsEnabled = checked))
        }
        container.addView(settingsCard, cardLayoutParams())

        scroll.addView(container)
        return scroll
    }

    private fun bindConfigToUi() {
        suppressListeners = true
        appendSpaceSwitch.isChecked = config.appendSpace
        hapticsSwitch.isChecked = config.hapticsEnabled
        suppressListeners = false
    }

    private fun updateConfig(newConfig: KeyboardConfig) {
        config = newConfig
        KeyboardPrefs.save(this, newConfig)
    }

    private fun refreshImeStatuses() {
        val imm = getSystemService(InputMethodManager::class.java)
        val ourComponent = ComponentName(this, OneButtonImeService::class.java).flattenToShortString()
        val isEnabled = imm?.enabledInputMethodList?.any {
            it.packageName == packageName || it.id == ourComponent
        } == true

        val defaultIme = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        val isActive = defaultIme == ourComponent || defaultIme.startsWith("$packageName/")

        enabledStatusBadge.text = if (isEnabled) "Enabled ✓" else "Not Enabled"
        enabledStatusBadge.setTextColor(if (isEnabled) 0xFF34D399.toInt() else 0xFFFBBF24.toInt())

        activeStatusBadge.text = if (isActive) "Active ✓" else "Not Selected"
        activeStatusBadge.setTextColor(if (isActive) 0xFF34D399.toInt() else 0xFFFBBF24.toInt())
    }

    private fun createCard(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBox(0xFF151C28.toInt(), 0xFF263349.toInt(), 16)
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }

    private fun cardLayoutParams(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(14)
        }

    private fun sectionTitle(title: String): TextView = TextView(this).apply {
        text = title
        textSize = 16.5f
        setTextColor(0xFFF8FAFC.toInt())
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setPadding(0, 0, 0, dp(10))
    }

    private fun statusRow(parent: LinearLayout, label: String): TextView {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, dp(6))
        }
        row.addView(TextView(this).apply {
            text = label
            textSize = 13.5f
            setTextColor(0xFFCBD5E1.toInt())
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val badge = TextView(this).apply {
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        row.addView(badge)
        parent.addView(row)
        return badge
    }

    private fun addSwitch(parent: LinearLayout, label: String, onToggle: (Boolean) -> Unit): Switch {
        val sw = Switch(this).apply {
            text = label
            textSize = 14f
            setTextColor(0xFFE2E8F0.toInt())
            setPadding(0, dp(8), 0, dp(6))
            setOnCheckedChangeListener { _, isChecked ->
                if (!suppressListeners) {
                    onToggle(isChecked)
                }
            }
        }
        parent.addView(sw)
        return sw
    }

    private fun primaryButton(label: String, onClick: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 14f
        setTextColor(0xFFFFFFFF.toInt())
        background = roundedBox(0xFFE11D48.toInt(), 0xFFFB7185.toInt(), 10)
        setOnClickListener { onClick() }
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(8)
        layoutParams = lp
    }

    private fun secondaryButton(label: String, onClick: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 14f
        setTextColor(0xFFE2E8F0.toInt())
        background = roundedBox(0xFF1E293B.toInt(), 0xFF334155.toInt(), 10)
        setOnClickListener { onClick() }
    }

    private fun roundedBox(fillColor: Int, strokeColor: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp).toFloat()
            setColor(fillColor)
            setStroke(dp(1), strokeColor)
        }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()
}
