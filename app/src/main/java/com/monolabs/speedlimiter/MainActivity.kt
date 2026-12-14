package com.monolabs.speedlimiter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.verticalScroll

private val Background = Color(0xFF080D14)
private val Panel = Color(0xFF101923)
private val Muted = Color(0xFF8795A5)
private val Mint = Color(0xFF00E0B8)
private val Blue = Color(0xFF65A8FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 20)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 20)
        setContent {
            MaterialTheme {
                Surface(color = Background) {
                    MonoLabsScreen()
                }
            }
        }
    }
}

@Composable
private fun MonoLabsScreen() {
    var download by remember { mutableStateOf("10") }
    var upload by remember { mutableStateOf("2") }
    var downloadUnit by remember { mutableStateOf("Mb/s") }
    var uploadUnit by remember { mutableStateOf("Mb/s") }
    var isDemoRunning by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C1721), Background, Background)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Header()
        HeroPanel()
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "BANDWIDTH LIMITS",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp
            )
            SpeedInput(
                title = "Download limit",
                subtitle = "Maximum incoming speed",
                value = download,
                unit = downloadUnit,
                accent = Blue,
                onValueChange = { download = it.filter { char -> char.isDigit() || char == '.' } },
                onUnitChange = { downloadUnit = it }
            )
            SpeedInput(
                title = "Upload limit",
                subtitle = "Maximum outgoing speed",
                value = upload,
                unit = uploadUnit,
                accent = Mint,
                onValueChange = { upload = it.filter { char -> char.isDigit() || char == '.' } },
                onUnitChange = { uploadUnit = it }
            )
        }

        if (error != null) {
            Text(error.orEmpty(), color = Color(0xFFFF7B82), fontSize = 13.sp)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isDemoRunning) Color(0xFF182532) else Mint)
                    .clickable {
                        if (isDemoRunning) {
                            isDemoRunning = false
                            error = null
                        } else {
                            val downloadValue = download.toDoubleOrNull()
                            val uploadValue = upload.toDoubleOrNull()
                            if (downloadValue == null || uploadValue == null ||
                                downloadValue <= 0 || uploadValue <= 0
                            ) {
                                error = "Maglagay ng speed na higit sa zero para sa parehong limit."
                            } else {
                                isDemoRunning = true
                                error = null
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isDemoRunning) "STOP DEMO" else "START DEMO",
                    color = if (isDemoRunning) Color.White else Background,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
            Text(
                if (isDemoRunning) {
                    "Demo active · Download $download $downloadUnit  /  Upload $upload $uploadUnit"
                } else {
                    "Shared limits for all apps · Demo mode"
                },
                color = Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        PrototypeNotice()
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0xFF12242A)),
            contentAlignment = Alignment.Center
        ) {
            Text("M", color = Mint, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("MONOLABS", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("NETWORK CONTROL", color = Muted, fontSize = 9.sp, letterSpacing = 1.7.sp)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF13231F))
                .padding(horizontal = 11.dp, vertical = 7.dp)
        ) {
            Text("PROTOTYPE", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun HeroPanel() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF152633), Color(0xFF101923), Color(0xFF111827))
                )
            )
            .border(1.dp, Color(0xFF273746), RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("DEVICE BANDWIDTH", color = Muted, fontSize = 10.sp, letterSpacing = 1.6.sp)
                Spacer(Modifier.height(6.dp))
                Text("Control your limits.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("One shared profile for this device", color = Muted, fontSize = 12.sp)
            }
            SpeedOrb()
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(Mint))
            Spacer(Modifier.width(8.dp))
            Text("READY TO CONFIGURE", color = Color(0xFFB7C7D5), fontSize = 10.sp, letterSpacing = 1.2.sp)
        }
    }
}

@Composable
private fun SpeedOrb() {
    Box(modifier = Modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            drawCircle(color = Color(0xFF263744), style = Stroke(width = stroke))
            drawArc(
                brush = Brush.sweepGradient(listOf(Mint, Blue, Mint)),
                startAngle = 130f,
                sweepAngle = 275f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F3947), Color(0xFF101923)),
                    center = Offset(size.width * 0.38f, size.height * 0.32f)
                ),
                radius = size.minDimension * 0.34f
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("LIVE", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("—", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Light)
            Text("Mb/s", color = Muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun SpeedInput(
    title: String,
    subtitle: String,
    value: String,
    unit: String,
    accent: Color,
    onValueChange: (String) -> Unit,
    onUnitChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Panel)
            .border(1.dp, Color(0xFF202D39), RoundedCornerShape(18.dp))
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(if (title.startsWith("Download")) "↓" else "↑", color = accent, fontSize = 21.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End
            ),
            modifier = Modifier.width(54.dp),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) Text("0", color = Muted, fontSize = 14.sp)
                    innerTextField()
                }
            }
        )
        Spacer(Modifier.width(8.dp))
        UnitSelector(unit = unit, onUnitChange = onUnitChange)
    }
}

@Composable
private fun UnitSelector(unit: String, onUnitChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFF1B2935))
                .clickable { expanded = true }
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(unit, color = Color(0xFFDCE6EF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(5.dp))
            Text("⌄", color = Muted, fontSize = 12.sp)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color(0xFF17232E))
        ) {
            listOf("Mb/s", "Kb/s").forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = Color.White) },
                    onClick = {
                        onUnitChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PrototypeNotice() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF191D22))
            .border(1.dp, Color(0xFF38342A), RoundedCornerShape(14.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFF3B3320)),
            contentAlignment = Alignment.Center
        ) {
            Text("i", color = Color(0xFFFFCF70), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Prototype only", color = Color(0xFFFFCF70), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(
                "Start is a visual demo. Android requires a real VPN/tunnel to shape network traffic; this app does not change your connection speed.",
                color = Color(0xFFA8A49A),
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}
