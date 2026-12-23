package com.caroli.ioslauncher

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LaunchableApp(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        setContent { LauncherScreen(onLaunch = ::launchPackage, apps = loadApps()) }
    }

    private fun loadApps(): List<LaunchableApp> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        return resolved.mapNotNull {
            val info = it.activityInfo.applicationInfo
            val launch = pm.getLaunchIntentForPackage(info.packageName) ?: return@mapNotNull null
            LaunchableApp(
                label = it.loadLabel(pm).toString(),
                packageName = info.packageName,
                icon = it.loadIcon(pm)
            )
        }.distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    private fun launchPackage(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
    }
}

@Composable
private fun LauncherScreen(
    apps: List<LaunchableApp>,
    onLaunch: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showControlCenter by remember { mutableStateOf(false) }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, true) }
    }
    val dockNames = listOf("phone", "messages", "chrome", "camera")
    val dockApps = dockNames.mapNotNull { key ->
        apps.firstOrNull { it.label.contains(key, true) ||
            (key == "phone" && it.packageName.contains("dialer")) ||
            (key == "messages" && it.packageName.contains("messaging")) }
    }.distinctBy { it.packageName }.take(4)
    val date = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
            .replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.linearGradient(
                listOf(Color(0xFF182B58), Color(0xFF426C9D), Color(0xFFB7C8D8), Color(0xFF263A68)),
                start = androidx.compose.ui.geometry.Offset.Zero,
                end = androidx.compose.ui.geometry.Offset(900f, 1800f)
            )
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(date, color = Color.White.copy(alpha = .88f), fontSize = 14.sp)
                    Text("Olá", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
                }
                Surface(
                    color = Color.White.copy(alpha = .18f),
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp).clickable { showControlCenter = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Settings, null, tint = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            SearchBar(query = query, onQueryChange = { query = it })
            Spacer(Modifier.height(18.dp))

            Text(if (query.isBlank()) "Aplicativos" else "Resultados",
                color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppTile(app = app, onClick = { onLaunch(app.packageName) })
                }
            }

            Surface(
                color = Color.White.copy(alpha = .23f),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dockItems = if (dockApps.isNotEmpty()) dockApps else apps.take(4)
                    dockItems.forEach { app ->
                        AppIcon(app, Modifier.size(54.dp).clickable { onLaunch(app.packageName) })
                    }
                }
            }
            Text("Toque no ícone para abrir • Deslize a lista para ver mais",
                color = Color.White.copy(alpha = .78f), fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 3.dp))
        }

        if (showControlCenter) {
            ControlCenter(onDismiss = { showControlCenter = false })
        }
    }
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    Surface(
        color = Color.White.copy(alpha = .24f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, null, tint = Color.White.copy(alpha = .9f))
            Spacer(Modifier.width(8.dp))
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Buscar", color = Color.White.copy(alpha = .75f)) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AppTile(app: LaunchableApp, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        AppIcon(app, Modifier.size(58.dp))
        Spacer(Modifier.height(6.dp))
        Text(app.label, color = Color.White, fontSize = 11.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AppIcon(app: LaunchableApp, modifier: Modifier = Modifier) {
    val bitmap = remember(app.packageName) {
        app.icon.toBitmap(128, 128).asImageBitmap()
    }
    Image(bitmap = bitmap, contentDescription = app.label,
        modifier = modifier.clip(RoundedCornerShape(15.dp)))
}

@Composable
private fun ControlCenter(onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color(0x99071225)).clickable { onDismiss() },
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            color = Color(0xDD243754),
            shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp),
            modifier = Modifier.fillMaxWidth().clickable(enabled = false) {}
        ) {
            Column(Modifier.padding(22.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Central de Controle", color = Color.White,
                        fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onDismiss) { Text("Fechar", color = Color.White) }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ControlTile("Wi-Fi", Icons.Default.Wifi, Modifier.weight(1f))
                    ControlTile("Bluetooth", Icons.Default.Bluetooth, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ControlTile("Lanterna", Icons.Default.FlashlightOn, Modifier.weight(1f))
                    ControlTile("Brilho", Icons.Default.Brightness6, Modifier.weight(1f))
                    ControlTile("Som", Icons.Default.VolumeUp, Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                Text("Painel visual demonstrativo. Os controles reais do sistema continuam disponíveis nas configurações rápidas do Android.",
                    color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ControlTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    var active by remember { mutableStateOf(false) }
    Surface(
        color = if (active) Color(0xFF4D8DE0) else Color.White.copy(alpha = .13f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.height(86.dp).clickable { active = !active }
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = Color.White)
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
