package com.example.data.curriculum

import com.example.data.model.LessonInfo
import com.example.data.model.MatchPair
import com.example.data.model.QuizQuestion
import com.example.data.model.RegionInfo
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineSoft
import kotlin.random.Random

/**
 * Ensures every core lesson (Bài 21–41) has EXACTLY 8 MultipleChoice + 2 TouchMatch = 10 questions,
 * and generates 10 Super Star comprehensive review stages (Màn 42–51) with double xu rewards.
 */
object CurriculumExtras {

    private fun matchQ(
        id: String,
        prompt: String,
        explanation: String,
        pairs: List<Pair<String, String>>,
    ): QuizQuestion.TouchMatch {
        val list = pairs.mapIndexed { idx, (l, r) ->
            MatchPair(id = "${id}_p$idx", leftText = l, rightText = r)
        }
        // Deterministically rotate right column so nothing starts trivially lined up
        val rights = list.map { it.rightText }
        val shuffled = if (rights.size >= 3) {
            listOf(rights[2], rights[0], rights.last(), if (rights.size > 3) rights[1] else rights[0])
                .distinct()
        } else {
            rights.reversed()
        }
        return QuizQuestion.TouchMatch(
            id = id,
            prompt = prompt,
            speakText = prompt,
            pairs = list,
            rightOrderShuffled = shuffled,
            explanation = explanation,
        )
    }

    val extraMatchByLesson: Map<Int, List<QuizQuestion.TouchMatch>> = mapOf(
        // Bài 22: So sánh số có hai chữ số (needs 2)
        22 to listOf(
            matchQ(
                "l22_m1",
                "Nối hai số với dấu so sánh đúng:",
                "25 < 52 · 48 > 39 · 60 = 60 · 71 < 79.",
                listOf("25 … 52" to "<", "48 … 39" to ">", "60 … 60" to "=", "71 … 79" to "bé hơn"),
            ),
            matchQ(
                "l22_m2",
                "Nối số với nhóm lớn hơn hoặc bé hơn 50:",
                "34 và 49 bé hơn 50; 62 và 85 lớn hơn 50.",
                listOf("Số 34" to "< 50 (nhỏ)", "Số 62" to "> 50 (lớn)", "Số 49" to "Sát dưới 50", "Số 85" to "Lớn nhất"),
            ),
        ),
        // Bài 23: Bảng các số từ 1 đến 100 (needs 2)
        23 to listOf(
            matchQ(
                "l23_m1",
                "Nối số với số liền sau của nó:",
                "Số liền sau lớn hơn số đó 1 đơn vị.",
                listOf("19 → ?" to "20", "39 → ?" to "40", "59 → ?" to "60", "89 → ?" to "90"),
            ),
            matchQ(
                "l23_m2",
                "Nối số với số liền trước của nó:",
                "Số liền trước bé hơn số đó 1 đơn vị.",
                listOf("? → 30" to "29", "? → 50" to "49", "? → 70" to "69", "? → 100" to "99"),
            ),
        ),
        // Bài 24: Luyện tập chung số đến 100 (needs 1)
        24 to listOf(
            matchQ(
                "l24_m1",
                "Nối cách đọc với số viết đúng:",
                "15 là mười lăm · 21 là hai mươi mốt · 34 là ba mươi tư · 55 là năm mươi lăm.",
                listOf("Mười lăm" to "15", "Hai mươi mốt" to "21", "Ba mươi tư" to "34", "Năm mươi lăm" to "55"),
            ),
        ),
        // Bài 25: Dài hơn, ngắn hơn (needs 2)
        25 to listOf(
            matchQ(
                "l25_m1",
                "Nối đồ vật với đặc điểm độ dài phù hợp:",
                "Thước kẻ dài hơn tẩy; bút chì dài hơn kẹp giấy; quyển vở rộng hơn con tem.",
                listOf("Cục tẩy" to "Ngắn hơn bút chì", "Cây cầu" to "Dài hơn xe máy", "Con kiến" to "Bé hơn con mèo", "Hươu cao cổ" to "Cao hơn thỏ"),
            ),
            matchQ(
                "l25_m2",
                "Nối từ trái nghĩa về độ dài và chiều cao:",
                "Dài ↔ Ngắn · Cao ↔ Thấp · Lớn ↔ Bé · Gần ↔ Xa.",
                listOf("Dài hơn" to "Ngắn hơn", "Cao hơn" to "Thấp hơn", "Lớn hơn" to "Bé hơn", "Gần hơn" to "Xa hơn"),
            ),
        ),
        // Bài 26: Đơn vị đo độ dài cm (needs 2)
        26 to listOf(
            matchQ(
                "l26_m1",
                "Nối phép tính độ dài (cm) với kết quả đúng:",
                "4 + 5 = 9 cm · 10 − 3 = 7 cm · 6 + 6 = 12 cm · 15 − 5 = 10 cm.",
                listOf("4 cm + 5 cm" to "9 cm", "10 cm − 3 cm" to "7 cm", "6 cm + 6 cm" to "12 cm", "15 cm − 5 cm" to "10 cm"),
            ),
            matchQ(
                "l26_m2",
                "Nối vật đặt trên thước với chiều dài thật:",
                "Lấy vạch cuối trừ vạch đầu sẽ ra độ dài thật.",
                listOf("Vạch 0 đến 6" to "6 cm", "Vạch 2 đến 7" to "5 cm", "Vạch 3 đến 10" to "7 cm", "Vạch 1 đến 9" to "8 cm"),
            ),
        ),
        // Bài 27: Ước lượng và đo độ dài (needs 2)
        27 to listOf(
            matchQ(
                "l27_m1",
                "Nối đồ vật với độ dài ước lượng hợp lý:",
                "Cục tẩy khoảng 4 cm · bút chì khoảng 16 cm · kẹp giấy khoảng 3 cm · bàn học khoảng 100 cm.",
                listOf("Kẹp giấy nhỏ" to "Khoảng 3 cm", "Bút chì mới" to "Khoảng 16 cm", "Cục tẩy" to "Khoảng 4 cm", "Chiếc bàn dài" to "Khoảng 100 cm"),
            ),
            matchQ(
                "l27_m2",
                "Nối đơn vị đo tự nhiên với bộ phận dùng để đo:",
                "Gang tay đo cạnh bàn, bước chân đo sân, sải tay đo bảng.",
                listOf("Gang tay" to "Đo cạnh sách", "Bước chân" to "Đo chiều dài lớp", "Sải tay" to "Đo bảng lớn", "Thước kẻ cm" to "Đo bút chì"),
            ),
        ),
        // Bài 28: Luyện tập chung độ dài (needs 2)
        28 to listOf(
            matchQ(
                "l28_m1",
                "Nối băng giấy với độ dài sau khi cắt hoặc nối:",
                "8 + 3 = 11 cm · 14 − 5 = 9 cm · 7 + 6 = 13 cm · 12 − 4 = 8 cm.",
                listOf("8 cm + 3 cm" to "11 cm", "14 cm − 5 cm" to "9 cm", "7 cm + 6 cm" to "13 cm", "12 cm − 4 cm" to "8 cm"),
            ),
            matchQ(
                "l28_m2",
                "Nối bài toán đo với kết quả đúng:",
                "Lấy vạch cuối trừ vạch đầu hoặc so sánh trực tiếp.",
                listOf("Từ 0 đến 10" to "10 cm", "Từ 2 đến 6" to "4 cm", "Từ 5 đến 12" to "7 cm", "Từ 3 đến 11" to "8 cm"),
            ),
        ),
        // Bài 29: Cộng 2 chữ số với 1 chữ số (needs 1)
        29 to listOf(
            matchQ(
                "l29_m1",
                "Nối phép cộng với kết quả đúng:",
                "23 + 5 = 28 · 41 + 6 = 47 · 52 + 7 = 59 · 34 + 3 = 37.",
                listOf("23 + 5" to "28", "41 + 6" to "47", "52 + 7" to "59", "34 + 3" to "37"),
            ),
        ),
        // Bài 30: Cộng 2 chữ số với 2 chữ số (needs 1)
        30 to listOf(
            matchQ(
                "l30_m1",
                "Nối phép cộng hai số có 2 chữ số với kết quả:",
                "21 + 14 = 35 · 32 + 25 = 57 · 40 + 30 = 70 · 53 + 16 = 69.",
                listOf("21 + 14" to "35", "32 + 25" to "57", "40 + 30" to "70", "53 + 16" to "69"),
            ),
        ),
        // Bài 32: Trừ 2 chữ số cho 2 chữ số (needs 2)
        32 to listOf(
            matchQ(
                "l32_m1",
                "Nối phép trừ với kết quả đúng:",
                "48 − 23 = 25 · 67 − 35 = 32 · 89 − 40 = 49 · 75 − 15 = 60.",
                listOf("48 − 23" to "25", "67 − 35" to "32", "89 − 40" to "49", "75 − 15" to "60"),
            ),
            matchQ(
                "l32_m2",
                "Nối hai phép tính có cùng kết quả:",
                "50 − 20 = 30 · 65 − 25 = 40 · 78 − 28 = 50 · 92 − 32 = 60.",
                listOf("50 − 20" to "30", "65 − 25" to "40", "78 − 28" to "50", "92 − 32" to "60"),
            ),
        ),
        // Bài 33: Luyện tập chung cộng trừ (needs 2)
        33 to listOf(
            matchQ(
                "l33_m1",
                "Nối phép tính 2 bước với kết quả đúng:",
                "30 + 20 − 10 = 40 · 50 − 10 + 5 = 45 · 60 − 30 + 20 = 50 · 40 + 10 + 5 = 55.",
                listOf("30 + 20 − 10" to "40", "50 − 10 + 5" to "45", "60 − 30 + 20" to "50", "40 + 10 + 5" to "55"),
            ),
            matchQ(
                "l33_m2",
                "Tìm số còn thiếu rồi nối cho đúng:",
                "20 + 15 = 35 · 40 − 10 = 30 · 25 + 14 = 39 · 48 − 8 = 40.",
                listOf("20 + ? = 35" to "15", "40 − ? = 30" to "10", "25 + ? = 39" to "14", "48 − ? = 40" to "8"),
            ),
        ),
        // Bài 34: Xem giờ đúng trên đồng hồ (needs 2)
        34 to listOf(
            matchQ(
                "l34_m1",
                "Nối đồng hồ chỉ giờ với hoạt động hợp lý:",
                "6 giờ sáng thức dậy · 11 giờ trưa ăn cơm · 5 giờ chiều đá bóng · 9 giờ tối đi ngủ.",
                listOf("6 giờ sáng" to "Thức dậy", "11 giờ trưa" to "Ăn trưa", "5 giờ chiều" to "Vui chơi", "9 giờ tối" to "Đi ngủ"),
            ),
            matchQ(
                "l34_m2",
                "Nối vị trí kim ngắn (khi kim dài chỉ 12) với giờ:",
                "Kim dài chỉ 12, kim ngắn chỉ số nào là đúng bấy nhiêu giờ.",
                listOf("Kim ngắn chỉ 2" to "2 giờ", "Kim ngắn chỉ 7" to "7 giờ", "Kim ngắn chỉ 10" to "10 giờ", "Kim ngắn chỉ 12" to "12 giờ"),
            ),
        ),
        // Bài 35: Các ngày trong tuần (needs 1)
        35 to listOf(
            matchQ(
                "l35_m1",
                "Nối hôm nay với ngày mai đúng thứ tự:",
                "Thứ Hai → Thứ Ba → Thứ Tư → Thứ Năm → Thứ Sáu → Thứ Bảy → Chủ Nhật.",
                listOf("Thứ Hai" to "Ngày mai: Thứ Ba", "Thứ Tư" to "Ngày mai: Thứ Năm", "Thứ Sáu" to "Ngày mai: Thứ Bảy", "Chủ Nhật" to "Ngày mai: Thứ Hai"),
            ),
        ),
        // Bài 37: Luyện tập chung giờ và lịch (needs 2)
        37 to listOf(
            matchQ(
                "l37_m1",
                "Nối thời gian bắt đầu và sau 1 giờ nữa:",
                "Sau 1 giờ, cộng thêm 1 vào số giờ hiện tại.",
                listOf("7 giờ + 1 giờ" to "8 giờ", "9 giờ + 1 giờ" to "10 giờ", "1 giờ + 1 giờ" to "2 giờ", "5 giờ + 1 giờ" to "6 giờ"),
            ),
            matchQ(
                "l37_m2",
                "Nối hôm nay với hôm qua đúng thứ tự:",
                "Hôm qua liền trước hôm nay 1 ngày trong tuần.",
                listOf("Hôm nay Thứ Ba" to "Hôm qua: Thứ Hai", "Hôm nay Thứ Năm" to "Hôm qua: Thứ Tư", "Hôm nay Thứ Bảy" to "Hôm qua: Thứ Sáu", "Hôm nay Thứ Hai" to "Hôm qua: Chủ Nhật"),
            ),
        ),
        // Bài 38: Ôn tập số và phép tính đến 10 (needs 2)
        38 to listOf(
            matchQ(
                "l38_m1",
                "Nối phép cộng trong phạm vi 10 với kết quả:",
                "3 + 5 = 8 · 4 + 3 = 7 · 2 + 4 = 6 · 5 + 5 = 10.",
                listOf("3 + 5" to "8", "4 + 3" to "7", "2 + 4" to "6", "5 + 5" to "10"),
            ),
            matchQ(
                "l38_m2",
                "Nối phép trừ trong phạm vi 10 với kết quả:",
                "9 − 4 = 5 · 10 − 3 = 7 · 8 − 2 = 6 · 7 − 3 = 4.",
                listOf("9 − 4" to "5", "10 − 3" to "7", "8 − 2" to "6", "7 − 3" to "4"),
            ),
        ),
        // Bài 39: Ôn tập số và phép tính đến 100 (needs 1)
        39 to listOf(
            matchQ(
                "l39_m1",
                "Nối số có 2 chữ số với cách tách chục – đơn vị:",
                "35 = 30 + 5 · 48 = 40 + 8 · 72 = 70 + 2 · 90 = 90 + 0.",
                listOf("35" to "3 chục, 5 đơn vị", "48" to "4 chục, 8 đơn vị", "72" to "7 chục, 2 đơn vị", "90" to "9 chục, 0 đơn vị"),
            ),
        ),
        // Bài 40: Ôn tập hình học và đo lường (needs 1)
        40 to listOf(
            matchQ(
                "l40_m1",
                "Nối hình phẳng với số cạnh của nó:",
                "Hình tam giác có 3 cạnh; hình vuông & chữ nhật có 4 cạnh; hình tròn không có cạnh thẳng.",
                listOf("Hình tam giác" to "3 cạnh thẳng", "Hình vuông" to "4 cạnh bằng nhau", "Hình chữ nhật" to "2 dài, 2 ngắn", "Hình tròn" to "Đường cong khép kín"),
            ),
        ),
        // Bài 41: Ôn tập chung cuối năm (needs 1)
        41 to listOf(
            matchQ(
                "l41_m1",
                "Nối câu hỏi tổng hợp cuối năm với đáp án đúng:",
                "25 + 14 = 39 · 68 − 25 = 43 · 1 tuần = 7 ngày · 10 chục = 100.",
                listOf("25 + 14" to "39", "68 − 25" to "43", "1 tuần lễ" to "7 ngày", "10 chục" to "100"),
            ),
        ),
    )

    /**
     * Guarantees every lesson (21..41) has 8 MultipleChoice + 2 TouchMatch = 10 questions.
     */
    fun enrichCoreLessons(base: List<LessonInfo>): List<LessonInfo> {
        return base.map { lesson ->
            val existingMatches = lesson.questions.filterIsInstance<QuizQuestion.TouchMatch>()
            val existingMcqs = lesson.questions.filterIsInstance<QuizQuestion.MultipleChoice>()
            val neededMatches = (2 - existingMatches.size).coerceAtLeast(0)
            val extras = extraMatchByLesson[lesson.number].orEmpty().take(neededMatches)
            val allMatches = (existingMatches + extras).take(2)
            val selectedMcqs = existingMcqs.take(8)

            // Interleave cleanly so matching questions appear around Q4 and Q9
            val merged = mutableListOf<QuizQuestion>()
            selectedMcqs.forEachIndexed { idx, q ->
                merged.add(q)
                if (idx == 2 && allMatches.isNotEmpty()) merged.add(allMatches[0])
                if (idx == 6 && allMatches.size > 1) merged.add(allMatches[1])
            }
            allMatches.forEach { m ->
                if (merged.none { it.id == m.id }) merged.add(m)
            }
            lesson.copy(questions = merged)
        }
    }

    val superStarRegion: RegionInfo = RegionInfo(
        id = 6,
        title = "Đấu Trường Siêu Sao",
        subtitle = "10 màn ôn tập tổng hợp · Thưởng x2 xu!",
        lessonRange = 42..51,
        accentColor = SunshineGold,
        softColor = SunshineSoft,
        emoji = "⭐",
    )

    private val reviewTitles = listOf(
        "Ôn tập tổng hợp #1 · Khởi động",
        "Ôn tập tổng hợp #2 · Vượt sóng",
        "Ôn tập tổng hợp #3 · Thước đo vàng",
        "Ôn tập tổng hợp #4 · Tính nhanh",
        "Ôn tập tổng hợp #5 · Phố thời gian",
        "Ôn tập tổng hợp #6 · Phép tính bí mật",
        "Ôn tập tổng hợp #7 · Nhà toán học nhí",
        "Ôn tập tổng hợp #8 · Tăng tốc",
        "Ôn tập tổng hợp #9 · Về đích gần rồi",
        "Ôn tập tổng hợp #10 · Chung kết Siêu Sao",
    )

    /**
     * Builds 10 deterministic review stages (42..51) at initialization, each mixing
     * 8 MultipleChoice + 2 TouchMatch from across Bài 21–41.
     * Each time the child starts a review stage, GameViewModel refreshes a fresh random draw.
     */
    fun buildInitialReviewStages(coreLessons: List<LessonInfo>): List<LessonInfo> {
        return (0 until 10).map { idx ->
            val stageNum = 42 + idx
            val questions = pickRandomReviewQuestions(coreLessons, Random(1000 + stageNum))
            LessonInfo(
                number = stageNum,
                regionId = 6,
                title = reviewTitles[idx],
                shortStory = "10 câu trộn từ tất cả 21 bài học (8 trắc nghiệm + 2 bài nối). Thưởng gấp đôi xu (x2)!",
                questions = questions,
            )
        }
    }

    fun pickRandomReviewQuestions(
        coreLessons: List<LessonInfo>,
        random: Random = Random.Default,
    ): List<QuizQuestion> {
        val allMcqs = coreLessons.flatMap { it.questions.filterIsInstance<QuizQuestion.MultipleChoice>() }
        val allMatches = coreLessons.flatMap { it.questions.filterIsInstance<QuizQuestion.TouchMatch>() }
        val pickedMcqs = allMcqs.shuffled(random).take(8)
        val pickedMatches = allMatches.shuffled(random).take(2)
        val result = mutableListOf<QuizQuestion>()
        pickedMcqs.forEachIndexed { idx, q ->
            result.add(q)
            if (idx == 2 && pickedMatches.isNotEmpty()) result.add(pickedMatches[0])
            if (idx == 6 && pickedMatches.size > 1) result.add(pickedMatches[1])
        }
        pickedMatches.forEach { m ->
            if (result.none { it.id == m.id }) result.add(m)
        }
        return result
    }
}
