package com.hhst.youtubelite.shorts.data

interface ShortsPreloader {
    fun select(videoId: String)
    fun preload(videoId: String?)
    fun preloadQueue(videoIds: List<String>) { preload(videoIds.firstOrNull()) }
    fun cancel()
}
