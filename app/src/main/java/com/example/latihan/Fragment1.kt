package com.example.latihan

import android.graphics.Rect
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.core.widget.NestedScrollView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class Fragment1 : Fragment() {

    private var player1: ExoPlayer? = null
    private var player2: ExoPlayer? = null
    private var nestedScrollView: NestedScrollView? = null
    private var playerView1: PlayerView? = null
    private var playerView2: PlayerView? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_1, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nestedScrollView = view.findViewById(R.id.nestedScrollView1)
        playerView1 = view.findViewById(R.id.playerView1)
        playerView2 = view.findViewById(R.id.playerView2)
        setupScrollListener()
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayers() {
        val context = context ?: return
        if (player1 != null) return

        val placeholder1 = view?.findViewById<View>(R.id.placeholder1)
        val placeholder2 = view?.findViewById<View>(R.id.placeholder2)

        val video1Uri = "android.resource://${context.packageName}/${R.raw.video_nature_1}"
        val video2Uri = "android.resource://${context.packageName}/${R.raw.video_nature_2}"

        try {
            player1 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video1Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder1?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder1.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView1?.player = player1

            player2 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video2Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder2?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder2.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView2?.player = player2
        } catch (e: Exception) {
        }
    }

    private fun releasePlayers() {
        player1?.release()
        player2?.release()
        player1 = null
        player2 = null
        playerView1?.player = null
        playerView2?.player = null
    }

    private fun setupScrollListener() {
        nestedScrollView?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, _, _, _ ->
            updatePlaybackBasedOnVisibility()
        })
    }

    private fun updatePlaybackBasedOnVisibility() {
        if (!isResumed) return
        
        if (player1 == null) initializePlayers()

        if (playerView1?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView1)) {
            player1?.play()
        } else {
            player1?.pause()
        }

        if (playerView2?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView2)) {
            player2?.play()
        } else {
            player2?.pause()
        }
    }

    private fun isViewVisible(view: View?): Boolean {
        if (view == null || !view.isShown) return false
        val actualPosition = Rect()
        view.getGlobalVisibleRect(actualPosition)
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        val screen = Rect(0, 0, screenWidth, screenHeight)
        return actualPosition.intersect(screen) && actualPosition.height() > view.height / 2
    }

    override fun onResume() {
        super.onResume()
        initializePlayers()
        updatePlaybackBasedOnVisibility()
    }

    override fun onPause() {
        super.onPause()
        releasePlayers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        releasePlayers()
        playerView1 = null
        playerView2 = null
        nestedScrollView = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = Fragment1()
    }
}