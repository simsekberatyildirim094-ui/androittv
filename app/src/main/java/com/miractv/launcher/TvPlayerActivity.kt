package com.miractv.launcher

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class TvPlayerActivity : Activity() {
    companion object {
        const val EXTRA_URL = "channel_url"
        const val EXTRA_NAME = "channel_name"
    }

    private data class Channel(val name: String, val url: String, val fallbacks: List<String> = emptyList())

    private val channels = listOf(
        Channel("TRT 1", "https://tv-trt1.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT 2", "https://tv-trt2.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Haber", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8", listOf("https://tv-trthaber.medya.trt.com.tr/master.m3u8")),
        Channel("TRT Spor", "https://tv-trtspor1.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Spor Yıldız", "https://tv-trtspor2.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Belgesel", "https://tv-trtbelgesel.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Çocuk", "https://tv-trtcocuk.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Müzik", "https://tv-trtmuzik.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Türk", "https://tv-trtturk.medya.trt.com.tr/master.m3u8"),
        Channel("TRT Avaz", "https://tv-trtavaz.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Kurdî", "https://tv-trtkurdi.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT Arabi", "https://tv-trtarabi.medya.trt.com.tr/master_720.m3u8"),
        Channel("TRT World", "https://tv-trtworld.medya.trt.com.tr/master.m3u8"),
        Channel("TV8", "https://tv8-live.daioncdn.net/tv8/tv8.m3u8"),
        Channel("ATV", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv.m3u8", listOf("https://trkvz-live.daioncdn.net/atv/atv.m3u8")),
        Channel("Show TV", "https://ciner.daioncdn.net/showtv/showtv.m3u8?ce=3&app=4bc856ef-4c68-4a94-bc87-37dfaaa66558", listOf("https://ciner-live.daioncdn.net/showtv/showtv.m3u8")),
        Channel("Kanal D", "https://demiroren.daioncdn.net/kanald/kanald.m3u8?app=kanald_web&ce=3", listOf("https://live.duhnet.tv/S2/HLS_LIVE/kanalddainp/track_4_1250/playlist.m3u8", "https://demiroren-live.daioncdn.net/kanald/kanald.m3u8")),
        Channel("Star TV", "https://dogus.daioncdn.net/startv/startv_720p.m3u8?app=a20ac41e-bdc3-4aa1-934d-26b484480ac9&ce=3&sid=8l4w3lst4co5", listOf("https://dogus-live.daioncdn.net/startv/startv.m3u8")),
        Channel("NOW", "https://uycyyuuzyh.turknet.ercdn.net/nphindgytw/nowtv/nowtv.m3u8"),
        Channel("A Haber", "https://trkvz-live.ercdn.net/ahaberhd/ahaberhd.m3u8"),
        Channel("NTV", "https://dogus.daioncdn.net/ntv/ntv.m3u8?app=ntv_web", listOf("https://dogus-live.daioncdn.net/ntv/ntv.m3u8")),
        Channel("CNN Türk", "https://live.duhnet.tv/S2/HLS_LIVE/cnnturknp/playlist.m3u8", listOf("https://live.duhnet.tv/S2/HLS_LIVE/cnnturknp/track_4_1000/playlist.m3u8")),
        Channel("Habertürk", "https://ciner.daioncdn.net/haberturktv/haberturktv.m3u8", listOf("https://ciner-live.daioncdn.net/haberturktv/haberturktv.m3u8")),
        Channel("Haber Global", "https://tv.ensonhaber.com/tv/tr/haberglobal/index.m3u8", listOf("https://stream2.filbox.com.tr/live/7d6b0f92687edd8eb008a8b4f223f1d0/72/index.m3u8")),
        Channel("24 TV", "https://turkmedya-live.ercdn.net/tv24/tv24.m3u8", listOf("https://turkmedya-live.ercdn.net/tv24/tv24_720p.m3u8", "https://mn-nl.mncdn.com/kanal24/smil:kanal24.smil/chunklist_b896000.m3u8")),
        Channel("Bloomberg HT", "https://ciner.daioncdn.net/bloomberght/bloomberght.m3u8", listOf("https://bloomberght-live.daioncdn.net/bloomberght/bloomberght.m3u8")),
        Channel("A Spor", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/aspor/aspor.m3u8", listOf("https://trkvz-live.daioncdn.net/aspor/aspor.m3u8")),
        Channel("Kanal 7", "https://kanal7-live.daioncdn.net/kanal7/kanal7.m3u8", listOf("https://kanal7-live.daioncdn.net/kanal7/kanal7_1080p.m3u8", "https://live.kanal7.com/live/kanal7LiveDesktop/index.m3u8")),
        Channel("Beyaz TV", "https://beyaztv-live.daioncdn.net/beyaztv/beyaztv.m3u8"),
        Channel("360", "https://turkmedya-live.ercdn.net/tv360/tv360.m3u8", listOf("https://tv.ensonhaber.com/tv/tr/360tv/index.m3u8")),
        Channel("teve2", "https://live.duhnet.tv/S2/HLS_LIVE/teve2np/track_4_1000/playlist.m3u8"),
        Channel("DMAX", "https://dogus.daioncdn.net/dmax/dmax_720p.m3u8"),
        Channel("TLC", "https://dogus.daioncdn.net/tlc/tlc_720p.m3u8", listOf("https://dogus-live.daioncdn.net/tlc/tlc_720p.m3u8", "https://dogus-live.daioncdn.net/tlc/playlist.m3u8"))
    )

    private lateinit var playerView: PlayerView
    private lateinit var statusView: TextView
    private lateinit var titleView: TextView
    private var player: ExoPlayer? = null
    private var currentIndex = 0
    private var loading = false
    private var streamCandidates: List<String> = emptyList()
    private var streamAttempt = 0
    private val resolverExecutor = Executors.newSingleThreadExecutor()
    private val uiHandler = Handler(Looper.getMainLooper())
    private val hideTitleRunnable = Runnable { if (::titleView.isInitialized) titleView.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )

        val requestedUrl = intent.getStringExtra(EXTRA_URL).orEmpty()
        val requestedName = intent.getStringExtra(EXTRA_NAME).orEmpty()
        currentIndex = channels.indexOfFirst { it.url == requestedUrl || it.name.equals(requestedName, true) }
            .let { if (it >= 0) it else 0 }

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        playerView = PlayerView(this).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
        }
        playerView.setOnClickListener { showTitleTemporarily() }
        root.addView(playerView, FrameLayout.LayoutParams(-1, -1))

        titleView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(24, 18, 24, 18)
            setBackgroundColor(0x99000000.toInt())
            visibility = View.GONE
        }
        root.addView(titleView, FrameLayout.LayoutParams(-1, FrameLayout.LayoutParams.WRAP_CONTENT))

        statusView = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
            setPadding(24, 12, 24, 12)
            setBackgroundColor(0xCC101820.toInt())
            visibility = View.GONE
        }
        val statusParams = FrameLayout.LayoutParams(-1, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
            gravity = android.view.Gravity.BOTTOM
        }
        root.addView(statusView, statusParams)
        setContentView(root)

        initializePlayer()
        playChannel(currentIndex)
    }

    private fun initializePlayer() {
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)

        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build().also { exo ->
                playerView.player = exo
                exo.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_BUFFERING) showStatus("Yayın yükleniyor…")
                        if (playbackState == Player.STATE_READY) hideStatus()
                        if (playbackState == Player.STATE_ENDED) showStatus("Yayın sona erdi.")
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        if (streamAttempt + 1 < streamCandidates.size) {
                            streamAttempt++
                            showStatus("Alternatif yayın adresi deneniyor (${streamAttempt + 1}/${streamCandidates.size})…")
                            startPlayback(streamCandidates[streamAttempt], channels[currentIndex].name)
                        } else {
                            showStatus("Bu kanalın yayın adresleri yanıt vermedi. Başka kanal deneyin.")
                        }
                    }
                })
            }
    }

    private fun playChannel(index: Int) {
        if (loading || channels.isEmpty()) return
        currentIndex = (index + channels.size) % channels.size
        val channel = channels[currentIndex]
        titleView.text = "${currentIndex + 1}/${channels.size}  •  ${channel.name}     •     ▲ / ▼ Kanal değiştir     •     O Geri"
        streamCandidates = (listOf(channel.url) + channel.fallbacks).distinct()
        streamAttempt = 0
        showTitleTemporarily()
        showStatus("${channel.name} yükleniyor…")
        loading = false
        if (channel.url.isBlank()) {
            showStatus("${channel.name} için yayın adresi bulunamadı.")
            return
        }
        startPlayback(streamCandidates[streamAttempt], channel.name)
    }

    private fun resolveTv8Stream(): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL("https://www.tv8.com.tr/canli-yayin").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
            }
            val html = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val pattern = Regex("""var\s+videoUrl\s*=\s*["'](https?://[^"']+?\.m3u8[^"']*)["']""")
            pattern.find(html)?.groupValues?.getOrNull(1)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun startPlayback(url: String, channelName: String) {
        val exo = player ?: return
        val item = MediaItem.Builder()
            .setUri(url)
            .setMimeType(MimeTypes.APPLICATION_M3U8)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(channelName).build())
            .build()
        exo.stop()
        exo.setMediaItem(item)
        exo.prepare()
        exo.playWhenReady = true
        hideStatus()
    }

    private fun showTitleTemporarily() {
        titleView.visibility = View.VISIBLE
        uiHandler.removeCallbacks(hideTitleRunnable)
        uiHandler.postDelayed(hideTitleRunnable, 3_500L)
    }

    private fun showStatus(message: String) {
        statusView.text = message
        statusView.visibility = View.VISIBLE
    }

    private fun hideStatus() {
        statusView.visibility = View.GONE
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        showTitleTemporarily()
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP -> {
                playChannel(currentIndex - 1)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                playChannel(currentIndex + 1)
                return true
            }
            KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_BUTTON_B -> {
                finish()
                return true
            }
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                player?.let { if (it.isPlaying) it.pause() else it.play() }
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        uiHandler.removeCallbacks(hideTitleRunnable)
        playerView.player = null
        player?.release()
        player = null
        resolverExecutor.shutdownNow()
        super.onDestroy()
    }
}
