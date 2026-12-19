package com.imix.dreamspell_tzolkin

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards Google Play's Payments policy compliance for the app bundle: no in-app links or calls
 * to action may lead users to an external payment method (e.g. Buy Me a Coffee).
 * The donation URL is allowed only in README/docs/marketing, never under app/src/main.
 */
class NoExternalPaymentLinksTest {

    private val mainDir = File("src/main")
    private val forbidden = listOf(
        "buymeacoffee",
        "bmcButton",
        "ic_coffee",
        "bmc_button_bg",
        "paypal.me",
        "ko-fi.com",
        "patreon.com",
    )

    private val sourceFiles: List<File> = mainDir.walkTopDown()
        .filter { it.isFile }
        .filter { it.extension in setOf("kt", "java", "xml") }
        .toList()

    @Test fun app_sources_were_found() {
        assertTrue("no app src/main source files found - check the test working directory", sourceFiles.size > 10)
    }

    @Test fun no_external_payment_links_or_resources_in_app() {
        val hits = mutableListOf<String>()
        sourceFiles.forEach { f ->
            val text = f.readText()
            forbidden.forEach { token ->
                if (text.contains(token, ignoreCase = true)) hits += "${f.path}: $token"
            }
        }
        assertTrue("external payment references found in app/src/main: $hits", hits.isEmpty())
    }

    @Test fun app_declares_no_internet_permission() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue(
            "manifest must not request INTERNET permission (app is offline)",
            !Regex("""android\.permission\.INTERNET""").containsMatchIn(manifest)
        )
    }
}
