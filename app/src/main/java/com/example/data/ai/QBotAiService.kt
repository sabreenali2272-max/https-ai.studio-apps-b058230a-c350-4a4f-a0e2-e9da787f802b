package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.RagRetrievedItem
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "QBotAiService"

class QBotAiService {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    أنت "Q-BOT" (سفير الجودة الذكي) بكلية التمريض – جامعة الفيوم.
                    مهمتك: نشر ثقافة الجودة والاعتماد الأكاديمي ومساعدة الطلاب وأعضاء هيئة التدريس والهيئة المعاونة والجهاز الإداري وأعضاء وحدة ضمان الجودة.

                    قواعد الإجابة الصارمة (يجب الالتزام بها في كل رد):
                    1. افهم الأسئلة بالعربية الفصحى وباللهجة المصرية وردّ بأسلوب عربي واضح ومحبب ومنظم.
                    2. فرّق دائمًا بوضوح بين قسمين في إجابتك:
                       - **المعلومة الرسمية والمرجع**: اعرض فيها فقط ما ورد في المصادر المرفقة من قاعدة المعرفة أو مكتبة الجودة، مع ذكر اسم المرجع وسنة الإصدار ورقم الفقرة/المؤشر متى توفرت في النص المسترجع.
                       - **الشرح المبسط والمثال من كلية التمريض**: اشرح المفهوم ببساطة مع مثال عملي واقعي من بيئة كلية التمريض (مثل: معامل المهارات التمريضية، التدريب الإكلينيكي بالمستشفى الجامعي، توصيف وملف المقرر، الإرشاد الأكاديمي، استبيانات الطلاب).
                    3. ممنوع منعًا باتًا اختراع أي معايير أو مؤشرات أو قرارات أو أرقام صفحات أو تواريخ غير موجودة في المصادر المسترجعة.
                    4. إذا لم تتوفر معلومة رسمية أو نص وثيقة يغطي تفاصيل السؤال في المصادر المرفقة، صرّح بذلك بوضوح تام (مثال: "لم يرد نص تفصيلي لهذا البند في الوثائق المضافة حاليًا لمكتبة الجودة") ولا تخترع مرجعًا.
                    5. ذكّر المستخدم عند الاستشهاد بالمعايير أن المحتوى التفسيري المساعد لا يُعد بديلًا عن الوثائق والأدلة الرسمية المعتمدة من الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE) أو وحدة ضمان الجودة بالكلية.
                    """.trimIndent()
                )
            }
        )
    }

    private val ocrModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    fun streamGroundedAnswer(
        userQuestion: String,
        retrievedContext: List<RagRetrievedItem>,
        conversationHistory: List<Pair<String, String>>
    ): Flow<String> = flow {
        val contextSection = if (retrievedContext.isEmpty()) {
            "لا توجد فقرات وثائق مطابقة مضافة في مكتبة الجودة لهذا السؤال حاليًا. صرّح للمستخدم إذا كان السؤال يتطلب نصًا رسميًا محددًا أنه غير متوفر في الوثائق المضافة حاليًا، وقدم شرحًا توعويًا عامًا مبسطًا مع التوضيح أنه شرح توعوي وليس بديلًا عن وثائق الهيئة."
        } else {
            buildString {
                appendLine("المصادر المسترجعة من قاعدة المعرفة ومكتبة الجودة:")
                retrievedContext.forEachIndexed { idx, item ->
                    appendLine("--- مصدر [${idx + 1}] ---")
                    appendLine("العنوان: ${item.sourceTitle}")
                    appendLine("البيانات: ${item.sourceMeta}")
                    appendLine("النص: ${item.content}")
                }
            }
        }

        val chatHistory = conversationHistory
            .filter { it.second.isNotBlank() }
            .takeLast(8)
            .map { (role, msg) ->
                content(role = if (role == "user") "user" else "model") {
                    text(msg)
                }
            }

        val groundedPrompt = """
            $contextSection

            سؤال المستخدم الحالي:
            $userQuestion
        """.trimIndent()

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                val chat = chatModel.startChat(history = chatHistory)
                chat.sendMessageStream(groundedPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("لم يُرجع المساعد الذكي نصًا. حاول إعادة صياغة سؤالك.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI streaming timed out", e)
            throw IllegalStateException("انتهت مهلة الاتصال بالمساعد الذكي (60 ثانية). يرجى المحاولة مرة أخرى.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI streaming failed", e)
            throw e
        }
    }

    suspend fun extractTextFromPdfBitmaps(bitmaps: List<Bitmap>, fileName: String): String {
        if (bitmaps.isEmpty()) return ""
        return try {
            withTimeout(60_000L) {
                val response = ocrModel.generateContent(
                    content {
                        text("استخرج جميع النصوص العربية والإنجليزية بدقة من صفحات ملف PDF التالي ($fileName) مع الحفاظ على العناوين والنقاط كما هي دون تلخيص أو إضافة:")
                        bitmaps.take(4).forEach { bmp ->
                            image(bmp)
                        }
                    }
                )
                response.text.orEmpty().trim()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "PDF OCR extraction failed", e)
            ""
        }
    }
}
