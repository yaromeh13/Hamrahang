package ir.hamrahang.tv.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HamrahangAppLinkParserTest {

    @Test
    fun parsesSongRoute() {
        assertEquals(
            HamrahangAppLink.Song("11210741"),
            HamrahangAppLinkParser.parse("https://hamrahang.ir/song/11210741")
        )
    }

    @Test
    fun parsesAlbumRouteAndIgnoresTrackingQuery() {
        assertEquals(
            HamrahangAppLink.Album("11210704"),
            HamrahangAppLinkParser.parse(
                "https://hamrahang.ir/album/11210704?utm_source=scorika#details"
            )
        )
    }

    @Test
    fun parsesAuthorRouteAsArtistAndIgnoresTrackingQuery() {
        assertEquals(
            HamrahangAppLink.Artist("11210705"),
            HamrahangAppLinkParser.parse(
                "https://hamrahang.ir/author/11210705?utm_source=scorika"
            )
        )
    }

    @Test
    fun acceptsOptionalTrailingSlashAndDefaultHttpsPort() {
        assertEquals(
            HamrahangAppLink.Song("42"),
            HamrahangAppLinkParser.parse("https://hamrahang.ir:443/song/42/")
        )
    }

    @Test
    fun rejectsOtherHostsAndLookalikeHosts() {
        assertNull(HamrahangAppLinkParser.parse("https://example.com/song/42"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir.example.com/song/42"))
    }

    @Test
    fun rejectsNonHttpsSchemesAndUnexpectedPorts() {
        assertNull(HamrahangAppLinkParser.parse("http://hamrahang.ir/song/42"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir:8443/song/42"))
    }

    @Test
    fun rejectsUnsupportedOrMalformedRoutes() {
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir/artist/42"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir/author/abc"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir/author/42/extra"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir/song/abc"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir/song/42/extra"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir//song/42"))
        assertNull(HamrahangAppLinkParser.parse("https://hamrahang.ir/song/"))
        assertNull(HamrahangAppLinkParser.parse("not a url"))
        assertNull(HamrahangAppLinkParser.parse(null))
    }

    @Test
    fun rejectsCredentialBearingUrls() {
        assertNull(HamrahangAppLinkParser.parse("https://user@hamrahang.ir/song/42"))
    }
}
