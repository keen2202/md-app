package com.moread.app.file

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentSavePolicyTest {

    @Test
    fun uncertainEncoding_alwaysUsesUtf8AndKeepsNewlineStyle() {
        val meta = DocumentCodecMeta(
            charsetName = "UTF-8-FALLBACK",
            hasBom = false,
            newline = NewlineStyle.CRLF,
            uncertain = true,
        )

        assertTrue(DocumentSavePolicy.shouldSaveAsUtf8("a", meta))
        assertEquals(
            DocumentCodecMeta.DEFAULT_UTF8.copy(newline = NewlineStyle.CRLF),
            DocumentSavePolicy.metaForSaveAs(meta, saveAsUtf8 = false),
        )
    }

    @Test
    fun unmappableText_requiresUtf8Fallback() {
        val meta = DocumentCodecMeta(
            charsetName = "GB18030",
            hasBom = false,
            newline = NewlineStyle.LF,
            uncertain = false,
        )

        assertTrue(DocumentSavePolicy.shouldSaveAsUtf8("\uD800", meta))
    }

    @Test
    fun knownEncoding_canBeKeptForSaveAs() {
        val meta = DocumentCodecMeta.DEFAULT_UTF8.copy(newline = NewlineStyle.CRLF)

        assertFalse(DocumentSavePolicy.shouldSaveAsUtf8("a\nb", meta))
        assertEquals(meta, DocumentSavePolicy.metaForSaveAs(meta, saveAsUtf8 = false))
    }

    @Test
    fun exceedsEditLimit_usesEncodedByteCount() {
        val meta = DocumentCodecMeta.DEFAULT_UTF8

        assertFalse(DocumentSavePolicy.exceedsEditLimit("12345", meta, saveAsUtf8 = false, maxBytes = 5))
        assertTrue(DocumentSavePolicy.exceedsEditLimit("123456", meta, saveAsUtf8 = false, maxBytes = 5))
    }

    @Test
    fun exceedsEditLimit_usesSelectedSaveEncoding() {
        val meta = DocumentCodecMeta(
            charsetName = "GB18030",
            hasBom = false,
            newline = NewlineStyle.LF,
            uncertain = false,
        )

        assertFalse(DocumentSavePolicy.exceedsEditLimit("中文", meta, saveAsUtf8 = false, maxBytes = 4))
        assertTrue(DocumentSavePolicy.exceedsEditLimit("中文", meta, saveAsUtf8 = true, maxBytes = 4))
    }
}
