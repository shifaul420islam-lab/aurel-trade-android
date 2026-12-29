package com.aureltrade.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Cream = Color(0xFFF7F6F0)
private val Sage = Color(0xFF718875)
private val Ink = Color(0xFF252B27)
private val Muted = Color(0xFF858B83)
private val Green = Color(0xFF4F8064)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AurelApp() }
    }
}

private enum class Tab(val title: String) {
    Home("Home"), Markets("Markets"), Practice("Practice"), Journal("Journal"), Coach("Coach")
}

@Composable
private fun AurelApp() {
    var tab by remember { mutableStateOf(Tab.Home) }
    var dark by remember { mutableStateOf(false) }
    val bg = if (dark) Color(0xFF171C19) else Cream
    val card = if (dark) Color(0xFF222A25) else Color(0xFFFFFEFA)
    val ink = if (dark) Color(0xFFECEFE9) else Ink
    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Color(0xFF9BB39C), background = bg, surface = card, onSurface = ink, onBackground = ink)
        else lightColorScheme(primary = Sage, background = bg, surface = card, onSurface = ink, onBackground = ink)) {
        Scaffold(containerColor = bg, bottomBar = {
            NavigationBar(containerColor = card, tonalElevation = 0.dp) {
                Tab.entries.forEach { item ->
                    val icon = when (item) {
                        Tab.Home -> Icons.Default.Home
                        Tab.Markets -> Icons.Default.ShowChart
                        Tab.Practice -> Icons.Default.School
                        Tab.Journal -> Icons.Default.MenuBook
                        Tab.Coach -> Icons.Default.AutoAwesome
                    }
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Icon(icon, contentDescription = item.title) },
                        label = { Text(item.title, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Sage, indicatorColor = Sage.copy(alpha = .13f), selectedTextColor = Sage))
                }
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().background(bg).padding(padding)) {
                when (tab) {
                    Tab.Home -> Home(ink, card, dark) { dark = !dark }
                    Tab.Markets -> Section("Markets", "Explore Binance Spot markets", "Live prices, searchable Spot pairs and charts are the next development milestone.")
                    Tab.Practice -> Section("Paper practice", "Learn by doing — without real money", "A virtual Spot wallet and fee-aware buy/sell simulator are coming next.")
                    Tab.Journal -> Section("Trade journal", "Every decision is a lesson", "Trade history, notes and performance analytics will live here.")
                    Tab.Coach -> Section("AI mentor", "Build skill, not signal dependency", "The mentor will review entries, exits, market structure, risk and recurring habits.")
                }
            }
        }
    }
}

@Composable
private fun Home(ink: Color, card: Color, dark: Boolean, toggleTheme: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("AUREL", color = Sage, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("TRADE", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                IconButton(onClick = toggleTheme) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle theme", tint = ink) }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Good practice starts here.", color = ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                Text("Learn. Practice. Improve.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = card), elevation = CardDefaults.cardElevation(0.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PAPER ACCOUNT", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
                        Surface(color = Sage.copy(alpha = .13f), shape = CircleShape) {
                            Text("SIMULATED", color = Sage, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                    Text("$1,000.00", color = ink, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
                    Text("Virtual balance · No real funds", color = Muted, fontSize = 12.sp)
                    HorizontalDivider(color = Muted.copy(alpha = .18f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Metric("Today's P&L", "$0.00", Green)
                        Metric("Open positions", "0", ink)
                        Metric("Total trades", "0", ink)
                    }
                }
            }
        }
        item { Text("Your workspace", color = ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickCard("Market watch", "Find a setup", Icons.Default.ShowChart, card, ink, Modifier.weight(1f))
                QuickCard("Trade journal", "Review decisions", Icons.Default.MenuBook, card, ink, Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = card), elevation = CardDefaults.cardElevation(0.dp)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Sage.copy(alpha = .13f), modifier = Modifier.size(42.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.AutoAwesome, null, tint = Sage) }
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("A thoughtful trading habit", color = ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Protect your capital. Record your reasoning. Learn from outcomes.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Text("BUILD STATUS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("Foundation preview · Live market data and paper execution are not connected yet.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Metric(label: String, value: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Muted, fontSize = 10.sp)
        Text(value, color = color, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QuickCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, card: Color, ink: Color, modifier: Modifier = Modifier) {
    Card(modifier.height(112.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = card), elevation = CardDefaults.cardElevation(0.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = Sage)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun Section(title: String, subtitle: String, detail: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("AUREL TRADE", color = Sage, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(title, color = MaterialTheme.colorScheme.onBackground, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Muted, fontSize = 15.sp)
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(0.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Construction, null, tint = Sage, modifier = Modifier.size(28.dp))
                Text("In development", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Text(detail, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}
