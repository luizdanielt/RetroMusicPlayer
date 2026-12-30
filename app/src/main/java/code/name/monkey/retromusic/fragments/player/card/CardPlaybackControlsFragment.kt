/*
 * Copyright (c) 2020 Hemanth Savarla.
 *
 * Licensed under the GNU General Public License v3
 *
 * This is free software: you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * This software is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 */
package code.name.monkey.retromusic.fragments.player.card

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.navOptions
import code.name.monkey.retromusic.R
import code.name.monkey.retromusic.activities.MainActivity
import code.name.monkey.retromusic.databinding.FragmentCardPlayerPlaybackControlsBinding
import code.name.monkey.retromusic.dialogs.SleepTimerDialog
import code.name.monkey.retromusic.extensions.showBounceAnimation
import code.name.monkey.retromusic.fragments.LibraryViewModel
import code.name.monkey.retromusic.fragments.base.AbsPlayerControlsFragment
import code.name.monkey.retromusic.fragments.base.goToLyrics
import code.name.monkey.retromusic.helper.MusicPlayerRemote
import code.name.monkey.retromusic.model.lyrics.AbsSynchronizedLyrics
import code.name.monkey.retromusic.model.lyrics.Lyrics
import code.name.monkey.retromusic.util.LrclibLyrics
import code.name.monkey.retromusic.util.LyricUtil
import code.name.monkey.retromusic.util.color.MediaNotificationProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.viewmodel.ext.android.activityViewModel

/**
 * Lado B 0.9 (imagem B): progresso fino papel/ambar com ponto ambar,
 * controles equilibrados (aleatorio, anterior, pause redondo ambar,
 * proxima, repetir), fileira secundaria (favorito, letra, fila, timer)
 * e uma linha da letra sincronizada quando houver (.lrc local, tag
 * embutida ou cache LRCLIB). Titulo/artista/album ficam sobre a capa.
 */
class CardPlaybackControlsFragment :
    AbsPlayerControlsFragment(R.layout.fragment_card_player_playback_controls) {

    private var _binding: FragmentCardPlayerPlaybackControlsBinding? = null
    private val binding get() = _binding!!

    private val libraryViewModel: LibraryViewModel by activityViewModel()

    private var syncedLyrics: AbsSynchronizedLyrics? = null

    override val seekBar: SeekBar
        get() = binding.progressSlider

    override val shuffleButton: ImageButton
        get() = binding.mediaButton.shuffleButton

    override val repeatButton: ImageButton
        get() = binding.mediaButton.repeatButton

    override val nextButton: ImageButton
        get() = binding.mediaButton.nextButton

    override val previousButton: ImageButton
        get() = binding.mediaButton.previousButton

    override val songTotalTime: TextView
        get() = binding.songTotalTime

    override val songCurrentProgress: TextView
        get() = binding.songCurrentProgress

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCardPlayerPlaybackControlsBinding.bind(view)
        setUpPlayPauseFab()
        setUpSecondaryRow()
        val barlow = ResourcesCompat.getFont(requireContext(), R.font.barlow_condensed_semibold)
        binding.lyricLabel.typeface = barlow
    }

    private fun setUpSecondaryRow() {
        binding.favoriteButton.setOnClickListener {
            (parentFragment as? CardFragment)?.onFavoriteToggled()
            it.postDelayed({ updateFavoriteIcon() }, 350)
        }
        binding.lyricsButton.setOnClickListener { goToLyrics(requireActivity()) }
        binding.lyricBlock.setOnClickListener { goToLyrics(requireActivity()) }
        binding.queueButton.setOnClickListener {
            requireActivity().findNavController(R.id.fragment_container).navigate(
                R.id.playing_queue_fragment,
                null,
                navOptions { launchSingleTop = true }
            )
            (requireActivity() as? MainActivity)?.collapsePanel()
        }
        binding.sleepButton.setOnClickListener {
            SleepTimerDialog().show(parentFragmentManager, "SLEEP_TIMER")
        }
    }

    private fun updateFavoriteIcon() {
        if (_binding == null) return
        val songId = MusicPlayerRemote.currentSong.id
        lifecycleScope.launch(Dispatchers.IO) {
            val isFavorite = libraryViewModel.isSongFavorite(songId)
            withContext(Dispatchers.Main) {
                if (_binding == null) return@withContext
                binding.favoriteButton.setImageResource(
                    if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
                )
                binding.favoriteButton.imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        if (isFavorite) R.color.ladob_amber else R.color.ladob_offwhite
                    )
                )
            }
        }
    }

    /** Linha atual da letra sincronizada; sem letra, convite discreto. */
    private fun loadSyncedLyricLine() {
        val song = MusicPlayerRemote.currentSong
        syncedLyrics = null
        if (_binding != null) binding.lyricLine.text = ""
        lifecycleScope.launch(Dispatchers.IO) {
            val data = try {
                val local = LyricUtil.getStringFromLrc(LyricUtil.getSyncedLyricsFile(song))
                local.ifEmpty {
                    LyricUtil.getEmbeddedSyncedLyrics(song.data)
                        ?: LrclibLyrics.cached(requireContext(), song)?.synced
                        ?: ""
                }
            } catch (e: Exception) {
                ""
            }
            val parsed = if (data.isNotEmpty()) {
                Lyrics.parse(song, data) as? AbsSynchronizedLyrics
            } else {
                null
            }
            withContext(Dispatchers.Main) {
                if (_binding == null) return@withContext
                syncedLyrics = parsed
                if (parsed == null) {
                    binding.lyricLine.text = getString(R.string.ladob_player_lyric_invite)
                    binding.lyricLine.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.ladob_offwhite_dim)
                    )
                } else {
                    binding.lyricLine.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.ladob_offwhite)
                    )
                    updateLyricLine(MusicPlayerRemote.songProgressMillis)
                }
            }
        }
    }

    private fun updateLyricLine(progress: Int) {
        val lyrics = syncedLyrics ?: return
        if (_binding == null) return
        val line = lyrics.getLine(progress)
        if (!line.isNullOrBlank() && binding.lyricLine.text.toString() != line) {
            binding.lyricLine.text = line
        }
    }

    override fun onUpdateProgressViews(progress: Int, total: Int) {
        // Barra/tempos pela classe base; a linha da letra acompanha junto.
        super.onUpdateProgressViews(progress, total)
        updateLyricLine(progress)
    }

    override fun onServiceConnected() {
        updatePlayPauseDrawableState()
        updateRepeatState()
        updateShuffleState()
        updateFavoriteIcon()
        loadSyncedLyricLine()
    }

    override fun onPlayingMetaChanged() {
        super.onPlayingMetaChanged()
        updateFavoriteIcon()
        loadSyncedLyricLine()
    }

    override fun onPlayStateChanged() {
        updatePlayPauseDrawableState()
    }

    override fun onRepeatModeChanged() {
        updateRepeatState()
    }

    override fun onShuffleModeChanged() {
        updateShuffleState()
    }

    override fun setColor(color: MediaNotificationProcessor) {
        // Lado B: acentos sempre ambar/papel sobre a cor da capa.
        val paper = ContextCompat.getColor(requireContext(), R.color.ladob_offwhite)
        val dim = ContextCompat.getColor(requireContext(), R.color.ladob_offwhite_dim)
        lastPlaybackControlsColor = paper
        lastDisabledPlaybackControlsColor = dim
        updateRepeatState()
        updateShuffleState()
        updatePrevNextColor()
        binding.songTotalTime.setTextColor(dim)
        binding.songCurrentProgress.setTextColor(dim)
        binding.mediaButton.playPauseButton.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.ladob_amber))
        binding.mediaButton.playPauseButton.imageTintList =
            ColorStateList.valueOf(Color.BLACK)
        volumeFragment?.setTintable(
            ContextCompat.getColor(requireContext(), R.color.ladob_amber)
        )
    }

    private fun setUpPlayPauseFab() {
        binding.mediaButton.playPauseButton.setOnClickListener {
            if (MusicPlayerRemote.isPlaying) {
                MusicPlayerRemote.pauseSong()
            } else {
                MusicPlayerRemote.resumePlaying()
            }
            it.showBounceAnimation()
        }
    }

    private fun updatePlayPauseDrawableState() {
        if (_binding == null) return
        binding.mediaButton.playPauseButton.setImageResource(
            if (MusicPlayerRemote.isPlaying) R.drawable.ic_pause
            else R.drawable.ic_play_arrow_white_32dp
        )
        binding.mediaButton.playPauseButton.imageTintList =
            ColorStateList.valueOf(Color.BLACK)
    }

    public override fun show() {}

    public override fun hide() {}

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
