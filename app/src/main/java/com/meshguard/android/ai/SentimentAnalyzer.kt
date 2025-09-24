package com.meshguard.android.ai

enum class Sentiment {
    VERY_POSITIVE, POSITIVE, NEUTRAL, NEGATIVE, VERY_NEGATIVE
}

data class SentimentResult(
    val sentiment: Sentiment,
    val confidence: Float,
    val emotionalIntensity: Float,
    val keywords: List<String> = emptyList()
)

class SentimentAnalyzer {
    
    // Positive words and their weights
    private val positiveWords = mapOf(
        "love" to 0.9f, "amazing" to 0.8f, "awesome" to 0.8f, "great" to 0.7f,
        "good" to 0.6f, "nice" to 0.5f, "happy" to 0.8f, "excited" to 0.8f,
        "wonderful" to 0.8f, "fantastic" to 0.8f, "excellent" to 0.8f,
        "perfect" to 0.7f, "beautiful" to 0.7f, "brilliant" to 0.7f,
        "thanks" to 0.6f, "thank" to 0.6f, "appreciate" to 0.7f,
        "yes" to 0.4f, "sure" to 0.4f, "definitely" to 0.6f,
        "😊" to 0.7f, "😄" to 0.8f, "😍" to 0.9f, "🥰" to 0.9f,
        "❤️" to 0.9f, "💕" to 0.8f, "👍" to 0.6f, "🎉" to 0.8f
    )
    
    // Negative words and their weights
    private val negativeWords = mapOf(
        "hate" to -0.9f, "terrible" to -0.8f, "awful" to -0.8f, "bad" to -0.6f,
        "horrible" to -0.8f, "disgusting" to -0.8f, "angry" to -0.7f,
        "sad" to -0.7f, "disappointed" to -0.7f, "frustrated" to -0.7f,
        "annoying" to -0.6f, "stupid" to -0.7f, "ridiculous" to -0.6f,
        "wrong" to -0.5f, "problem" to -0.4f, "issue" to -0.4f,
        "no" to -0.3f, "never" to -0.4f, "can't" to -0.3f,
        "sorry" to -0.5f, "apologize" to -0.4f,
        "😢" to -0.7f, "😞" to -0.6f, "😠" to -0.8f, "😡" to -0.9f,
        "💔" to -0.8f, "👎" to -0.6f, "😤" to -0.7f
    )
    
    // Intensity modifiers
    private val intensifiers = mapOf(
        "very" to 1.5f, "really" to 1.4f, "extremely" to 1.8f,
        "absolutely" to 1.6f, "totally" to 1.5f, "completely" to 1.6f,
        "so" to 1.3f, "quite" to 1.2f, "pretty" to 1.1f,
        "!!!" to 1.4f, "!!" to 1.2f, "!" to 1.1f
    )
    
    // Negation words that flip sentiment
    private val negationWords = setOf(
        "not", "no", "never", "nothing", "nobody", "nowhere",
        "neither", "nor", "none", "hardly", "scarcely", "barely"
    )
    
    fun analyzeSentiment(text: String): SentimentResult {
        if (text.isBlank()) {
            return SentimentResult(Sentiment.NEUTRAL, 0.5f, 0f)
        }
        
        val words = preprocessText(text)
        var sentimentScore = 0f
        var totalWeight = 0f
        val foundKeywords = mutableListOf<String>()
        
        var i = 0
        while (i < words.size) {
            val word = words[i]
            var isNegated = false
            
            // Check for negation in previous 2 words
            if (i > 0 && negationWords.contains(words[i - 1])) {
                isNegated = true
            } else if (i > 1 && negationWords.contains(words[i - 2])) {
                isNegated = true
            }
            
            // Get sentiment score for current word
            val wordScore = getWordSentiment(word)
            if (wordScore != 0f) {
                foundKeywords.add(word)
                
                // Apply negation
                val adjustedScore = if (isNegated) -wordScore else wordScore
                
                // Check for intensifiers
                val intensifier = getIntensifier(words, i)
                val finalScore = adjustedScore * intensifier
                
                sentimentScore += finalScore
                totalWeight += kotlin.math.abs(finalScore)
            }
            
            i++
        }
        
        // Normalize score
        val normalizedScore = if (totalWeight > 0) {
            sentimentScore / totalWeight
        } else {
            0f
        }
        
        val sentiment = classifySentiment(normalizedScore)
        val confidence = calculateConfidence(totalWeight, words.size)
        val intensity = kotlin.math.abs(normalizedScore)
        
        return SentimentResult(sentiment, confidence, intensity, foundKeywords)
    }
    
    private fun preprocessText(text: String): List<String> {
        return text.lowercase()
            .replace(Regex("[^a-zA-Z0-9\\s!?😊😄😍🥰❤️💕👍🎉😢😞😠😡💔👎😤]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
    }
    
    private fun getWordSentiment(word: String): Float {
        return positiveWords[word] ?: negativeWords[word] ?: 0f
    }
    
    private fun getIntensifier(words: List<String>, currentIndex: Int): Float {
        // Check previous word for intensifier
        if (currentIndex > 0) {
            val prevWord = words[currentIndex - 1]
            intensifiers[prevWord]?.let { return it }
        }
        
        // Check for exclamation marks
        val word = words[currentIndex]
        if (word.contains("!")) {
            val exclamationCount = word.count { it == '!' }
            return 1f + (exclamationCount * 0.2f)
        }
        
        return 1f
    }
    
    private fun classifySentiment(score: Float): Sentiment {
        return when {
            score >= 0.6f -> Sentiment.VERY_POSITIVE
            score >= 0.2f -> Sentiment.POSITIVE
            score <= -0.6f -> Sentiment.VERY_NEGATIVE
            score <= -0.2f -> Sentiment.NEGATIVE
            else -> Sentiment.NEUTRAL
        }
    }
    
    private fun calculateConfidence(totalWeight: Float, wordCount: Int): Float {
        // Higher confidence with more sentiment words and longer messages
        val sentimentDensity = if (wordCount > 0) totalWeight / wordCount else 0f
        val lengthFactor = (wordCount / 10f).coerceAtMost(1f)
        
        return (sentimentDensity * 0.7f + lengthFactor * 0.3f).coerceIn(0.1f, 1f)
    }
    
    fun getSentimentColor(sentiment: Sentiment): androidx.compose.ui.graphics.Color {
        return when (sentiment) {
            Sentiment.VERY_POSITIVE -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
            Sentiment.POSITIVE -> androidx.compose.ui.graphics.Color(0xFF8BC34A)
            Sentiment.NEUTRAL -> androidx.compose.ui.graphics.Color(0xFF9E9E9E)
            Sentiment.NEGATIVE -> androidx.compose.ui.graphics.Color(0xFFFF9800)
            Sentiment.VERY_NEGATIVE -> androidx.compose.ui.graphics.Color(0xFFF44336)
        }
    }
    
    fun getSentimentEmoji(sentiment: Sentiment): String {
        return when (sentiment) {
            Sentiment.VERY_POSITIVE -> "😄"
            Sentiment.POSITIVE -> "🙂"
            Sentiment.NEUTRAL -> "😐"
            Sentiment.NEGATIVE -> "😕"
            Sentiment.VERY_NEGATIVE -> "😢"
        }
    }
}
