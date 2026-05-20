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

class Fragment2 : Fragment() {

    private var player3: ExoPlayer? = null
    private var player4: ExoPlayer? = null
    private var nestedScrollView: NestedScrollView? = null
    private var playerView3: PlayerView? = null
    private var playerView4: PlayerView? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nestedScrollView = view.findViewById(R.id.nestedScrollView2)
        playerView3 = view.findViewById(R.id.playerView3)
        playerView4 = view.findViewById(R.id.playerView4)
        setupScrollListener()
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayers() {
        val context = context ?: return
        if (player3 != null) return

        val placeholder3 = view?.findViewById<View>(R.id.placeholder3)
        val placeholder4 = view?.findViewById<View>(R.id.placeholder4)

        val video3Uri = "android.resource://${context.packageName}/${R.raw.video_nature_3}"
        val video4Uri = "android.resource://${context.packageName}/${R.raw.video_nature_4}"

        try {
            player3 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video3Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder3?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder3.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView3?.player = player3

            player4 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video4Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder4?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder4.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView4?.player = player4
        } catch (e: Exception) {
        }
    }

    private fun releasePlayers() {
        player3?.release()
        player4?.release()
        player3 = null
        player4 = null
        playerView3?.player = null
        playerView4?.player = null
    }

    private fun setupScrollListener() {
        nestedScrollView?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, _, _, _ ->
            updatePlaybackBasedOnVisibility()
        })
    }

    private fun updatePlaybackBasedOnVisibility() {
        if (!isResumed) return
        
        if (player3 == null) initializePlayers()

        if (playerView3?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView3)) {
            player3?.play()
        } else {
            player3?.pause()
        }

        if (playerView4?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView4)) {
            player4?.play()
        } else {
            player4?.pause()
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
        playerView3 = null
        playerView4 = null
        nestedScrollView = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = Fragment2()
    }
}