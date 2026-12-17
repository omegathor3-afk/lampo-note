/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.lampo.note.ai.OfflinePrompts
import com.lampo.note.security.SecurityManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LAMPO Note", appName)
  }

  @Test
  fun `verify security manager default PIN and update`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val securityManager = SecurityManager(context)
    assertEquals("1234", securityManager.getVaultPin())
    assertTrue(securityManager.verifyPin("1234"))

    securityManager.setVaultPin("5678")
    assertEquals("5678", securityManager.getVaultPin())
    assertTrue(securityManager.verifyPin("5678"))
  }

  @Test
  fun `verify offline writing prompts availability`() {
    val prompts = OfflinePrompts.allPrompts
    assertTrue(prompts.isNotEmpty())
    val randomPrompt = OfflinePrompts.getRandomPrompt("Deep Ocean Reflections")
    assertNotNull(randomPrompt)
    assertEquals("Deep Ocean Reflections", randomPrompt.category)
  }

  @Test
  fun `verify cosmic audio engine track configuration and boost`() {
    val engine = com.lampo.note.audio.CosmicAudioEngine()
    assertEquals(com.lampo.note.audio.AmbientTrack.INTERSTELLAR_DRIFT, engine.currentTrack.value)
    assertTrue(engine.boostEnabled.value)

    engine.setTrack(com.lampo.note.audio.AmbientTrack.CELESTIAL_AURORA)
    assertEquals(com.lampo.note.audio.AmbientTrack.CELESTIAL_AURORA, engine.currentTrack.value)

    engine.setVolume(0.95f)
    assertEquals(0.95f, engine.volume.value, 0.001f)

    engine.toggleBoost()
    assertTrue(!engine.boostEnabled.value)
  }

  @Test
  fun `verify gemini writing assistant note suggestion generator`() = kotlinx.coroutines.runBlocking {
    val assistant = com.lampo.note.ai.GeminiWritingAssistant()

    val finishResult = assistant.generateNoteSuggestion(
      mode = com.lampo.note.ai.AiSuggestionMode.FINISH_NOTE,
      tone = "Cosmic & Poetic",
      currentTitle = "Starry Voyage",
      currentContent = "We departed the lunar orbit into the silent void."
    )
    assertTrue(finishResult.isNotBlank())

    val expandResult = assistant.generateNoteSuggestion(
      mode = com.lampo.note.ai.AiSuggestionMode.EXPAND_CONTENT,
      tone = "Deep & Reflective",
      currentTitle = "Abyssal Silence",
      currentContent = "The deep waters keep secrets untold."
    )
    assertTrue(expandResult.isNotBlank())
  }

  @Test
  fun `verify book page theme registry and stickers parsing`() {
    val theme = com.lampo.note.book.BookPageThemeRegistry.getTheme(com.lampo.note.book.BookPageThemeId.VINTAGE_LINEN)
    assertEquals("Vintage Linen", theme.name)
    assertTrue(com.lampo.note.book.BookPageThemeRegistry.allThemes.size >= 8)

    val stickers = listOf(
      com.lampo.note.book.BookSticker(id = "s1", stickerId = "wax_seal_gold", normalizedX = 0.8f, normalizedY = 0.2f),
      com.lampo.note.book.BookSticker(id = "s2", stickerId = "pressed_flower", normalizedX = 0.1f, normalizedY = 0.9f)
    )
    val json = com.lampo.note.book.BookSticker.toJson(stickers)
    val parsed = com.lampo.note.book.BookSticker.parseList(json)
    assertEquals(2, parsed.size)
    assertEquals("wax_seal_gold", parsed[0].stickerId)
    assertEquals(0.8f, parsed[0].normalizedX, 0.001f)
  }
}
