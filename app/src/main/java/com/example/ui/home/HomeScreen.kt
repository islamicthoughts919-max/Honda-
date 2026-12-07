package com.example.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.TimeOfDay
import com.example.domain.model.UserPreferences
import com.example.ui.theme.CharminarGold
import com.example.ui.theme.ControlGasGreen
import com.example.ui.theme.DeccanCardBorder
import com.example.ui.theme.DeccanCardSurface
import com.example.ui.theme.DeccanNightSurface
import com.example.ui.theme.DeccanRoyalIndigo
import com.example.ui.theme.HussainSagarTeal
import com.example.ui.theme.UnicornImperialRed

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartRide: () -> Unit,
    onOpenGarage: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeccanRoyalIndigo, DeccanNightSurface, Color(0xFF0A0D26))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Bar: Brand Badge + Best Stars + Sound Toggle
            item {
                HomeTopHeader(
                    prefs = prefs,
                    onToggleSound = viewModel::toggleSound
                )
            }

            // 2. Hero Console Showcase Banner + Primary RIDE NOW / GARAGE CTAs
            item {
                HeroShowcaseCard(
                    prefs = prefs,
                    onStartRide = onStartRide,
                    onOpenGarage = onOpenGarage
                )
            }

            // 3. Sky & Time of Day Selector
            item {
                TimeOfDaySelector(
                    selected = prefs.timeOfDay,
                    onSelect = viewModel::selectTimeOfDay
                )
            }

            // 4. Hyderabad Routes Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.action_choose_route),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                    Surface(
                        color = HussainSagarTeal.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "4 Hyderabad Roads",
                            style = MaterialTheme.typography.labelSmall.copy(color = HussainSagarTeal),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // 5. 2x2 Grid of Colorful Hyderabad Environment Cards
            item {
                val envs = HyderabadEnvironment.entries
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (rowIndex in envs.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val first = envs[rowIndex]
                            HyderabadRouteCard(
                                environment = first,
                                isSelected = prefs.environment == first,
                                onClick = { viewModel.selectEnvironment(first) },
                                modifier = Modifier.weight(1f)
                            )
                            if (rowIndex + 1 < envs.size) {
                                val second = envs[rowIndex + 1]
                                HyderabadRouteCard(
                                    environment = second,
                                    isSelected = prefs.environment == second,
                                    onClick = { viewModel.selectEnvironment(second) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HomeTopHeader(
    prefs: UserPreferences,
    onToggleSound: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = UnicornImperialRed,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.TwoWheeler,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.labelSmall.copy(color = CharminarGold)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (prefs.bestStars > 0) {
                Surface(
                    color = DeccanCardSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CharminarGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = CharminarGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${prefs.bestStars}",
                            style = MaterialTheme.typography.labelLarge.copy(color = CharminarGold)
                        )
                    }
                }
            }

            Surface(
                color = DeccanCardSurface,
                shape = CircleShape,
                border = BorderStroke(1.dp, DeccanCardBorder)
            ) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (prefs.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        tint = if (prefs.soundEnabled) CharminarGold else Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroShowcaseCard(
    prefs: UserPreferences,
    onStartRide: () -> Unit,
    onOpenGarage: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = DeccanCardSurface),
        border = BorderStroke(2.dp, DeccanCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_hyderabad_1796639905343),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0x33101538),
                                    Color(0xEE11163B)
                                )
                            )
                        )
                )
                // Active Bike & Mode Tag
                Surface(
                    color = DeccanNightSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(prefs.bikeColor.primaryArgb))
                        )
                        Text(
                            text = "${prefs.bikeColor.displayName} • ${prefs.rideMode.label}",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                        )
                    }
                }

                // Bottom Overlay Route Title
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "READY TO RIDE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CharminarGold,
                            letterSpacing = 1.4.sp
                        )
                    )
                    Text(
                        text = prefs.environment.title,
                        style = MaterialTheme.typography.headlineLarge.copy(color = Color.White)
                    )
                }
            }

            // Big Kid-Friendly Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onStartRide,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(58.dp)
                        .testTag("home_ride_now_button"),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ControlGasGreen)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_ride_now),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                    )
                }

                OutlinedButton(
                    onClick = onOpenGarage,
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("home_garage_button"),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, CharminarGold)
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        tint = CharminarGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_garage),
                        style = MaterialTheme.typography.labelLarge.copy(color = CharminarGold)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeOfDaySelector(
    selected: TimeOfDay,
    onSelect: (TimeOfDay) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TimeOfDay.entries.forEach { slot ->
            val active = slot == selected
            val icon: ImageVector = when (slot) {
                TimeOfDay.SUNNY_MORNING -> Icons.Default.WbSunny
                TimeOfDay.GOLDEN_SUNSET -> Icons.Default.WbTwilight
                TimeOfDay.FESTIVE_EVENING -> Icons.Default.NightsStay
            }
            val accent = when (slot) {
                TimeOfDay.SUNNY_MORNING -> CharminarGold
                TimeOfDay.GOLDEN_SUNSET -> Color(0xFFFF7043)
                TimeOfDay.FESTIVE_EVENING -> HussainSagarTeal
            }
            Surface(
                color = if (active) accent.copy(alpha = 0.22f) else DeccanCardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (active) 2.dp else 1.dp,
                    color = if (active) accent else DeccanCardBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(slot) }
                    .testTag("time_chip_${slot.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (active) accent else Color(0xFFAAB4E6),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = slot.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (active) Color.White else Color(0xFFC4CCE8),
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun HyderabadRouteCard(
    environment: HyderabadEnvironment,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    @DrawableRes
    val artRes: Int? = when (environment) {
        HyderabadEnvironment.CHARMINAR_OLD_CITY -> R.drawable.img_env_charminar_1796639904829
        HyderabadEnvironment.NECKLACE_ROAD -> R.drawable.img_env_necklace_road_1796639905217
        HyderabadEnvironment.HITEC_CITY -> R.drawable.img_env_hitec_city_1796639905859
        HyderabadEnvironment.OUTER_RING_ROAD -> null
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DeccanCardSurface),
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) CharminarGold else DeccanCardBorder
        ),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("route_card_${environment.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                if (artRes != null) {
                    Image(
                        painter = painterResource(id = artRes),
                        contentDescription = environment.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Bespoke procedural console landscape illustration for Deccan Hills ORR
                    DeccanHillsThumbnailCanvas(modifier = Modifier.fillMaxSize())
                }

                if (isSelected) {
                    Surface(
                        color = CharminarGold,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF1F1600),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF1F1600),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp
                                )
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = environment.title,
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = environment.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFBDC6EB),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = HussainSagarTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Top ${environment.maxCruiseKmh.toInt()} km/h",
                        style = MaterialTheme.typography.labelSmall.copy(color = HussainSagarTeal)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeccanHillsThumbnailCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Sunny Deccan sky
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFFFEF08A))
            )
        )
        // Bright sun
        drawCircle(color = Color(0xFFFFD54F), radius = h * 0.14f, center = Offset(w * 0.78f, h * 0.24f))
        // Rolling green hills
        val hillBack = Path().apply {
            moveTo(0f, h * 0.65f)
            quadraticTo(w * 0.28f, h * 0.36f, w * 0.56f, h * 0.58f)
            quadraticTo(w * 0.82f, h * 0.40f, w, h * 0.62f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(hillBack, Color(0xFF34A853))
        // Iconic Hyderabad granite boulders
        drawOval(color = Color(0xFF8D7B68), topLeft = Offset(w * 0.14f, h * 0.44f), size = Size(w * 0.22f, h * 0.18f))
        drawOval(color = Color(0xFFA4907C), topLeft = Offset(w * 0.20f, h * 0.35f), size = Size(w * 0.13f, h * 0.14f))
        // Winding highway ribbon
        val roadPath = Path().apply {
            moveTo(0f, h * 0.84f)
            quadraticTo(w * 0.45f, h * 0.66f, w, h * 0.78f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(roadPath, Color(0xFF334155))
        // Gulmohar orange blossom trees
        drawCircle(color = Color(0xFFFF5722), radius = h * 0.13f, center = Offset(w * 0.76f, h * 0.58f))
        drawCircle(color = Color(0xFFFFAB40), radius = h * 0.08f, center = Offset(w * 0.72f, h * 0.54f))
    }
}
