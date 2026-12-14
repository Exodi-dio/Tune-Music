package me.misa198.airmedy.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import me.misa198.airmedy.R
import me.misa198.airmedy.player.PlaybackQueueSnapshot
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryArtist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

private val HomeTrackCardWidth = 152.dp
private const val HomeVisibleTrackLimit = 12

enum class HomeQuickAction(@StringRes val labelRes: Int, val symbol: String) {
    Shuffle(R.string.home_quick_shuffle, MaterialSymbols.Shuffle),
    RecentlyAdded(R.string.home_quick_recently_added, MaterialSymbols.Schedule),
    Favorites(R.string.home_quick_favorites, MaterialSymbols.Star),
}

@Composable
internal fun HomeContent(
    isLoaded: Boolean,
    keepListeningTracks: List<LibraryTrack>,
    mostPlayedTracks: List<LibraryTrack>,
    forgottenTracks: List<LibraryTrack>,
    topArtists: List<LibraryArtist>,
    topAlbums: List<LibraryAlbum>,
    recentArtists: List<LibraryArtist>,
    recentAlbums: List<LibraryAlbum>,
    favoriteTracks: List<LibraryTrack>,
    onQuickAction: (HomeQuickAction) -> Unit,
    onArtistClick: (LibraryArtist) -> Unit,
    onAlbumClick: (LibraryAlbum) -> Unit,
    onTrackClick: (List<LibraryTrack>, String) -> Unit,
    playbackQueue: PlaybackQueueSnapshot,
    onTrackPlayNext: (LibraryTrack) -> Unit,
    onTrackAddToQueue: (LibraryTrack) -> Unit,
    onTrackFavoriteToggle: (LibraryTrack, Boolean) -> Unit,
    onTrackAlbumClick: (LibraryTrack) -> Unit,
    onTrackArtistClick: (TrackContextArtist) -> Unit,
    onTrackContextBottomSheet: (TrackContextBottomSheetRequest) -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    val horizontalPadding = contentPadding.calculateStartPadding(layoutDirection)
    val hasLibraryContent = keepListeningTracks.isNotEmpty() ||
        mostPlayedTracks.isNotEmpty() ||
        forgottenTracks.isNotEmpty() ||
        topArtists.isNotEmpty() ||
        topAlbums.isNotEmpty() ||
        recentArtists.isNotEmpty() ||
        recentAlbums.isNotEmpty() ||
        favoriteTracks.isNotEmpty()

    LazyColumn(
        modifier = modifier.testTag("home-content"),
        state = listState,
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        item(key = "welcome", contentType = "welcome") {
            HomeWelcome(horizontalPadding = horizontalPadding)
        }
        item(key = "quick-actions", contentType = "quick-actions") {
            HomeQuickActions(
                onAction = onQuickAction,
                horizontalPadding = horizontalPadding,
            )
        }
        if (!isLoaded && !hasLibraryContent) {
            return@LazyColumn
        }
        if (!hasLibraryContent) {
            item(key = "empty-library", contentType = "empty") {
                Box(modifier = Modifier.padding(horizontal = horizontalPadding)) {
                    HeroCard(
                        symbol = MaterialSymbols.MusicNote,
                        title = stringResource(R.string.library_empty_title),
                        description = stringResource(R.string.library_empty_description),
                    )
                }
            }
        } else {
            if (keepListeningTracks.isNotEmpty()) item(key = "keep-listening", contentType = "track-section") {
                HomeTrackSection(
                    titleRes = R.string.home_keep_listening,
                    tracks = keepListeningTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (recentAlbums.isNotEmpty()) item(key = "recent-albums", contentType = "album-section") {
                HomeAlbumSection(
                    titleRes = R.string.home_recent_albums,
                    albums = recentAlbums,
                    onAlbumClick = onAlbumClick,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (favoriteTracks.isNotEmpty()) item(key = "favorite-tracks", contentType = "track-section") {
                HomeTrackSection(
                    titleRes = R.string.home_favorites,
                    tracks = favoriteTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (topArtists.isNotEmpty()) item(key = "top-artists", contentType = "artist-section") {
                HomeArtistSection(
                    titleRes = R.string.home_top_artists,
                    artists = topArtists,
                    onArtistClick = onArtistClick,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (topAlbums.isNotEmpty()) item(key = "top-albums", contentType = "album-section") {
                HomeAlbumSection(
                    titleRes = R.string.home_top_albums,
                    albums = topAlbums,
                    onAlbumClick = onAlbumClick,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (recentArtists.isNotEmpty()) item(key = "recent-artists", contentType = "artist-section") {
                HomeArtistSection(
                    titleRes = R.string.home_recent_artists,
                    artists = recentArtists,
                    onArtistClick = onArtistClick,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (mostPlayedTracks.isNotEmpty()) item(key = "most-played", contentType = "track-section") {
                HomeTrackSection(
                    titleRes = R.string.home_most_played,
                    tracks = mostPlayedTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    horizontalPadding = horizontalPadding,
                )
            }
            if (forgottenTracks.isNotEmpty()) item(key = "forgotten", contentType = "track-section") {
                HomeTrackSection(
                    titleRes = R.string.home_forgotten,
                    tracks = forgottenTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    horizontalPadding = horizontalPadding,
                )
            }
        }
    }
}

@Composable
private fun HomeWelcome(horizontalPadding: Dp) {
    val colors = LocalAirmedyColors.current
    val greeting = stringResource(homeGreetingRes(remember { LocalTime.now().hour }))
    Column(
        modifier = Modifier.padding(horizontal = horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textMain,
        )
        Text(
            text = stringResource(R.string.home_welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textMuted,
        )
    }
}

@Composable
private fun HomeQuickActions(
    onAction: (HomeQuickAction) -> Unit,
    horizontalPadding: Dp,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HomeQuickAction.entries.forEach { action ->
            HomeQuickActionCard(
                action = action,
                onClick = { onAction(action) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HomeQuickActionCard(
    action: HomeQuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAirmedyColors.current
    Column(
        modifier = modifier
            .height(94.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterVertically),
    ) {
        MaterialSymbol(
            symbol = action.symbol,
            contentDescription = null,
            size = 24.dp,
            tint = colors.textMain,
            filled = action == HomeQuickAction.Favorites,
        )
        Text(
            text = stringResource(action.labelRes),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textMain,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HomeArtistSection(
    @StringRes titleRes: Int,
    artists: List<LibraryArtist>,
    onArtistClick: (LibraryArtist) -> Unit,
    horizontalPadding: Dp,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HomeSectionTitle(titleRes = titleRes, horizontalPadding = horizontalPadding)
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(artists, key = LibraryArtist::id, contentType = { "artist" }) { artist ->
                HomeArtistCard(artist = artist, onClick = { onArtistClick(artist) })
            }
        }
    }
}

@Composable
private fun HomeArtistCard(
    artist: LibraryArtist,
    onClick: () -> Unit,
) {
    val colors = LocalAirmedyColors.current
    val bitmap = rememberArtworkThumbnail(artist.artworkPath, targetPx = 220)
    Column(
        modifier = Modifier
            .width(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(colors.glassElevated)
                .border(1.dp, colors.borderGlass, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                MaterialSymbol(
                    symbol = MaterialSymbols.Person,
                    contentDescription = null,
                    size = 36.dp,
                    tint = colors.textMuted,
                )
            }
        }
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textMain,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 9.dp),
        )
    }
}

@Composable
private fun HomeAlbumSection(
    @StringRes titleRes: Int,
    albums: List<LibraryAlbum>,
    onAlbumClick: (LibraryAlbum) -> Unit,
    horizontalPadding: Dp,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HomeSectionTitle(titleRes = titleRes, horizontalPadding = horizontalPadding)
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(albums, key = LibraryAlbum::id, contentType = { "album" }) { album ->
                DiscCard(
                    title = album.title,
                    subtitle = album.artist,
                    artworkPath = album.artworkPath,
                    artworkShape = RoundedCornerShape(18.dp),
                    modifier = Modifier.width(148.dp),
                    onClick = { onAlbumClick(album) },
                )
            }
        }
    }
}

@Composable
private fun HomeSectionTitle(
    @StringRes titleRes: Int,
    horizontalPadding: Dp,
) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = LocalAirmedyColors.current.textMain,
        modifier = Modifier.padding(horizontal = horizontalPadding),
    )
}

@Composable
private fun HomeTrackSection(
    @StringRes titleRes: Int,
    tracks: List<LibraryTrack>,
    onTrackClick: (List<LibraryTrack>, String) -> Unit,
    playbackQueue: PlaybackQueueSnapshot,
    onTrackPlayNext: (LibraryTrack) -> Unit,
    onTrackAddToQueue: (LibraryTrack) -> Unit,
    onTrackFavoriteToggle: (LibraryTrack, Boolean) -> Unit,
    onTrackAlbumClick: (LibraryTrack) -> Unit,
    onTrackArtistClick: (TrackContextArtist) -> Unit,
    onTrackContextBottomSheet: (TrackContextBottomSheetRequest) -> Unit,
    horizontalPadding: Dp,
) {
    if (tracks.isEmpty()) return

    val visibleTracks = remember(tracks) { tracks.take(HomeVisibleTrackLimit) }
    var contextTrack by remember { mutableStateOf<LibraryTrack?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HomeSectionTitle(titleRes = titleRes, horizontalPadding = horizontalPadding)
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(visibleTracks, key = LibraryTrack::id, contentType = { "track" }) { track ->
                TrackContextMenu(
                    track = track,
                    expanded = contextTrack?.id == track.id,
                    onDismiss = { if (contextTrack?.id == track.id) contextTrack = null },
                    modifier = Modifier.width(HomeTrackCardWidth),
                    playbackQueue = playbackQueue,
                    onPlayNext = onTrackPlayNext,
                    onAddToQueue = onTrackAddToQueue,
                    onFavoriteChange = onTrackFavoriteToggle,
                    onGoToAlbum = onTrackAlbumClick,
                    onGoToArtist = onTrackArtistClick,
                    onBottomSheetRequested = onTrackContextBottomSheet,
                ) {
                    DiscCard(
                        title = track.title,
                        subtitle = track.artists,
                        artworkPath = track.artworkPath,
                        artworkShape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onTrackClick(visibleTracks, track.id) },
                        onLongClick = { contextTrack = track },
                    )
                }
            }
        }
    }
}

internal fun homeGreetingRes(hour: Int): Int = when (hour) {
    in 5..11 -> R.string.home_greeting_morning
    in 12..16 -> R.string.home_greeting_afternoon
    in 17..21 -> R.string.home_greeting_evening
    else -> R.string.home_greeting_night
}
