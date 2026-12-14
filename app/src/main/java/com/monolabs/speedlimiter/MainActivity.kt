package com.monolabs.speedlimiter

import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alphynia.pakomo.core.model.EngineStage
import com.alphynia.pakomo.core.model.InstalledApp
import com.alphynia.pakomo.core.model.NetworkRule
import com.alphynia.pakomo.core.model.TargetScope
import com.alphynia.pakomo.data.InstalledAppCatalog
import com.alphynia.pakomo.data.PakomoPreferences
import com.alphynia.pakomo.vpn.VpnServiceController
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Screen = Color(0xFF101010)
private val Card = Color(0xFF252525)
private val Field = Color(0xFF303030)
private val Cyan = Color(0xFF00C4D8)
private val SecondaryText = Color(0xFFAAAAAA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 16, 16)
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cyan,
                    onPrimary = Color.Black,
                    background = Screen,
                    surface = Card,
                    onSurface = Color.White,
                )
            ) {
                Surface(color = Screen) {
                    MonoLabsScreen(this)
                }
            }
        }
    }
}

@Composable
private fun MonoLabsScreen(activity: ComponentActivity) {
    val context = LocalContext.current
    val preferences = remember { PakomoPreferences(context) }
    val catalog = remember { InstalledAppCatalog(context) }
    val runtime by VpnServiceController.runtime.collectAsState()

    var apps by remember { mutableStateOf(emptyList<InstalledApp>()) }
    var selectedPackages by remember {
        mutableStateOf(preferences.readSelectedPackages().toSet())
    }
    var query by remember { mutableStateOf("") }
    var download by remember { mutableStateOf("5") }
    var upload by remember { mutableStateOf("5") }
    var downloadUnit by remember { mutableStateOf("Mb/s") }
    var uploadUnit by remember { mutableStateOf("Mb/s") }
    var error by remember { mutableStateOf<String?>(null) }

    val running = runtime.stage == EngineStage.FORWARDING ||
        runtime.stage == EngineStage.STARTING

    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) {
            catalog.load(selectedPackages, emptyMap())
        }
        apps = result.apps
        selectedPackages = result.apps
            .filter(InstalledApp::isSelected)
            .mapTo(linkedSetOf(), InstalledApp::packageName)
        preferences.writeSelectedPackages(selectedPackages)
    }

    fun startVpn() {
        val downloadKbps = speedLimitKbps(download, downloadUnit)
        val uploadKbps = speedLimitKbps(upload, uploadUnit)
        if (selectedPackages.isEmpty()) {
            error = "Pumili muna ng kahit isang app."
            return
        }
        if (downloadKbps == null || uploadKbps == null) {
            error = "Maglagay ng download at upload limit na higit sa zero."
            return
        }

        error = null
        val rule = NetworkRule(
            id = "monolabs-user-limit",
            name = "MONOLABS",
            latencyMs = 0,
            jitterMs = 0,
            packetLossPercent = 0,
            downloadKbps = downloadKbps,
            uploadKbps = uploadKbps,
            isSystem = false,
        )
        VpnServiceController.start(
            context = context,
            scope = TargetScope.APPLICATIONS,
            selectedPackages = selectedPackages.toList(),
            targetDomains = emptyList(),
            domainsByPackage = emptyMap(),
            rule = rule,
        )
    }

    val vpnConsent = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            startVpn()
        } else {
            error = "Kailangan ang VPN permission para malimitahan ang traffic."
        }
    }

    val filteredApps = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter {
            it.label.contains(query.trim(), ignoreCase = true)
        }
    }
    val editingEnabled = !running

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF15191C), Screen, Screen)
                )
            ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 20.dp,
            vertical = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Header(
                running = runtime.stage == EngineStage.FORWARDING,
                uploadRate = runtime.stats.uploadBytesPerSecond,
                downloadRate = runtime.stats.downloadBytesPerSecond,
            )
        }
        item {
            SpeedLimits(
                download = download,
                upload = upload,
                downloadUnit = downloadUnit,
                uploadUnit = uploadUnit,
                enabled = editingEnabled,
                onDownloadChange = { download = it },
                onUploadChange = { upload = it },
                onDownloadUnitChange = { downloadUnit = it },
                onUploadUnitChange = { uploadUnit = it },
            )
        }
        item {
            Text(
                "Each selected app gets its own download and upload cap.",
                color = SecondaryText,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        item {
            Text(
                "IPv4 traffic is limited. IPv6 traffic is blocked to prevent an unmetered bypass.",
                color = SecondaryText,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = editingEnabled,
                placeholder = { Text("Search installed apps", color = SecondaryText) },
                shape = RoundedCornerShape(28.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Selected Apps", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("${selectedPackages.size} selected", color = SecondaryText, fontSize = 12.sp)
            }
        }
        if (filteredApps.isEmpty()) {
            item {
                Text(
                    if (apps.isEmpty()) "Walang nakitang installed apps." else "Walang katugmang app.",
                    color = SecondaryText,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            items(filteredApps, key = InstalledApp::packageName) { app ->
                AppRow(
                    app = app,
                    selected = app.packageName in selectedPackages,
                    enabled = editingEnabled,
                    download = download,
                    downloadUnit = downloadUnit,
                    upload = upload,
                    uploadUnit = uploadUnit,
                    onSelectedChange = { selected ->
                        val updated = selectedPackages.toMutableSet().apply {
                            if (selected) add(app.packageName) else remove(app.packageName)
                        }
                        selectedPackages = updated
                        preferences.writeSelectedPackages(updated)
                        apps = apps.map {
                            if (it.packageName == app.packageName) it.copy(isSelected = selected) else it
                        }
                    },
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (error != null || runtime.stage == EngineStage.ERROR) {
                    Text(
                        error ?: runtime.message.orEmpty(),
                        color = Color(0xFFFF7777),
                        fontSize = 13.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (running) Color(0xFF383838) else Cyan)
                        .clickable {
                            if (running) {
                                VpnServiceController.stop(context)
                            } else {
                                val permissionIntent = VpnService.prepare(context)
                                if (permissionIntent == null) {
                                    startVpn()
                                } else {
                                    vpnConsent.launch(permissionIntent)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        when (runtime.stage) {
                            EngineStage.STARTING -> "STARTING VPN"
                            EngineStage.FORWARDING -> "STOP CONTROL"
                            EngineStage.ERROR -> "RETRY CONTROL"
                            EngineStage.STOPPED -> "START CONTROL"
                        },
                        color = if (running) Color.White else Color.Black,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    )
                }
                Text(
                    when (runtime.stage) {
                        EngineStage.FORWARDING ->
                            "VPN active · live rate shown above and in the ongoing notification"
                        EngineStage.STARTING -> "Connecting the local VPN tunnel…"
                        EngineStage.ERROR -> "VPN stopped. Check the message above and try again."
                        EngineStage.STOPPED -> "Your phone will show Android's VPN key indicator."
                    },
                    color = SecondaryText,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun Header(
    running: Boolean,
    uploadRate: Long,
    downloadRate: Long,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0xFF12313A)),
            contentAlignment = Alignment.Center,
        ) {
            Text("M", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("MONOLABS", color = Cyan, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Speed Limiter", color = SecondaryText, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (running) Color(0xFF15362C) else Color(0xFF303030))
                .padding(horizontal = 11.dp, vertical = 8.dp),
        ) {
            Text(
                if (running) "VPN ON" else "READY",
                color = if (running) Color(0xFF51E0A2) else SecondaryText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Card)
            .border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        CurrentRate("DOWNLOAD", downloadRate, Cyan)
        CurrentRate("UPLOAD", uploadRate, Color(0xFF59D6AA))
    }
}

@Composable
private fun CurrentRate(label: String, bytesPerSecond: Long, color: Color) {
    Column {
        Text(label, color = SecondaryText, fontSize = 9.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            if (VpnServiceController.runtime.value.stage == EngineStage.FORWARDING) {
                formatBitsPerSecond(bytesPerSecond)
            } else {
                "— Mb/s"
            },
            color = color,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SpeedLimits(
    download: String,
    upload: String,
    downloadUnit: String,
    uploadUnit: String,
    enabled: Boolean,
    onDownloadChange: (String) -> Unit,
    onUploadChange: (String) -> Unit,
    onDownloadUnitChange: (String) -> Unit,
    onUploadUnitChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF2D2D2D))
            .border(1.dp, Color(0xFF383838), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("PER-APP SPEED LIMIT", color = SecondaryText, fontSize = 10.sp, letterSpacing = 1.5.sp)
        SpeedInput(
            label = "Download",
            value = download,
            unit = downloadUnit,
            direction = "↓",
            accent = Cyan,
            enabled = enabled,
            onValueChange = onDownloadChange,
            onUnitChange = onDownloadUnitChange,
        )
        SpeedInput(
            label = "Upload",
            value = upload,
            unit = uploadUnit,
            direction = "↑",
            accent = Color(0xFF59D6AA),
            enabled = enabled,
            onValueChange = onUploadChange,
            onUnitChange = onUploadUnitChange,
        )
    }
}

@Composable
private fun SpeedInput(
    label: String,
    value: String,
    unit: String,
    direction: String,
    accent: Color,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(Field)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(direction, color = accent, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { text ->
                onValueChange(text.filter { it.isDigit() || it == '.' })
            },
            modifier = Modifier.weight(1f),
            enabled = enabled,
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
        )
        Spacer(Modifier.width(8.dp))
        UnitSelector(unit, enabled, onUnitChange)
    }
}

@Composable
private fun UnitSelector(
    unit: String,
    enabled: Boolean,
    onUnitChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (enabled) Color(0xFF1D2729) else Color(0xFF333333))
                .clickable(enabled = enabled) { expanded = true }
                .padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(unit, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(6.dp))
            Text("⌄", color = SecondaryText, fontSize = 12.sp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Mb/s", "Kb/s").forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onUnitChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun AppRow(
    app: InstalledApp,
    selected: Boolean,
    enabled: Boolean,
    download: String,
    downloadUnit: String,
    upload: String,
    uploadUnit: String,
    onSelectedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(Card)
            .clickable(enabled = enabled) { onSelectedChange(!selected) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF344A52)),
                contentAlignment = Alignment.Center,
            ) {
                Text(app.label.take(1).uppercase(), color = Cyan, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                app.label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                if (selected) {
                    "↓ $download $downloadUnit  ↑ $upload $uploadUnit per app"
                } else {
                    "Not limited"
                },
                color = if (selected) Cyan else SecondaryText,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
        Switch(
            checked = selected,
            onCheckedChange = onSelectedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Cyan),
        )
    }
}

private fun formatBitsPerSecond(bytesPerSecond: Long): String {
    val bitsPerSecond = bytesPerSecond.coerceAtLeast(0L) * 8.0
    return when {
        bitsPerSecond >= 1_000_000.0 ->
            String.format(Locale.US, "%.2f Mb/s", bitsPerSecond / 1_000_000.0)
        bitsPerSecond >= 1_000.0 ->
            String.format(Locale.US, "%.0f Kb/s", bitsPerSecond / 1_000.0)
        else -> String.format(Locale.US, "%.0f b/s", bitsPerSecond)
    }
}
