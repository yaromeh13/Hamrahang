package ir.hamrahang.tv.data.taxonomy

import com.google.gson.Gson
import ir.hamrahang.tv.data.MediaMeta
import ir.hamrahang.tv.data.artist.ArtistMeta
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.AlbumEntityMapper
import ir.hamrahang.tv.data.local.ArtistEntityMapper
import ir.hamrahang.tv.data.local.MusicVideoEntityMapper
import ir.hamrahang.tv.data.local.PodcastEntityMapper
import ir.hamrahang.tv.data.local.SongEntityMapper
import ir.hamrahang.tv.data.local.VideoEntityMapper
import ir.hamrahang.tv.data.live.LiveEntityMapper
import kotlin.math.pow

/**
 * Builds a guest-only profile from Room. No local IDs or private profile data
 * leave the device. Missing item cache entries simply contribute no signal.
 */
internal object TaxonomyLocalProfile {
    private val gson = Gson()

    suspend fun load(genres: List<TaxonomyOption>): TaxonomyDiscoverySignals {
        val database = DatabaseProvider.database()
        val favorites = database.favoriteDao().getAllFavorites(userId = 0)
            .distinctBy { it.type to it.mediaId }

        val historyTypes = listOf(
            ContentType.SONG,
            ContentType.PODCAST,
            ContentType.MUSICVIDEO,
            ContentType.VIDEO
        )
        val history = historyTypes.flatMap { type ->
            database.playbackHistoryDao().getLastPlayed(
                type = type.value,
                userId = 0,
                limit = Int.MAX_VALUE
            )
        }.distinctBy { it.type to it.mediaId }
            .sortedWith(
                compareByDescending<ir.hamrahang.tv.data.local.playback.PlaybackHistoryEntity> { it.lastPlayed }
                    .thenBy { it.type }
                    .thenBy { it.mediaId }
            )

        val genreScores = mutableMapOf<Int, Double>()
        val modeScores = mutableMapOf<Int, Double>()

        suspend fun apply(type: Int, mediaId: Long, weight: Double) {
            if (mediaId <= 0L || weight <= 0.0) return
            val key = mediaId.toString()
            val (directGenres, directModes) = when (type) {
                ContentType.SONG.value ->
                    database.songDao().get(key)?.let { SongEntityMapper.jsonToMeta(it.meta) }
                        .asTaxonomyTags()
                ContentType.PODCAST.value ->
                    database.podcastDao().get(key)?.let { PodcastEntityMapper.jsonToMeta(it.meta) }
                        .asTaxonomyTags()
                ContentType.MUSICVIDEO.value ->
                    database.musicVideoDao().get(key)?.let { VideoEntityMapper.jsonToMeta(it.meta) }
                        .asTaxonomyTags()
                ContentType.VIDEO.value ->
                    database.videoDao().get(key)?.let { VideoEntityMapper.jsonToMeta(it.meta) }
                        .asTaxonomyTags()
                ContentType.ALBUM.value ->
                    database.albumDao().get(key)?.let { AlbumEntityMapper.jsonToMeta(it.meta) }
                        .asTaxonomyTags()
                ContentType.ARTIST.value -> {
                    val meta: ArtistMeta? = database.artistDao().get(key)?.let {
                        ArtistEntityMapper.jsonToMeta(it.meta)
                    }
                    (meta?.gnr.orEmpty() to meta?.mod.orEmpty())
                }
                ContentType.LIVE.value -> {
                    val meta: MediaMeta? = database.liveDao().get(key)?.let {
                        runCatching { gson.fromJson(it.meta, MediaMeta::class.java) }.getOrNull()
                    }
                    meta.asTaxonomyTags()
                }
                else -> emptyList<Int>() to emptyList()
            }

            // One item contributes only its strongest relation to each target.
            val perItemGenre = mutableMapOf<Int, Double>()
            directGenres.distinct().forEach { genreId ->
                val best = mutableMapOf(genreId to 1.0)
                var frontier = listOf(genreId to 1.0)
                while (frontier.isNotEmpty()) {
                    val next = mutableListOf<Pair<Int, Double>>()
                    frontier.forEach { (childId, childWeight) ->
                        val parentWeight = childWeight * 0.5
                        genres.firstOrNull { it.id == childId }?.parentIds.orEmpty().forEach { parentId ->
                            if (parentWeight > (best[parentId] ?: 0.0)) {
                                best[parentId] = parentWeight
                                next += parentId to parentWeight
                            }
                        }
                    }
                    frontier = next
                }
                best.forEach { (id, value) ->
                    if (value > (perItemGenre[id] ?: 0.0)) perItemGenre[id] = value
                }
            }
            perItemGenre.forEach { (id, value) -> genreScores[id] = (genreScores[id] ?: 0.0) + weight * value }
            directModes.distinct().forEach { id ->
                modeScores[id] = (modeScores[id] ?: 0.0) + weight
            }
        }

        favorites.forEach { apply(it.type, it.mediaId, 1.0) }
        history.forEachIndexed { rank, row ->
            val weight = 1.0 / (kotlin.math.ln(2.0 + rank.toDouble()) / kotlin.math.ln(2.0))
            apply(row.type, row.mediaId, weight)
        }

        return TaxonomyDiscoverySignals(
            personalAffinity = genreScores,
            globalPopularity = modeScores
        ).let { signals ->
            signals.copy(
                // Mode's local profile is personal affinity, not global popularity.
                globalPopularity = emptyMap(),
                localeMatch = emptyMap()
            ).also {
                localModeAffinity = modeScores
            }
        }
    }

    // Kept private to this process; read immediately by TaxonomyRepository.
    var localModeAffinity: Map<Int, Double> = emptyMap()
        private set

    private fun MediaMeta?.asTaxonomyTags(): Pair<List<Int>, List<Int>> =
        (this?.gnr.orEmpty() to this?.mod.orEmpty())
}
