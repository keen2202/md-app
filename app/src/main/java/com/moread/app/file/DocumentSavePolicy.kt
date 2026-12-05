package com.moread.app.file

/**
 * 保存前的编码策略。
 *
 * 编辑器内部只处理文本，具体采用原编码还是 UTF-8 另存为由这里决定，
 * 这样 UI 不需要知道编码失败后的回退规则，也能在没有 Android 依赖的情况下测试。
 */
object DocumentSavePolicy {

    fun shouldSaveAsUtf8(text: String, originalMeta: DocumentCodecMeta): Boolean {
        if (originalMeta.uncertain) return true
        return DocumentTextCodec.encode(text, originalMeta) !is EncodeResult.Success
    }

    fun metaForSaveAs(
        originalMeta: DocumentCodecMeta,
        saveAsUtf8: Boolean,
    ): DocumentCodecMeta {
        return if (saveAsUtf8 || originalMeta.uncertain) {
            DocumentCodecMeta.DEFAULT_UTF8.copy(newline = originalMeta.newline)
        } else {
            originalMeta
        }
    }

    /**
     * 检查另存为候选内容是否超过编辑上限。
     * 编码失败时仍用 UTF-8 计算大小，因为调用方会把这类内容引导到 UTF-8 另存为。
     */
    fun exceedsEditLimit(
        text: String,
        originalMeta: DocumentCodecMeta,
        saveAsUtf8: Boolean,
        maxBytes: Long = EDIT_MAX_BYTES,
    ): Boolean {
        val candidate = DocumentTextCodec.encode(
            text,
            metaForSaveAs(originalMeta, saveAsUtf8),
        )
        return when (candidate) {
            is EncodeResult.Success -> candidate.bytes.size > maxBytes
            else -> {
                val utf8 = DocumentTextCodec.encode(
                    text,
                    DocumentCodecMeta.DEFAULT_UTF8.copy(newline = originalMeta.newline),
                )
                utf8 is EncodeResult.Success && utf8.bytes.size > maxBytes
            }
        }
    }
}
