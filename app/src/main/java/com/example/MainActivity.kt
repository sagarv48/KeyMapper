package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CyberNeonGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SlateCardBg
import com.example.ui.theme.SlateDarkBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: WakeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { TopBar() },
                    bottomBar = { BottomNav() },
                    containerColor = SlateDarkBg
                ) { innerPadding ->
                    WakeScreenContent(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (viewModel.handlePhysicalButtonPress(keyCode)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onResume() {
        super.onResume()
        viewModel.registerSensor()
    }

    override fun onPause() {
        super.onPause()
        viewModel.unregisterSensor()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    TopAppBar(
        title = {
            Text(
                text = "Key Mapper",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                color = TextPrimary
            )
        },
        navigationIcon = {
            IconButton(
                onClick = {},
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clip(CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(28.dp))
            }
        },
        actions = {
            IconButton(
                onClick = {},
                modifier = Modifier
                    .padding(end = 4.dp)
                    .clip(CircleShape)
            ) {
                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextPrimary, modifier = Modifier.size(28.dp))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = SlateDarkBg,
            titleContentColor = TextPrimary
        )
    )
}

@Composable
fun BottomNav() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(SlateCardBg)
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(0.6f)) {
            Icon(Icons.Default.Home, contentDescription = "Home", tint = TextPrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CyberNeonGreen)
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Settings", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(0.6f)) {
            Icon(Icons.Default.History, contentDescription = "Logs", tint = TextPrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Logs", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}

@Composable
fun WakeScreenContent(
    viewModel: WakeViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateDarkBg)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Section: Wake Gestures
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(SlateCardBg)
                    .clickable { viewModel.setShakeEnabled(!state.isShakeEnabled) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = "Vibration",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text("Shake to wake", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        Text("Wake screen when moving device", color = TextSecondary, fontSize = 14.sp)
                    }
                }
                Switch(
                    checked = state.isShakeEnabled,
                    onCheckedChange = { viewModel.setShakeEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CyberNeonGreen,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = BorderSlate,
                        uncheckedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.testTag("shake_enable_switch")
                )
            }

            if (state.isShakeEnabled) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Shake Sensitivity", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                        Text(
                            text = state.shakePreset.displayName.substringBefore(" "),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberNeonGreen
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Slider(
                            value = state.shakeSensitivityG,
                            onValueChange = { viewModel.adjustSensitivitySlider(it) },
                            valueRange = 1.2f..4.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberNeonGreen,
                                activeTrackColor = CyberNeonGreen,
                                inactiveTrackColor = BorderSlate
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sensitivity_slider")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("LOW", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 1.sp)
                        Text("MEDIUM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 1.sp)
                        Text("HIGH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 1.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Shake Action", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppAction.values().forEach { action ->
                            val isSelected = state.shakeAction == action
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) CyberNeonGreen.copy(alpha = 0.15f) else SlateCardBg)
                                    .border(1.dp, if (isSelected) CyberNeonGreen else BorderSlate, RoundedCornerShape(16.dp))
                                    .clickable { viewModel.setShakeAction(action) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = action.displayName,
                                    fontSize = 12.sp,
                                    color = if (isSelected) CyberNeonGreen else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section: Physical Buttons
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Hardware Mappings",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = CyberNeonGreen,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, BorderSlate, RoundedCornerShape(28.dp))
                    .clickable { viewModel.setButtonMappingEnabled(!state.isButtonMappingEnabled) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Mappings",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text("Enable Physical Buttons", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        Text("Map hardware keys to custom actions", color = TextSecondary, fontSize = 14.sp)
                    }
                }
                Switch(
                    checked = state.isButtonMappingEnabled,
                    onCheckedChange = { viewModel.setButtonMappingEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CyberNeonGreen,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = BorderSlate,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }

            if (state.isButtonMappingEnabled) {
                state.buttonMappings.forEach { (keycode, action) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(SlateCardBg)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(action.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Mapped to: ${keycodeToString(keycode)}", color = TextSecondary, fontSize = 14.sp)
                        }
                        IconButton(onClick = { viewModel.removeButtonMapping(keycode) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondary)
                        }
                    }
                }
                
                var showActionPicker by remember { mutableStateOf(false) }
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(CyberNeonGreen.copy(alpha = 0.15f))
                        .clickable { showActionPicker = true }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+ Add New Button Mapping", color = CyberNeonGreen, fontWeight = FontWeight.Bold)
                }
                
                if (showActionPicker) {
                    AlertDialog(
                        onDismissRequest = { showActionPicker = false },
                        title = { Text("Select Action to Map", color = TextPrimary) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppAction.values().forEach { action ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                showActionPicker = false
                                                viewModel.startListeningForButton(action)
                                            }
                                            .padding(12.dp)
                                    ) {
                                        Text(text = action.displayName, color = TextPrimary)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showActionPicker = false }) {
                                Text("Cancel", color = CyberNeonGreen)
                            }
                        },
                        containerColor = SlateCardBg
                    )
                }
                
                if (state.isListeningForButton) {
                    AlertDialog(
                        onDismissRequest = { viewModel.cancelListeningForButton() },
                        title = { Text("Listening for Button...", color = TextPrimary) },
                        text = { Text("Please press any physical volume or hardware button now to assign it to:\n\n${state.pendingActionToMap?.displayName}", color = TextSecondary) },
                        confirmButton = {
                            TextButton(onClick = { viewModel.cancelListeningForButton() }) {
                                Text("Cancel Mapping", color = CyberNeonGreen)
                            }
                        },
                        containerColor = SlateCardBg
                    )
                }
            }
        }
    }
}
