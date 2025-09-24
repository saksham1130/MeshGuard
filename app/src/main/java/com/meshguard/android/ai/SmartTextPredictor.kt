package com.meshguard.android.ai

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class TextSuggestion(
    val text: String,
    val confidence: Float,
    val type: SuggestionType
)

enum class SuggestionType {
    WORD_COMPLETION, PHRASE_COMPLETION, EMOJI, QUICK_REPLY
}

class SmartTextPredictor {
    private val _suggestions = MutableStateFlow<List<TextSuggestion>>(emptyList())
    val suggestions: StateFlow<List<TextSuggestion>> = _suggestions
    
    // Common phrases and completions
    private val commonPhrases = mapOf(
        "hi" to listOf("Hi there!", "Hi, how are you?", "Hi! What's up?"),
        "hello" to listOf("Hello!", "Hello there!", "Hello, how are you?"),
        "how" to listOf("how are you?", "how's it going?", "how was your day?"),
        "what" to listOf("what's up?", "what are you doing?", "what's new?"),
        "good" to listOf("good morning!", "good afternoon!", "good evening!", "good night!"),
        "see" to listOf("see you later!", "see you soon!", "see you tomorrow!"),
        "talk" to listOf("talk to you later!", "talk soon!", "talk to you tomorrow!"),
        "thank" to listOf("thank you!", "thanks!", "thank you so much!"),
        "sorry" to listOf("sorry about that!", "sorry for the delay!", "sorry, I'm busy right now"),
        "yes" to listOf("yes, definitely!", "yes, sounds good!", "yes, I agree!"),
        "no" to listOf("no, thanks!", "no, not right now", "no, maybe later"),
        "ok" to listOf("okay!", "okay, sounds good!", "okay, let's do it!"),
        "sure" to listOf("sure thing!", "sure, no problem!", "sure, I'd love to!")
    )
    
    // Emoji suggestions based on context
    private val emojiSuggestions = mapOf(
        "happy" to listOf("😊", "😄", "🙂", "😁"),
        "sad" to listOf("😢", "😞", "😔", "😿"),
        "love" to listOf("❤️", "💕", "😍", "🥰"),
        "laugh" to listOf("😂", "🤣", "😆", "😄"),
        "angry" to listOf("😠", "😡", "🤬", "😤"),
        "surprised" to listOf("😮", "😲", "🤯", "😱"),
        "food" to listOf("🍕", "🍔", "🍟", "🥗"),
        "work" to listOf("💼", "💻", "📊", "⚡"),
        "time" to listOf("⏰", "🕐", "⏳", "📅"),
        "weather" to listOf("☀️", "🌧️", "⛅", "❄️")
    )
    
    // Quick replies for common scenarios
    private val quickReplies = listOf(
        "👍", "👎", "😊", "😢", "❤️", "🔥",
        "Yes", "No", "Maybe", "Sure", "Thanks", "Sorry",
        "On my way!", "Running late", "Almost there", "Can't make it"
    )
    
    fun predictText(input: String): List<TextSuggestion> {
        if (input.isBlank()) {
            return getQuickReplies()
        }
        
        val suggestions = mutableListOf<TextSuggestion>()
        val lowercaseInput = input.lowercase().trim()
        
        // Word/phrase completion
        suggestions.addAll(getPhraseCompletions(lowercaseInput))
        
        // Emoji suggestions
        suggestions.addAll(getEmojiSuggestions(lowercaseInput))
        
        // Quick replies if input is short
        if (input.length < 10) {
            suggestions.addAll(getQuickReplies().take(3))
        }
        
        _suggestions.value = suggestions.take(6) // Limit to 6 suggestions
        return suggestions
    }
    
    private fun getPhraseCompletions(input: String): List<TextSuggestion> {
        val suggestions = mutableListOf<TextSuggestion>()
        
        // Find matching phrases
        commonPhrases.forEach { (key, phrases) ->
            if (key.startsWith(input) || input.contains(key)) {
                phrases.forEach { phrase ->
                    val confidence = calculateConfidence(input, key, phrase)
                    suggestions.add(
                        TextSuggestion(
                            text = phrase,
                            confidence = confidence,
                            type = SuggestionType.PHRASE_COMPLETION
                        )
                    )
                }
            }
        }
        
        return suggestions.sortedByDescending { it.confidence }.take(3)
    }
    
    private fun getEmojiSuggestions(input: String): List<TextSuggestion> {
        val suggestions = mutableListOf<TextSuggestion>()
        
        emojiSuggestions.forEach { (keyword, emojis) ->
            if (input.contains(keyword)) {
                emojis.forEach { emoji ->
                    suggestions.add(
                        TextSuggestion(
                            text = emoji,
                            confidence = 0.8f,
                            type = SuggestionType.EMOJI
                        )
                    )
                }
            }
        }
        
        return suggestions.take(4)
    }
    
    private fun getQuickReplies(): List<TextSuggestion> {
        return quickReplies.map { reply ->
            TextSuggestion(
                text = reply,
                confidence = 0.7f,
                type = SuggestionType.QUICK_REPLY
            )
        }
    }
    
    private fun calculateConfidence(input: String, key: String, phrase: String): Float {
        val inputLength = input.length.toFloat()
        val keyLength = key.length.toFloat()
        val phraseLength = phrase.length.toFloat()
        
        // Higher confidence for better matches
        val matchRatio = if (key.startsWith(input)) {
            inputLength / keyLength
        } else {
            0.5f // Partial match
        }
        
        // Prefer shorter, more common phrases
        val lengthPenalty = 1f - (phraseLength / 50f).coerceAtMost(0.5f)
        
        return (matchRatio * 0.7f + lengthPenalty * 0.3f).coerceIn(0.1f, 1f)
    }
    
    fun learnFromMessage(message: String) {
        // Simple learning: could be enhanced with more sophisticated ML
        val words = message.lowercase().split(" ")
        
        // Track common word patterns (simplified implementation)
        if (words.size >= 2) {
            val firstWord = words[0]
            val completion = words.drop(1).joinToString(" ")
            
            // Add to common phrases if not already present
            if (firstWord.length > 2 && completion.length > 3) {
                // In a real implementation, this would update a persistent model
            }
        }
    }
}
