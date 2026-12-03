package com.kuputok.data.preferences.models

data class FeedSettings(
    val hideAds: Boolean = true,
    val hideLive: Boolean = false,
    val hideStories: Boolean = false,
    val hidePhotoPosts: Boolean = false,
    val keywordFilterEnabled: Boolean = false,
    val hashtagFilterEnabled: Boolean = false,
    val authorFilterEnabled: Boolean = false,
    val minLikes: Int = 0,
    val minViews: Int = 0,
    val hideWatched: Boolean = false,
    val hideLongVideos: Boolean = false,
    val showPublishDate: Boolean = false,
    val smartFeedEnabled: Boolean = false
)