package com.example.myhalaldetector.util

/**
 * Mengambil bagian komposisi saja dari teks hasil OCR.
 * OCR membaca seluruh tulisan di foto (nama produk, nilai gizi, dll.),
 * jadi teks diambil mulai setelah kata "Komposisi"/"Bahan"/"Ingredients"
 * dan berhenti sebelum bagian lain seperti alergen atau informasi gizi.
 * Bila kata kunci tidak ditemukan, teks dikembalikan apa adanya
 * (pengguna tetap bisa mengedit manual, REQ-SCAN-7).
 */
object CompositionExtractor {

    private val START = Regex(
        "\\b(komposisi|bahan[- ]bahan|ingredients?)\\b\\s*[:;.]?",
        RegexOption.IGNORE_CASE,
    )

    private val END = Regex(
        "\\b(informasi nilai gizi|nilai gizi|nutrition facts|mengandung alergen|alergen|allergen|" +
                "contains|kode produksi|baik digunakan sebelum|best before|exp|simpan di|cara penyimpanan|" +
                "setelah dibuka|diproduksi oleh|produced by|netto|berat bersih|bpom|pirt)\\b",
        RegexOption.IGNORE_CASE,
    )

    fun extract(raw: String): String {
        val text = raw.trim()
        val start = START.find(text) ?: return text

        val afterStart = text.substring(start.range.last + 1)
        val end = END.find(afterStart)
        val body = if (end != null) afterStart.substring(0, end.range.first) else afterStart

        val cleaned = body
            .replace(Regex("\\s*\\n\\s*"), " ") // gabungkan baris yang terpotong
            .replace(Regex("\\s{2,}"), " ")
            .trim()
            .trimEnd('.', ',', ';')
        return cleaned.ifBlank { text }
    }
}