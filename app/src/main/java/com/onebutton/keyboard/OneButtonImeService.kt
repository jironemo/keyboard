package com.onebutton.keyboard

import android.content.SharedPreferences
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout

/**
 * Android InputMethodService with strictly one button that types "ဂျီရို့ကိုချစ်တယ်".
 */
class OneButtonImeService : InputMethodService(),
    SharedPreferences.OnSharedPreferenceChangeListener {

    private lateinit var monoButton: MonoButtonView
    private var config: KeyboardConfig = KeyboardConfig()

    override fun onCreate() {
        super.onCreate()
        config = KeyboardPrefs.load(this)
        KeyboardPrefs.prefs(this).registerOnSharedPreferenceChangeListener(this)
    }

    override fun onDestroy() {
        KeyboardPrefs.prefs(this).unregisterOnSharedPreferenceChangeListener(this)
        super.onDestroy()
    }

    override fun onCreateInputView(): View {
        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFF0E131D.toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnApplyWindowInsetsListener { v, insets ->
                val bottomInset = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    insets.getInsets(WindowInsets.Type.systemBars()).bottom
                } else {
                    @Suppress("DEPRECATION")
                    insets.systemWindowInsetBottom
                }
                v.setPadding(0, 0, 0, bottomInset)
                insets
            }
        }

        monoButton = MonoButtonView(this).apply {
            onButtonPressed = {
                commitPhrase()
            }
        }

        root.addView(
            monoButton,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        config = KeyboardPrefs.load(this)
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        config = KeyboardPrefs.load(this)
    }

    private fun commitPhrase() {
        val ic = currentInputConnection ?: return
        ic.commitText(config.textToCommit(), 1)
        if (::monoButton.isInitialized) {
            monoButton.triggerFlash()
        }
        vibrateTap()
    }

    @Suppress("DEPRECATION")
    private fun vibrateTap() {
        if (!config.hapticsEnabled) return
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            getSystemService(Vibrator::class.java)
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        vibrator.vibrate(VibrationEffect.createOneShot(18L, 140))
    }
}
