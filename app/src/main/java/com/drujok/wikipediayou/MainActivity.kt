package com.drujok.wikipediayou

import android.content.Context
import android.content.Intent
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import java.io.File
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class WikiArticle(
    val title: String,
    val snippet: String,
    val fullText: String = "",
    val imageUrl: String? = null,
    val lang: String = "ru",
    val savedAt: Long = System.currentTimeMillis()
)

data class AppStrings(
    val searchPlaceholder: String,
    val random: String,
    val tabSearch: String,
    val tabOffline: String,
    val tabFav: String,
    val tabHistory: String,
    val tabOptions: String,
    val offlineTitle: String,
    val favTitle: String,
    val historyTitle: String,
    val optionsTitle: String,
    val emptySearch: String,
    val emptyOffline: String,
    val emptyFav: String,
    val emptyHistory: String,
    val langTitle: String,
    val themeTitle: String,
    val themeAuto: String,
    val themeLight: String,
    val themeDark: String,
    val animTitle: String,
    val animOff: String,
    val animFast: String,
    val animSmooth: String,
    val fontSize: String,
    val checkUpdates: String,
    val openInWiki: String,
    val minRead: String,
    val chooseLangTitle: String,
    val chooseLangText: String,
    val topics: List<String>
)

fun getStrings(lang: String): AppStrings = when (lang) {
    "uk" -> AppStrings(
        searchPlaceholder = "Пошук у Вікіпедії (uk)...",
        random = "Випадкова",
        tabSearch = "Пошук",
        tabOffline = "Офлайн",
        tabFav = "Обране",
        tabHistory = "Історія",
        tabOptions = "Опції",
        offlineTitle = "Офлайн",
        favTitle = "Обране",
        historyTitle = "Історія",
        optionsTitle = "Налаштування",
        emptySearch = "Введіть запит або натисніть «Випадкова»",
        emptyOffline = "Немає збережених офлайн-статей",
        emptyFav = "В обраному поки порожньо",
        emptyHistory = "Історія порожня",
        langTitle = "Мова Вікіпедії та інтерфейсу",
        themeTitle = "Тема",
        themeAuto = "Авто",
        themeLight = "Світла",
        themeDark = "Темна",
        animTitle = "Анімації",
        animOff = "Вимк",
        animFast = "Швидкі",
        animSmooth = "Плавні",
        fontSize = "Розмір шрифту",
        checkUpdates = "Перевірити оновлення",
        openInWiki = "Відкрити у Вікіпедії",
        minRead = "хв читання",
        chooseLangTitle = "Оберіть мову / Choose language",
        chooseLangText = "Цю мову можна буде будь-коли змінити в налаштуваннях.",
        topics = listOf("Космос", "Linux", "Python", "Україна", "Штучний інтелект")
    )
    "en" -> AppStrings(
        searchPlaceholder = "Search Wikipedia (en)...",
        random = "Random",
        tabSearch = "Search",
        tabOffline = "Offline",
        tabFav = "Saved",
        tabHistory = "History",
        tabOptions = "Options",
        offlineTitle = "Offline",
        favTitle = "Saved",
        historyTitle = "History",
        optionsTitle = "Settings",
        emptySearch = "Type a query or tap Random",
        emptyOffline = "No saved offline articles",
        emptyFav = "No favorites yet",
        emptyHistory = "History is empty",
        langTitle = "Wikipedia & App Language",
        themeTitle = "Theme",
        themeAuto = "Auto",
        themeLight = "Light",
        themeDark = "Dark",
        animTitle = "Animations",
        animOff = "Off",
        animFast = "Fast",
        animSmooth = "Smooth",
        fontSize = "Font size",
        checkUpdates = "Check updates",
        openInWiki = "Open in Wikipedia",
        minRead = "min read",
        chooseLangTitle = "Choose language",
        chooseLangText = "You can change it anytime in Settings.",
        topics = listOf("Space", "Linux", "Python", "Science", "Artificial intelligence")
    )
    else -> AppStrings(
        searchPlaceholder = "Поиск в Википедии (ru)...",
        random = "Случайная",
        tabSearch = "Поиск",
        tabOffline = "Офлайн",
        tabFav = "Избр.",
        tabHistory = "История",
        tabOptions = "Опции",
        offlineTitle = "Офлайн",
        favTitle = "Избранное",
        historyTitle = "История",
        optionsTitle = "Настройки",
        emptySearch = "Введите запрос или нажмите «Случайная»",
        emptyOffline = "Нет сохранённых офлайн-статей",
        emptyFav = "В избранном пока пусто",
        emptyHistory = "История пуста",
        langTitle = "Язык Википедии и интерфейса",
        themeTitle = "Тема",
        themeAuto = "Авто",
        themeLight = "Светлая",
        themeDark = "Тёмная",
        animTitle = "Анимации",
        animOff = "Выкл",
        animFast = "Быстрые",
        animSmooth = "Плавные",
        fontSize = "Размер шрифта",
        checkUpdates = "Проверить обновления",
        openInWiki = "Открыть в Википедии",
        minRead = "мин чтения",
        chooseLangTitle = "Выберите язык / Choose language",
        chooseLangText = "Язык можно изменить в любой момент в настройках.",
        topics = listOf("Космос", "Linux", "Python", "Наука", "Искусственный интеллект")
    )
}

class WikiStore(context: Context) {
    private val prefs = context.getSharedPreferences("wikipediayou_store", Context.MODE_PRIVATE)

    fun loadList(key: String): List<WikiArticle> {
        val raw = prefs.getString(key, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                WikiArticle(
                    title = o.getString("title"),
                    snippet = o.optString("snippet", ""),
                    fullText = o.optString("fullText", ""),
                    imageUrl = o.optString("imageUrl").takeIf { it.isNotEmpty() },
                    lang = o.optString("lang", "ru"),
                    savedAt = o.optLong("savedAt", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveList(key: String, list: List<WikiArticle>) {
        val arr = JSONArray()
        list.take(100).forEach { a ->
            arr.put(JSONObject().apply {
                put("title", a.title)
                put("snippet", a.snippet)
                put("fullText", a.fullText)
                put("imageUrl", a.imageUrl ?: "")
                put("lang", a.lang)
                put("savedAt", a.savedAt)
            })
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    fun getString(key: String, default: String): String = prefs.getString(key, default) ?: default
    fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()
    fun getFloat(key: String, default: Float): Float = prefs.getFloat(key, default)
    fun putFloat(key: String, value: Float) = prefs.edit().putFloat(key, value).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val store = remember { WikiStore(context) }
            var themeMode by remember { mutableStateOf(store.getString("theme", "system")) }
            val darkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            val colorScheme = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                }
                darkTheme -> darkColorScheme()
                else -> lightColorScheme()
            }
            MaterialTheme(colorScheme = colorScheme) {
                WikipediaYouApp(themeMode = themeMode, onThemeChange = {
                    themeMode = it
                    store.putString("theme", it)
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WikipediaYouApp(themeMode: String, onThemeChange: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { WikiStore(context) }

    var currentTab by remember { mutableStateOf(0) } // 0=Поиск, 1=Офлайн, 2=Избранное, 3=История, 4=Настройки
    var lang by remember { mutableStateOf(store.getString("lang", "ru")) }
    var langPicked by remember { mutableStateOf(store.getString("lang_picked", "false") == "true") }
    val tr = remember(lang) { getStrings(lang) }
    var currentIcon by remember { mutableStateOf(store.getString("app_icon", ".MainActivityClassic")) }
    val shortcutPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                pinCustomShortcut(context, uri)
                Toast.makeText(context, "Ярлык со своей фоткой создан!", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Не удалось создать ярлык", Toast.LENGTH_SHORT).show()
            }
        }
    }
    var userAvatarId by remember { mutableStateOf(store.getString("user_avatar_id", "av_0")) }
    var customAvatarPath by remember { mutableStateOf(store.getString("custom_avatar_path", "")) }
    var showAvatarPicker by remember { mutableStateOf(false) }

    val avatarPresets = remember {
        listOf(
            "av_0" to ("📚" to 0xFF1E88E5),
            "av_1" to ("🚀" to 0xFF5E35B1),
            "av_2" to ("🧠" to 0xFFD81B60),
            "av_3" to ("🌌" to 0xFF283593),
            "av_4" to ("🦊" to 0xFFEF6C00),
            "av_5" to ("🐱" to 0xFF8E24AA),
            "av_6" to ("🐺" to 0xFF455A64),
            "av_7" to ("🐼" to 0xFF2E7D32),
            "av_8" to ("🤖" to 0xFF00838F),
            "av_9" to ("⚡" to 0xFFF9A825),
            "av_10" to ("🔥" to 0xFFC62828),
            "av_11" to ("🌙" to 0xFF37474F),
            "av_12" to ("🎮" to 0xFF6A1B9A),
            "av_13" to ("🎧" to 0xFF00695C),
            "av_14" to ("🌍" to 0xFF1565C0),
            "av_15" to ("⭐" to 0xFFAD1457)
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val dest = File(context.filesDir, "user_avatar_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                customAvatarPath = dest.absolutePath
                userAvatarId = "custom"
                store.putString("custom_avatar_path", customAvatarPath)
                store.putString("user_avatar_id", "custom")
                showAvatarPicker = false
            }
        }
    }
    var fontSize by remember { mutableStateOf(store.getFloat("fontSize", 16f)) }
    var animSpeed by remember { mutableStateOf(store.getString("animSpeed", "smooth")) }
    val animMs = when (animSpeed) { "off" -> 0; "fast" -> 150; else -> 320 }
    var query by remember { mutableStateOf("") }

    var searchResults by remember { mutableStateOf<List<WikiArticle>>(emptyList()) }
    var offlineList by remember { mutableStateOf(store.loadList("offline")) }
    var favorites by remember { mutableStateOf(store.loadList("favorites")) }
    var history by remember { mutableStateOf(store.loadList("history")) }

    var isLoading by remember { mutableStateOf(false) }
    var activeArticle by remember { mutableStateOf<WikiArticle?>(null) }
    var isTtsSpeaking by remember { mutableStateOf(false) }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) {}
        tts = engine
        onDispose { engine.stop(); engine.shutdown() }
    }

    fun doSearch(q: String) {
        if (q.isBlank()) return
        scope.launch {
            isLoading = true
            searchResults = runCatching { searchWikipedia(q, lang) }.getOrDefault(emptyList())
            isLoading = false
        }
    }

    fun openArticle(article: WikiArticle, forceOffline: Boolean = false) {
        val saved = offlineList.find { it.title == article.title && it.lang == article.lang }
        if (saved != null && saved.fullText.isNotEmpty()) {
            activeArticle = saved
            val upd = listOf(saved) + history.filter { it.title != saved.title }
            history = upd
            store.saveList("history", upd)
            if (forceOffline) return
        } else {
            activeArticle = article.copy(fullText = "Загрузка статьи...")
        }

        scope.launch {
            val loaded = runCatching { fetchArticleFull(article.title, article.lang) }.getOrNull()
            if (loaded != null) {
                activeArticle = loaded
                val upd = listOf(loaded) + history.filter { it.title != loaded.title }
                history = upd
                store.saveList("history", upd)
            } else if (saved == null) {
                activeArticle = article.copy(fullText = "Не удалось загрузить статью. Проверь интернет или открой сохранённую в разделе «Офлайн».")
            }
        }
    }

    fun openRandomArticle() {
        scope.launch {
            isLoading = true
            val rnd = runCatching { fetchRandomArticle(lang) }.getOrNull()
            isLoading = false
            if (rnd != null) openArticle(rnd)
            else Toast.makeText(context, "Ошибка сети", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleOffline(article: WikiArticle) {
        val exists = offlineList.any { it.title == article.title && it.lang == article.lang }
        val upd = if (exists) {
            offlineList.filter { !(it.title == article.title && it.lang == article.lang) }
        } else {
            listOf(article) + offlineList
        }
        offlineList = upd
        store.saveList("offline", upd)
        Toast.makeText(context, if (exists) "Удалено из офлайна" else "Сохранено для офлайна", Toast.LENGTH_SHORT).show()
    }

    fun toggleFavorite(article: WikiArticle) {
        val exists = favorites.any { it.title == article.title && it.lang == article.lang }
        val upd = if (exists) favorites.filter { !(it.title == article.title && it.lang == article.lang) } else listOf(article) + favorites
        favorites = upd
        store.saveList("favorites", upd)
        Toast.makeText(context, if (exists) "Убрано из избранного" else "Добавлено в избранное", Toast.LENGTH_SHORT).show()
    }

    fun speakArticle(article: WikiArticle) {
        val engine = tts ?: return
        if (isTtsSpeaking) {
            engine.stop()
            isTtsSpeaking = false
        } else {
            engine.language = Locale(article.lang)
            engine.speak(article.fullText.take(3500), TextToSpeech.QUEUE_FLUSH, null, "wiki_tts")
            isTtsSpeaking = true
        }
    }

    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text(if (lang == "en") "Choose avatar" else if (lang == "uk") "Оберіть аватар" else "Выберите аватар") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(240.dp)
                    ) {
                        items(avatarPresets) { (id, pair) ->
                            val (emoji, colorHex) = pair
                            val selected = userAvatarId == id
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(androidx.compose.ui.graphics.Color(colorHex))
                                    .then(
                                        if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                        else Modifier
                                    )
                                    .clickable {
                                        userAvatarId = id
                                        store.putString("user_avatar_id", id)
                                        showAvatarPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, style = MaterialTheme.typography.headlineSmall)
                            }
                        }
                    }
                    Button(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (lang == "en") "Upload from gallery" else if (lang == "uk") "Завантажити з галереї" else "Загрузить свою из галереи")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAvatarPicker = false }) {
                    Text(if (lang == "en") "Close" else if (lang == "uk") "Закрити" else "Закрыть")
                }
            }
        )
    }

    if (!langPicked) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(tr.chooseLangTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr.chooseLangText)
                    Spacer(Modifier.height(4.dp))
                    listOf("ru" to "🇷🇺 Русский", "uk" to "🇺🇦 Українська", "en" to "🇬🇧 English").forEach { (id, label) ->
                        Button(
                            onClick = {
                                lang = id
                                langPicked = true
                                store.putString("lang", id)
                                store.putString("lang_picked", "true")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(label) }
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Плавный полноэкранный просмотр статьи
    AnimatedVisibility(
        visible = activeArticle != null,
        enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(animMs)) + fadeIn(tween(animMs)),
        exit = slideOutVertically(targetOffsetY = { it / 2 }, animationSpec = tween(animMs)) + fadeOut(tween(animMs))
    ) {
        activeArticle?.let { art ->
            BackHandler {
                tts?.stop(); isTtsSpeaking = false
                activeArticle = null
            }
            val isOffline = offlineList.any { it.title == art.title && it.lang == art.lang }
            val isFav = favorites.any { it.title == art.title && it.lang == art.lang }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(art.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        navigationIcon = {
                            IconButton(onClick = { tts?.stop(); isTtsSpeaking = false; activeArticle = null }) {
                                Icon(Icons.Rounded.ArrowBack, "Назад")
                            }
                        },
                        actions = {
                            IconButton(onClick = { speakArticle(art) }) {
                                Icon(if (isTtsSpeaking) Icons.Rounded.StopCircle else Icons.Rounded.RecordVoiceOver, "Озвучить")
                            }
                            IconButton(onClick = { toggleOffline(art) }) {
                                Icon(if (isOffline) Icons.Rounded.DownloadDone else Icons.Rounded.Download, "Офлайн")
                            }
                            IconButton(onClick = { toggleFavorite(art) }) {
                                Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, "Избранное")
                            }
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${art.title}\nhttps://${art.lang}.wikipedia.org/wiki/${URLEncoder.encode(art.title, "UTF-8")}")
                                }
                                context.startActivity(Intent.createChooser(intent, "Поделиться"))
                            }) { Icon(Icons.Rounded.Share, "Поделиться") }
                        }
                    )
                }
            ) { p ->
                Column(
                    Modifier.fillMaxSize().padding(p).verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    if (!art.imageUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = art.imageUrl, contentDescription = art.title, contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                    Text(art.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    val words = art.fullText.split(Regex("\\s+")).count { it.isNotBlank() }
                    val readMin = maxOf(1, words / 180)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("⏱ ~$readMin ${tr.minRead}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = {
                            val url = "https://${art.lang}.wikipedia.org/wiki/${URLEncoder.encode(art.title, "UTF-8")}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }) { Text(tr.openInWiki) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        art.fullText.ifEmpty { art.snippet },
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.55f).sp
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }

    if (activeArticle != null) return

    Scaffold(
        topBar = {
            if (currentTab == 0) {
                Column(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(tr.searchPlaceholder) },
                        singleLine = true,
                        shape = CircleShape,
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { doSearch(query) }) { Icon(Icons.Rounded.ArrowForward, "Найти") }
                            }
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            AssistChip(
                                onClick = { openRandomArticle() },
                                label = { Text(tr.random) },
                                leadingIcon = { Icon(Icons.Rounded.Casino, null, Modifier.size(18.dp)) }
                            )
                        }
                        items(tr.topics) { topic ->
                            FilterChip(
                                selected = query == topic,
                                onClick = { query = topic; doSearch(topic) },
                                label = { Text(topic) }
                            )
                        }
                    }
                }
            } else {
                TopAppBar(
                    title = {
                        Text(when (currentTab) { 1 -> tr.offlineTitle; 2 -> tr.favTitle; 3 -> tr.historyTitle; else -> tr.optionsTitle })
                    },
                    actions = {
                        if (currentTab == 3 && history.isNotEmpty()) {
                            IconButton(onClick = {
                                history = emptyList()
                                store.saveList("history", emptyList())
                            }) { Icon(Icons.Rounded.DeleteSweep, "Очистить") }
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = currentTab == 0, onClick = { currentTab = 0 }, icon = { Icon(Icons.Rounded.Search, null) }, label = { Text(tr.tabSearch) })
                NavigationBarItem(selected = currentTab == 1, onClick = { currentTab = 1 }, icon = { Icon(Icons.Rounded.DownloadDone, null) }, label = { Text(tr.tabOffline) })
                NavigationBarItem(selected = currentTab == 2, onClick = { currentTab = 2 }, icon = { Icon(Icons.Rounded.Bookmark, null) }, label = { Text(tr.tabFav) })
                NavigationBarItem(selected = currentTab == 3, onClick = { currentTab = 3 }, icon = { Icon(Icons.Rounded.History, null) }, label = { Text(tr.tabHistory) })
                NavigationBarItem(selected = currentTab == 4, onClick = { currentTab = 4 }, icon = { Icon(Icons.Rounded.Settings, null) }, label = { Text(tr.tabOptions) })
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = { fadeIn(tween(animMs)) togetherWith fadeOut(tween(if (animMs == 0) 0 else animMs / 2)) },
            modifier = Modifier.fillMaxSize().padding(padding),
            label = "tab_anim"
        ) { tab ->
            if (tab == 4) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    item {
                        Text(tr.langTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ru" to "Русский", "uk" to "Українська", "en" to "English").forEach { (id, label) ->
                                FilterChip(selected = lang == id, onClick = { lang = id; store.putString("lang", id); searchResults = emptyList() }, label = { Text(label) })
                            }
                        }
                    }
                    item {
                        Text(tr.themeTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("system" to tr.themeAuto, "light" to tr.themeLight, "dark" to tr.themeDark).forEach { (id, label) ->
                                FilterChip(selected = themeMode == id, onClick = { onThemeChange(id) }, label = { Text(label) })
                            }
                        }
                    }
                    item {
                        Card(
                            onClick = { showAvatarPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (userAvatarId == "custom" && customAvatarPath.isNotEmpty() && File(customAvatarPath).exists()) {
                                    AsyncImage(
                                        model = File(customAvatarPath),
                                        contentDescription = "Avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(64.dp).clip(CircleShape)
                                    )
                                } else {
                                    val preset = avatarPresets.find { it.first == userAvatarId }?.second ?: ("📚" to 0xFF1E88E5)
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(androidx.compose.ui.graphics.Color(preset.second)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(preset.first, style = MaterialTheme.typography.headlineMedium)
                                    }
                                }
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(
                                        if (lang == "en") "Profile avatar" else if (lang == "uk") "Аватар профілю" else "Аватар профиля",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        if (lang == "en") "Tap to choose or upload photo" else if (lang == "uk") "Натисніть, щоб обрати або завантажити" else "Нажмите, чтобы выбрать или загрузить фото",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            if (lang == "en") "App icon" else if (lang == "uk") "Іконка застосунку" else "Иконка приложения",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    ".MainActivityClassic" to (if (lang == "en") "Classic" else "Классика"),
                                    ".MainActivityDark" to (if (lang == "en") "Dark" else "Тёмная"),
                                    ".MainActivityBlue" to (if (lang == "en") "Blue" else "Синяя"),
                                    ".MainActivityPurple" to (if (lang == "en") "Purple" else "Фиолетовая"),
                                    ".MainActivityGold" to (if (lang == "en") "Gold" else "Золотая")
                                )
                            ) { (alias, label) ->
                                FilterChip(
                                    selected = currentIcon == alias,
                                    onClick = {
                                        currentIcon = alias
                                        store.putString("app_icon", alias)
                                        switchAppIcon(context, alias)
                                        Toast.makeText(context, "Иконка изменена (лаунчер обновит за пару секунд)", Toast.LENGTH_SHORT).show()
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { shortcutPicker.launch("image/*") }) {
                            Text(if (lang == "en") "Create shortcut with own photo" else if (lang == "uk") "Ярлик зі своїм фото" else "Создать ярлык со своей фоткой")
                        }
                    }
                    item {
                        Text(tr.animTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("off" to tr.animOff, "fast" to tr.animFast, "smooth" to tr.animSmooth).forEach { (id, label) ->
                                FilterChip(
                                    selected = animSpeed == id,
                                    onClick = { animSpeed = id; store.putString("animSpeed", id) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    item {
                        Text("${tr.fontSize}: ${fontSize.toInt()} sp", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = fontSize, onValueChange = { fontSize = it; store.putFloat("fontSize", it) },
                            valueRange = 13f..24f
                        )
                    }
                    item {
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        Text("WikipediaYou v1.3.0", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Автор: drujok", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            scope.launch {
                                val latest = runCatching { checkLatestRelease() }.getOrNull()
                                if (latest == null) {
                                    Toast.makeText(context, "Не удалось проверить обновления", Toast.LENGTH_SHORT).show()
                                } else if (latest.first != "v1.3.0") {
                                    Toast.makeText(context, "Доступно обновление: ${latest.first}", Toast.LENGTH_LONG).show()
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(latest.second)))
                                } else {
                                    Toast.makeText(context, "У вас последняя версия (v1.3.0)", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }) {
                            Icon(Icons.Rounded.SystemUpdate, null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr.checkUpdates)
                        }
                    }
                }
            } else {
                val list = when (tab) { 0 -> searchResults; 1 -> offlineList; 2 -> favorites; else -> history }
                when {
                    tab == 0 && isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                    list.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Text(when (tab) {
                            0 -> tr.emptySearch
                            1 -> tr.emptyOffline
                            2 -> tr.emptyFav
                            else -> tr.emptyHistory
                        })
                    }
                    else -> LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(list, key = { "${tab}_${it.lang}_${it.title}" }) { art ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth().animateContentSize().clickable { openArticle(art, forceOffline = (tab == 1)) },
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (!art.imageUrl.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = art.imageUrl,
                                            contentDescription = art.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(Modifier.width(12.dp))
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(art.title, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        if (art.snippet.isNotEmpty()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(art.snippet, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (tab == 3) {
                                        IconButton(onClick = {
                                            val upd = history.filter { it.title != art.title }
                                            history = upd; store.saveList("history", upd)
                                        }) { Icon(Icons.Rounded.DeleteOutline, "Удалить") }
                                    }
                                    if (tab == 1) {
                                        IconButton(onClick = { toggleOffline(art) }) { Icon(Icons.Rounded.DeleteOutline, "Удалить") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun httpGet(urlStr: String): String = withContext(Dispatchers.IO) {
    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
        connectTimeout = 9000; readTimeout = 9000
        setRequestProperty("User-Agent", "WikipediaYou/1.0 (Android; drujok)")
    }
    try { conn.inputStream.bufferedReader().use { it.readText() } } finally { conn.disconnect() }
}

private suspend fun searchWikipedia(query: String, lang: String): List<WikiArticle> {
    val q = URLEncoder.encode(query, "UTF-8")
    val url = "https://$lang.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=$q&gsrlimit=25&prop=pageimages|extracts&exintro=1&explaintext=1&exchars=140&piprop=thumbnail&pithumbsize=300&format=json"
    val resp = JSONObject(httpGet(url))
    val pages = resp.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
    val list = mutableListOf<WikiArticle>()
    val keys = pages.keys()
    while (keys.hasNext()) {
        val p = pages.getJSONObject(keys.next())
        val thumb = p.optJSONObject("thumbnail")?.optString("source")
        list.add(
            WikiArticle(
                title = p.optString("title", "Без названия"),
                snippet = p.optString("extract", "").replace("\n", " "),
                imageUrl = thumb,
                lang = lang
            )
        )
    }
    return list
}

private suspend fun fetchArticleFull(title: String, lang: String): WikiArticle {
    val t = URLEncoder.encode(title, "UTF-8")
    val url = "https://$lang.wikipedia.org/w/api.php?action=query&prop=extracts|pageimages&explaintext=1&pithumbsize=800&titles=$t&format=json"
    val pages = JSONObject(httpGet(url)).getJSONObject("query").getJSONObject("pages")
    val key = pages.keys().next()
    val p = pages.getJSONObject(key)
    val thumb = p.optJSONObject("thumbnail")?.optString("source")
    val extract = p.optString("extract", "Текст отсутствует.")
    return WikiArticle(title = p.optString("title", title), snippet = extract.take(140), fullText = extract, imageUrl = thumb, lang = lang)
}

private suspend fun fetchRandomArticle(lang: String): WikiArticle {
    val url = "https://$lang.wikipedia.org/w/api.php?action=query&list=random&rnnamespace=0&rnlimit=1&format=json"
    val arr = JSONObject(httpGet(url)).getJSONObject("query").getJSONArray("random")
    return fetchArticleFull(arr.getJSONObject(0).getString("title"), lang)
}


private suspend fun checkLatestRelease(): Pair<String, String> {
    val json = JSONObject(httpGet("https://api.github.com/repos/drujokoffical-byte/WikipediaYou/releases/latest"))
    val tag = json.optString("tag_name", "v1.1.0")
    val htmlUrl = json.optString("html_url", "https://github.com/drujokoffical-byte/WikipediaYou/releases")
    return tag to htmlUrl
}


private fun switchAppIcon(context: Context, aliasName: String) {
    val pm = context.packageManager
    val pkg = context.packageName
    val all = listOf(
        ".MainActivityClassic",
        ".MainActivityDark",
        ".MainActivityBlue",
        ".MainActivityPurple",
        ".MainActivityGold"
    )
    for (name in all) {
        val state = if (name == aliasName) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        pm.setComponentEnabledSetting(
            ComponentName(pkg, pkg + name),
            state,
            PackageManager.DONT_KILL_APP
        )
    }
}

private fun pinCustomShortcut(context: Context, imageUri: Uri) {
    val bmp = context.contentResolver.openInputStream(imageUri)?.use { BitmapFactory.decodeStream(it) } ?: return
    val intent = Intent(context, MainActivity::class.java).apply {
        action = Intent.ACTION_MAIN
    }
    val shortcut = ShortcutInfoCompat.Builder(context, "custom_wiki_${System.currentTimeMillis()}")
        .setShortLabel("WikipediaYou")
        .setIcon(IconCompat.createWithBitmap(bmp))
        .setIntent(intent)
        .build()
    ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
}
