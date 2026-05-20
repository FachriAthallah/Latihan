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

class Fragment3 : Fragment() {

    private var player5: ExoPlayer? = null
    private var player6: ExoPlayer? = null
    private var nestedScrollView: NestedScrollView? = null
    private var playerView5: PlayerView? = null
    private var playerView6: PlayerView? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_3, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nestedScrollView = view.findViewById(R.id.nestedScrollView3)
        playerView5 = view.findViewById(R.id.playerView5)
        playerView6 = view.findViewById(R.id.playerView6)
        setupScrollListener()
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayers() {
        val context = context ?: return
        if (player5 != null) return

        val placeholder5 = view?.findViewById<View>(R.id.placeholder5)
        val placeholder6 = view?.findViewById<View>(R.id.placeholder6)

        val video5Uri = "android.resource://${context.packageName}/${R.raw.video_nature_5}"
        val video6Uri = "android.resource://${context.packageName}/${R.raw.video_nature_6}"

        try {
            player5 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video5Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder5?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder5.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView5?.player = player5

            player6 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video6Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder6?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder6.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView6?.player = player6
        } catch (e: Exception) {
        }
    }

    private fun releasePlayers() {
        player5?.release()
        player6?.release()
        player5 = null
        player6 = null
        playerView5?.player = null
        playerView6?.player = null
    }

    private fun setupScrollListener() {
        nestedScrollView?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, _, _, _ ->
            updatePlaybackBasedOnVisibility()
        })
    }

    private fun updatePlaybackBasedOnVisibility() {
        if (!isResumed) return
        
        if (player5 == null) initializePlayers()

        if (playerView5?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView5)) {
            player5?.play()
        } else {
            player5?.pause()
        }

        if (playerView6?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView6)) {
            player6?.play()
        } else {
            player6?.pause()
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
        playerView5 = null
        playerView6 = null
        nestedScrollView = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = Fragment3()
    }
}