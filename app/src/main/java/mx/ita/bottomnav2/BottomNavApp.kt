package mx.ita.bottomnav2

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class BottomDestination(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val backgroundColor: Color,
    val accentColor: Color,
) {
    Home(
        labelRes = R.string.home_title,
        icon = Icons.Filled.Home,
        backgroundColor = Color(0xFF4F8E9D),
        accentColor = Color(0xFFD9F1F5),
    ),
    Favorites(
        labelRes = R.string.favorites_title,
        icon = Icons.Filled.Favorite,
        backgroundColor = Color(0xFF5B4B8A),
        accentColor = Color(0xFFF3D7FF),
    ),
    Email(
        labelRes = R.string.email_title,
        icon = Icons.Filled.Email,
        backgroundColor = Color(0xFF7C5B4B),
        accentColor = Color(0xFFFFE4D1),
    ),
    Profile(
        labelRes = R.string.profile_title,
        icon = Icons.Filled.Person,
        backgroundColor = Color(0xFF3D6A57),
        accentColor = Color(0xFFD5F5E3),
    ),
    Ubication(
        labelRes = R.string.ubication_title,
        icon = Icons.Filled.LocationOn,
        backgroundColor = Color(0xFF7A4E6E),
        accentColor = Color(0xFFFFD7EE),
    ),
}

@Composable
fun BottomNavApp() {
    val context = LocalContext.current
    var currentDestination by remember { mutableStateOf(BottomDestination.Home) }
    var fabExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = currentDestination.backgroundColor,
        floatingActionButton = {
            MultiActionFab(
                expanded = fabExpanded,
                onExpandedChange = { fabExpanded = it },
                onLanguageClick = {
                    fabExpanded = false
                    openLanguageSettings(context)
                },
                onShareClick = {
                    fabExpanded = false
                    shareApp(context)
                },
            )
        },
        bottomBar = {
            if (currentDestination != BottomDestination.Ubication) {
                BottomBar(
                    selectedDestination = currentDestination,
                    onDestinationSelected = {
                        currentDestination = it
                        fabExpanded = false
                    },
                )
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            currentDestination.backgroundColor,
                            currentDestination.backgroundColor.copy(alpha = 0.88f),
                            currentDestination.backgroundColor.copy(alpha = 0.72f),
                        ),
                    ),
                )
                .padding(paddingValues),
        ) {
            when (currentDestination) {
                BottomDestination.Home -> HomeScreen(
                    accentColor = currentDestination.accentColor,
                    onOpenFavorites = {
                        currentDestination = BottomDestination.Favorites
                        fabExpanded = false
                    },
                    onOpenLanguageSettings = {
                        fabExpanded = false
                        openLanguageSettings(context)
                    },
                    onShareApp = {
                        fabExpanded = false
                        shareApp(context)
                    },
                )
                BottomDestination.Favorites -> FavoritesScreen(
                    accentColor = currentDestination.accentColor,
                )
                BottomDestination.Email -> EmailScreen(
                    accentColor = currentDestination.accentColor,
                )
                BottomDestination.Profile -> ProfileScreen(
                    accentColor = currentDestination.accentColor,
                )
                BottomDestination.Ubication -> UbicationScreen(
                    accentColor = currentDestination.accentColor,
                    onBackHome = {
                        currentDestination = BottomDestination.Home
                    },
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    selectedDestination: BottomDestination,
    onDestinationSelected: (BottomDestination) -> Unit,
) {
    Surface(tonalElevation = 8.dp) {
        NavigationBar(modifier = Modifier.navigationBarsPadding()) {
            BottomDestination.entries.forEach { destination ->
                NavigationBarItem(
                    selected = selectedDestination == destination,
                    onClick = { onDestinationSelected(destination) },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = stringResource(destination.labelRes),
                        )
                    },
                    label = { Text(text = stringResource(destination.labelRes)) },
                )
            }
        }
    }
}

@Composable
private fun MultiActionFab(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onLanguageClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.9f),
        ) {
            ActionRow(
                label = stringResource(R.string.fab_change_language),
                icon = Icons.Filled.Language,
                onClick = onLanguageClick,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.9f),
        ) {
            ActionRow(
                label = stringResource(R.string.fab_share),
                icon = Icons.Filled.Share,
                onClick = onShareClick,
            )
        }
        FloatingActionButton(
            onClick = { onExpandedChange(!expanded) },
        ) {
            Icon(
                imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.Add,
                contentDescription = if (expanded) {
                    stringResource(R.string.fab_menu_close)
                } else {
                    stringResource(R.string.fab_menu_open)
                },
            )
        }
    }
}

@Composable
private fun ActionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            tonalElevation = 2.dp,
            color = Color.White.copy(alpha = 0.95f),
        ) {
            TextButton(onClick = onClick) {
                Text(text = label, color = Color(0xFF24313A))
            }
        }
        SmallFloatingActionButton(onClick = onClick) {
            Icon(imageVector = icon, contentDescription = label)
        }
    }
}

@Composable
private fun HomeScreen(
    accentColor: Color,
    onOpenFavorites: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onShareApp: () -> Unit,
) {
    ScreenContent(
        title = stringResource(R.string.home_title),
        subtitle = stringResource(R.string.home_intro),
        accentColor = accentColor,
        facts = listOf(
            stringResource(R.string.home_fact_one),
            stringResource(R.string.home_fact_two),
            stringResource(R.string.home_fact_three),
        ),
    ) {
        Text(
            text = stringResource(R.string.quick_actions_title),
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        QuickActionChip(
            label = stringResource(R.string.quick_action_favorites),
            icon = Icons.Filled.Favorite,
            onClick = onOpenFavorites,
        )
        QuickActionChip(
            label = stringResource(R.string.quick_action_language),
            icon = Icons.Filled.Language,
            onClick = onOpenLanguageSettings,
        )
        QuickActionChip(
            label = stringResource(R.string.quick_action_share),
            icon = Icons.Filled.Share,
            onClick = onShareApp,
        )
    }
}

@Composable
private fun FavoritesScreen(accentColor: Color) {
    ScreenContent(
        title = stringResource(R.string.favorites_title),
        subtitle = stringResource(R.string.favorites_intro),
        accentColor = accentColor,
        facts = listOf(
            stringResource(R.string.favorites_fact_one),
            stringResource(R.string.favorites_fact_two),
            stringResource(R.string.favorites_fact_three),
        ),
    ) {
        HighlightCard(
            title = stringResource(R.string.section_highlights),
            description = stringResource(R.string.favorites_intro),
            accentColor = accentColor,
        )
    }
}

@Composable
private fun EmailScreen(accentColor: Color) {
    ScreenContent(
        title = stringResource(R.string.email_title),
        subtitle = stringResource(R.string.email_intro),
        accentColor = accentColor,
        facts = listOf(
            stringResource(R.string.email_fact_one),
            stringResource(R.string.email_fact_two),
            stringResource(R.string.email_fact_three),
        ),
    ) {
        HighlightCard(
            title = stringResource(R.string.section_contact),
            description = stringResource(R.string.email_intro),
            accentColor = accentColor,
        )
    }
}

@Composable
private fun ProfileScreen(accentColor: Color) {
    ScreenContent(
        title = stringResource(R.string.profile_title),
        subtitle = stringResource(R.string.profile_intro),
        accentColor = accentColor,
        facts = listOf(
            stringResource(R.string.profile_fact_one),
            stringResource(R.string.profile_fact_two),
            stringResource(R.string.profile_fact_three),
        ),
    ) {
        HighlightCard(
            title = stringResource(R.string.section_details),
            description = stringResource(R.string.profile_intro),
            accentColor = accentColor,
        )
    }
}

@Composable
private fun UbicationScreen(
    accentColor: Color,
    onBackHome: () -> Unit,
) {
    ScreenContent(
        title = stringResource(R.string.ubication_title),
        subtitle = stringResource(R.string.ubication_intro),
        accentColor = accentColor,
        facts = listOf(
            stringResource(R.string.ubication_fact_one),
            stringResource(R.string.ubication_fact_two),
            stringResource(R.string.ubication_fact_three),
        ),
    ) {
        HighlightCard(
            title = stringResource(R.string.section_location),
            description = stringResource(R.string.ubication_intro),
            accentColor = accentColor,
        )
        Button(onClick = onBackHome, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.back_home))
        }
    }
}

@Composable
private fun ScreenContent(
    title: String,
    subtitle: String,
    accentColor: Color,
    facts: List<String>,
    extraContent: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        HeroCard(title = title, subtitle = subtitle, accentColor = accentColor)
        FactsCard(facts = facts, accentColor = accentColor)
        extraContent()
        Spacer(modifier = Modifier.height(88.dp))
    }
}

@Composable
private fun HeroCard(
    title: String,
    subtitle: String,
    accentColor: Color,
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = title,
                    modifier = Modifier.size(54.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.86f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun FactsCard(
    facts: List<String>,
    accentColor: Color,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            facts.forEach { fact ->
                FactRow(text = fact, accentColor = accentColor)
            }
        }
    }
}

@Composable
private fun FactRow(
    text: String,
    accentColor: Color,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(accentColor),
        )
        Text(
            text = text,
            color = Color(0xFF24313A),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HighlightCard(
    title: String,
    description: String,
    accentColor: Color,
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White.copy(alpha = 0.9f)),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                color = accentColor.copy(alpha = 0.95f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                color = Color(0xFF24313A),
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
            )
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

private fun openLanguageSettings(context: Context) {
    val intent = Intent(Settings.ACTION_LOCALE_SETTINGS)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            context.getString(R.string.language_settings_unavailable),
            Toast.LENGTH_SHORT,
        ).show()
        context.startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

private fun shareApp(context: Context) {
    val shareText = context.getString(R.string.share_text, context.getString(R.string.app_name))
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    val chooser = Intent.createChooser(shareIntent, context.getString(R.string.share_chooser_title))
    context.startActivity(chooser)
}