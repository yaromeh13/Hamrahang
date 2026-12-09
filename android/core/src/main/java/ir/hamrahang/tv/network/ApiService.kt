package ir.hamrahang.tv.network

import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.artist.ArtistResponseDto
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.search.SearchApiContract
import ir.hamrahang.tv.data.search.SearchResponseDto
import ir.hamrahang.tv.data.song.SongResponseDto
import ir.hamrahang.tv.data.album.AlbumResponseDto
import ir.hamrahang.tv.data.favorite.FavoriteResponseDto
import ir.hamrahang.tv.data.favorite.UacRequest
import ir.hamrahang.tv.data.favorite.UacResponse
import ir.hamrahang.tv.data.auth.AuthRequest
import ir.hamrahang.tv.data.auth.AuthResponse
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.data.video.VideoResponseDto
import ir.hamrahang.tv.data.live.LiveDto
import ir.hamrahang.tv.data.playlist.PlaylistEnvelope
import ir.hamrahang.tv.data.home.HomeFeedResponse
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @GET("/")
    suspend fun getGenres(
        @Query("_qjs") qjs: String = "gnr"
    ): JsonObject

    @GET("/")
    suspend fun getModes(
        @Query("_qjs") qjs: String = "mod"
    ): JsonObject

    @GET("/")
    suspend fun getLanguages(
        @Query("_qjs") qjs: String = "lan"
    ): JsonObject


    @GET("/")
    suspend fun getPromotedFeed(
        @Query("_qjs") qjs: String = "ep",
        @Query("p") page: String = "media",
        @Query("q1") action: String = "promoted"
    ): HomeFeedResponse

    @GET("app/ping")
    suspend fun ping(): Response<PingResponse>

    @GET("live/latest")
    suspend fun getLatestLives(
        @Query("_qjs") qjs: String = "ep"
    ): List<LiveDto>

    // Search returns 20 cards per type/page; PHP reads one look-ahead row only for has_more.
    // Query parameters and endpoint path are centralized in SearchApiContract.
    @GET(SearchApiContract.ENDPOINT_PATH)
    suspend fun searchLives(
        @Query(SearchApiContract.QUERY_QJS) qjs: String = SearchApiContract.QJS,
        @Query(SearchApiContract.QUERY_PAGE) page: String = SearchApiContract.PAGE,
        @Query(SearchApiContract.QUERY_TEXT) query: String,
        @Query(SearchApiContract.QUERY_TYPE) type: String = SearchApiContract.LIVE_TYPE,
        @Query(SearchApiContract.QUERY_NUMBER) pageNumber: Int = SearchApiContract.FIRST_PAGE,
        @Query(SearchApiContract.QUERY_TAXONOMY) taxonomyType: String? = null,
        @Query(SearchApiContract.QUERY_TAXONOMY_ID) taxonomyId: Int? = null,
        @Query(SearchApiContract.QUERY_TAXONOMY_SCOPE) taxonomyScope: String? = null,
        @Header("Authorization") authorization: String? = null
    ): SearchResponseDto

    // Resolve incomplete public Live cards without incrementing play counts.
    @POST("/")
    suspend fun resolveLives(
        @Query("_qjs") qjs: String = "ep",
        @Query("p") page: String = "live",
        @Query("q1") action: String = "resolve",
        @Body body: ir.hamrahang.tv.data.live.ResolveLivesRequest
    ): List<LiveDto>

    // Lightweight public media cards for display/queue metadata; never fetch detail payloads here.
    @POST("/")
    suspend fun resolveSongs(
        @Query("_qjs") qjs: String = "ep",
        @Query("p") page: String = "song",
        @Query("q1") action: String = "resolve",
        @Body body: ir.hamrahang.tv.data.ResolveMediaRequest
    ): List<SongDto>

    @POST("/")
    suspend fun resolveVideos(
        @Query("_qjs") qjs: String = "ep",
        @Query("p") page: String = "video",
        @Query("q1") action: String = "resolve",
        @Body body: ir.hamrahang.tv.data.ResolveMediaRequest
    ): List<VideoDto>

    @GET("video/top")
    suspend fun getTopVideos(
        @Query("_qjs") qjs: String = "ep",
        @Query("page") pageNumber: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("t") type: String = "musicvideo"
    ): List<VideoDto>

    @GET("video/latest")
    suspend fun getLatestVideos(
        @Query("_qjs") qjs: String = "ep",
        @Query("page") pageNumber: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("t") type: String = "musicvideo"
    ): List<VideoDto>

    @GET("artist/top")
    suspend fun getTopArtists(
        @Query("_qjs") qjs: String = "ep",
        @Query("page") pageNumber: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): List<ArtistDto>

    @GET("song/top")
    suspend fun getTopSongs(
        @Query("_qjs") qjs: String = "ep",
        @Query("page") pageNumber: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("t") type: String = "song"
    ): List<SongDto>

    @GET("song/latest")
    suspend fun getLatestSongs(
        @Query("_qjs") qjs: String = "ep",
        @Query("page") pageNumber: Int? = null,
        @Query("per_page") perPage: Int? = null,
        @Query("t") type: String = "song"
    ): List<SongDto>

    // Web API: /album/latest and /album/featured
    @GET("album/latest")
    suspend fun getLatestAlbums(
        @Query("_qjs") qjs: String = "ep",
        @Query("page") pageNumber: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): List<AlbumDto>

    @GET("album/featured")
    suspend fun getFeaturedAlbums(
        @Query("_qjs") qjs: String = "ep"
    ): List<AlbumDto>

    // Unified Search contract and supported types are defined in SearchApiContract.
    @GET(SearchApiContract.ENDPOINT_PATH)
    suspend fun search(
        @Query(SearchApiContract.QUERY_QJS) qjs: String = SearchApiContract.QJS,
        @Query(SearchApiContract.QUERY_PAGE) page: String = SearchApiContract.PAGE,
        @Query(SearchApiContract.QUERY_TEXT) query: String,
        @Query(SearchApiContract.QUERY_TYPE) type: String = SearchApiContract.DEFAULT_TYPE,
        @Query(SearchApiContract.QUERY_NUMBER) pageNumber: Int = SearchApiContract.FIRST_PAGE,
        @Query(SearchApiContract.QUERY_TAXONOMY) taxonomyType: String? = null,
        @Query(SearchApiContract.QUERY_TAXONOMY_ID) taxonomyId: Int? = null,
        @Query(SearchApiContract.QUERY_TAXONOMY_SCOPE) taxonomyScope: String? = null,
        @Header("Authorization") authorization: String? = null
    ): SearchResponseDto

    // Web API detail response: { "artist": { ... } }
    @GET("artist/{id}")
    suspend fun getArtist(
        @retrofit2.http.Path("id") id: String,
        @Query("_qjs") qjs: String = "ep"
    ): ArtistResponseDto

    @GET("video/{id}")
    suspend fun getVideo(
        @retrofit2.http.Path("id") id: String,
        @Query("_qjs") qjs: String = "ep"
    ): VideoResponseDto

    @GET("playlist/{id}")
    suspend fun getPlaylist(
        @retrofit2.http.Path("id") id: String,
        @Query("_qjs") qjs: String = "ep"
    ): PlaylistEnvelope

    @GET("song/{id}")
    suspend fun getSong(
        @retrofit2.http.Path("id") id: String,
        @Query("_qjs") qjs: String = "ep"
    ): SongResponseDto

    // Web API detail response: { "album": { ... } }
    @GET("album/{id}")
    suspend fun getAlbum(
        @retrofit2.http.Path("id") id: String,
        @Query("_qjs") qjs: String = "ep"
    ): AlbumResponseDto

    // Existing web endpoint: ?_qjs=own&ids=publicId,publicId
    @GET("/")
    suspend fun getOwners(
        @Query("_qjs") qjs: String = "own",
        @Query("ids") ids: String
    ): ir.hamrahang.tv.data.SourceOwnersResponse

    @GET("favorite")
    suspend fun getFavorites(
        @Query("_qjs") qjs: String = "ep"
    ): FavoriteResponseDto

    // Same authenticated account API used by the web client.
    @POST("/")
    suspend fun authAction(
        @Query("_qjs") qjs: String = "ual",
        @Body body: AuthRequest
    ): AuthResponse

    @POST("/")
    suspend fun deviceAction(
        @Query("_qjs") qjs: String = "ual",
        @Header("Authorization") authorization: String,
        @Body body: AuthRequest
    ): AuthResponse

    @POST("/")
    suspend fun favoriteAccountAction(
        @Query("_qjs") qjs: String = "uac",
        @Header("Authorization") authorization: String,
        @Body body: UacRequest
    ): UacResponse
}
