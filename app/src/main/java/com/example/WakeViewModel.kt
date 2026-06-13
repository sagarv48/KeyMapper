package com.example

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.PowerManager
import android.os.SystemClock
import android.os.Vibrator
import android.os.VibratorManager
import android.os.VibrationEffect
import android.os.Build
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppAction(val displayName: String, val description: String) {
    WAKE_SCREEN("Wake Screen ON", "Turn the screen on"),
    SLEEP_SCREEN("Screen Sleep", "Put the screen into Deep Sleep"),
    TOGGLE_FLASHLIGHT("Toggle Flashlight", "Turn flashlight on or off"),
    PLAY_PAUSE_MEDIA("Play/Pause Media", "Toggle music playback"),
    MUTE_RINGER("Mute/Unmute Ringer", "Toggle between silent and normal mode")
}

enum class ShakeSensitivityPreset(val gValue: Float, val displayName: String, val description: String) {
    LOW(2.7f, "Low Sensitivity", "Requires a very hard, sudden shake. Best to prevent any false triggers."),
    MEDIUM(2.0f, "Medium Sensitivity", "Comfortable, normal wrist-shaking sensitivity."),
    HIGH(1.4f, "High Sensitivity", "Ultra-sensitive. Picking up or slight movement can wake the screen.")
}

enum class SimulatedScreenState {
    ON,
    LOCKED,
    SLEEP
}

fun keycodeToString(keycode: Int): String {
    return when (keycode) {
        KeyEvent.KEYCODE_VOLUME_UP -> "Volume Up"
        KeyEvent.KEYCODE_VOLUME_DOWN -> "Volume Down"
        KeyEvent.KEYCODE_POWER -> "Power Button"
        KeyEvent.KEYCODE_CAMERA -> "Camera Button"
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> "Media Play/Pause"
        else -> "Key Code $keycode"
    }
}

data class WakeUiState(
    val isShakeEnabled: Boolean = true,
    val shakeSensitivityG: Float = 2.0f,
    val shakePreset: ShakeSensitivityPreset = ShakeSensitivityPreset.MEDIUM,
    val shakeAction: AppAction = AppAction.WAKE_SCREEN,
    
    val isButtonMappingEnabled: Boolean = true,
    val buttonMappings: Map<Int, AppAction> = emptyMap(),
    
    val isListeningForButton: Boolean = false,
    val pendingActionToMap: AppAction? = null,
    
    val simulatedScreenState: SimulatedScreenState = SimulatedScreenState.ON,
    val sensorValuesHistory: List<Float> = emptyList(),
    val currentGForce: Float = 1.0f,
    val triggerCount: Int = 0,
    val lastTriggerReason: String = "None yet",
    val isPhysicalSensorAvailable: Boolean = false,
    val isDeviceShakingFlash: Boolean = false
)

class WakeViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val _uiState = MutableStateFlow(WakeUiState())
    val uiState: StateFlow<WakeUiState> = _uiState.asStateFlow()

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val prefs = application.getSharedPreferences("wake_utility_prefs", Context.MODE_PRIVATE)

    private var lastTriggerTime: Long = 0
    private var lastSensorHistoryUpdate: Long = 0
    private val maxHistorySize = 40

    init {
        loadSettings()
        registerSensor()
    }

    private fun loadSettings() {
        val isShakeEnabled = prefs.getBoolean("shake_enabled", true)
        val shakeSensitivityG = prefs.getFloat("shake_sensitivity", 2.0f)
        val presetName = prefs.getString("shake_preset_name", ShakeSensitivityPreset.MEDIUM.name)
        val shakePreset = try { ShakeSensitivityPreset.valueOf(presetName ?: "MEDIUM") } catch (e: Exception) { ShakeSensitivityPreset.MEDIUM }

        val actionNameShake = prefs.getString("shake_action_name", AppAction.WAKE_SCREEN.name)
        val shakeAction = try { AppAction.valueOf(actionNameShake ?: "WAKE_SCREEN") } catch (e: Exception) { AppAction.WAKE_SCREEN }

        val isButtonMappingEnabled = prefs.getBoolean("button_mapping_enabled", true)
        
        val mappingsStr = prefs.getString("button_mappings", "") ?: ""
        val mappings = mutableMapOf<Int, AppAction>()
        if (mappingsStr.isNotEmpty()) {
            mappingsStr.split(",").forEach {
                val parts = it.split(":")
                if (parts.size == 2) {
                    try { mappings[parts[0].toInt()] = AppAction.valueOf(parts[1]) } catch (e: Exception) {}
                }
            }
        } else {
            // Default mappings if empty for the first time
            mappings[KeyEvent.KEYCODE_VOLUME_UP] = AppAction.WAKE_SCREEN
        }

        _uiState.update {
            it.copy(
                isShakeEnabled = isShakeEnabled,
                shakeSensitivityG = shakeSensitivityG,
                shakePreset = shakePreset,
                shakeAction = shakeAction,
                isButtonMappingEnabled = isButtonMappingEnabled,
                buttonMappings = mappings,
                isPhysicalSensorAvailable = accelerometer != null,
                sensorValuesHistory = List(maxHistorySize) { 1.0f }
            )
        }
    }

    fun registerSensor() {
        if (uiState.value.isShakeEnabled && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun unregisterSensor() {
        sensorManager.unregisterListener(this)
    }

    override fun onCleared() {
        super.onCleared()
        unregisterSensor()
    }

    fun setShakeEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isShakeEnabled = enabled) }
        prefs.edit().putBoolean("shake_enabled", enabled).apply()
        if (enabled) { registerSensor() } else {
            unregisterSensor()
            _uiState.update { it.copy(currentGForce = 1.0f) }
        }
    }

    fun adjustSensitivitySlider(gValue: Float) {
        val preset = ShakeSensitivityPreset.values().minByOrNull { Math.abs(it.gValue - gValue) } ?: ShakeSensitivityPreset.MEDIUM
        _uiState.update { it.copy(shakeSensitivityG = gValue, shakePreset = preset) }
        prefs.edit().putFloat("shake_sensitivity", gValue).putString("shake_preset_name", preset.name).apply()
    }

    fun setShakeAction(action: AppAction) {
        _uiState.update { it.copy(shakeAction = action) }
        prefs.edit().putString("shake_action_name", action.name).apply()
    }

    fun setButtonMappingEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isButtonMappingEnabled = enabled) }
        prefs.edit().putBoolean("button_mapping_enabled", enabled).apply()
    }

    fun startListeningForButton(action: AppAction) {
        _uiState.update { it.copy(isListeningForButton = true, pendingActionToMap = action) }
    }

    fun cancelListeningForButton() {
        _uiState.update { it.copy(isListeningForButton = false, pendingActionToMap = null) }
    }

    fun removeButtonMapping(keycode: Int) {
        val newMap = _uiState.value.buttonMappings.toMutableMap()
        newMap.remove(keycode)
        _uiState.update { it.copy(buttonMappings = newMap) }
        saveMappings(newMap)
    }

    private fun saveMappings(map: Map<Int, AppAction>) {
        val mappingsStr = map.entries.joinToString(",") { "${it.key}:${it.value.name}" }
        prefs.edit().putString("button_mappings", mappingsStr).apply()
    }

    fun handlePhysicalButtonPress(keycode: Int): Boolean {
        val state = uiState.value
        if (state.isListeningForButton && state.pendingActionToMap != null) {
            val newMap = state.buttonMappings.toMutableMap()
            newMap[keycode] = state.pendingActionToMap
            _uiState.update { it.copy(buttonMappings = newMap, isListeningForButton = false, pendingActionToMap = null) }
            saveMappings(newMap)
            return true
        }
        
        if (state.isButtonMappingEnabled) {
            val action = state.buttonMappings[keycode]
            if (action != null) {
                triggerAction("Button: ${keycodeToString(keycode)}", action)
                return true
            }
        }
        return false
    }

    fun triggerAction(reason: String, action: AppAction) {
        val currentState = uiState.value.simulatedScreenState
        when (action) {
            AppAction.TOGGLE_FLASHLIGHT -> { /* Flashlight mock */ }
            AppAction.PLAY_PAUSE_MEDIA -> {
                try {
                    val audioManager = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val event = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                    audioManager.dispatchMediaKeyEvent(event)
                } catch (e: Exception) {}
            }
            AppAction.MUTE_RINGER -> {
                try {
                    val audioManager = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    val currentMode = audioManager.ringerMode
                    audioManager.ringerMode = if (currentMode == AudioManager.RINGER_MODE_NORMAL) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
                } catch (e: Exception) {}
            }
            else -> {}
        }

        val nextState = when (action) {
            AppAction.WAKE_SCREEN -> SimulatedScreenState.ON
            AppAction.SLEEP_SCREEN -> SimulatedScreenState.SLEEP
            else -> currentState
        }

        acquireRealWakeLock()
        vibrateFeedback()
        playAudioFeedback()

        _uiState.update { it.copy(simulatedScreenState = nextState, triggerCount = it.triggerCount + 1, lastTriggerReason = reason, isDeviceShakingFlash = reason.contains("Shake")) }

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ _uiState.update { it.copy(isDeviceShakingFlash = false) } }, 600)
    }

    private fun playAudioFeedback() {
        try { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 30).startTone(ToneGenerator.TONE_PROP_BEEP, 50) } catch (e: Exception) {}
    }

    private fun vibrateFeedback() {
        try {
            val ctx = getApplication<Application>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                (ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)?.vibrate(80)
            }
        } catch (e: Exception) {}
    }

    private fun acquireRealWakeLock() {
        try {
            val pm = getApplication<Application>().getSystemService(Context.POWER_SERVICE) as PowerManager
            @Suppress("DEPRECATION")
            val wakeLock = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "WakeUtility::WakeEvent")
            wakeLock.acquire(1500)
        } catch (e: Exception) {}
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val gForce = Math.sqrt(((x / SensorManager.GRAVITY_EARTH) * (x / SensorManager.GRAVITY_EARTH) + (y / SensorManager.GRAVITY_EARTH) * (y / SensorManager.GRAVITY_EARTH) + (z / SensorManager.GRAVITY_EARTH) * (z / SensorManager.GRAVITY_EARTH)).toDouble()).toFloat()

        val now = SystemClock.elapsedRealtime()
        if (now - lastSensorHistoryUpdate > 100) {
            lastSensorHistoryUpdate = now
            _uiState.update { state ->
                val newHistory = state.sensorValuesHistory.toMutableList()
                newHistory.add(gForce)
                if (newHistory.size > maxHistorySize) newHistory.removeAt(0)
                state.copy(sensorValuesHistory = newHistory, currentGForce = gForce)
            }
        }

        if (uiState.value.isShakeEnabled && gForce > uiState.value.shakeSensitivityG && (now - lastTriggerTime) > 1500) {
            lastTriggerTime = now
            triggerAction("Physical Shake", uiState.value.shakeAction)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
