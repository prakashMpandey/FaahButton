package com.example.faahbutton

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer

/**
 * Plays the "faah" sound effect (res/raw/faah.mp3) each time the button is tapped.
 * A fresh MediaPlayer is used per tap so rapid taps overlap instead of cutting
 * each other off, and each player releases itself once playback completes.
 */
object SoundPlayer {

    fun playFaah(context: Context) {
        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
        }

        val afd = context.resources.openRawResourceFd(R.raw.faah)
        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()

        player.setOnCompletionListener { it.release() }
        player.setOnErrorListener { mp, _, _ -> mp.release(); true }

        player.prepare()
        player.start()
    }
}
