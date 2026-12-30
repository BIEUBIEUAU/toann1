package com.example.data.model

import androidx.compose.ui.graphics.Color

data class RegionInfo(
    val id: Int,
    val title: String,
    val subtitle: String,
    val lessonRange: IntRange,
    val accentColor: Color,
    val softColor: Color,
    val emoji: String,
)

data class LessonInfo(
    val number: Int,
    val regionId: Int,
    val title: String,
    val shortStory: String,
    val questions: List<QuizQuestion>,
)

sealed interface QuestionVisual {
    data object None : QuestionVisual

    data class TomatoGroups(
        val bagsOfTen: Int,
        val singles: Int,
        val label: String? = null,
    ) : QuestionVisual

    data class StickBundles(
        val tens: Int,
        val ones: Int,
        val crossedOnes: Int = 0,
        val crossedTens: Int = 0,
    ) : QuestionVisual

    data class NumberCards(
        val cards: List<String>,
        val highlightIndex: Int? = null,
        val isComparison: Boolean = false,
    ) : QuestionVisual

    data class NumberSequence(
        val items: List<String>,
    ) : QuestionVisual

    data class NumberTree(
        val top: String,
        val left: String,
        val right: String,
    ) : QuestionVisual

    data class NumberBoardPatch(
        val rows: List<List<String>>,
    ) : QuestionVisual

    data class LengthCompare(
        val bars: List<Pair<String, Float>>,
        val vertical: Boolean = false,
        val unitLabel: String? = null,
    ) : QuestionVisual

    data class RulerMeasure(
        val objectName: String,
        val startCm: Int,
        val lengthCm: Int,
        val maxCm: Int = 14,
        val showStartZero: Boolean = true,
    ) : QuestionVisual

    data class VerticalCalc(
        val top: String,
        val operator: String,
        val bottom: String,
        val result: String = "?",
    ) : QuestionVisual

    data class AnalogClock(
        val hour: Int,
        val label: String? = null,
        val showMinuteHint: Boolean = false,
    ) : QuestionVisual

    data class CalendarCard(
        val month: Int,
        val day: Int,
        val weekday: String,
        val secondDay: Int? = null,
        val secondWeekday: String? = null,
    ) : QuestionVisual

    data class BalanceScale(
        val leftLabel: String,
        val rightItems: List<String>,
    ) : QuestionVisual

    data class RobotShapes(
        val squares: Int,
        val rectangles: Int,
        val circles: Int,
        val triangles: Int,
    ) : QuestionVisual

    data class PatternSequence(
        val shapes: List<String>,
    ) : QuestionVisual

    data class SquareGridCount(
        val rows: Int,
        val cols: Int,
        val title: String? = null,
    ) : QuestionVisual

    data class MatchstickEquation(
        val equation: String,
        val hint: String,
    ) : QuestionVisual

    data class FruitCount(
        val emoji: String,
        val count: Int,
        val crossed: Int = 0,
        val extraEmoji: String? = null,
        val extraCount: Int = 0,
    ) : QuestionVisual
}

data class MatchPair(
    val id: String,
    val leftText: String,
    val rightText: String,
    val leftSub: String? = null,
    val rightSub: String? = null,
)

sealed class QuizQuestion {
    abstract val id: String
    abstract val prompt: String
    abstract val speakText: String
    abstract val explanation: String
    abstract val visual: QuestionVisual

    data class MultipleChoice(
        override val id: String,
        override val prompt: String,
        override val speakText: String = prompt,
        val options: List<String>,
        val correctIndex: Int,
        override val explanation: String,
        override val visual: QuestionVisual = QuestionVisual.None,
    ) : QuizQuestion()

    data class TouchMatch(
        override val id: String,
        override val prompt: String,
        override val speakText: String = prompt,
        val pairs: List<MatchPair>,
        val rightOrderShuffled: List<String>,
        override val explanation: String,
        override val visual: QuestionVisual = QuestionVisual.None,
    ) : QuizQuestion()
}

data class ShopItem(
    val id: String,
    val name: String,
    val emoji: String,
    val category: String,
    val priceXu: Int,
    val accentColor: Color,
)

data class GlossaryTerm(
    val term: String,
    val pageRef: Int,
    val emoji: String,
    val explanation: String,
    val example: String,
)

enum class AppTab {
    MAP,
    SUPERMARKET,
    DICTIONARY,
}

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data class LessonIntro(val lessonNumber: Int) : ActiveOverlay
    data class Quiz(val lessonNumber: Int) : ActiveOverlay
    data class Result(
        val lessonNumber: Int,
        val score: Int,
        val total: Int,
        val earnedNewDiamond: Boolean,
        val earnedXu: Int,
    ) : ActiveOverlay
}
