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
import com.example.latihan.R.raw.video_nature_8

class Fragment4 : Fragment() {

    private var player7: ExoPlayer? = null
    private var player8: ExoPlayer? = null
    private var nestedScrollView: NestedScrollView? = null
    private var playerView7: PlayerView? = null
    private var playerView8: PlayerView? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_4, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nestedScrollView = view.findViewById(R.id.nestedScrollView4)
        playerView7 = view.findViewById(R.id.playerView7)
        playerView8 = view.findViewById(R.id.playerView8)
        setupScrollListener()
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayers() {
        val context = context ?: return
        if (player7 != null) return

        val placeholder7 = view?.findViewById<View>(R.id.placeholder7)
        val placeholder8 = view?.findViewById<View>(R.id.placeholder8)

        val video7Uri = "android.resource://${context.packageName}/${R.raw.video_nature_7}"
        val video8Uri = "android.resource://${context.packageName}/${R.raw.video_nature_8}"

        try {
            player7 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video7Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder7?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder7.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView7?.player = player7

            player8 = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(video8Uri))
                repeatMode = Player.REPEAT_MODE_ALL
                volume = 0f
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            placeholder8?.animate()?.alpha(0f)?.setDuration(500)?.withEndAction {
                                placeholder8.visibility = View.GONE
                            }
                        }
                    }
                })
                prepare()
                playWhenReady = false
            }
            playerView8?.player = player8
        } catch (e: Exception) {
        }
    }

    private fun releasePlayers() {
        player7?.release()
        player8?.release()
        player7 = null
        player8 = null
        playerView7?.player = null
        playerView8?.player = null
    }

    private fun setupScrollListener() {
        nestedScrollView?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, _, _, _ ->
            updatePlaybackBasedOnVisibility()
        })
    }

    private fun updatePlaybackBasedOnVisibility() {
        if (!isResumed) return
        
        if (player7 == null) initializePlayers()

        if (playerView7?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView7)) {
            player7?.play()
        } else {
            player7?.pause()
        }

        if (playerView8?.getLocalVisibleRect(Rect()) == true && isViewVisible(playerView8)) {
            player8?.play()
        } else {
            player8?.pause()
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
        playerView7 = null
        playerView8 = null
        nestedScrollView = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = Fragment4()
    }
}