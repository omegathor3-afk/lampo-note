/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lampo.note.reader.ReaderSpeakerEngine

class ReaderNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val speaker = ReaderSpeakerEngine.activeInstance ?: return
        when (intent?.action) {
            ReaderSpeakerEngine.ACTION_READER_PLAY_PAUSE -> {
                speaker.togglePlayPause()
            }
            ReaderSpeakerEngine.ACTION_READER_NEXT -> {
                speaker.nextParagraph()
            }
            ReaderSpeakerEngine.ACTION_READER_PREVIOUS -> {
                speaker.previousParagraph()
            }
            ReaderSpeakerEngine.ACTION_READER_STOP -> {
                speaker.stop()
            }
        }
    }
}
