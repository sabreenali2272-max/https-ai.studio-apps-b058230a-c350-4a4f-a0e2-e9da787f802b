package com.example.data.repository

import com.example.data.model.Announcement
import com.example.data.model.LearningLesson
import com.example.data.model.QaEntry
import com.example.data.model.QaUnitInfo
import com.example.data.model.QualityTopic
import com.example.data.model.Quiz
import com.example.data.model.QuizQuestion
import com.example.data.model.TeamChallenge
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object SeedDataHelper {

    suspend fun seedInitialContentIfEmpty(
        db: FirebaseFirestore,
        knowledgeRepo: KnowledgeRepository,
        activityRepo: ActivityRepository
    ): Result<String> {
        return try {
            var seededCount = 0

            // 1. Seed QA Unit Info if missing
            val unitDoc = db.collection("qa_unit_info").document("main").get().await()
            if (!unitDoc.exists()) {
                knowledgeRepo.saveQaUnitInfo(
                    QaUnitInfo(
                        mission = "تعمل وحدة ضمان الجودة بكلية التمريض – جامعة الفيوم على ترسيخ ثقافة الجودة الشاملة والتحسين المستمر في العملية التعليمية والبحثية وخدمة المجتمع، بما يواكب معايير الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE) ويُعدّ خريجًا تمريضيًا متميزًا وقادرًا على المنافسة.",
                        vision = "الريادة والتميز في ضمان الجودة والاعتماد الأكاديمي على مستوى كليات التمريض محليًا وإقليميًا.",
                        objectives = listOf(
                            "نشر الوعي بثقافة الجودة والاعتماد بين الطلاب وأعضاء هيئة التدريس والهيئة المعاونة والجهاز الإداري.",
                            "متابعة استيفاء معايير الاعتماد المؤسسي والبرامجي ومعايير قطاع التمريض.",
                            "دعم توصيف البرامج والمقررات وإعداد التقارير السنوية وخطط التحسين المستمر.",
                            "تفعيل نظم التغذية الراجعة واستطلاعات رأي الطلاب والخريجين وأطراف المجتمع.",
                            "تطوير قدرات منسوبي الكلية في مجال التخطيط الاستراتيجي والتقويم الذاتي."
                        ),
                        responsibilities = listOf(
                            "إعداد الدراسة الذاتية للكلية والبرامج الأكاديمية وفق أدلة NAQAAE.",
                            "مراجعة ملفات المقررات وتقارير التدريب الإكلينيكي والميداني دوريًا.",
                            "متابعة مؤشرات الأداء وخطط التحسين والتدريب المستمر.",
                            "التنسيق مع مركز ضمان الجودة بجامعة الفيوم واللجان الداخلية بالكلية."
                        ),
                        cultureRole = "تقود الوحدة ورش العمل التوعوية والمبادرات الطلابية والمنصات الرقمية التفاعلية مثل Q-BOT لتحويل الجودة من إجراءات ورقية إلى ممارسة يومية داخل المدرجات والمعامل والمستشفيات التدريبية.",
                        studentRole = "يمثل الطالب محور العملية التعليمية؛ ويسهم في الجودة من خلال المشاركة الجادة في استبيانات تقييم المقررات، والالتزام بمعايير التدريب الإكلينيكي وسلامة المرضى، والانضمام إلى فريق سفراء الجودة والأنشطة الطلابية.",
                        participationImportance = "تضمن مشاركة جميع منسوبي الكلية تحقيق التحسين الواقعي المستدام، ورفع كفاءة الخريج التمريضي، واستمرارية تميز الكلية في استيفاء متطلبات الاعتماد."
                    )
                )
                seededCount++
            }

            // 2. Seed Foundational Topics if empty
            val topicsSnap = db.collection("topics").limit(1).get().await()
            if (topicsSnap.isEmpty) {
                val starterTopics = listOf(
                    QualityTopic(
                        title = "مفهوم الجودة الشاملة وثقافة الجودة في التمريض",
                        category = "مفهوم الجودة الشاملة",
                        officialInfo = "الجودة الشاملة في التعليم العالي تعني توافق الأداء المؤسسي والأكاديمي مع المعايير القومية المعتمدة لتحقيق نواتج التعلم المستهدفة والتحسين المستمر. (يرجى إرفاق دليل NAQAAE الرسمي في مكتبة الجودة لاعتماد أرقام الصفحات والمؤشرات).",
                        simplifiedExplanation = "في كلية التمريض جامعة الفيوم، تعني الجودة أن يتقن الطالب المهارة التمريضية داخل المعمل والمستشفى بالطريقة الصحيحة والآمنة للمريض، وأن تتطور المناهج والتدريس بناءً على نتائج التقييم والتغذية الراجعة.",
                        referenceSource = "ملخص توعوي تأسيسي — يُستكمل بالأدلة الرسمية المرفوعة"
                    ),
                    QualityTopic(
                        title = "الفرق بين الاعتماد المؤسسي والاعتماد البرامجي",
                        category = "الاعتماد المؤسسي",
                        officialInfo = "الاعتماد المؤسسي يقيّم الكلية ككل من حيث القيادة والحوكمة والموارد والبحث العلمي وخدمة المجتمع، بينما الاعتماد البرامجي يقيّم برنامجًا دراسيًا محددًا مثل برنامج بكالوريوس التمريض أو برامج الدراسات العليا.",
                        simplifiedExplanation = "تخيل الكلية كمستشفى متكامل: الاعتماد المؤسسي يفحص كفاءة الإدارة والمباني والأجهزة والخدمات كلها، أما الاعتماد البرامجي فيفحص جودة برنامج البكالوريوس نفسه ومقرراته وتدريبه العملي وتخريج ممرض مؤهل.",
                        referenceSource = "ملخص توعوي تأسيسي — دليل مفاهيم الجودة"
                    ),
                    QualityTopic(
                        title = "التدريب العملي والإكلينيكي ومعايير قطاع التمريض",
                        category = "التدريب العملي والتدريب الميداني",
                        officialInfo = "يشترط قطاع التمريض وضوح أهداف التدريب الإكلينيكي، وتناسب أعداد الطلاب مع أعضاء الهيئة المعاونة، وتوافر معامل محاكاة ومستشفيات تدريبية، مع تقييم موضوعي للمهارات.",
                        simplifiedExplanation = "أثناء تدريب الطالب في وحدات الرعاية أو الطوارئ بمستشفى الفيوم الجامعي، وجود سجل المهارات (Logbook) وإشراف المعيد أو المدرس المساعد وتقييم الأداء العملي بقوائم المراجعة (Checklists) هو تطبيق مباشر لمعيار الجودة.",
                        referenceSource = "ملخص توعوي تأسيسي — معايير التعليم التمريضي"
                    ),
                    QualityTopic(
                        title = "دور الطالب وعضو هيئة التدريس في تحقيق الجودة",
                        category = "دور الطالب في تحقيق الجودة",
                        officialInfo = "تعتمد منظومة ضمان الجودة على الشراكة بين القيادات الأكاديمية وأعضاء هيئة التدريس والهيئة المعاونة والطلاب والجهاز الإداري لضمان فاعلية التعليم والتعلم والتحسين المستمر.",
                        simplifiedExplanation = "الطالب يشارك بملء استبيان المقرر بموضوعية والإبلاغ عن التحديات عبر الإرشاد الأكاديمي، وعضو هيئة التدريس يعدّ ملف المقرر ويطور أساليب التدريس والتقويم بناءً على تحليل النتائج.",
                        referenceSource = "ملخص توعوي تأسيسي — وحدة ضمان الجودة"
                    )
                )
                starterTopics.forEach { knowledgeRepo.saveTopic(it) }
                seededCount += starterTopics.size
            }

            // 3. Seed Starter Q&A if empty
            val qaSnap = db.collection("qa_entries").limit(1).get().await()
            if (qaSnap.isEmpty) {
                val starterQa = listOf(
                    QaEntry(
                        question = "إزاي أشارك كطالب تمريض في أنشطة وحدة ضمان الجودة؟",
                        answer = "يمكنك المشاركة عبر: (1) استيفاء استبيانات تقييم المقررات والتدريب الإكلينيكي بمصداقية، (2) حضور ندوات التوعية والانضمام لأسرة أو سفراء الجودة بالكلية، (3) التواصل مع المرشد الأكاديمي لتقديم مقترحات تحسين البيئة التعليمية.",
                        topicCategory = "دور الطالب في تحقيق الجودة",
                        referenceSource = "دليل مشاركة الطلاب — وحدة ضمان الجودة"
                    ),
                    QaEntry(
                        question = "ما هو ملف المقرر وما أهميته لعضو هيئة التدريس؟",
                        answer = "ملف المقرر هو سجل موثق يضم توصيف المقرر، ونماذج الامتحانات، وتوزيع الدرجات، وعينات من إجابات الطلاب، وتقرير المقرر متضمنًا خطة التحسين للفصل الدراسي التالي.",
                        topicCategory = "التعليم والتعلم",
                        referenceSource = "نماذج ضمان الجودة للعملية التعليمية"
                    )
                )
                starterQa.forEach { knowledgeRepo.saveQaEntry(it) }
                seededCount += starterQa.size
            }

            // 4. Seed Announcements if empty
            val annSnap = db.collection("announcements").limit(1).get().await()
            if (annSnap.isEmpty) {
                knowledgeRepo.saveAnnouncement(
                    Announcement(
                        title = "مرحبًا بكم في منصة Q-BOT بكلية التمريض – جامعة الفيوم",
                        body = "نرحب بجميع الطلاب وأعضاء هيئة التدريس والهيئة المعاونة والجهاز الإداري في منصة سفير الجودة الذكي. شاركوا في مسارات التعلم الأربعة وتحديات الجودة.",
                        priority = "important",
                        active = true
                    )
                )
                seededCount++
            }

            // 5. Seed 4 Learning Levels if empty
            val lessonsSnap = db.collection("learning_lessons").limit(1).get().await()
            if (lessonsSnap.isEmpty) {
                val lessons = listOf(
                    LearningLesson(
                        levelNumber = 1L,
                        levelTitle = "أنا أفهم الجودة",
                        title = "مدخل إلى ثقافة الجودة في التعليم التمريضي",
                        summary = "تعرّف على معنى الجودة الشاملة، ولماذا تهتم كليات التمريض بتطبيق معايير الجودة في المحاضرات والمعامل والمستشفيات.",
                        activityPrompt = "اكتب في ذهنك مثالًا لموقف تمريضي واحد تحسن فيه الأداء بفضل الالتزام بمعايير مكافحة العدوى أو قوائم المراجعة.",
                        pointsReward = 25L,
                        orderIndex = 1L
                    ),
                    LearningLesson(
                        levelNumber = 2L,
                        levelTitle = "أنا أعرف الاعتماد",
                        title = "مفاهيم الاعتماد المؤسسي والبرامجي (NAQAAE)",
                        summary = "فهم الفرق بين الاعتماد المؤسسي للكلية والاعتماد البرامجي لبرنامج البكالوريوس، وأهمية الدراسة الذاتية وخطة التحسين.",
                        activityPrompt = "راجع قائمة المعايير في مكتبة الجودة وحدد 3 معايير ترتبط مباشرة بتجربتك داخل الكلية.",
                        pointsReward = 35L,
                        orderIndex = 1L
                    ),
                    LearningLesson(
                        levelNumber = 3L,
                        levelTitle = "أنا أشارك في الجودة",
                        title = "التغذية الراجعة واستبيانات المقررات والتدريب الإكلينيكي",
                        summary = "كيف تتحول آراء الطلاب وأعضاء هيئة التدريس إلى خطط تحسين فعلية ترفع كفاءة المقررات والتدريب العملي.",
                        activityPrompt = "احرص على إبداء رأيك الموضوعي في استبيان نهاية الفصل الدراسي مع ذكر مقترح عملي بنّاء.",
                        pointsReward = 45L,
                        orderIndex = 1L
                    ),
                    LearningLesson(
                        levelNumber = 4L,
                        levelTitle = "أنا سفير الجودة",
                        title = "نشر ثقافة الجودة والقيادة الطلابية والمؤسسية",
                        summary = "مهارات سفير الجودة في دعم الزيارات الميدانية، وتشجيع الزملاء على الممارسات السليمة، والمساهمة في التحسين المستمر.",
                        activityPrompt = "شارك زميلًا لك بمعلومة صحيحة عن دور وحدة ضمان الجودة بكلية التمريض – جامعة الفيوم.",
                        pointsReward = 60L,
                        orderIndex = 1L
                    )
                )
                lessons.forEach { activityRepo.saveLearningLesson(it) }
                seededCount += lessons.size
            }

            // 6. Seed Starter Quizzes & Questions if empty
            val quizSnap = db.collection("quizzes").limit(1).get().await()
            if (quizSnap.isEmpty) {
                val q1Res = activityRepo.saveQuiz(
                    Quiz(
                        title = "تحدي أساسيات الجودة والاعتماد في التمريض",
                        description = "اختبار شامل يضم اختيار من متعدد، صح أو خطأ، اكتشف الخطأ، أكمل العبارة، وموقفًا تطبيقيًا من كلية التمريض.",
                        topicCategory = "ثقافة الجودة",
                        difficulty = "easy",
                        quizType = "mixed",
                        pointsPerQuestion = 20L,
                        learningLevel = 1L
                    )
                )
                val q1Id = q1Res.getOrNull()
                if (!q1Id.isNullOrBlank()) {
                    val questions = listOf(
                        QuizQuestion(
                            quizId = q1Id,
                            questionText = "ما الجهة الوطنية المختصة بمنح الاعتماد الأكاديمي لمؤسسات وبرامج التعليم العالي في مصر؟",
                            questionType = "mcq",
                            options = listOf(
                                "الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE)",
                                "نقابة المهن الرياضية",
                                "هيئة السكك الحديدية",
                                "مصلحة الضرائب"
                            ),
                            correctAnswer = "الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE)",
                            explanation = "تتولى الهيئة القومية لضمان جودة التعليم والاعتماد (NAQAAE) وضع المعايير القومية وتقييم الكليات والبرامج لمنح الاعتماد.",
                            points = 20L,
                            difficulty = "easy"
                        ),
                        QuizQuestion(
                            quizId = q1Id,
                            questionText = "الجودة الشاملة هي مسؤولية وحدة ضمان الجودة وحدها دون مشاركة الطلاب أو أعضاء هيئة التدريس.",
                            questionType = "true_false",
                            options = listOf("صح", "خطأ"),
                            correctAnswer = "خطأ",
                            explanation = "الجودة مسؤولية تشاركية بين القيادات وأعضاء هيئة التدريس والهيئة المعاونة والطلاب والجهاز الإداري.",
                            points = 20L,
                            difficulty = "easy"
                        ),
                        QuizQuestion(
                            quizId = q1Id,
                            questionText = "اكتشف الخطأ في العبارة التالية: \"الاعتماد البرامجي يقتصر على فحص مباني الكلية وميزانيتها فقط دون النظر إلى توصيف المقررات أو نواتج التعلم.\"",
                            questionType = "find_error",
                            options = listOf(
                                "الخطأ: تجاهل توصيف المقررات ونواتج التعلم، لأن الاعتماد البرامجي يركز أساسًا على البرنامج والمقررات والتعلم",
                                "الخطأ: كلمة الميزانية لأن الكليات لا تملك ميزانية",
                                "لا يوجد خطأ في العبارة"
                            ),
                            correctAnswer = "الخطأ: تجاهل توصيف المقررات ونواتج التعلم، لأن الاعتماد البرامجي يركز أساسًا على البرنامج والمقررات والتعلم",
                            explanation = "الاعتماد البرامجي يقيّم البرنامج الأكاديمي ومخرجات التعلم المستهدفة وتوصيف المقررات وطرق التدريس والتقويم.",
                            points = 20L,
                            difficulty = "medium"
                        ),
                        QuizQuestion(
                            quizId = q1Id,
                            questionText = "أكمل العبارة: تُعد خطة ________ وثيقة عملية تعالج نقاط الضعف التي تظهر في التقرير السنوي أو نتائج الاستبيانات.",
                            questionType = "fill_blank",
                            options = listOf("التحسين", "المغادرة", "الترفيه"),
                            correctAnswer = "التحسين",
                            explanation = "خطة التحسين المستمر هي الأداة التنفيذية لتحويل نتائج التقويم الذاتي والاستبيانات إلى إجراءات تطويرية محددة بجدول زمني.",
                            points = 20L,
                            difficulty = "easy"
                        ),
                        QuizQuestion(
                            quizId = q1Id,
                            questionText = "موقف تطبيقي: لاحظ طالب تمريض أثناء التدريب الإكلينيكي نقصًا في شرح خطوات قائمة مهارات محددة قبل التقييم العملي. ما التصرف الداعم للجودة؟",
                            questionType = "scenario",
                            options = listOf(
                                "نقل الملاحظة بأسلوب مهني للمشرف الإكلينيكي أو المرشد الأكاديمي وتدوينها في استبيان التقييم",
                                "الامتناع عن حضور التدريب العملي نهائيًا",
                                "تجاهل الموقف وعدم إخبار أحد"
                            ),
                            correctAnswer = "نقل الملاحظة بأسلوب مهني للمشرف الإكلينيكي أو المرشد الأكاديمي وتدوينها في استبيان التقييم",
                            explanation = "التواصل الأكاديمي البناء واستيفاء استبيانات التقييم يمكّنان وحدة الجودة والقسم العلمي من تحسين التدريب العملي فورًا.",
                            points = 20L,
                            difficulty = "medium"
                        )
                    )
                    questions.forEach { activityRepo.saveQuizQuestion(q1Id, it) }
                    seededCount++
                }
            }

            // 7. Seed Starter Team Challenge if empty
            val teamSnap = db.collection("team_challenges").limit(1).get().await()
            if (teamSnap.isEmpty) {
                activityRepo.saveTeamChallenge(
                    TeamChallenge(
                        title = "تحدي الفرق: سفراء الجودة بكلية التمريض",
                        teamName = "فريق التميز التمريضي – جامعة الفيوم",
                        topicCategory = "ثقافة الجودة",
                        targetScore = 500L,
                        active = true
                    )
                )
                seededCount++
            }

            Result.success("تمت تهيئة $seededCount عنصرًا أساسيًا بنجاح.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
