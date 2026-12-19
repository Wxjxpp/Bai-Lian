package com.example.quiz

import com.example.data.QuizJson

sealed interface EvaluationResult {
    data class ExactMatch(val matchedAnswer: String) : EvaluationResult
    data class AcceptedWithTypos(
        val matchedAnswer: String,
        val typoIndices: Set<Int>,
        val missingCount: Int,
        val editDistance: Int
    ) : EvaluationResult
    data class NeedsAiOrWrong(val acceptedAnswers: List<String>) : EvaluationResult
}

object AnswerEvaluator {

    const val MAX_ACCEPTED_ANSWERS = 3

    /**
     * Collects up to [MAX_ACCEPTED_ANSWERS] accepted answers (primary answer + synonyms).
     */
    fun acceptedAnswers(quiz: QuizJson): List<String> {
        val seen = linkedSetOf<String>()
        val result = mutableListOf<String>()
        val candidates = listOf(quiz.answer) + quiz.acceptAnswers
        for (raw in candidates) {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) continue
            val norm = normalizeAnswer(trimmed)
            if (norm.isNotEmpty() && seen.add(norm)) {
                result.add(trimmed)
                if (result.size >= MAX_ACCEPTED_ANSWERS) break
            }
        }
        return if (result.isEmpty() && quiz.answer.isNotBlank()) listOf(quiz.answer.trim()) else result
    }

    /**
     * Lowercases, removes all ASCII/Unicode punctuation (apostrophes, periods, Chinese marks, etc.),
     * and collapses whitespace to single spaces.
     */
    fun normalizeAnswer(raw: String): String {
        val sb = StringBuilder(raw.length)
        var lastWasSpace = true
        for (ch in raw.trim()) {
            when {
                ch.isLetterOrDigit() -> {
                    sb.append(ch.lowercaseChar())
                    lastWasSpace = false
                }
                ch.isWhitespace() -> {
                    if (!lastWasSpace) {
                        sb.append(' ')
                        lastWasSpace = true
                    }
                }
                else -> {
                    // Strip punctuation completely (per spec: ignore punctuation)
                }
            }
        }
        return sb.toString().trim()
    }

    /**
     * Evaluates a user's written answer locally before falling back to optional AI judging.
     * - Exact match (case- and punctuation-insensitive) against up to 3 accepted answers.
     * - Single-word typo tolerance (up to 2 edits: substitute/insert/delete/adjacent swap),
     *   returning exact character indices in [userInput] to highlight in blue.
     */
    fun evaluate(userInput: String, quiz: QuizJson): EvaluationResult {
        val accepted = acceptedAnswers(quiz)
        val normUser = normalizeAnswer(userInput)
        if (normUser.isEmpty()) {
            return EvaluationResult.NeedsAiOrWrong(accepted)
        }

        // 1. Exact match (ignoring case and punctuation)
        for (candidate in accepted) {
            if (normUser == normalizeAnswer(candidate)) {
                return EvaluationResult.ExactMatch(candidate)
            }
        }

        // 2. Single-word typo tolerance (<= 2 Damerau-Levenshtein edits)
        val userIsSingleWord = !normUser.contains(' ')
        if (userIsSingleWord && normUser.all { it.isLetter() || it.isDigit() }) {
            // Map normalized character positions back to original userInput indices
            val normToOriginalIndices = buildNormIndexMap(userInput)

            var bestMatch: EvaluationResult.AcceptedWithTypos? = null
            for (candidate in accepted) {
                val normTarget = normalizeAnswer(candidate)
                if (normTarget.contains(' ') || normTarget.isEmpty()) continue
                val maxAllowed = maxAllowedEdits(normTarget.length, normUser.length)
                if (maxAllowed <= 0) continue

                val alignment = alignDamerauLevenshtein(normUser, normTarget)
                if (alignment.distance in 1..maxAllowed && !isGrammaticalFormMismatch(normUser, normTarget)) {
                    val mappedIndices = alignment.userTypoPositions
                        .mapNotNull { pos -> normToOriginalIndices.getOrNull(pos) }
                        .toSet()
                    val candidateResult = EvaluationResult.AcceptedWithTypos(
                        matchedAnswer = candidate,
                        typoIndices = mappedIndices,
                        missingCount = alignment.missingCount,
                        editDistance = alignment.distance
                    )
                    if (bestMatch == null || candidateResult.editDistance < bestMatch.editDistance) {
                        bestMatch = candidateResult
                    }
                }
            }
            if (bestMatch != null) return bestMatch
        }

        return EvaluationResult.NeedsAiOrWrong(accepted)
    }

    /**
     * Stricter typo tolerance:
     * - Short words (<= 3 chars): exact match only (rejects his/has, cat/car, not/now).
     * - Medium words (4..5 chars): at most 1 edit (genuine typo like hlelo/helo),
     *   and grammatical suffix shifts (name/names) are blocked separately.
     * - Longer words (>= 6 chars): at most 2 edits.
     */
    private fun maxAllowedEdits(targetLen: Int, userLen: Int): Int {
        val diff = kotlin.math.abs(targetLen - userLen)
        return when {
            targetLen <= 3 -> 0
            targetLen in 4..5 -> if (diff <= 1) 1 else 0
            else -> if (diff <= 2) 2 else 0
        }
    }

    /**
     * Rejects changes that alter English grammatical form / inflection / number / tense,
     * such as "name" <-> "names", "box" <-> "boxes", "walk" <-> "walked", "play" <-> "playing".
     * Also blocks known minimal-pair pronoun/auxiliary swaps like "he" <-> "she", "your" <-> "yours".
     */
    private fun isGrammaticalFormMismatch(user: String, target: String): Boolean {
        val (shorter, longer) = if (user.length <= target.length) user to target else target to user

        // Exact plural / 3rd-person singular / possessive suffix addition or omission
        if (longer == shorter + "s" || longer == shorter + "es") return true
        // Past tense / participle / continuous / comparative suffix shifts
        if (longer == shorter + "d" || longer == shorter + "ed" || longer == shorter + "ing") return true
        if (longer == shorter + "er" || longer == shorter + "est" || longer == shorter + "ly") return true
        // Stem + y -> ies / ied
        if (shorter.endsWith("y") && (longer == shorter.dropLast(1) + "ies" || longer == shorter.dropLast(1) + "ied")) return true
        // Final-letter grammatical swap: -s/-d/-n/-t/-r endings on distinct words (e.g. his/him, walk/wall)
        if (user.length == target.length) {
            val diffs = user.indices.filter { user[it] != target[it] }
            if (diffs.size == 1) {
                val i = diffs[0]
                // Single trailing suffix letter difference like "that"/"than", "your"/"youn", "name"/"namd"?
                // Block known grammatical word pairs explicitly while still allowing genuine typos
                if ((user in DISTINCT_WORDS && target in DISTINCT_WORDS) || i == user.lastIndex && user[i] in "sd" || i == target.lastIndex && target[i] in "sd") {
                    if (user in DISTINCT_WORDS && target in DISTINCT_WORDS) return true
                }
            }
        }
        // Any time user wrote a completely different common dictionary word (e.g. "here" vs "were", "work" vs "word")
        if (user in DISTINCT_WORDS && target in DISTINCT_WORDS) return true
        return false
    }

    private val DISTINCT_WORDS = setOf(
        "am", "is", "are", "was", "were", "be", "been",
        "he", "she", "it", "we", "they", "you", "me", "him", "her", "us", "them",
        "my", "your", "yours", "his", "hers", "our", "ours", "their", "theirs", "its",
        "this", "that", "these", "those", "here", "there", "where", "when", "what", "who", "how", "why",
        "have", "has", "had", "do", "does", "did", "can", "could", "will", "would", "shall", "should",
        "name", "names", "same", "some", "come", "home", "time", "times",
        "like", "likes", "liked", "live", "lives", "lived", "love", "loves", "loved",
        "good", "food", "foot", "feet", "book", "books", "look", "looks", "looked",
        "work", "works", "worked", "word", "words", "walk", "walks", "walked",
        "play", "plays", "played", "make", "makes", "made", "take", "takes", "took",
        "day", "days", "say", "says", "said", "year", "years", "dear", "hear", "near",
        "want", "wants", "went", "need", "needs", "read", "reads", "write", "writes",
        "know", "knows", "knew", "now", "not", "new", "knew", "then", "than", "form", "from",
        "fine", "five", "nine", "nice", "rice", "meet", "meat", "week", "weak",
        "friend", "friends", "school", "schools", "teacher", "teachers", "student", "students"
    )

    private fun buildNormIndexMap(raw: String): List<Int> {
        val map = mutableListOf<Int>()
        for (i in raw.indices) {
            if (raw[i].isLetterOrDigit()) {
                map.add(i)
            }
        }
        return map
    }

    private data class Alignment(
        val distance: Int,
        val userTypoPositions: Set<Int>,
        val missingCount: Int
    )

    /**
     * Optimal String Alignment (Damerau-Levenshtein) DP with traceback.
     * Tracks:
     * - Substitution: marks user[i-1]
     * - Extra char in user (insertion): marks user[i-1]
     * - Missing char from target (deletion): increments missingCount
     * - Adjacent transposition: marks both user[i-2] and user[i-1]
     */
    private fun alignDamerauLevenshtein(user: String, target: String): Alignment {
        val m = user.length
        val n = target.length
        val dp = Array(m + 1) { IntArray(n + 1) }
        val op = Array(m + 1) { IntArray(n + 1) }
        // op codes: 0=match, 1=sub, 2=delete(extra in user), 3=insert(missing from target), 4=transpose

        for (i in 0..m) {
            dp[i][0] = i
            op[i][0] = 2
        }
        for (j in 0..n) {
            dp[0][j] = j
            op[0][j] = 3
        }
        op[0][0] = 0

        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (user[i - 1] == target[j - 1]) 0 else 1
                var best = dp[i - 1][j - 1] + cost
                var bestOp = if (cost == 0) 0 else 1

                val delCost = dp[i - 1][j] + 1 // extra letter in user input
                if (delCost < best) {
                    best = delCost
                    bestOp = 2
                }
                val insCost = dp[i][j - 1] + 1 // missing letter from target
                if (insCost < best) {
                    best = insCost
                    bestOp = 3
                }
                if (i > 1 && j > 1 &&
                    user[i - 1] == target[j - 2] &&
                    user[i - 2] == target[j - 1]
                ) {
                    val transCost = dp[i - 2][j - 2] + 1
                    if (transCost < best) {
                        best = transCost
                        bestOp = 4
                    }
                }
                dp[i][j] = best
                op[i][j] = bestOp
            }
        }

        val typoPositions = mutableSetOf<Int>()
        var missing = 0
        var i = m
        var j = n
        while (i > 0 || j > 0) {
            when (op[i][j]) {
                0 -> {
                    i--
                    j--
                }
                1 -> {
                    typoPositions.add(i - 1)
                    i--
                    j--
                }
                2 -> {
                    typoPositions.add(i - 1)
                    i--
                }
                3 -> {
                    missing++
                    j--
                }
                4 -> {
                    typoPositions.add(i - 1)
                    typoPositions.add(i - 2)
                    i -= 2
                    j -= 2
                }
                else -> break
            }
        }

        return Alignment(
            distance = dp[m][n],
            userTypoPositions = typoPositions,
            missingCount = missing
        )
    }
}
