package com.example.ui.garage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.BikeColor
import com.example.domain.model.BikeState
import com.example.domain.model.HelmetStyle
import com.example.domain.model.RideMode
import com.example.ui.game.renderer.UnicornBikeRenderer.drawUnicornBike
import com.example.ui.home.HomeViewModel
import com.example.ui.theme.CharminarGold
import com.example.ui.theme.ControlGasGreen
import com.example.ui.theme.ControlHornYellow
import com.example.ui.theme.DeccanCardBorder
import com.example.ui.theme.DeccanCardSurface
import com.example.ui.theme.DeccanNightSurface
import com.example.ui.theme.DeccanRoyalIndigo
import com.example.ui.theme.HussainSagarTeal
import com.example.ui.theme.UnicornImperialRed
import kotlin.math.sin

@Composable
fun GarageScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onStartRide: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val revving by viewModel.garageRevving.collectAsStateWithLifecycle()
    val hornPulse by viewModel.garageHornPulse.collectAsStateWithLifecycle()

    var elapsed by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsed += ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
            last = now
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DeccanRoyalIndigo, DeccanNightSurface, Color(0xFF0A0D26)))
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Nav Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = DeccanCardSurface,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, DeccanCardBorder)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("garage_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.action_back),
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.garage_title),
                                style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Honda Unicorn 160 Customizer",
                                style = MaterialTheme.typography.labelSmall.copy(color = CharminarGold)
                            )
                        }
                    }

                    Button(
                        onClick = onStartRide,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ControlGasGreen),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("garage_ride_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_ride_now), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Live Interactive Honda Unicorn Showroom Stage
            item {
                Surface(
                    color = DeccanCardSurface,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(2.dp, DeccanCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF2B3B8C),
                                            Color(0xFF151C48),
                                            Color(0xFF0B0F2B)
                                        )
                                    )
                                )
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Glowing showroom turntable pedestal
                                drawOval(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color(0x4438E8FF), Color(0x9938E8FF), Color(0x4438E8FF))
                                    ),
                                    topLeft = Offset(size.width * 0.08f, size.height * 0.74f),
                                    size = Size(size.width * 0.84f, size.height * 0.18f)
                                )

                                val idleVibration = if (revving) sin(elapsed * 42f) * 2.4f else sin(elapsed * 8f) * 0.6f
                                val previewBike = BikeState(
                                    speedMps = if (revving) 14f else 0f,
                                    rpm = if (revving) 6800f else 1250f,
                                    pitchDeg = if (revving) 8f + sin(elapsed * 12f) * 3f else 0f,
                                    wheelRotationRad = if (revving) elapsed * 18f else 0f,
                                    rearSuspension = if (revving) 0.25f else 0.05f,
                                    headlightOn = true,
                                    hornWaveTimer = if (hornPulse) 0.22f else 0f,
                                    chaiBoostTimer = if (revving) 1f else 0f,
                                    exhaustPuff = if (revving) 0.95f else 0.2f
                                )
                                drawUnicornBike(
                                    anchorX = size.width * 0.46f,
                                    groundY = size.height * 0.84f + idleVibration,
                                    scale = (size.height / 145f).coerceIn(1.15f, 1.85f),
                                    bike = previewBike,
                                    bikeColor = prefs.bikeColor,
                                    helmetStyle = prefs.helmetStyle,
                                    isEvening = true,
                                    elapsedSec = elapsed
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Interactive Sound Test Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = viewModel::testEngineRev,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("garage_test_rev_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = UnicornImperialRed)
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.garage_test_rev),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = viewModel::testHorn,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("garage_test_horn_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(2.dp, ControlHornYellow)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = null,
                                    tint = ControlHornYellow
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.garage_test_horn),
                                    style = MaterialTheme.typography.labelLarge.copy(color = ControlHornYellow)
                                )
                            }
                        }
                    }
                }
            }

            // Paint Color Selector
            item {
                GarageSectionCard(title = stringResource(R.string.garage_paint_label)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BikeColor.entries.forEach { color ->
                            val selected = prefs.bikeColor == color
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) Color(0xFF2B357A) else Color(0xFF161D4B))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) CharminarGold else DeccanCardBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.selectBikeColor(color) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .testTag("paint_option_${color.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(color.primaryArgb))
                                        .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = color.displayName.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Kid Helmet Selector
            item {
                GarageSectionCard(title = stringResource(R.string.garage_helmet_label)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HelmetStyle.entries.forEach { helmet ->
                            val selected = prefs.helmetStyle == helmet
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) Color(0xFF2B357A) else Color(0xFF161D4B))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) HussainSagarTeal else DeccanCardBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.selectHelmetStyle(helmet) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .testTag("helmet_option_${helmet.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(helmet.shellArgb))
                                        .border(2.dp, Color(helmet.stripeArgb), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = helmet.displayName.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Ride Assist Mode & Sound Settings
            item {
                GarageSectionCard(title = stringResource(R.string.garage_mode_label)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RideMode.entries.forEach { mode ->
                                val selected = prefs.rideMode == mode
                                Surface(
                                    color = if (selected) ControlGasGreen.copy(alpha = 0.22f) else Color(0xFF161D4B),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) ControlGasGreen else DeccanCardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { viewModel.selectRideMode(mode) }
                                        .testTag("mode_option_${mode.id}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = if (selected) ControlGasGreen else Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = mode.description,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color(0xFFC5CCE8),
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Engine Sound Toggle Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.garage_sound_label),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Switch(
                                checked = prefs.soundEnabled,
                                onCheckedChange = { viewModel.toggleSound() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = ControlGasGreen
                                ),
                                modifier = Modifier.testTag("garage_sound_switch")
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun GarageSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = DeccanCardSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, DeccanCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(color = CharminarGold)
            )
            content()
        }
    }
}
