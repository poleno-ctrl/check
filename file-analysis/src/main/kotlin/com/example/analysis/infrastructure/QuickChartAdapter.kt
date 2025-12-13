package com.example.analysis.infrastructure

import com.example.analysis.domain.WordCloudGeneratorPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Component
class QuickChartWordCloudAdapter : WordCloudGeneratorPort {

    override fun generate(content: ByteArray): String {
        val text = content.toString(StandardCharsets.UTF_8)

        val stopWords = setOf(
            "и", "в", "на", "с", "по", "для", "не", "что", "это", "как", "но",
            "а", "или", "же", "к", "от", "до", "у", "о", "об", "за", "под",
            "the", "a", "an", "is", "of", "to", "in", "it", "and", "or", "on",
            "with", "for", "that", "this", "but", "by", "from", "at", "as", "be",
            "was", "were", "are", "have", "has", "had", "do", "does", "did", "so"
        )

        val wordCounts = text
            .lowercase()
            .replace("[^а-яa-z\\s]".toRegex(), " ")
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() && it.length > 2 && it !in stopWords && it.length < 15 }
            .groupingBy { it }
            .eachCount()

        val topTenWordsList = wordCounts
            .entries
            .sortedByDescending { it.value }
            .take(10)
            .map { it.key }

        val finalCleanText = topTenWordsList.joinToString(" ")

        val encodedText = URLEncoder.encode(finalCleanText, StandardCharsets.UTF_8.toString())

        return "https://quickchart.io/wordcloud?text=$encodedText"
    }
}