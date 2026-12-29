package com.cinefalo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.focusable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.activity.compose.BackHandler
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080A0F)
private val Surface = Color(0xFF151923)
private val Surface2 = Color(0xFF202633)
private val TextMuted = Color(0xFFA6ADBA)
private val Red = Color(0xFFE5093B)
private val Gold = Color(0xFFD8B77A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CinefaloApp() }
    }
}

@Composable
private fun CinefaloApp() {
    var page by remember { mutableStateOf("Inicio") }
    val context = LocalContext.current
    val store = remember { AddonStore(context) }
    val scope = rememberCoroutineScope()
    var addons by remember { mutableStateOf(store.load()) }
    var installing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(addons) { store.save(addons) }
    BackHandler(page != "Inicio") { page = "Inicio" }
    var showAddDialog by remember { mutableStateOf(false) }
    var newAddonUrl by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red, background = Bg, surface = Surface,
            onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Row(Modifier.fillMaxSize().background(Bg)) {
            NavigationRail(page = page, onSelect = { page = it })
            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (page) {
                    "Inicio" -> HomeScreen(onBrowse = { page = "Catálogo" }, onAddons = { page = "Complementos" })
                    "Catálogo" -> CatalogScreen()
                    "Mi lista" -> EmptyState("Tu lista", "Guarda aquí las películas y series que quieras ver.")
                    "Complementos" -> AddonsScreen(
                        addons = addons,
                        onToggle = { name ->
                            addons = addons.map { if (it.address == name) it.copy(enabled = !it.enabled) else it }
                        },
                        onMoveUp = { name ->
                            val i = addons.indexOfFirst { it.address == name }
                            if (i > 0) addons = addons.toMutableList().also {
                                val item = it.removeAt(i); it.add(i - 1, item)
                            }
                        },
                        onMoveDown = { name ->
                            val i = addons.indexOfFirst { it.address == name }
                            if (i >= 0 && i < addons.lastIndex) addons = addons.toMutableList().also {
                                val item = it.removeAt(i); it.add(i + 1, item)
                            }
                        },
                        onRemove = { address -> addons = addons.filterNot { it.address == address } },
                        onAdd = { error = null; showAddDialog = true }
                    )
                    else -> SettingsScreen()
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { if (!installing) showAddDialog = false },
                title = { Text("Añadir complemento") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Introduce la URL HTTPS del manifiesto del complemento.", color = TextMuted)
                        OutlinedTextField(
                            value = newAddonUrl,
                            onValueChange = { newAddonUrl = it },
                            label = { Text("Dirección del complemento") },
                            singleLine = true,
                            enabled = !installing
                        )
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (installing) LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    TextButton(enabled = !installing && newAddonUrl.isNotBlank(), onClick = {
                        installing = true
                        error = null
                        scope.launch {
                            try {
                                val addon = store.install(newAddonUrl)
                                require(addons.none { it.address == addon.address }) { "Este complemento ya está instalado" }
                                addons = addons + addon
                                newAddonUrl = ""
                                showAddDialog = false
                            } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                            catch (e: Exception) { error = "No se pudo instalar. Comprueba la URL y el manifiesto." }
                            finally { installing = false }
                        }
                    }) { Text("Instalar") }
                },
                dismissButton = { TextButton(enabled = !installing, onClick = { showAddDialog = false }) { Text("Cancelar") } },
                containerColor = Surface
            )
        }
    }
}

@Composable
private fun NavigationRail(page: String, onSelect: (String) -> Unit) {
    Column(
        Modifier.width(150.dp).fillMaxHeight().background(Color(0xFF0D1017)).padding(vertical = 22.dp, horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("CINEFALO", color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp, letterSpacing = 2.sp, modifier = Modifier.padding(start = 8.dp, bottom = 22.dp))
        listOf("Inicio", "Catálogo", "Mi lista", "Complementos", "Ajustes").forEach { item ->
            val selected = page == item
            Row(
                Modifier.fillMaxWidth()
                    .background(if (selected) Color(0xFF29202A) else Color.Transparent, RoundedCornerShape(10.dp))
                    .clickable { onSelect(item) }
                    .focusable()
                    .padding(horizontal = 10.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selected) Box(Modifier.width(3.dp).height(18.dp).background(Red, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(if (selected) 8.dp else 11.dp))
                Text(item, color = if (selected) Color.White else TextMuted, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("VERSIÓN 0.2 · DESARROLLO", color = Color(0xFF697181), fontSize = 9.sp, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun HomeScreen(onBrowse: () -> Unit, onAddons: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(start = 28.dp, end = 28.dp, top = 24.dp, bottom = 20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("TU NOCHE EMPIEZA AQUÍ", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Bienvenido a Cinefalo", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            }
            Text("PERFIL 1", color = TextMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().weight(1f)
                .background(Brush.linearGradient(listOf(Color(0xFF344A62), Color(0xFF1B2431), Color(0xFF10131B))), RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFF303A49), RoundedCornerShape(20.dp))
                .padding(26.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(Modifier.fillMaxWidth(0.7f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("SELECCIÓN CINEFALO  •  PRESENTACIÓN", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("EL CINE,\nA TU MANERA.", color = Color.White, fontSize = 36.sp, lineHeight = 39.sp, fontWeight = FontWeight.Black)
                Text("Tus películas, tus series y tus complementos en una sola experiencia.", color = Color(0xFFD0D6E0), fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onBrowse, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Explorar catálogo") }
                    OutlinedButton(onClick = onAddons) { Text("Gestionar addons") }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("EXPLORA POR UNIVERSOS", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GenreTile("Ciencia ficción", "Mundos por descubrir", Color(0xFF273F58), Modifier.weight(1f))
            GenreTile("Thriller", "Historias que atrapan", Color(0xFF4A303B), Modifier.weight(1f))
            GenreTile("Acción", "Adrenalina pura", Color(0xFF55432F), Modifier.weight(1f))
            GenreTile("Drama", "Grandes historias", Color(0xFF31504B), Modifier.weight(1f))
        }
    }
}

@Composable
private fun GenreTile(title: String, subtitle: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier.height(94.dp).background(Brush.linearGradient(listOf(color, Surface)), RoundedCornerShape(12.dp)).padding(12.dp), verticalArrangement = Arrangement.Bottom) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(subtitle, color = Color(0xFFD0D4DC), fontSize = 9.sp)
    }
}

@Composable
private fun CatalogScreen() {
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Catálogo", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("La estructura visual está preparada. En la siguiente fase conectaremos catálogos y metadatos reales.", color = TextMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todo", "Películas", "Series", "Tendencias").forEach { label ->
                Surface(color = if (label == "Todo") Red else Surface2, shape = RoundedCornerShape(20.dp)) {
                    Text(label, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        EmptyState("Tu catálogo está esperando", "Conectaremos la cuenta de Stremio y los addons para mostrar aquí contenido real.")
    }
}

@Composable
private fun AddonsScreen(
    addons: List<Addon>,
    onToggle: (String) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onRemove: (String) -> Unit,
    onAdd: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(26.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CENTRO DE CONTROL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Complementos", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("${addons.count { it.enabled }} activos · ${addons.size} instalados", color = TextMuted, fontSize = 12.sp)
            }
            Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("+ Añadir addon") }
        }
        Spacer(Modifier.height(18.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(addons, key = { it.address }) { addon ->
                Row(
                    Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(13.dp)).padding(horizontal = 15.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(38.dp).background(Surface2, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                        Text("✦", color = Gold, fontSize = 19.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(addon.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(addon.detail, color = TextMuted, fontSize = 11.sp)
                    }
                    TextButton(onClick = { onMoveUp(addon.address) }) { Text("↑") }
                    TextButton(onClick = { onMoveDown(addon.address) }) { Text("↓") }
                    TextButton(onClick = { onRemove(addon.address) }) { Text("×") }
                    Switch(checked = addon.enabled, onCheckedChange = { onToggle(addon.address) })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Los complementos se guardan en este dispositivo. La sincronización con Stremio todavía no está disponible.", color = TextMuted, fontSize = 10.sp)
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Ajustes", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        SettingCard("Cuenta Stremio", "Conectar cuenta y sincronizar biblioteca", "Próxima fase")
        SettingCard("Servicios Debrid", "Gestionar conexiones de servicios compatibles", "Próxima fase")
        SettingCard("Apariencia", "Tema, densidad y organización del catálogo", "En desarrollo")
        SettingCard("Reproducción", "Idioma, subtítulos y preferencias de vídeo", "Próxima fase")
    }
}

@Composable
private fun SettingCard(title: String, subtitle: String, status: String) {
    Row(Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(13.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TextMuted, fontSize = 11.sp)
        }
        Text(status, color = Gold, fontSize = 10.sp)
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(message, color = TextMuted, fontSize = 12.sp)
        }
    }
}
