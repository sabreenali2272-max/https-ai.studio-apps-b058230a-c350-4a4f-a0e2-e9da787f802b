package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AcademicRole
import com.example.data.model.AdminMember
import com.example.data.model.AmbassadorLevels
import com.example.data.model.Announcement
import com.example.data.model.AuditLog
import com.example.data.model.DocumentChunk
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QaUnitInfo
import com.example.data.model.QualityTopic
import com.example.data.model.UserProfile
import com.example.data.rag.DocumentParserAndRag
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

class KnowledgeRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول أولًا.")

    private fun requireAdminName(): String =
        auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.email
            ?: "المسؤولة الإدارية"

    // --- User Profile & Admin Status ---

    suspend fun ensureUserProfile(preferredRole: AcademicRole): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("غير مسجل"))
        val uid = user.uid
        val userDoc = db.collection("users").document(uid)
        val leaderDoc = db.collection("leaderboard").document(uid)
        return try {
            val existing = userDoc.get().await()
            val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "مستخدم Q-BOT"
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to (user.email ?: ""),
                    "academicRole" to preferredRole.code,
                    "points" to 0L,
                    "level" to 1L,
                    "quizzesCompleted" to 0L,
                    "lessonsCompleted" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDoc.set(payload).await()
                leaderDoc.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "academicRole" to preferredRole.code,
                        "points" to 0L,
                        "level" to 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (!leaderDoc.get().await().exists()) {
                val pts = existing.getLong("points") ?: 0L
                val lvl = existing.getLong("level") ?: 1L
                val role = existing.getString("academicRole") ?: preferredRole.code
                leaderDoc.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "academicRole" to role,
                        "points" to pts,
                        "level" to lvl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDoc.path)
            Result.failure(e)
        }
    }

    suspend fun updateAcademicRole(role: AcademicRole): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "academicRole" to role.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "academicRole" to role.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    fun observeCurrentUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.isEmailVerified && user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    fun observeAdmins(): Flow<List<AdminMember>> =
        db.collection("admins").snapshots().map { snap ->
            snap.toObjects(AdminMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> =
        db.collection("users").snapshots().map { snap ->
            snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    suspend fun addAdminMember(uid: String, email: String, displayName: String): Result<Unit> {
        val adminUid = requireUserId()
        val cleanUid = uid.trim()
        if (!VALID_ID_REGEX.matches(cleanUid)) {
            return Result.failure(IllegalArgumentException("معرّف المستخدم غير صالح."))
        }
        return try {
            db.collection("admins").document(cleanUid).set(
                mapOf(
                    "uid" to cleanUid,
                    "email" to email.trim(),
                    "displayName" to displayName.trim().ifBlank { email.trim() },
                    "addedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog("CREATE", "ADMIN", displayName, "إضافة مسؤول جديد: $email", mapOf("uid" to cleanUid, "email" to email))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "admins/$cleanUid")
            Result.failure(e)
        }
    }

    suspend fun removeAdminMember(uid: String, displayName: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("admins").document(uid).delete().await()
            recordAuditLog("DELETE", "ADMIN", displayName, "إزالة صلاحية مسؤول", mapOf("uid" to uid))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "admins/$uid")
            Result.failure(e)
        }
    }

    // --- Topics ---

    fun observeTopics(): Flow<List<QualityTopic>> =
        db.collection("topics").snapshots().map { snap ->
            snap.toObjects(QualityTopic::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.requestCount }
        }

    suspend fun saveTopic(topic: QualityTopic): Result<Unit> {
        val uid = requireUserId()
        val isNew = topic.id.isBlank()
        val docRef = if (isNew) db.collection("topics").document() else db.collection("topics").document(topic.id)
        return try {
            if (isNew) {
                val payload = mapOf(
                    "title" to topic.title.trim(),
                    "category" to topic.category.trim(),
                    "officialInfo" to topic.officialInfo.trim(),
                    "simplifiedExplanation" to topic.simplifiedExplanation.trim(),
                    "referenceSource" to topic.referenceSource.trim(),
                    "requestCount" to 0L,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                recordAuditLog("CREATE", "TOPIC", topic.title, "إضافة موضوع جودة جديد", payload)
            } else {
                val updates = mapOf(
                    "title" to topic.title.trim(),
                    "category" to topic.category.trim(),
                    "officialInfo" to topic.officialInfo.trim(),
                    "simplifiedExplanation" to topic.simplifiedExplanation.trim(),
                    "referenceSource" to topic.referenceSource.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                recordAuditLog("UPDATE", "TOPIC", topic.title, "تعديل موضوع جودة", updates)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTopic(topic: QualityTopic): Result<Unit> {
        return try {
            requireUserId()
            db.collection("topics").document(topic.id).delete().await()
            recordAuditLog("DELETE", "TOPIC", topic.title, "حذف موضوع جودة", mapOf("title" to topic.title, "category" to topic.category))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "topics/${topic.id}")
            Result.failure(e)
        }
    }

    suspend fun incrementTopicRequestCount(topicId: String) {
        if (topicId.isBlank() || auth.currentUser == null) return
        try {
            db.collection("topics").document(topicId).update(
                mapOf(
                    "requestCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Non-critical analytics increment
        }
    }

    // --- Q&A Entries ---

    fun observeQaEntries(): Flow<List<QaEntry>> =
        db.collection("qa_entries").snapshots().map { snap ->
            snap.toObjects(QaEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.askCount }
        }

    suspend fun saveQaEntry(entry: QaEntry): Result<Unit> {
        val uid = requireUserId()
        val isNew = entry.id.isBlank()
        val docRef = if (isNew) db.collection("qa_entries").document() else db.collection("qa_entries").document(entry.id)
        return try {
            if (isNew) {
                val payload = mapOf(
                    "question" to entry.question.trim(),
                    "answer" to entry.answer.trim(),
                    "topicCategory" to entry.topicCategory.trim(),
                    "referenceSource" to entry.referenceSource.trim(),
                    "askCount" to 0L,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                recordAuditLog("CREATE", "QA", entry.question, "إضافة سؤال وجواب جديد", payload)
            } else {
                val updates = mapOf(
                    "question" to entry.question.trim(),
                    "answer" to entry.answer.trim(),
                    "topicCategory" to entry.topicCategory.trim(),
                    "referenceSource" to entry.referenceSource.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                recordAuditLog("UPDATE", "QA", entry.question, "تعديل سؤال وجواب", updates)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteQaEntry(entry: QaEntry): Result<Unit> {
        return try {
            requireUserId()
            db.collection("qa_entries").document(entry.id).delete().await()
            recordAuditLog("DELETE", "QA", entry.question, "حذف سؤال وجواب", mapOf("question" to entry.question))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "qa_entries/${entry.id}")
            Result.failure(e)
        }
    }

    suspend fun incrementQaAskCount(entryId: String) {
        if (entryId.isBlank() || auth.currentUser == null) return
        try {
            db.collection("qa_entries").document(entryId).update(
                mapOf(
                    "askCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    // --- Announcements ---

    fun observeAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements").snapshots().map { snap ->
            snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun saveAnnouncement(announcement: Announcement): Result<Unit> {
        val uid = requireUserId()
        val isNew = announcement.id.isBlank()
        val docRef = if (isNew) db.collection("announcements").document() else db.collection("announcements").document(announcement.id)
        return try {
            if (isNew) {
                val payload = mapOf(
                    "title" to announcement.title.trim(),
                    "body" to announcement.body.trim(),
                    "priority" to announcement.priority,
                    "active" to announcement.active,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                recordAuditLog("CREATE", "ANNOUNCEMENT", announcement.title, "إضافة إعلان جديد", payload)
            } else {
                val updates = mapOf(
                    "title" to announcement.title.trim(),
                    "body" to announcement.body.trim(),
                    "priority" to announcement.priority,
                    "active" to announcement.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                recordAuditLog("UPDATE", "ANNOUNCEMENT", announcement.title, "تعديل إعلان", updates)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcement: Announcement): Result<Unit> {
        return try {
            requireUserId()
            db.collection("announcements").document(announcement.id).delete().await()
            recordAuditLog("DELETE", "ANNOUNCEMENT", announcement.title, "حذف إعلان", mapOf("title" to announcement.title))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "announcements/${announcement.id}")
            Result.failure(e)
        }
    }

    // --- Smart Quality Library Documents & RAG Chunks ---

    fun observeDocuments(): Flow<List<LibraryDocument>> =
        db.collection("documents").snapshots().map { snap ->
            snap.toObjects(LibraryDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun fetchChunksForDocuments(docIds: List<String>): List<DocumentChunk> {
        val result = mutableListOf<DocumentChunk>()
        for (docId in docIds.take(15)) {
            try {
                val snap = db.collection("documents").document(docId)
                    .collection("chunks")
                    .get()
                    .await()
                result.addAll(snap.toObjects(DocumentChunk::class.java))
            } catch (_: Exception) {
            }
        }
        return result.sortedBy { it.chunkIndex }
    }

    suspend fun fetchDocumentFullText(docId: String): String {
        return try {
            val snap = db.collection("documents").document(docId)
                .collection("chunks")
                .get()
                .await()
            snap.toObjects(DocumentChunk::class.java)
                .sortedBy { it.chunkIndex }
                .joinToString("\n\n") { it.content }
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun saveDocumentWithChunks(
        existingDocId: String?,
        title: String,
        issuer: String,
        issueYear: String,
        category: String,
        description: String,
        fileName: String,
        fileType: String,
        fullText: String
    ): Result<Unit> {
        val uid = requireUserId()
        val isNew = existingDocId.isNullOrBlank()
        val docRef = if (isNew) db.collection("documents").document() else db.collection("documents").document(existingDocId!!)
        val chunksList = DocumentParserAndRag.chunkText(fullText)
        val preview = fullText.trim().take(4500)

        return try {
            if (isNew) {
                val payload = mapOf(
                    "title" to title.trim(),
                    "issuer" to issuer.trim(),
                    "issueYear" to issueYear.trim(),
                    "category" to category.trim(),
                    "description" to description.trim(),
                    "fileName" to fileName.trim(),
                    "fileType" to fileType,
                    "chunkCount" to chunksList.size.toLong(),
                    "indexed" to chunksList.isNotEmpty(),
                    "contentPreview" to preview,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                // Remove old chunks when replacing or updating document text
                val oldChunks = docRef.collection("chunks").get().await()
                oldChunks.documents.forEach { it.reference.delete().await() }

                val updates = mapOf(
                    "title" to title.trim(),
                    "issuer" to issuer.trim(),
                    "issueYear" to issueYear.trim(),
                    "category" to category.trim(),
                    "description" to description.trim(),
                    "fileName" to fileName.trim(),
                    "fileType" to fileType,
                    "chunkCount" to chunksList.size.toLong(),
                    "indexed" to chunksList.isNotEmpty(),
                    "contentPreview" to preview,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }

            // Write new chunks for RAG retrieval
            chunksList.forEachIndexed { index, chunkText ->
                val chunkPayload = mapOf(
                    "docId" to docRef.id,
                    "docTitle" to title.trim(),
                    "issuer" to issuer.trim(),
                    "issueYear" to issueYear.trim(),
                    "chunkIndex" to index.toLong(),
                    "content" to chunkText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.collection("chunks").document("chunk_$index").set(chunkPayload).await()
            }

            recordAuditLog(
                if (isNew) "CREATE" else "UPDATE",
                "DOCUMENT",
                title,
                if (isNew) "إضافة وثيقة جديدة وفهرستها (${chunksList.size} فقرة)" else "تحديث/استبدال وثيقة وإعادة فهرستها (${chunksList.size} فقرة)",
                mapOf("title" to title, "issuer" to issuer, "issueYear" to issueYear, "category" to category, "chunks" to chunksList.size)
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(doc: LibraryDocument): Result<Unit> {
        return try {
            requireUserId()
            val docRef = db.collection("documents").document(doc.id)
            val oldChunks = docRef.collection("chunks").get().await()
            oldChunks.documents.forEach { it.reference.delete().await() }
            docRef.delete().await()
            recordAuditLog("DELETE", "DOCUMENT", doc.title, "حذف وثيقة من مكتبة الجودة", mapOf("title" to doc.title, "fileName" to doc.fileName))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "documents/${doc.id}")
            Result.failure(e)
        }
    }

    // --- Quality Assurance Unit Info ---

    fun observeQaUnitInfo(): Flow<QaUnitInfo?> =
        db.collection("qa_unit_info").document("main")
            .snapshots()
            .map { snap -> snap.toObject(QaUnitInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    suspend fun saveQaUnitInfo(info: QaUnitInfo): Result<Unit> {
        val uid = requireUserId()
        return try {
            val payload = mapOf(
                "mission" to info.mission.trim(),
                "vision" to info.vision.trim(),
                "objectives" to info.objectives.filter { it.isNotBlank() },
                "responsibilities" to info.responsibilities.filter { it.isNotBlank() },
                "cultureRole" to info.cultureRole.trim(),
                "studentRole" to info.studentRole.trim(),
                "participationImportance" to info.participationImportance.trim(),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("qa_unit_info").document("main").set(payload).await()
            recordAuditLog("UPDATE", "QA_UNIT", "صفحة وحدة ضمان الجودة", "تحديث بيانات وحدة ضمان الجودة", payload)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "qa_unit_info/main")
            Result.failure(e)
        }
    }

    // --- Audit Logs & Backups ---

    fun observeAuditLogs(): Flow<List<AuditLog>> = flow {
        emitAll(
            db.collection("audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    throw error
                }
        )
    }

    suspend fun recordAuditLog(
        actionType: String,
        entityType: String,
        entityTitle: String,
        details: String,
        snapshotData: Map<String, Any?>
    ) {
        val uid = auth.currentUser?.uid ?: return
        try {
            val json = JSONObject(snapshotData.mapValues { it.value?.toString() ?: "" }).toString()
            db.collection("audit_logs").document().set(
                mapOf(
                    "adminUid" to uid,
                    "adminName" to requireAdminName(),
                    "actionType" to actionType,
                    "entityType" to entityType,
                    "entityTitle" to entityTitle.take(240),
                    "details" to details.take(1900),
                    "snapshotJson" to json.take(90000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    suspend fun awardPointsToCurrentUser(pointsDelta: Long, isQuiz: Boolean = false, isLesson: Boolean = false): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("غير مسجل"))
        val uid = user.uid
        return try {
            val userDoc = db.collection("users").document(uid)
            val snap = userDoc.get().await()
            val currentPoints = snap.getLong("points") ?: 0L
            val newPoints = currentPoints + pointsDelta
            val newLevel = AmbassadorLevels.levelForPoints(newPoints.toInt()).toLong()

            val updates = mutableMapOf<String, Any>(
                "points" to newPoints,
                "level" to newLevel,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isQuiz) {
                updates["quizzesCompleted"] = (snap.getLong("quizzesCompleted") ?: 0L) + 1L
            }
            if (isLesson) {
                updates["lessonsCompleted"] = (snap.getLong("lessonsCompleted") ?: 0L) + 1L
            }
            userDoc.update(updates).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "points" to newPoints,
                    "level" to newLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    companion object {
        const val PRIMARY_ADMIN_EMAIL = "sabreenali2272@gmail.com"
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")
    }
}
