/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.content.Context
import com.shared.updatecheck.AppUpdate
import java.io.File

/**
 * LAMPO Note's settings for the shared update check. The logic lives in
 * shared/updatecheck/AppUpdate.kt, the same file Egypt Guide uses; only the repo, the release tag,
 * the FileProvider authority and the prefs file change per app.
 */
object Update {
  private const val OWNER = "omegathor3-afk"
  private const val REPO = "lampo-note"
  private const val TAG = "latest-apk"
  private const val AUTHORITY = "com.aistudio.spaceocean.rvmpxq.provider"
  private const val PREFS = "lampo_update"

  fun check(currentCode: Int): AppUpdate.Info? = AppUpdate.find(OWNER, REPO, TAG, currentCode)
  fun download(ctx: Context, info: AppUpdate.Info): File? = AppUpdate.download(ctx, info, "lampo-note")
  fun install(ctx: Context, apk: File) = AppUpdate.install(ctx, apk, AUTHORITY)
  fun snoozed(ctx: Context): Boolean = AppUpdate.snoozed(ctx, PREFS)
  fun snooze(ctx: Context) = AppUpdate.snooze(ctx, PREFS)
  val error: String? get() = AppUpdate.error
}
