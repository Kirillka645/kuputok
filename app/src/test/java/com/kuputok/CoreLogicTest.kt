package com.kuputok

import com.kuputok.data.model.SavedVideo
import com.kuputok.data.preferences.models.FeedSettings
import com.kuputok.data.preferences.models.VideoSettings
import com.kuputok.data.update.UpdateChecker
import com.kuputok.ui.screens.feed.applyFeedRules
import com.kuputok.utils.Sha256
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLogicTest {

    // ---------- VideoSettings ----------
    @Test
    fun `speed is clamped below minimum`() {
        assertEquals(0.25f, VideoSettings.clampSpeed(0.1f))
    }

    @Test
    fun `speed is clamped above maximum`() {
        assertEquals(3.0f, VideoSettings.clampSpeed(5f))
    }

    @Test
    fun `speed inside range is preserved`() {
        assertEquals(1.75f, VideoSettings.clampSpeed(1.75f))
    }

    @Test
    fun `speed labels formatted`() {
        assertEquals("1×", VideoSettings.speedLabel(1.0f))
        assertEquals("0.25×", VideoSettings.speedLabel(0.25f))
        assertEquals("3×", VideoSettings.speedLabel(3.0f))
    }

    // ---------- UpdateChecker ----------
    @Test
    fun `newer version detected`() {
        assertTrue(UpdateChecker.isNewer("1.0.1", "1.0.0"))
        assertTrue(UpdateChecker.isNewer("1.1.0", "1.0.9"))
        assertTrue(UpdateChecker.isNewer("2.0.0", "1.9.9"))
    }

    @Test
    fun `older or equal version not newer`() {
        assertFalse(UpdateChecker.isNewer("1.0.0", "1.0.0"))
        assertFalse(UpdateChecker.isNewer("0.9.9", "1.0.0"))
        assertFalse(UpdateChecker.isNewer("v1.0.0".removePrefix("v"), "1.0.0"))
    }

    // ---------- Sha256 ----------
    @Test
    fun `sha256 hash is stable and verifies`() {
        val hash = Sha256.hash("1234")
        assertEquals(hash, Sha256.hash("1234"))
        assertTrue(Sha256.verify("1234", hash))
        assertFalse(Sha256.verify("4321", hash))
        assertFalse(Sha256.verify("1234", ""))
    }

    // ---------- Feed rules ----------
    private fun video(
        title: String = "Видео",
        author: String = "author",
        tags: List<String> = emptyList(),
        likes: Long = 0,
        views: Long = 0,
        watched: Boolean = false
    ) = SavedVideo(
        id = 1,
        title = title,
        author = author,
        url = "",
        hashtags = tags,
        likes = likes,
        views = views,
        note = "",
        collectionId = 0,
        isFavorite = false,
        watched = watched,
        savedAt = 0
    )

    private fun filtered(
        videos: List<SavedVideo>,
        feed: FeedSettings,
        keywordsHide: List<String> = emptyList(),
        keywordsAllow: List<String> = emptyList(),
        hashtagsHide: List<String> = emptyList(),
        hashtagsAllow: List<String> = emptyList(),
        authorsHide: List<String> = emptyList(),
        authorsAllow: List<String> = emptyList()
    ) = applyFeedRules(
        videos, feed,
        keywordsHide, keywordsAllow,
        hashtagsHide, hashtagsAllow,
        authorsHide, authorsAllow
    )

    @Test
    fun `empty filters keep all videos`() {
        val videos = listOf(video("a"), video("b"))
        assertEquals(2, filtered(videos, FeedSettings()).size)
    }

    @Test
    fun `keyword blacklist hides matching video`() {
        val videos = listOf(video("Смешные коты"), video("Новости"))
        val feed = FeedSettings(keywordFilterEnabled = true)
        val result = filtered(videos, feed, keywordsHide = listOf("коты"))
        assertEquals(1, result.size)
        assertEquals("Новости", result.first().title)
    }

    @Test
    fun `keyword whitelist requires match`() {
        val videos = listOf(video("Смешные коты"), video("Новости"))
        val feed = FeedSettings(keywordFilterEnabled = true)
        val result = filtered(videos, feed, keywordsAllow = listOf("новости"))
        assertEquals(1, result.size)
        assertEquals("Новости", result.first().title)
    }

    @Test
    fun `hashtag blacklist works with and without hash`() {
        val videos = listOf(video(tags = listOf("cats")), video(tags = listOf("news")))
        val feed = FeedSettings(hashtagFilterEnabled = true)
        assertEquals(1, filtered(videos, feed, hashtagsHide = listOf("#cats")).size)
        assertEquals(1, filtered(videos, feed, hashtagsHide = listOf("cats")).size)
    }

    @Test
    fun `author blacklist works case insensitive`() {
        val videos = listOf(video(author = "CoolAuthor"), video(author = "other"))
        val feed = FeedSettings(authorFilterEnabled = true)
        assertEquals(1, filtered(videos, feed, authorsHide = listOf("coolauthor")).size)
    }

    @Test
    fun `min likes and views thresholds applied`() {
        val videos = listOf(
            video(likes = 10, views = 100),
            video(likes = 1000, views = 100000)
        )
        val feed = FeedSettings(minLikes = 500, minViews = 5000)
        val result = filtered(videos, feed)
        assertEquals(1, result.size)
        assertEquals(1000L, result.first().likes)
    }

    @Test
    fun `watched videos hidden when enabled`() {
        val videos = listOf(video(watched = true), video(watched = false))
        val feed = FeedSettings(hideWatched = true)
        assertEquals(1, filtered(videos, feed).size)
    }
}
