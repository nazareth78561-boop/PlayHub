package com.gamechat.app

import android.os.Bundle
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                GameChatApp()
            }
        }
    }
}

private val Ink = Color(0xFF17202A)
private val Muted = Color(0xFF8795A5)
private val CardBackground = Color(0xFFFFFFFF)
private val PageBackground = Color(0xFFF5F7FB)
private val Purple = Color(0xFF7357FF)
private val Pink = Color(0xFFFF5C93)

data class GameChatItem(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val color: Color,
    val badge: String? = null
)

private val games = listOf(
    GameChatItem("Nebula Arena", "1 284 online", "⚡", Color(0xFF6747F5)),
    GameChatItem("Pixel Racing", "842 online", "🏁", Color(0xFF00A9A5)),
    GameChatItem("Sky Legends", "2 105 online", "🚀", Color(0xFFFF7A5C)),
    GameChatItem("Magic Quest", "615 online", "🗺️", Color(0xFFFCB35B))
)

private val videoItems = listOf(
    GameChatItem("Як побудувати ігровий командний драфт", "Pro Gamer · 18 хв", "▶", Color(0xFF7357FF), "12K"),
    GameChatItem("Повний розбір фіналу сезону", "Arena Live · 42 хв", "🎬", Color(0xFFE94F64), "8.4K"),
    GameChatItem("Презентація оновлення 2026", "Sky Legends · 6 хв", "📊", Color(0xFF43A047), "3.1K")
)

private val chats = listOf(
    GameChatItem("Команда Nebula", "Макс: Уже влаштувався!", "N", Purple, "3"),
    GameChatItem("Оля і Дмитро", "Надсилаю презентацію", "О", Pink, null),
    GameChatItem("Друзі по іграх", "Артем: Граємо о 20:00?", "D", Color(0xFF00A9A5), "12"),
    GameChatItem("Новини Sky Legends", "Глобальне оновлення вийшло", "S", Color(0xFFFCB35B), "1")
)

private val communities = listOf(
    GameChatItem("Nebula Україна", "18 420 учасників", "NU", Purple),
    GameChatItem("Кіберспортивний клуб", "8 126 учасників", "КС", Pink),
    GameChatItem("Кіно та ігри", "5 880 учасників", "KG", Color(0xFF43A047))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameChatApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var profileName by remember { mutableStateOf("") }
    var googleConnected by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf<String?>(null) }
    var friendDialogOpen by remember { mutableStateOf(false) }
    var friendQuery by remember { mutableStateOf("") }
    val communityItems = remember { mutableStateOf(communities) }
    val chatItems = remember { mutableStateOf(chats) }

    Scaffold(
        containerColor = PageBackground,
        topBar = {
            GameChatTopBar(selectedTab)
        },
        bottomBar = {
            GameChatBottomBar(
                selectedTab = selectedTab,
                onSelected = { selectedTab = it }
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = PageBackground
        ) {
            when (selectedTab) {
                0 -> GamesScreen()
                1 -> VideosScreen()
                2 -> ChatsScreen(
                    chatItems = chatItems.value,
                    onAddFriend = { friendDialogOpen = true }
                )
                3 -> CommunitiesScreen(
                    communityItems = communityItems.value,
                    onCreate = { showCreateDialog = it }
                )
                else -> ProfileScreen(
                    profileName = profileName,
                    googleConnected = googleConnected,
                    onProfileNameChange = { profileName = it },
                    onGoogleToggle = { googleConnected = it }
                )
            }
        }
    }

    if (friendDialogOpen) {
        AddFriendDialog(
            query = friendQuery,
            onQueryChange = { friendQuery = it },
            onDismiss = { friendDialogOpen = false },
            onAdd = {
                if (friendQuery.trim().isNotEmpty()) {
                    chatItems.value = chatItems.value + GameChatItem(
                        friendQuery.trim(),
                        "Новий чат",
                        friendQuery.trim().take(1).uppercase(),
                        Purple,
                        null
                    )
                    friendQuery = ""
                    friendDialogOpen = false
                }
            }
        )
    }

    showCreateDialog?.let { kind ->
        CreateCommunityDialog(
            kind = kind,
            onDismiss = { showCreateDialog = null },
            onCreate = { name ->
                communityItems.value = communityItems.value + GameChatItem(
                    name,
                    if (kind == "Канал") "Новий канал" else "Нова група",
                    name.take(2).uppercase(),
                    Pink
                )
                showCreateDialog = null
            }
        )
    }
}

@Composable
private fun GameChatTopBar(selectedTab: Int) {
    val titles = listOf("Ігри", "Відео", "Розмови", "Спільноти", "Профіль")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PageBackground)
            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titles[selectedTab],
            modifier = Modifier.weight(1f),
            color = Ink,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = {}) {
            Text("⌕", color = Ink, fontSize = 25.sp)
        }
        IconButton(onClick = {}) {
            Box(
                contentAlignment = Alignment.TopEnd,
                modifier = Modifier.size(28.dp)
            ) {
                Text("♢", color = Ink, fontSize = 24.sp)
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(Pink, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun GameChatBottomBar(
    selectedTab: Int,
    onSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = CardBackground,
        tonalElevation = 0.dp
    ) {
        val tabs = listOf(
            "🎮" to "Ігри",
            "▶" to "Відео",
            "☵" to "Чати",
            "◎" to "Спільноти",
            "●" to "Профіль"
        )

        tabs.forEachIndexed { index, (icon, label) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onSelected(index) },
                icon = { Text(icon, fontSize = 20.sp) },
                label = { Text(label, fontSize = 11.sp) },
                alwaysShowLabel = true
            )
        }
    }
}

@Composable
private fun GamesScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            FeaturedGameCard()
        }
        item {
            SectionTitle("Популярні ігри", "Усі")
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(games) { game -> GameTile(game) }
            }
        }
        item {
            SectionTitle("Прямі ефіри", "Усі")
        }
        items(games.take(3)) { game ->
            LiveStreamRow(game)
        }
    }
}

@Composable
private fun FeaturedGameCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Purple)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .size(128.dp)
                    .background(Color(0x55FFFFFF), CircleShape)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text("ГРА ТИЖНЯ", color = Color(0xFFE5DEFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Nebula Arena", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White
                ) {
                    Text(
                        "  Грати  ",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = Purple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            Text(
                "🚀",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 30.dp, end = 28.dp),
                fontSize = 58.sp
            )
        }
    }
}

@Composable
private fun GameTile(game: GameChatItem) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .height(188.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(game.color, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(game.emoji, fontSize = 48.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(game.title, color = Ink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(game.subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LiveStreamRow(game: GameChatItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .background(game.color, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(game.emoji, fontSize = 34.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Pink
                ) {
                    Text(" LIVE ", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(5.dp))
                Text(game.title, color = Ink, fontWeight = FontWeight.Bold)
                Text(game.subtitle, color = Muted, fontSize = 12.sp)
            }
            Text("•••", color = Muted)
        }
    }
}

@Composable
private fun VideosScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Для вас", "Показати все")
        }
        items(videoItems) { video -> VideoCard(video) }
    }
}

@Composable
private fun VideoCard(video: GameChatItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(video.color),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(Color(0xCCFFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶", color = video.color, fontSize = 20.sp)
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xB3000000)
                ) {
                    Text(" ${video.badge ?: "LIVE"} ", modifier = Modifier.padding(5.dp), color = Color.White, fontSize = 10.sp)
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(video.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(video.subtitle, color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ChatsScreen(
    chatItems: List<GameChatItem>,
    onAddFriend: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Останні розмови",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                TextButton(onClick = onAddFriend) {
                    Text("＋ Додати друга", color = Purple)
                }
            }
        }
        items(chatItems) { chat -> ChatRow(chat) }
    }
}

@Composable
private fun ChatRow(chat: GameChatItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {},
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(chat.color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(chat.emoji, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(chat.title, color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(chat.subtitle, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            chat.badge?.let { badge ->
                Surface(
                    modifier = Modifier.size(24.dp),
                    shape = CircleShape,
                    color = Purple
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunitiesScreen(
    communityItems: List<GameChatItem>,
    onCreate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Твої спільноти",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                TextButton(onClick = { onCreate("Група") }) {
                    Text("＋ Група", color = Purple)
                }
                TextButton(onClick = { onCreate("Канал") }) {
                    Text("Канал", color = Pink)
                }
            }
        }
        items(communityItems) { community -> CommunityRow(community) }
        item {
            Spacer(Modifier.height(8.dp))
            SectionTitle("Канали та групи", "")
        }
        items(chats.take(3)) { chat -> ChatRow(chat) }
    }
}

@Composable
private fun CommunityRow(community: GameChatItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(community.color, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(community.emoji, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(community.title, color = Ink, fontWeight = FontWeight.Bold)
                Text(community.subtitle, color = Muted, fontSize = 12.sp)
            }
            Text("›", color = Muted, fontSize = 28.sp)
        }
    }
}

@Composable
private fun ProfileScreen(
    profileName: String,
    googleConnected: Boolean,
    onProfileNameChange: (String) -> Unit,
    onGoogleToggle: (Boolean) -> Unit
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var privateProfile by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(Purple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (profileName.isBlank()) "PH" else profileName.take(2).uppercase(),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = profileName,
                        onValueChange = onProfileNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ім’я профілю") },
                        singleLine = true
                    )
                }
            }
        }

        item {
            SettingsRow(
                title = "Сповіщення",
                subtitle = "Повідомлення та новини",
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
        }

        item {
            SettingsRow(
                title = "Приватний профіль",
                subtitle = "Показувати лише друзям",
                checked = privateProfile,
                onCheckedChange = { privateProfile = it }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color(0xFFEAF1FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", color = Color(0xFF4285F4), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Google", color = Ink, fontWeight = FontWeight.Bold)
                        Text(
                            if (googleConnected) "Аккаунт підключено" else "Не підключено",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = { onGoogleToggle(!googleConnected) }) {
                        Text(if (googleConnected) "Вийти" else "Увійти")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun AddFriendDialog(
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onAdd: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Додати друга") },
        text = {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Нікнейм або ID користувача") },
                singleLine = true
            )
        },
        confirmButton = { TextButton(onClick = onAdd) { Text("Додати") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
private fun CreateCommunityDialog(
    kind: String,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember(kind) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Створити $kind".lowercase().replaceFirstChar { it.titlecase() }) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Назва $kind".lowercase()) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                onClick = { onCreate(name.trim()) }
            ) { Text("Створити") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати") } }
    )
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = Ink,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        if (action.isNotEmpty()) {
            Text(action, color = Purple, fontWeight = FontWeight.Medium, fontSize = 13.sp)
        }
    }
}
