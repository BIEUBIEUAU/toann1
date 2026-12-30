package com.example.data.curriculum

import com.example.data.model.GlossaryTerm
import com.example.data.model.LessonInfo
import com.example.data.model.MatchPair
import com.example.data.model.QuestionVisual
import com.example.data.model.QuizQuestion
import com.example.data.model.RegionInfo
import com.example.data.model.ShopItem
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.RegionArena
import com.example.ui.theme.RegionArenaSoft
import com.example.ui.theme.RegionClock
import com.example.ui.theme.RegionClockSoft
import com.example.ui.theme.RegionForest
import com.example.ui.theme.RegionForestSoft
import com.example.ui.theme.RegionPenguin
import com.example.ui.theme.RegionPenguinSoft
import com.example.ui.theme.RegionRuler
import com.example.ui.theme.RegionRulerSoft
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunshineGold

object CurriculumPart3 {
    val lessons: List<LessonInfo> = listOf(
        // ==================== BÀI 36: THỰC HÀNH XEM LỊCH VÀ GIỜ ====================
        LessonInfo(
            number = 36,
            regionId = 4,
            title = "Thực hành xem lịch và giờ",
            shortStory = "Xé tờ lịch tháng 5, giúp sóc–chó–mèo tìm quà và xem cuộc đua Rùa và Thỏ!",
            questions = listOf(
                QuizQuestion.MultipleChoice(
                    id = "l36_q1",
                    prompt = "Nếu Thứ Hai là ngày 7 tháng 5, thì Thứ Ba là ngày mấy?",
                    options = listOf("Ngày 6", "Ngày 7", "Ngày 8", "Ngày 9"),
                    correctIndex = 2,
                    explanation = "Ngày sau ngày 7 là ngày 8 tháng 5.",
                    visual = QuestionVisual.CalendarCard(month = 5, day = 7, weekday = "Thứ Hai", secondDay = 8, secondWeekday = "?"),
                ),
                QuizQuestion.TouchMatch(
                    id = "l36_q2",
                    prompt = "Biết Thứ Ba là ngày 22. Kéo bút giúp mỗi bạn Sóc về đúng gốc cây!",
                    pairs = listOf(
                        MatchPair("s22", "Ngày 22", "Thứ Ba"),
                        MatchPair("s23", "Ngày 23", "Thứ Tư"),
                        MatchPair("s24", "Ngày 24", "Thứ Năm"),
                        MatchPair("s25", "Ngày 25", "Thứ Sáu"),
                    ),
                    rightOrderShuffled = listOf("Thứ Năm", "Thứ Ba", "Thứ Sáu", "Thứ Tư"),
                    explanation = "T3: 22 → T4: 23 → T5: 24 → T6: 25.",
                ),
                QuizQuestion.TouchMatch(
                    id = "l36_q3",
                    prompt = "Hôm nay là ngày 20. Kéo bút tìm đúng khúc xương cho mỗi chú chó!",
                    pairs = listOf(
                        MatchPair("dog19", "Ngày 19", "Hôm qua"),
                        MatchPair("dog20", "Ngày 20", "Hôm nay"),
                        MatchPair("dog21", "Ngày 21", "Ngày mai"),
                    ),
                    rightOrderShuffled = listOf("Ngày mai", "Hôm qua", "Hôm nay"),
                    explanation = "Hôm nay là 20 → Hôm qua là 19, Ngày mai là 21.",
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q4",
                    prompt = "Mai xé lịch từ tờ ngày 16 đến tờ ngày 19 (hiện ra ngày 19). Mai đã xé bao nhiêu tờ?",
                    options = listOf("2 tờ", "3 tờ", "4 tờ", "5 tờ"),
                    correctIndex = 1,
                    explanation = "Mai đã xé tờ 16, 17, 18 → tổng cộng 3 tờ lịch.",
                    visual = QuestionVisual.CalendarCard(month = 5, day = 16, weekday = "Thứ Tư", secondDay = 19, secondWeekday = "Thứ Bảy"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q5",
                    prompt = "Nếu ngày 16 là Thứ Tư, thì ngày 19 là thứ mấy?",
                    options = listOf("Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật"),
                    correctIndex = 2,
                    explanation = "16 (T4) → 17 (T5) → 18 (T6) → 19 (Thứ Bảy).",
                    visual = QuestionVisual.CalendarCard(month = 5, day = 16, weekday = "Thứ Tư"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q6",
                    prompt = "Truyện Rùa và Thỏ: Hai bạn xuất phát lúc mấy giờ?",
                    options = listOf("6 giờ", "7 giờ", "8 giờ", "9 giờ"),
                    correctIndex = 0,
                    explanation = "Đồng hồ lúc xuất phát chỉ 6 giờ đúng.",
                    visual = QuestionVisual.AnalogClock(hour = 6, label = "Xuất phát"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q7",
                    prompt = "Thỏ mải ngủ quên dưới gốc cây lúc mấy giờ?",
                    options = listOf("7 giờ", "8 giờ", "9 giờ", "10 giờ"),
                    correctIndex = 2,
                    explanation = "Kim ngắn chỉ 9, kim dài chỉ 12 là 9 giờ.",
                    visual = QuestionVisual.AnalogClock(hour = 9, label = "Thỏ ngủ quên"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q8",
                    prompt = "Rùa kiên trì về đích lúc mấy giờ?",
                    options = listOf("9 giờ", "10 giờ", "11 giờ", "12 giờ"),
                    correctIndex = 2,
                    explanation = "Kim ngắn chỉ 11, kim dài chỉ 12 là 11 giờ.",
                    visual = QuestionVisual.AnalogClock(hour = 11, label = "Rùa về đích"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q9",
                    prompt = "Chuyến bay Hà Nội – Đà Nẵng khởi hành lúc 7 giờ sáng. Đồng hồ nào đúng?",
                    options = listOf("Kim ngắn chỉ 5", "Kim ngắn chỉ 7", "Kim ngắn chỉ 8", "Kim ngắn chỉ 9"),
                    correctIndex = 1,
                    explanation = "7 giờ đúng thì kim ngắn chỉ số 7, kim dài chỉ số 12.",
                    visual = QuestionVisual.AnalogClock(hour = 7, label = "Hà Nội – Đà Nẵng"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l36_q10",
                    prompt = "Gia đình Mai xuất phát lúc 7 giờ, về đến quê lúc 10 giờ. Đi hết mấy giờ?",
                    options = listOf("2 giờ", "3 giờ", "4 giờ", "5 giờ"),
                    correctIndex = 1,
                    explanation = "Từ 7 giờ đến 10 giờ là: 10 − 7 = 3 giờ.",
                    visual = QuestionVisual.NumberSequence(listOf("7 giờ", "→", "10 giờ", "(? giờ)")),
                ),
            ),
        ),

        // ==================== BÀI 37: LUYỆN TẬP CHUNG (CHỦ ĐỀ 9) ====================
        LessonInfo(
            number = 37,
            regionId = 4,
            title = "Luyện tập chung",
            shortStory = "Xem lịch chơi thể thao của Rô-bốt, cà rốt của thỏ và Đưa ong về tổ!",
            questions = listOf(
                QuizQuestion.MultipleChoice(
                    id = "l37_q1",
                    prompt = "Đồng hồ bên dưới chỉ mấy giờ?",
                    options = listOf("1 giờ", "2 giờ", "3 giờ", "12 giờ"),
                    correctIndex = 2,
                    explanation = "Kim ngắn chỉ 3, kim dài chỉ 12 là 3 giờ.",
                    visual = QuestionVisual.AnalogClock(hour = 3),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q2",
                    prompt = "Đồng hồ bên dưới chỉ mấy giờ?",
                    options = listOf("5 giờ", "6 giờ", "7 giờ", "12 giờ"),
                    correctIndex = 1,
                    explanation = "Hai kim thẳng hàng dọc (6 và 12) là 6 giờ.",
                    visual = QuestionVisual.AnalogClock(hour = 6),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q3",
                    prompt = "Đồng hồ bên dưới chỉ mấy giờ?",
                    options = listOf("8 giờ", "9 giờ", "10 giờ", "11 giờ"),
                    correctIndex = 1,
                    explanation = "Kim ngắn chỉ 9, kim dài chỉ 12 là 9 giờ.",
                    visual = QuestionVisual.AnalogClock(hour = 9),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q4",
                    prompt = "Chủ nhật, Việt thức dậy lúc 7 giờ, đá bóng lúc 9 giờ. Việt chơi game lúc 10 giờ tối (khuya) có NÊN không?",
                    options = listOf("Không nên (cần đi ngủ sớm)", "Rất nên", "Chơi tới sáng", "Không sao cả"),
                    correctIndex = 0,
                    explanation = "10 giờ tối là muộn rồi, bé nên đi ngủ sớm để giữ sức khỏe.",
                    visual = QuestionVisual.AnalogClock(hour = 10, label = "10 giờ tối"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q5",
                    prompt = "Rô-bốt chơi bóng bàn vào Thứ Năm và Thứ Bảy. Mỗi tuần Rô-bốt chơi bóng bàn mấy ngày?",
                    options = listOf("1 ngày", "2 ngày", "3 ngày", "4 ngày"),
                    correctIndex = 1,
                    explanation = "Thứ Năm và Thứ Bảy là 2 ngày.",
                    visual = QuestionVisual.NumberCards(cards = listOf("Thứ Năm", "Thứ Bảy")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q6",
                    prompt = "Thứ Hai Rô-bốt chơi bóng chuyền & quần vợt. Ngày nào Rô-bốt chơi giống Thứ Hai?",
                    options = listOf("Thứ Ba", "Thứ Tư", "Thứ Sáu", "Chủ nhật"),
                    correctIndex = 2,
                    explanation = "Theo lịch trang 85, sáng Thứ Sáu chơi bóng chuyền, chiều chơi quần vợt giống Thứ Hai.",
                    visual = QuestionVisual.NumberCards(cards = listOf("T2: Bóng chuyền + Quần vợt")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q7",
                    prompt = "Đàn thỏ ăn cà rốt: T2 (21), T3 (25), T4 (20), T5 (28), T6 (31), T7 (25), CN (30). Hai ngày nào ăn BẰNG NHAU?",
                    options = listOf("Thứ Hai và Thứ Tư", "Thứ Ba và Thứ Bảy", "Thứ Năm và Chủ nhật", "Thứ Sáu và Chủ nhật"),
                    correctIndex = 1,
                    explanation = "Cả Thứ Ba và Thứ Bảy đàn thỏ đều ăn 25 củ cà rốt.",
                    visual = QuestionVisual.NumberCards(cards = listOf("T3: 25", "T7: 25")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q8",
                    prompt = "Từ bảng trên, có mấy ngày đàn thỏ ăn NHIỀU HƠN 27 củ cà rốt?",
                    options = listOf("1 ngày", "2 ngày", "3 ngày", "4 ngày"),
                    correctIndex = 2,
                    explanation = "Gồm Thứ Năm (28), Thứ Sáu (31), Chủ nhật (30) → 3 ngày.",
                    visual = QuestionVisual.NumberCards(cards = listOf("28", "31", "30")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q9",
                    prompt = "Nam nói: \"Hôm qua là Thứ Tư\". Hỏi bạn ấy: \"Vậy NGÀY MAI là thứ mấy?\"",
                    options = listOf("Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật"),
                    correctIndex = 1,
                    explanation = "Hôm qua T4 → Hôm nay T5 → Ngày mai là Thứ Sáu.",
                    visual = QuestionVisual.NumberSequence(listOf("Hôm qua: T4", "Hôm nay: T5", "Ngày mai: ?")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l37_q10",
                    prompt = "Trò chơi Đưa ong về tổ: Đọc đồng hồ dưới đây giúp chú ong bay tiếp nhé!",
                    options = listOf("2 giờ", "4 giờ", "8 giờ", "10 giờ"),
                    correctIndex = 1,
                    explanation = "Kim ngắn chỉ số 4, kim dài chỉ số 12 là 4 giờ đúng.",
                    visual = QuestionVisual.AnalogClock(hour = 4, label = "Đưa ong về tổ"),
                ),
            ),
        ),

        // ==================== BÀI 38: ÔN TẬP TRONG PHẠM VI 10 ====================
        LessonInfo(
            number = 38,
            regionId = 5,
            title = "Ôn tập số và phép tính đến 10",
            shortStory = "Bước vào Đấu Trường Về Đích! Giải câu đố ô tô, bướm đậu hoa và xếp que tính!",
            questions = listOf(
                QuizQuestion.MultipleChoice(
                    id = "l38_q1",
                    prompt = "Điền số giảm dần: 10, ?, 8, 7, ?, 5, ?",
                    options = listOf("9, 6, 4", "9, 5, 4", "8, 6, 4", "9, 6, 3"),
                    correctIndex = 0,
                    explanation = "Đếm ngược từ 10: 10, 9, 8, 7, 6, 5, 4.",
                    visual = QuestionVisual.NumberSequence(listOf("10", "?", "8", "7", "?", "5", "?")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q2",
                    prompt = "Bình hoa có các số 4, 8, 6, 7, 3. Những bông hoa nào lớn hơn 5?",
                    options = listOf("4, 6, 7", "6, 7, 8", "3, 4, 6", "7, 8, 3"),
                    correctIndex = 1,
                    explanation = "Các số lớn hơn 5 là 6, 7, 8.",
                    visual = QuestionVisual.NumberCards(cards = listOf("4", "8", "6", "7", "3")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q3",
                    prompt = "Hàng trên có 8 ô tô xanh, hàng dưới có 6 ô tô đỏ. Chuyển 1 ô tô từ trên xuống dưới thì:",
                    options = listOf("Hàng trên nhiều hơn", "Hàng dưới nhiều hơn", "Hai hàng bằng nhau (đều 7)", "Không đổi"),
                    correctIndex = 2,
                    explanation = "8 − 1 = 7 và 6 + 1 = 7 nên hai hàng bằng nhau!",
                    visual = QuestionVisual.FruitCount(emoji = "🚗", count = 8, extraEmoji = "🚙", extraCount = 6),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q4",
                    prompt = "Điểm kiểm tra của Mai, Việt, Nam là 9, 10, 10. Mai cao hơn Nam. Hỏi Việt được mấy điểm?",
                    options = listOf("8 điểm", "9 điểm", "10 điểm", "Không rõ"),
                    correctIndex = 2,
                    explanation = "Mai > Nam nên Mai = 10, Nam = 9, vậy Việt được 10 điểm!",
                    visual = QuestionVisual.NumberCards(cards = listOf("9", "10", "10")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q5",
                    prompt = "Toa tàu nào ghi phép tính có kết quả bằng 8?",
                    options = listOf("8 − 1", "5 + 2", "9 − 1", "9 − 2"),
                    correctIndex = 2,
                    explanation = "9 − 1 = 8 (các toa khác: 7, 7, 7).",
                    visual = QuestionVisual.NumberCards(cards = listOf("8 − 1", "5 + 2", "9 − 1", "9 − 2")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q6",
                    prompt = "Thỏ về chuồng: 10−3 (7), 6+3 (9), 8−4 (4), 5+2 (7). Chuồng số mấy có HAI chú thỏ?",
                    options = listOf("Chuồng 4", "Chuồng 7", "Chuồng 9", "Không có"),
                    correctIndex = 1,
                    explanation = "Cả 10 − 3 và 5 + 2 đều bằng 7 nên chuồng 7 có 2 chú thỏ.",
                    visual = QuestionVisual.NumberCards(cards = listOf("Chuồng 4", "Chuồng 7", "Chuồng 9")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q7",
                    prompt = "Điền dấu thích hợp: 4 + 3 ? 6",
                    options = listOf(">", "<", "=", "+"),
                    correctIndex = 0,
                    explanation = "4 + 3 = 7, mà 7 > 6.",
                    visual = QuestionVisual.NumberCards(cards = listOf("4 + 3", "?", "6"), highlightIndex = 1, isComparison = true),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q8",
                    prompt = "Điền dấu thích hợp: 8 ? 10 − 2",
                    options = listOf(">", "<", "=", "-"),
                    correctIndex = 2,
                    explanation = "10 − 2 = 8 nên 8 = 10 − 2.",
                    visual = QuestionVisual.NumberCards(cards = listOf("8", "?", "10 − 2"), highlightIndex = 1, isComparison = true),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q9",
                    prompt = "Bướm đậu hoa số 7: có những con bướm ghi 3 + 4 và 8 − 1. Hoa số 7 có mấy con bướm?",
                    options = listOf("1 con", "2 con", "3 con", "0 con"),
                    correctIndex = 1,
                    explanation = "3 + 4 = 7 và 8 − 1 = 7 nên có 2 con bướm.",
                    visual = QuestionVisual.FruitCount(emoji = "🦋", count = 2),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l38_q10",
                    prompt = "Đố que tính: Chuyển 1 que tính ở số 8 sang thành số 9? Đâu là phép tính đúng khi sửa \"6 + 3 = 8\"?",
                    options = listOf("6 + 3 = 9", "5 + 2 = 8", "6 + 4 = 8", "7 + 3 = 8"),
                    correctIndex = 0,
                    explanation = "Nhấc 1 que của số 8 (chuyển sang cạnh) thành số 9 → 6 + 3 = 9!",
                    visual = QuestionVisual.MatchstickEquation(equation = "6 + 3 = 8", hint = "Chỉ đổi 1 que tính để được phép tính đúng!"),
                ),
            ),
        ),

        // ==================== BÀI 39: ÔN TẬP TRONG PHẠM VI 100 ====================
        LessonInfo(
            number = 39,
            regionId = 5,
            title = "Ôn tập số và phép tính đến 100",
            shortStory = "Nối mèo với cá, đánh thức rồng vàng phép tính và trồng vườn hoa hồng!",
            questions = listOf(
                QuizQuestion.MultipleChoice(
                    id = "l39_q1",
                    prompt = "Số \"sáu mươi mốt\" gồm mấy chục và mấy đơn vị?",
                    options = listOf("1 chục, 6 đơn vị", "6 chục, 1 đơn vị", "6 chục, 0 đơn vị", "5 chục, 1 đơn vị"),
                    correctIndex = 1,
                    explanation = "61 gồm 6 chục và 1 đơn vị.",
                    visual = QuestionVisual.StickBundles(tens = 6, ones = 1),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q2",
                    prompt = "Phân tích số trên búp bê: 47 = 40 + 7. Vậy 69 = ? + 9",
                    options = listOf("6", "9", "60", "69"),
                    correctIndex = 2,
                    explanation = "69 = 60 + 9.",
                    visual = QuestionVisual.NumberTree(top = "69", left = "?", right = "9"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q3",
                    prompt = "Bước chân Mai 32 cm, Việt 30 cm, Nam 34 cm. Ai có bước chân DÀI NHẤT?",
                    options = listOf("Mai", "Việt", "Nam", "Bằng nhau"),
                    correctIndex = 2,
                    explanation = "34 > 32 > 30 nên Nam có bước chân dài nhất.",
                    visual = QuestionVisual.LengthCompare(listOf("Mai: 32" to 0.78f, "Việt: 30" to 0.7f, "Nam: 34" to 0.9f), unitLabel = "cm"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q4",
                    prompt = "Từ 3 thẻ 3, 0, 7, ghép được những số có HAI chữ số nào?",
                    options = listOf("30, 37, 70, 73", "03, 07, 37, 73", "30, 70", "37, 73"),
                    correctIndex = 0,
                    explanation = "Số 0 không đứng đầu số có hai chữ số, nên ghép được 30, 37, 70, 73.",
                    visual = QuestionVisual.NumberCards(cards = listOf("3", "0", "7")),
                ),
                QuizQuestion.TouchMatch(
                    id = "l39_q5",
                    prompt = "Kéo bút giúp mỗi chú mèo tìm đúng con cá có cùng kết quả!",
                    pairs = listOf(
                        MatchPair("m1", "Mèo: 35 + 12", "Cá: 40 + 7"),
                        MatchPair("m2", "Mèo: 53 + 6", "Cá: 40 + 19"),
                        MatchPair("m3", "Mèo: 60 + 20", "Cá: 30 + 50"),
                    ),
                    rightOrderShuffled = listOf("Cá: 30 + 50", "Cá: 40 + 7", "Cá: 40 + 19"),
                    explanation = "35+12=40+7=47; 53+6=40+19=59; 60+20=30+50=80.",
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q6",
                    prompt = "Tính theo chuỗi: 23 → (+41) → ? → (−50) → ?",
                    options = listOf("64 và 14", "64 và 24", "54 và 4", "63 và 13"),
                    correctIndex = 0,
                    explanation = "23 + 41 = 64; 64 − 50 = 14.",
                    visual = QuestionVisual.NumberSequence(listOf("23", "+41 → ?", "−50 → ?")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q7",
                    prompt = "Trên thân rồng vàng có phép tính 66 − 16. Kết quả là:",
                    options = listOf("40", "50", "52", "60"),
                    correctIndex = 1,
                    explanation = "66 − 16 = 50.",
                    visual = QuestionVisual.VerticalCalc(top = "66", operator = "−", bottom = "16"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q8",
                    prompt = "Ngôi sao nào ghi phép tính có kết quả LỚN HƠN 26?",
                    options = listOf("67 − 41", "76 − 50", "23 + 3", "47 − 7"),
                    correctIndex = 3,
                    explanation = "67−41=26, 76−50=26, 23+3=26, còn 47−7=40 > 26!",
                    visual = QuestionVisual.NumberCards(cards = listOf("67−41", "76−50", "23+3", "47−7")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q9",
                    prompt = "Trường có 75 cây hoa hồng, sáng nay đã nở 52 cây. Còn bao nhiêu cây chưa nở?",
                    options = listOf("21 cây", "22 cây", "23 cây", "33 cây"),
                    correctIndex = 2,
                    explanation = "75 − 52 = 23 cây hoa hồng.",
                    visual = QuestionVisual.VerticalCalc(top = "75", operator = "−", bottom = "52"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l39_q10",
                    prompt = "Cắm trại: lớp 1A có 32 bạn, lớp 1B có 35 bạn. Cả hai lớp có bao nhiêu bạn?",
                    options = listOf("65 bạn", "66 bạn", "67 bạn", "77 bạn"),
                    correctIndex = 2,
                    explanation = "32 + 35 = 67 bạn.",
                    visual = QuestionVisual.VerticalCalc(top = "32", operator = "+", bottom = "35"),
                ),
            ),
        ),

        // ==================== BÀI 40: ÔN TẬP HÌNH HỌC VÀ ĐO LƯỜNG ====================
        LessonInfo(
            number = 40,
            regionId = 5,
            title = "Ôn tập hình học và đo lường",
            shortStory = "Đếm hình ghép trên người bạn Rô-bốt, tìm quy luật hình và chọn đồng hồ cho Việt!",
            questions = listOf(
                QuizQuestion.MultipleChoice(
                    id = "l40_q1",
                    prompt = "Khối lập phương có đặc điểm nào?",
                    options = listOf("Mọi mặt đều là hình vuông bằng nhau", "Có mặt tròn", "Chỉ có 3 cạnh", "Giống hình nón"),
                    correctIndex = 0,
                    explanation = "Khối lập phương có 6 mặt đều là hình vuông bằng nhau (như con xúc xắc).",
                    visual = QuestionVisual.PatternSequence(listOf("🟦", "🟨")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q2",
                    prompt = "Đếm trên chú Rô-bốt hình học: có mấy hình tam giác (mũ/mũi/tai)?",
                    options = listOf("1 hình", "2 hình", "3 hình", "4 hình"),
                    correctIndex = 2,
                    explanation = "Chú rô-bốt có 1 mũi và 2 tai là hình tam giác → 3 hình tam giác!",
                    visual = QuestionVisual.RobotShapes(squares = 2, rectangles = 6, circles = 11, triangles = 3),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q3",
                    prompt = "Trên chú Rô-bốt hình học này, có mấy hình vuông xanh dương?",
                    options = listOf("1 hình", "2 hình", "3 hình", "4 hình"),
                    correctIndex = 1,
                    explanation = "Có 2 hình vuông (đầu và ngực rô-bốt).",
                    visual = QuestionVisual.RobotShapes(squares = 2, rectangles = 6, circles = 11, triangles = 3),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q4",
                    prompt = "Tìm hình tiếp theo đặt vào dấu \"?\":",
                    options = listOf("Hình thoi cam ◆", "Hình tam giác vàng ▲", "Hình tròn xanh ●", "Hình chữ nhật hồng ▬"),
                    correctIndex = 3,
                    explanation = "Quy luật lặp lại: ◆ → ▲ → ● → ▬. Sau ● là ▬!",
                    visual = QuestionVisual.PatternSequence(listOf("◆", "▲", "●", "▬", "◆", "▲", "●", "?")),
                ),
                QuizQuestion.TouchMatch(
                    id = "l40_q5",
                    prompt = "Kéo bút chọn đồng hồ đúng với từng hoạt động của Việt!",
                    pairs = listOf(
                        MatchPair("v1", "Tập thể dục sáng", "6 giờ"),
                        MatchPair("v2", "Đi học sáng", "7 giờ"),
                        MatchPair("v3", "Ăn trưa", "12 giờ"),
                        MatchPair("v4", "Đi ngủ tối", "9 giờ"),
                    ),
                    rightOrderShuffled = listOf("12 giờ", "9 giờ", "6 giờ", "7 giờ"),
                    explanation = "6 giờ thể dục, 7 giờ đi học, 12 giờ ăn trưa, 9 giờ đi ngủ.",
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q6",
                    prompt = "Trong một tuần, nếu ngày 20 là Thứ Hai thì ngày 22 là thứ mấy?",
                    options = listOf("Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Ba"),
                    correctIndex = 0,
                    explanation = "20 (T2) → 21 (T3) → 22 (Thứ Tư).",
                    visual = QuestionVisual.CalendarCard(month = 5, day = 20, weekday = "Thứ Hai", secondDay = 22, secondWeekday = "?"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q7",
                    prompt = "Nếu hôm qua là Thứ Ba thì ngày mai là thứ mấy?",
                    options = listOf("Thứ Tư", "Thứ Năm", "Thứ Sáu", "Chủ nhật"),
                    correctIndex = 1,
                    explanation = "Hôm qua T3 → Hôm nay T4 → Ngày mai Thứ Năm.",
                    visual = QuestionVisual.NumberSequence(listOf("Hôm qua: T3", "Hôm nay: T4", "Ngày mai: ?")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q8",
                    prompt = "Trong 4 băng giấy: A (5 ô), B (8 ô), C (6 ô), D (4 ô). Băng giấy nào dài nhất và ngắn nhất?",
                    options = listOf("B dài nhất, D ngắn nhất", "B dài nhất, A ngắn nhất", "C dài nhất, D ngắn nhất", "A dài nhất, C ngắn nhất"),
                    correctIndex = 0,
                    explanation = "8 ô lớn nhất (B) và 4 ô bé nhất (D).",
                    visual = QuestionVisual.LengthCompare(listOf("A (5)" to 0.55f, "B (8)" to 0.92f, "C (6)" to 0.68f, "D (4)" to 0.44f)),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q9",
                    prompt = "Gang tay của em dài khoảng bao nhiêu?",
                    options = listOf("10 cm", "1 cm", "5 cm", "90 cm"),
                    correctIndex = 0,
                    explanation = "Gang tay học sinh lớp 1 thường dài khoảng 10 cm.",
                    visual = QuestionVisual.NumberCards(cards = listOf("10 cm", "1 cm", "5 cm")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l40_q10",
                    prompt = "Bàn học của em cao khoảng bao nhiêu?",
                    options = listOf("6 cm", "6 gang tay", "20 cm", "1 sải tay"),
                    correctIndex = 1,
                    explanation = "Bàn học cao khoảng 6 gang tay (tầm 60 cm).",
                    visual = QuestionVisual.NumberCards(cards = listOf("6 cm", "6 gang tay", "20 cm")),
                ),
            ),
        ),

        // ==================== BÀI 41: ÔN TẬP CHUNG (CHỦ ĐỀ 10) ====================
        LessonInfo(
            number = 41,
            regionId = 5,
            title = "Ôn tập chung cuối năm",
            shortStory = "Chặng cuối săn viên kim cương thứ 21 để mở tung cánh cửa Siêu Thị Kỳ Diệu!",
            questions = listOf(
                QuizQuestion.TouchMatch(
                    id = "l41_q1",
                    prompt = "Kéo bút đưa các xe tải về đúng chỗ đỗ theo tên gọi của số!",
                    pairs = listOf(
                        MatchPair("t35", "Ba mươi lăm", "35"),
                        MatchPair("t64", "Sáu mươi tư", "64"),
                        MatchPair("t71", "Bảy mươi mốt", "71"),
                        MatchPair("t48", "Bốn mươi tám", "48"),
                    ),
                    rightOrderShuffled = listOf("48", "71", "35", "64"),
                    explanation = "35, 64, 71, 48 tương ứng đúng với cách đọc trên xe tải!",
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q2",
                    prompt = "Sắp xếp các số 48; 25; 42; 74 theo thứ tự từ BÉ đến LỚN:",
                    options = listOf("25, 42, 48, 74", "25, 48, 42, 74", "74, 48, 42, 25", "42, 25, 48, 74"),
                    correctIndex = 0,
                    explanation = "25 < 42 < 48 < 74.",
                    visual = QuestionVisual.NumberCards(cards = listOf("48", "25", "42", "74")),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q3",
                    prompt = "Tính: 13 + 5 = ?",
                    options = listOf("17", "18", "19", "63"),
                    correctIndex = 1,
                    explanation = "3 + 5 = 8, hạ 1 → 18.",
                    visual = QuestionVisual.VerticalCalc(top = "13", operator = "+", bottom = "5"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q4",
                    prompt = "Tính: 42 + 56 = ?",
                    options = listOf("88", "96", "98", "99"),
                    correctIndex = 2,
                    explanation = "2+6=8, 4+5=9 → 98.",
                    visual = QuestionVisual.VerticalCalc(top = "42", operator = "+", bottom = "56"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q5",
                    prompt = "Tính: 69 − 63 = ?",
                    options = listOf("4", "5", "6", "16"),
                    correctIndex = 2,
                    explanation = "9−3=6, 6−6=0 → 6.",
                    visual = QuestionVisual.VerticalCalc(top = "69", operator = "−", bottom = "63"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q6",
                    prompt = "Chiếc đồng hồ đỏ tai tròn chỉ mấy giờ?",
                    options = listOf("1 giờ", "2 giờ", "12 giờ", "10 giờ"),
                    correctIndex = 1,
                    explanation = "Kim ngắn chỉ số 2, kim dài chỉ 12 là 2 giờ.",
                    visual = QuestionVisual.AnalogClock(hour = 2),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q7",
                    prompt = "Mai hái 23 bông hoa, Mi hái 14 bông hoa. Cả hai chị em hái được bao nhiêu bông hoa?",
                    options = listOf("36 bông", "37 bông", "38 bông", "39 bông"),
                    correctIndex = 1,
                    explanation = "23 + 14 = 37 bông hoa.",
                    visual = QuestionVisual.VerticalCalc(top = "23", operator = "+", bottom = "14"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q8",
                    prompt = "Nam có 25 viên bi, cho Việt 10 viên. Nam còn lại bao nhiêu viên bi?",
                    options = listOf("10 viên", "15 viên", "20 viên", "35 viên"),
                    correctIndex = 1,
                    explanation = "25 − 10 = 15 viên bi.",
                    visual = QuestionVisual.VerticalCalc(top = "25", operator = "−", bottom = "10"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q9",
                    prompt = "Nếu Thứ Ba là ngày 11 thì Thứ Sáu tuần đó là ngày mấy?",
                    options = listOf("Ngày 13", "Ngày 14", "Ngày 15", "Ngày 16"),
                    correctIndex = 1,
                    explanation = "T3: 11 → T4: 12 → T5: 13 → T6: 14.",
                    visual = QuestionVisual.CalendarCard(month = 5, day = 11, weekday = "Thứ Ba", secondDay = 14, secondWeekday = "Thứ Sáu"),
                ),
                QuizQuestion.MultipleChoice(
                    id = "l41_q10",
                    prompt = "Câu hỏi chốt lấy kim cương thứ 21! Hình vuông 2×2 bên dưới có TẤT CẢ bao nhiêu hình vuông?",
                    options = listOf("1 hình vuông", "4 hình vuông", "5 hình vuông", "6 hình vuông"),
                    correctIndex = 2,
                    explanation = "4 hình vuông nhỏ cộng 1 hình vuông to bao ngoài = 5 hình vuông!",
                    visual = QuestionVisual.SquareGridCount(rows = 2, cols = 2, title = "Đếm cả hình to nhé!"),
                ),
            ),
        ),
    )
}

object CurriculumRepository {
    val regions: List<RegionInfo> = listOf(
        RegionInfo(
            id = 1,
            title = "Đảo Cánh Cụt",
            subtitle = "Chủ đề 6 · Các số đến 100",
            lessonRange = 21..24,
            accentColor = RegionPenguin,
            softColor = RegionPenguinSoft,
            emoji = "🐧",
        ),
        RegionInfo(
            id = 2,
            title = "Công Viên Thước Đo",
            subtitle = "Chủ đề 7 · Độ dài & đo độ dài",
            lessonRange = 25..28,
            accentColor = RegionRuler,
            softColor = RegionRulerSoft,
            emoji = "📏",
        ),
        RegionInfo(
            id = 3,
            title = "Rừng Phép Tính",
            subtitle = "Chủ đề 8 · Cộng trừ phạm vi 100",
            lessonRange = 29..33,
            accentColor = RegionForest,
            softColor = RegionForestSoft,
            emoji = "🌳",
        ),
        RegionInfo(
            id = 4,
            title = "Phố Đồng Hồ",
            subtitle = "Chủ đề 9 · Thời gian, giờ & lịch",
            lessonRange = 34..37,
            accentColor = RegionClock,
            softColor = RegionClockSoft,
            emoji = "⏰",
        ),
        RegionInfo(
            id = 5,
            title = "Đấu Trường Về Đích",
            subtitle = "Chủ đề 10 · Ôn tập cuối năm",
            lessonRange = 38..41,
            accentColor = RegionArena,
            softColor = RegionArenaSoft,
            emoji = "🏆",
        ),
        CurriculumExtras.superStarRegion,
    )

    val coreLessons: List<LessonInfo> = CurriculumExtras.enrichCoreLessons(
        CurriculumPart1.lessons + CurriculumPart2.lessons + CurriculumPart3.lessons,
    )

    val reviewLessons: List<LessonInfo> = CurriculumExtras.buildInitialReviewStages(coreLessons)

    val allLessons: List<LessonInfo> = coreLessons + reviewLessons

    /** Supermarket unlocks at 21 diamonds (after Bài 41); 10 bonus review stages award 2x xu. */
    const val TOTAL_DIAMONDS = 21
    const val TOTAL_STAGES = 31

    fun lessonByNumber(number: Int): LessonInfo =
        allLessons.first { it.number == number }

    fun regionById(id: Int): RegionInfo =
        regions.first { it.id == id }

    val shopItems: List<ShopItem> = listOf(
        ShopItem("ice_cream", "Kem dâu tươi", "🍦", "Đồ ăn vặt", 15, RegionArena),
        ShopItem("cupcake", "Bánh cupcake", "🧁", "Đồ ăn vặt", 20, CoralAccent),
        ShopItem("apple", "Giỏ táo giòn", "🍎", "Trái cây", 15, MintSuccess),
        ShopItem("juice", "Hộp sữa cam", "🧃", "Đồ ăn vặt", 15, RegionForest),
        ShopItem("teddy", "Gấu bông nâu", "🧸", "Đồ chơi", 45, RegionForest),
        ShopItem("car", "Ô tô đua đỏ", "🚗", "Đồ chơi", 40, RegionArena),
        ShopItem("robot", "Rô-bốt mini", "🤖", "Đồ chơi", 60, SkyPrimary),
        ShopItem("ball", "Bóng đá vui", "⚽", "Đồ chơi", 35, MintSuccess),
        ShopItem("rocket", "Tên lửa nhỏ", "🚀", "Đồ chơi", 55, RegionClock),
        ShopItem("crayons", "Hộp bút màu", "🖍️", "Học tập", 25, SunshineGold),
        ShopItem("book", "Truyện tranh", "📚", "Học tập", 30, SkyPrimary),
        ShopItem("crown", "Vương miện vàng", "👑", "Đặc biệt", 80, DiamondCyan),
    )

    // 18 thuật ngữ từ trang 106–107 sách Toán 1 Tập 2 (Kết nối tri thức)
    val glossaryTerms: List<GlossaryTerm> = listOf(
        GlossaryTerm("Bảng các số từ 1 đến 100", 22, "🔢", "Bảng xếp các số liên tiếp từ 1 đến 100 theo 10 hàng, mỗi hàng 10 số.", "Xuống 1 dòng là tăng 10."),
        GlossaryTerm("Buổi sáng", 72, "🌅", "Khoảng thời gian mặt trời mọc, bé thức dậy và đi học.", "7 giờ sáng em đi học."),
        GlossaryTerm("Buổi trưa", 72, "☀️", "Khoảng thời gian giữa ngày khi mặt trời lên cao.", "11 giờ trưa em ăn cơm."),
        GlossaryTerm("Buổi chiều", 72, "🌤️", "Khoảng thời gian sau buổi trưa đến khi mặt trời lặn.", "5 giờ chiều em đá bóng."),
        GlossaryTerm("Buổi tối", 72, "🌙", "Khoảng thời gian trời tối, có trăng sao.", "9 giờ tối em đi ngủ."),
        GlossaryTerm("Cao hơn", 30, "🦒", "Dùng khi so sánh vật đứng cao vượt trội hơn vật kia.", "Hươu cao cổ cao hơn ngựa vằn."),
        GlossaryTerm("Chiều dài", 37, "📏", "Độ lớn đo từ đầu này đến đầu kia của đồ vật.", "Chiều dài bảng lớp khoảng 4 sải tay."),
        GlossaryTerm("Dài hơn", 28, "✏️", "Vật có chiều dài vượt ra xa hơn khi đặt ngang hàng.", "Bút mực dài hơn bút chì."),
        GlossaryTerm("Độ dài", 32, "📐", "Số đo dài của một vật (bằng gang tay, bước chân hoặc cm).", "Hộp bút dài 15 cm."),
        GlossaryTerm("Đồng hồ", 72, "⏰", "Đồ vật dùng để xem giờ trong ngày.", "Đồng hồ báo thức kêu lúc 6 giờ."),
        GlossaryTerm("Giờ", 72, "🕒", "Đơn vị đo thời gian khi kim dài chỉ đúng số 12.", "Kim ngắn chỉ số 8 là 8 giờ."),
        GlossaryTerm("Kim dài", 72, "📍", "Chiếc kim dài trên mặt đồng hồ (chỉ phút).", "Xem giờ đúng, kim dài chỉ số 12."),
        GlossaryTerm("Kim ngắn", 72, "📌", "Chiếc kim ngắn trên mặt đồng hồ (chỉ giờ).", "Kim ngắn chỉ số 6 là 6 giờ."),
        GlossaryTerm("Lịch", 80, "📅", "Cho biết ngày, tháng và thứ trong tuần.", "Thứ Hai, ngày 7 tháng 5."),
        GlossaryTerm("Ngắn hơn", 28, "🖍️", "Vật có chiều dài ít hơn khi đặt thẳng cùng vạch đầu.", "Bút chì ngắn hơn bút mực."),
        GlossaryTerm("Số có hai chữ số", 4, "🔟", "Số viết bằng 2 chữ số, gồm hàng chục và hàng đơn vị.", "24 gồm 2 chục và 4 đơn vị."),
        GlossaryTerm("Số tròn chục", 8, "⭕", "Số có hai chữ số và chữ số đơn vị là 0.", "10, 20, 30, 40, ..., 90."),
        GlossaryTerm("Thấp hơn", 30, "🐣", "Vật đứng có chiều cao ít hơn vật còn lại.", "Chú gà thấp hơn đà điểu."),
        GlossaryTerm("Xăng-ti-mét", 34, "📏", "Đơn vị đo độ dài viết tắt là cm.", "Bút chì dài 9 cm."),
    )
}
