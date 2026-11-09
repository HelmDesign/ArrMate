package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testUrlNormalization() {
    assertEquals("http://192.168.1.100:8989", com.example.utils.UrlUtils.normalizeUrl("192.168.1.100:8989/"))
    assertEquals("https://domain.com/sonarr", com.example.utils.UrlUtils.normalizeUrl("https://domain.com/sonarr///"))
    assertEquals("http://192.168.1.100:7878", com.example.utils.UrlUtils.normalizeUrl(" http://192.168.1.100:7878 "))
  }

  @Test
  fun testFormatBytes() {
    assertEquals("1.0 KB", com.example.utils.Formatters.formatBytes(1024L))
    assertEquals("1.0 MB", com.example.utils.Formatters.formatBytes(1024L * 1024L))
    assertEquals("2.5 GB", com.example.utils.Formatters.formatBytes((2.5 * 1024 * 1024 * 1024).toLong()))
  }
}
