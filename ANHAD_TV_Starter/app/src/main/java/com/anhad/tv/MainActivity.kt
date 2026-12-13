package com.anhad.tv

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

private enum class Screen(val label: String) {
    HOME("Home"), DISCOVER("Discover"), FOR_YOU("For You"),
    LIBRARY("My Library"), PLAYER("Now Playing"), LYRICS("Lyrics")
}

private data class Track(
    val title: String,
    val artist: String,
    val genre: String,
    val colors: List<Color>,
    val duration: String = "Demo track",
    val demo: Boolean = true
)

private val demoTracks = listOf(
    Track("Midnight Drive", "ANHAD Sessions", "Alternative", listOf(Color(0xFF242B50), Color(0xFF8465C9))),
    Track("Soft Horizons", "Northbound", "Indie", listOf(Color(0xFF315B62), Color(0xFF9A8D78))),
    Track("Afterglow", "Aarav & The Quiet", "Electronic", listOf(Color(0xFF633C62), Color(0xFFCA8E9A))),
    Track("Paper Moons", "The Sunday Project", "Indie", listOf(Color(0xFF5C5145), Color(0xFFB5A17D))),
    Track("Blue Hour", "Mira Sen", "Ambient", listOf(Color(0xFF244A67), Color(0xFF9CAFC2))),
    Track("Raaste", "The Local Train Demo", "Indian Indie", listOf(Color(0xFF754B39), Color(0xFFD29B69))),
    Track("Open Skies", "ANHAD Sessions", "Electronic", listOf(Color(0xFF344F65), Color(0xFF8C9CC5))),
    Track("Slow Motion", "Indigo Rooms", "Alternative", listOf(Color(0xFF493E5B), Color(0xFF9E8AB0)))
)

class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()

        setContent {
            AnhadTheme {
                AnhadApp(
                    player = player!!,
                    onOpenAudio = { launchAudioPicker() }
                )
            }
        }
    }

    private fun launchAudioPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        audioPicker.launch(intent)
    }

    private val audioPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                player?.setMediaItem(MediaItem.fromUri(uri))
                player?.prepare()
                player?.play()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

@Composable
private fun AnhadApp(player: ExoPlayer, onOpenAudio: () -> Unit) {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var selectedTrack by remember { mutableStateOf(demoTracks.first()) }
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("All") }
    val genres = listOf("All", "Indie", "Alternative", "Electronic", "Ambient", "Indian Indie")

    val filtered = demoTracks.filter {
        (selectedGenre == "All" || it.genre == selectedGenre) &&
            (it.title.contains(query, true) || it.artist.contains(query, true) || it.genre.contains(query, true))
    }

    Row(
        modifier = Modifier.fillMaxSize().background(Ink).padding(34.dp)
    ) {
        Column(
            modifier = Modifier.width(205.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text("ANHAD.", color = Ivory, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
            Text("MUSIC, WITHOUT BOUNDARIES.", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(18.dp))
            listOf(Screen.HOME, Screen.DISCOVER, Screen.FOR_YOU, Screen.LIBRARY).forEach { item ->
                NavItem(item.label, screen == item) { screen = item }
            }
            Spacer(Modifier.weight(1f))
            Text("TV EDITION  ·  0.1", color = Muted, fontSize = 10.sp)
        }

        Spacer(Modifier.width(34.dp))

        Column(Modifier.fillMaxSize()) {
            when (screen) {
                Screen.HOME -> HomeScreen(
                    onOpen = { selectedTrack = it; screen = Screen.PLAYER },
                    onNavigate = { screen = it }
                )
                Screen.DISCOVER -> DiscoverScreen(
                    query = query,
                    onQuery = { query = it },
                    genres = genres,
                    selectedGenre = selectedGenre,
                    onGenre = { selectedGenre = it },
                    tracks = filtered,
                    onOpen = { selectedTrack = it; screen = Screen.PLAYER }
                )
                Screen.FOR_YOU -> ForYouScreen(
                    onOpen = { selectedTrack = it; screen = Screen.PLAYER }
                )
                Screen.LIBRARY -> LibraryScreen(
                    onOpenAudio = onOpenAudio,
                    onOpen = { selectedTrack = it; screen = Screen.PLAYER }
                )
                Screen.PLAYER -> PlayerScreen(
                    track = selectedTrack,
                    player = player,
                    onLyrics = { screen = Screen.LYRICS },
                    onBack = { screen = Screen.HOME },
                    onOpenAudio = onOpenAudio
                )
                Screen.LYRICS -> LyricsScreen(selectedTrack) { screen = Screen.PLAYER }
            }
        }
    }
}

@Composable
private fun NavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val bg = when {
        focused -> Color(0xFF34313F)
        selected -> SurfaceRaised
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .then(if (focused) Modifier.border(2.dp, Ivory, RoundedCornerShape(10.dp)) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable { onClick() }
            .focusable()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected || focused) Ivory else Muted, fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun HomeScreen(onOpen: (Track) -> Unit, onNavigate: (Screen) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(23.dp)) {
        Text("Good evening.", color = Ivory, fontSize = 34.sp, fontWeight = FontWeight.Medium)
        Box(
            Modifier.fillMaxWidth().height(255.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF252B45), Color(0xFF5D4C83), Color(0xFF191A20))))
                .clickable { onOpen(demoTracks[0]) }
                .padding(28.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("ANHAD SELECTS", color = Color(0xFFD8D0EB), fontSize = 11.sp, letterSpacing = 2.sp)
                Text("Your evening,\nin music.", color = Ivory, fontSize = 38.sp, lineHeight = 43.sp, fontWeight = FontWeight.Medium)
                Text("A collection for slower moments  ·  Demo playlist", color = Color(0xFFD2CDDA), fontSize = 14.sp)
            }
        }
        SectionTitle("Recently played")
        TrackRow(demoTracks.take(5), onOpen)
        SectionTitle("Made for discovery")
        TrackRow(demoTracks.drop(3), onOpen)
        SectionTitle("Explore genres")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Indie", "Electronic", "Alternative", "Ambient").forEach { genre ->
                GenrePill(genre) { onNavigate(Screen.DISCOVER) }
            }
        }
    }
}

@Composable
private fun DiscoverScreen(
    query: String, onQuery: (String) -> Unit,
    genres: List<String>, selectedGenre: String, onGenre: (String) -> Unit,
    tracks: List<Track>, onOpen: (Track) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Discover", color = Ivory, fontSize = 34.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = query, onValueChange = onQuery,
            label = { Text("Search songs, artists or genres") },
            singleLine = true, modifier = Modifier.fillMaxWidth(0.75f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Ivory, unfocusedTextColor = Ivory,
                focusedBorderColor = Accent, unfocusedBorderColor = Muted,
                focusedLabelColor = Accent, unfocusedLabelColor = Muted,
                cursorColor = Accent
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            genres.forEach { GenrePill(it, selectedGenre == it) { onGenre(it) } }
        }
        SectionTitle("Explore music")
        if (tracks.isEmpty()) Text("No matches. Try another search.", color = Muted)
        else TrackRow(tracks, onOpen)
    }
}

@Composable
private fun ForYouScreen(onOpen: (Track) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text("Made for you", color = Ivory, fontSize = 34.sp, fontWeight = FontWeight.Medium)
        Text("A few starting points. Your recommendations will become personal as you listen.", color = Muted, fontSize = 15.sp)
        val mixes = listOf(
            "Indian Indie Essentials" to "Independent sounds from India",
            "Alternative After Hours" to "Guitars, atmosphere and late nights",
            "Electronic Landscapes" to "Warm synths and new textures",
            "The Unfamiliar" to "A little outside your usual taste"
        )
        mixes.forEachIndexed { index, mix ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(SurfaceDark).clickable { onOpen(demoTracks[index]) }.padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Artwork(demoTracks[index], Modifier.size(82.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(mix.first, color = Ivory, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(mix.second, color = Muted, fontSize = 13.sp)
                }
                Text("OPEN  ›", color = Accent, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LibraryScreen(onOpenAudio: () -> Unit, onOpen: (Track) -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Your library", color = Ivory, fontSize = 34.sp, fontWeight = FontWeight.Medium)
        Text("Your music, collected in one place.", color = Muted, fontSize = 15.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton("Open audio file", onOpenAudio)
            ActionButton("Liked songs", { onOpen(demoTracks[1]) })
        }
        SectionTitle("Recently added")
        TrackRow(demoTracks.take(5), onOpen)
        Text("Demo catalog entries are examples. Open an audio file you own to play real music.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun PlayerScreen(
    track: Track, player: ExoPlayer, onLyrics: () -> Unit,
    onBack: () -> Unit, onOpenAudio: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(player.isPlaying) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("NOW PLAYING", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp)
            ActionButton("Back", onBack)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            Artwork(track, Modifier.size(300.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(track.title, color = Ivory, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
                Text(track.artist, color = Muted, fontSize = 18.sp)
                Text("${track.genre}  ·  ANHAD demo catalog", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(if (isPlaying) "Pause" else "Play", {
                        if (player.isPlaying) player.pause() else player.play()
                        isPlaying = player.isPlaying
                    })
                    ActionButton("Lyrics", onLyrics)
                    ActionButton("Open local audio", onOpenAudio)
                }
                Text(
                    if (player.currentMediaItem != null) "Local audio player ready" else "Demo track selected · choose local audio to hear music",
                    color = Accent, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun LyricsScreen(track: Track, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("LYRICS", color = Muted, fontSize = 11.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(12.dp))
        Text(track.title, color = Ivory, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Text(track.artist, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(36.dp))
        Text("A quiet road beneath the stars", color = Color(0xFF666670), fontSize = 19.sp)
        Text("The city fades into the blue", color = Accent, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Text("And every sound feels new", color = Color(0xFF666670), fontSize = 19.sp)
        Spacer(Modifier.height(36.dp))
        Text("Illustrative placeholder lyrics — not synced to audio.", color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(24.dp))
        ActionButton("Back to player", onBack)
    }
}

@Composable
private fun TrackRow(tracks: List<Track>, onOpen: (Track) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        items(tracks) { track ->
            Column(Modifier.width(150.dp).clickable { onOpen(track) }.focusable()) {
                Artwork(track, Modifier.fillMaxWidth().height(125.dp))
                Spacer(Modifier.height(8.dp))
                Text(track.title, color = Ivory, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun Artwork(track: Track, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(track.colors))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            track.title.uppercase(),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(10.dp),
            maxLines = 2
        )
    }
}

@Composable
private fun GenrePill(label: String, selected: Boolean = false, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (selected || focused) SurfaceRaised else SurfaceDark)
            .border(if (focused) 2.dp else 1.dp, if (focused) Ivory else Color(0xFF383941), RoundedCornerShape(50))
            .onFocusChanged { focused = it.isFocused }
            .clickable { onClick() }
            .focusable()
            .padding(horizontal = 15.dp, vertical = 10.dp)
    ) {
        Text(label, color = if (selected || focused) Ivory else Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ActionButton(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier.clip(RoundedCornerShape(9.dp))
            .background(if (focused) Color(0xFF393541) else SurfaceRaised)
            .border(if (focused) 2.dp else 1.dp, if (focused) Ivory else Color(0xFF41414A), RoundedCornerShape(9.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable { onClick() }
            .focusable()
            .padding(horizontal = 17.dp, vertical = 12.dp)
    ) {
        Text(label, color = Ivory, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = Ivory, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
}
