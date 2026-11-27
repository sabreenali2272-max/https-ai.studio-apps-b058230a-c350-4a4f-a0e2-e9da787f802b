package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AmbassadorLevels
import com.example.data.model.Quiz
import com.example.data.model.QuizQuestion
import com.example.data.repository.ActivityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ActiveQuizState(
    val quiz: Quiz,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val answerSubmitted: Boolean = false,
    val isCorrect: Boolean = false,
    val earnedScore: Long = 0L,
    val totalPossibleScore: Long = 0L,
    val correctCount: Int = 0,
    val finished: Boolean = false
)

class ChallengeViewModel(
    private val activityRepo: ActivityRepository
) : ViewModel() {

    private val _activeQuiz = MutableStateFlow<ActiveQuizState?>(null)
    val activeQuiz: StateFlow<ActiveQuizState?> = _activeQuiz.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun startQuiz(quiz: Quiz) {
        viewModelScope.launch {
            val questions = activityRepo.observeQuizQuestions(quiz.id).first()
            if (questions.isEmpty()) {
                _message.value = "لا توجد أسئلة مضافة لهذا الاختبار حتى الآن."
                return@launch
            }
            val totalPossible = questions.sumOf { it.points.coerceAtLeast(1L) }
            _activeQuiz.value = ActiveQuizState(
                quiz = quiz,
                questions = questions,
                totalPossibleScore = totalPossible
            )
        }
    }

    fun selectAndCheckAnswer(option: String) {
        val current = _activeQuiz.value ?: return
        if (current.answerSubmitted || current.finished) return
        val q = current.questions[current.currentIndex]
        val isCorrect = option.trim() == q.correctAnswer.trim()
        val pointsAdded = if (isCorrect) q.points else 0L
        _activeQuiz.value = current.copy(
            selectedOption = option,
            answerSubmitted = true,
            isCorrect = isCorrect,
            earnedScore = current.earnedScore + pointsAdded,
            correctCount = current.correctCount + if (isCorrect) 1 else 0
        )
    }

    fun nextQuestion() {
        val current = _activeQuiz.value ?: return
        if (current.currentIndex + 1 < current.questions.size) {
            _activeQuiz.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOption = null,
                answerSubmitted = false,
                isCorrect = false
            )
        } else {
            _activeQuiz.value = current.copy(finished = true)
            viewModelScope.launch {
                val res = activityRepo.recordQuizAttempt(
                    quiz = current.quiz,
                    score = current.earnedScore,
                    maxScore = current.totalPossibleScore
                )
                if (res.isFailure) {
                    _message.value = "تعذر حفظ نتيجة الاختبار في السحابة."
                }
            }
        }
    }

    fun exitQuiz() {
        _activeQuiz.value = null
    }

    fun contributeToTeamChallenge(challengeId: String, points: Long = 20L) {
        viewModelScope.launch {
            val res = activityRepo.contributeToTeamChallenge(challengeId, points)
            _message.value = if (res.isSuccess) {
                "شكرًا لمشاركتك! تم إضافة $points نقطة لفريقك ولرصيدك الشخصي."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "تعذر تسجيل المشاركة."
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun printCertificate(context: Context, userName: String, roleLabel: String, points: Long, level: Int) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            _message.value = "خدمة الطباعة غير متوفرة على هذا الجهاز."
            return
        }
        val levelInfo = AmbassadorLevels.infoForLevel(level)
        val dateStr = SimpleDateFormat("yyyy/MM/dd", Locale("ar")).format(Date())

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("QBOT_Certificate.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val pdf = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(842, 595, 1).create() // A4 Landscape
                val page = pdf.startPage(pageInfo)
                drawCertificatePage(page.canvas, userName, roleLabel, points, levelInfo.title, dateStr)
                pdf.finishPage(page)

                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        pdf.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    pdf.close()
                }
            }
        }

        printManager.print("QBOT_Quality_Certificate", adapter, PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape()).build())
    }

    private fun drawCertificatePage(
        canvas: Canvas,
        userName: String,
        roleLabel: String,
        points: Long,
        levelTitle: String,
        dateStr: String
    ) {
        val w = canvas.width.toFloat()
        val h = canvas.height.toFloat()

        canvas.drawColor(Color.WHITE)

        // Outer Navy & Gold Border
        val navyPaint = Paint().apply {
            color = Color.rgb(11, 36, 71)
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        canvas.drawRect(RectF(24f, 24f, w - 24f, h - 24f), navyPaint)

        val goldPaint = Paint().apply {
            color = Color.rgb(212, 160, 23)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(RectF(38f, 38f, w - 38f, h - 38f), goldPaint)

        val headerPaint = Paint().apply {
            color = Color.rgb(21, 70, 160)
            textSize = 26f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("جامعة الفيوم – كلية التمريض", w / 2f, 95f, headerPaint)

        val subHeaderPaint = Paint().apply {
            color = Color.rgb(0, 168, 181)
            textSize = 20f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("وحدة ضمان الجودة • منصة سفير الجودة الذكي Q-BOT", w / 2f, 130f, subHeaderPaint)

        val titlePaint = Paint().apply {
            color = Color.rgb(212, 160, 23)
            textSize = 34f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("شهادة مشاركة وتقدير في نشر ثقافة الجودة", w / 2f, 200f, titlePaint)

        val bodyPaint = Paint().apply {
            color = Color.rgb(11, 36, 71)
            textSize = 20f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تشهد منصة Q-BOT بأن:", w / 2f, 255f, bodyPaint)

        val namePaint = Paint().apply {
            color = Color.rgb(21, 70, 160)
            textSize = 30f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(userName, w / 2f, 305f, namePaint)

        canvas.drawText("الصفة: $roleLabel  •  المستوى المحقق: $levelTitle", w / 2f, 355f, bodyPaint)
        canvas.drawText("قد أتم متطلبات المشاركة التفاعلية وحصل على ($points) نقطة في تحديات الجودة.", w / 2f, 395f, bodyPaint)

        val footerPaint = Paint().apply {
            color = Color.rgb(74, 93, 122)
            textSize = 15f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تاريخ الإصدار: $dateStr", w / 2f, 465f, footerPaint)
        canvas.drawText("فكرة وإعداد وتصميم: صابرين علي عبدالمجيد – المنسق الإداري بوحدة ضمان الجودة", w / 2f, 515f, footerPaint)
    }
}
