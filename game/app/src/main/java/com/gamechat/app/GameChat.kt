package com.gamechat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = androidx.compose.material3.darkColorScheme(
                    primary = Cyan,
                    background = Black,
                    surface = Panel
                )
            ) {
                PlayHubApp()
            }
        }
    }
}

private val Black = Color(0xFF0A0D12)
private val Panel = Color(0xFF151A21)
private val PanelLight = Color(0xCC202731)
private val Cyan = Color(0xFF61C7F2)
private val Green = Color(0xFF58D68D)
private val Muted = Color(0xFF9BA5B1)
private val TextWhite = Color(0xFFF5F7FA)

private data class ChatItem(
    val name: String,
    val message: String,
    val time: String,
    val unread: Int = 0,
    val isChannel: Boolean = false,
    val color: Color = Cyan
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayHubApp() {
    var menuOpen by remember { mutableStateOf(false) }
    var selectedChat by remember { mutableStateOf<ChatItem?>(null) }
    var profileOpen by remember { mutableStateOf(false) }
    var addFriendOpen by remember { mutableStateOf(false) }
    var createRoomOpen by remember { mutableStateOf(false) }
    var createKind by remember { mutableStateOf("Групу") }
    var search by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("В мережі") }
    var googleConnected by remember { mutableStateOf(false) }
    val chats = remember {
        mutableStateOf(
            listOf(
                ChatItem("Saved Messages", "Збережено: новий APK", "12:42", 2),
                ChatItem("Команда PlayHub", "Макс: збірка готова", "12:30", 5),
                ChatItem("Оля", "Надіслала фото", "11:18", 1),
                ChatItem("Новини Sky", "Оновлення вийшло", "09:50", 0, true),
                ChatItem("Друзі по іграх", "Завтра граємо о 20:00", "Вчора", 8),
                ChatItem("Дмитро", "Добре, подивлюся", "Вчора", 0),
                ChatItem("Pixel Racing", "Новий турнір доступний", "Пн", 3, true)
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Black)) {
        if (selectedChat == null) {
            ChatsScreen(
                chats = chats.value,
                search = search,
                onSearchChange = { search = it },
                onMenu = { menuOpen = true },
                onChat = { selectedChat = it }
            )
        } else {
            ConversationScreen(
                chat = selectedChat!!,
                onBack = { selectedChat = null }
            )
        }

        if (menuOpen) {
            SideMenu(
                chats = chats.value,
                status = status,
                googleConnected = googleConnected,
                onClose = { menuOpen = false },
                onProfile = {
                    menuOpen = false
                    profileOpen = true
                },
                onAddFriend = {
                    menuOpen = false
                    addFriendOpen = true
                },
                onCreateRoom = { kind ->
                    createKind = kind
                    menuOpen = false
                    createRoomOpen = true
                },
                onChat = {
                    menuOpen = false
                    selectedChat = it
                }
            )
        }

        if (selectedChat == null) {
            ProfileBar(
                status = status,
                modifier = Modifier.align(Alignment.BottomCenter),
                onClick = { profileOpen = true }
            )
        }
    }

    if (profileOpen) {
        ProfileDialog(
            status = status,
            googleConnected = googleConnected,
            onStatusChange = { status = it },
            onGoogleChange = { googleConnected = it },
            onDismiss = { profileOpen = false }
        )
    }

    if (addFriendOpen) {
        AddFriendDialog(
            onDismiss = { addFriendOpen = false },
            onAdd = { name ->
                chats.value = listOf(ChatItem(name, "Новий чат", "Зараз")) + chats.value
                addFriendOpen = false
            }
        )
    }

    if (createRoomOpen) {
        CreateRoomDialog(
            kind = createKind,
            onDismiss = { createRoomOpen = false },
            onCreate = { name ->
                chats.value = listOf(
                    ChatItem(name, "Новий ${createKind.lowercase()}", "Зараз", isChannel = createKind == "Канал")
                ) + chats.value
                createRoomOpen = false
            }
        )
    }
}

@Composable
private fun ChatsScreen(
    chats: List<ChatItem>,
    search: String,
    onSearchChange: (String) -> Unit,
    onMenu: () -> Unit,
    onChat: (ChatItem) -> Unit
) {
    val visible = chats.filter {
        search.isBlank() ||
            it.name.contains(search, ignoreCase = true) ||
            it.message.contains(search, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().background(Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu, modifier = Modifier.size(44.dp)) {
                Text("☰", color = TextWhite, fontSize = 24.sp)
            }
            Text(
                "Чати",
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                color = TextWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {}, modifier = Modifier.size(44.dp)) {
                Text("＋", color = Cyan, fontSize = 24.sp)
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Пошук", color = Muted) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(visible) { chat ->
                ChatRow(chat = chat, onClick = { onChat(chat) })
            }
        }
    }
}

@Composable
private fun ChatRow(chat: ChatItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(
            size = 56.dp,
            online = chat.name == "Оля" || chat.name == "Дмитро",
            channel = chat.isChannel
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    chat.name,
                    modifier = Modifier.weight(1f),
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(chat.time, color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    chat.message,
                    modifier = Modifier.weight(1f),
                    color = Muted,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (chat.unread > 0) {
                    Box(
                        modifier = Modifier.size(22.dp).background(Cyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.unread.toString(), color = Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun Avatar(size: androidx.compose.ui.unit.Dp, online: Boolean = false, channel: Boolean = false) {
    Box(contentAlignment = Alignment.BottomEnd) {
        if (channel) {
            Box(
                modifier = Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(Cyan, Color(0xFF4B6EF5)))),
                contentAlignment = Alignment.Center
            ) {
                Text("▶", color = TextWhite, fontSize = (size.value * 0.28).sp)
            }
        } else {
            Image(
                painter = painterResource(id = R.drawable.telegram_avatar),
                contentDescription = null,
                modifier = Modifier.size(size).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        if (online) {
            Box(
                modifier = Modifier.size((size.value * 0.23).dp).background(Black, CircleShape).padding(2.dp)
                    .background(Green, CircleShape)
            )
        }
    }
}

@Composable
private fun ProfileBar(status: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(PanelLight)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(size = 48.dp, online = status == "В мережі")
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Користувач", color = TextWhite, fontWeight = FontWeight.Bold)
            Text(status, color = if (status == "В мережі") Green else Muted, fontSize = 12.sp)
        }
        Text("⚙", color = TextWhite.copy(alpha = 0.72f), fontSize = 20.sp)
    }
}

@Composable
private fun SideMenu(
    chats: List<ChatItem>,
    status: String,
    googleConnected: Boolean,
    onClose: () -> Unit,
    onProfile: () -> Unit,
    onAddFriend: () -> Unit,
    onCreateRoom: (String) -> Unit,
    onChat: (ChatItem) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xAA000000)).clickable(onClick = onClose)) {
        Column(
            modifier = Modifier.fillMaxHeight().width(300.dp)
                .background(Brush.horizontalGradient(listOf(Panel, Panel.copy(alpha = 0.94f))))
                .padding(bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(size = 64.dp, online = status == "В мережі")
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Користувач", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(status, color = if (status == "В мережі") Green else Muted, fontSize = 12.sp)
                }
                IconButton(onClick = onClose) {
                    Text("×", color = TextWhite, fontSize = 24.sp)
                }
            }

            MenuButton("＋ Додати друга", onClick = onAddFriend)
            MenuButton("Створити групу", onClick = { onCreateRoom("Групу") })
            MenuButton("Створити канал", onClick = { onCreateRoom("Канал") })
            MenuButton("Профіль і налаштування", onClick = onProfile)

            Text(
                "ЧАТИ",
                color = Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 18.dp, top = 14.dp, bottom = 6.dp)
            )
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(chats.take(6)) { chat ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onChat(chat) }.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(size = 42.dp, online = chat.name == "Оля")
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(chat.name, color = TextWhite, fontWeight = FontWeight.Medium)
                            Text(chat.message, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Text(
                if (googleConnected) "Google: підключено" else "Google: не підключено",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }
    }
}

@Composable
private fun MenuButton(text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.06f)
    ) {
        Text(
            text,
            color = TextWhite.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
        )
    }
}

@Composable
private fun ConversationScreen(chat: ChatItem, onBack: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    var messages by remember(chat) {
        mutableStateOf(listOf(chat.message, "Готово. Дивись оновлення.", "Напиши, коли будеш в мережі."))
    }

    Column(modifier = Modifier.fillMaxSize().background(Black)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(PanelLight).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Text("‹", color = TextWhite, fontSize = 30.sp) }
            Avatar(size = 42.dp)
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(chat.name, color = TextWhite, fontWeight = FontWeight.Bold)
                Text("в мережі", color = Cyan, fontSize = 12.sp)
            }
            IconButton(onClick = {}) { Text("☎", color = TextWhite, fontSize = 18.sp) }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Surface(
                        shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                        color = Color(0xCC2A5F78)
                    ) {
                        Text(message, color = TextWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(Panel).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Повідомлення", color = Muted) },
                shape = RoundedCornerShape(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = {
                if (draft.trim().isNotEmpty()) {
                    messages = messages + draft.trim()
                    draft = ""
                }
            }) {
                Text("➤", color = Cyan, fontSize = 22.sp)
            }
        }
    }
}

@Composable
private fun ProfileDialog(
    status: String,
    googleConnected: Boolean,
    onStatusChange: (String) -> Unit,
    onGoogleChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Профіль", color = TextWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Avatar(size = 88.dp, online = status == "В мережі")
                Text("Статус", color = TextWhite, fontWeight = FontWeight.Bold)
                listOf("В мережі", "Не турбувати", "Невидимий", "Відійшов").forEach { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onStatusChange(item) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (status == item) Cyan.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f)
                    ) {
                        Text(
                            item,
                            color = if (status == item) Cyan else TextWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Text(
                    "Google: ${if (googleConnected) "підключено" else "не підключено"}",
                    color = Muted,
                    fontSize = 12.sp
                )
                TextButton(onClick = { onGoogleChange(!googleConnected) }) {
                    Text(if (googleConnected) "Вийти з Google" else "Увійти через Google")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово", color = Cyan) } }
    )
}

@Composable
private fun AddFriendDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Додати друга", color = TextWhite) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Нікнейм або ID") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(enabled = name.trim().isNotEmpty(), onClick = { onAdd(name.trim()) }) {
                Text("Додати", color = Cyan)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати", color = Muted) } }
    )
}

@Composable
private fun CreateRoomDialog(kind: String, onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember(kind) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Створити $kind", color = TextWhite) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Назва") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(enabled = name.trim().isNotEmpty(), onClick = { onCreate(name.trim()) }) {
                Text("Створити", color = Cyan)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Скасувати", color = Muted) } }
    )
}

