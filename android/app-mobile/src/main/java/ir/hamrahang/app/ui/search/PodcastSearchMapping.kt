package ir.hamrahang.app.ui.search

import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.podcast.PodcastDto
import ir.hamrahang.tv.util.ImageResolver

/** Maps podcast search results to the same mobile card model used by other search categories. */
internal fun PodcastDto.toCard(type: ContentType): HomeCard? {
    if (type != ContentType.PODCAST) return null
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
    val artistsText = artists.orEmpty()
        .mapNotNull { artist ->
            artist.name?.takeIf(String::isNotBlank) ?: artist.names?.values?.firstOrNull()
        }
        .joinToString(" · ")

    return HomeCard(
        id = id,
        title = title.ifBlank { id },
        subtitle = artistsText,
        image = ImageResolver.podcast(meta),
        contentType = type,
        playCount = meta?.ncp
    )
}
