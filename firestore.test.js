const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_sabreen";
const ADMIN_EMAIL = "sabreenali2272@gmail.com";
const STUDENT_UID = "student_ali";
const OTHER_UID = "student_mona";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminCtx() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("topics").get());
  await assertFails(unauth.collection("documents").get());
  await assertFails(unauth.collection("users").doc(STUDENT_UID).get());
  await assertFails(
    unauth.collection("topics").doc("t1").set({
      title: "Hack",
      category: "Cat",
      officialInfo: "Info",
      simplifiedExplanation: "Exp",
      referenceSource: "Ref",
      requestCount: 0,
      createdBy: "x",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Email spoofing with email_verified=false cannot gain admin privileges", async () => {
  const spoofDb = spoofedAdminCtx().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("announcements").doc("ann1").set({
      title: "Fake Alert",
      body: "Spoofed",
      priority: "urgent",
      active: true,
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile PII isolation and valid owner CRUD", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID, { email: "ali@fayoum.edu.eg", email_verified: true }).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = adminCtx().firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "علي محمد",
      email: "ali@fayoum.edu.eg",
      academicRole: "student",
      points: 0,
      level: 1,
      quizzesCompleted: 0,
      lessonsCompleted: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Ghost field rejected
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Other student cannot read PII or list users
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(otherDb.collection("users").get());

  // Admin can read and list users
  await assertSucceeds(adminDb.collection("users").doc(STUDENT_UID).get());
  await assertSucceeds(adminDb.collection("users").get());
});

test("Admin can create/update/delete topics, documents, chunks, quizzes, and audit logs; student cannot", async () => {
  const adminDb = adminCtx().firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("topics").doc("topic_1").set({
      title: "مفهوم الجودة الشاملة",
      category: "ثقافة الجودة",
      officialInfo: "معلومات رسمية",
      simplifiedExplanation: "شرح مبسط مع مثال من كلية التمريض",
      referenceSource: "دليل NAQAAE 2024",
      requestCount: 0,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("documents").doc("doc_1").set({
      title: "دليل معايير التمريض",
      issuer: "الهيئة القومية لضمان جودة التعليم والاعتماد",
      issueYear: "2024",
      category: "أدلة قطاع التمريض",
      description: "وصف مختصر",
      fileName: "nursing_guide.pdf",
      fileType: "PDF",
      chunkCount: 1,
      indexed: true,
      contentPreview: "محتوى تجريبي",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("documents").doc("doc_1").collection("chunks").doc("chunk_0").set({
      docId: "doc_1",
      docTitle: "دليل معايير التمريض",
      issuer: "الهيئة القومية",
      issueYear: "2024",
      chunkIndex: 0,
      content: "نص الفقرة الأولى من الدليل.",
      createdAt: now,
    })
  );

  // Student can read topics and documents, and increment requestCount by 1
  await assertSucceeds(studentDb.collection("topics").get());
  await assertSucceeds(studentDb.collection("documents").get());
  await assertSucceeds(
    studentDb.collection("topics").doc("topic_1").update({
      requestCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Student CANNOT modify topic text, delete documents, or create quizzes
  await assertFails(
    studentDb.collection("topics").doc("topic_1").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(studentDb.collection("documents").doc("doc_1").delete());
  await assertFails(
    studentDb.collection("audit_logs").doc("log_1").set({
      adminUid: STUDENT_UID,
      adminName: "Student",
      actionType: "CREATE",
      entityType: "TOPIC",
      entityTitle: "X",
      details: "X",
      snapshotJson: "{}",
      createdAt: now,
    })
  );

  // Admin can write immutable audit log
  await assertSucceeds(
    adminDb.collection("audit_logs").doc("log_1").set({
      adminUid: ADMIN_UID,
      adminName: "د. صابرين علي عبد المجيد",
      actionType: "CREATE",
      entityType: "DOCUMENT",
      entityTitle: "دليل معايير التمريض",
      details: "إضافة وثيقة جديدة",
      snapshotJson: "{\"title\":\"دليل معايير التمريض\"}",
      createdAt: now,
    })
  );
  await assertFails(adminDb.collection("audit_logs").doc("log_1").delete());
});

test("Quiz attempts and chat sessions follow strict owner/admin query alignment", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = adminCtx().firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    studentDb.collection("quiz_attempts").doc("att_1").set({
      userId: STUDENT_UID,
      userName: "علي",
      quizId: "quiz_1",
      quizTitle: "اختبار الجودة",
      score: 80,
      maxScore: 100,
      percentage: 80,
      passed: true,
      createdAt: now,
    })
  );

  // Filtered query succeeds for owner
  await assertSucceeds(
    studentDb.collection("quiz_attempts").where("userId", "==", STUDENT_UID).get()
  );
  // Unfiltered query fails for non-admin
  await assertFails(studentDb.collection("quiz_attempts").get());
  // Cross-user read fails
  await assertFails(otherDb.collection("quiz_attempts").doc("att_1").get());
  // Admin unfiltered query succeeds for analytics
  await assertSucceeds(adminDb.collection("quiz_attempts").get());

  // Chat session + messages
  await assertSucceeds(
    studentDb.collection("chat_sessions").doc("sess_1").set({
      userId: STUDENT_UID,
      userName: "علي",
      firstQuestion: "ما هو الاعتماد البرامجي؟",
      topicMatched: "الاعتماد البرامجي",
      messageCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    studentDb.collection("chat_sessions").doc("sess_1").collection("messages").doc("msg_1").set({
      userId: STUDENT_UID,
      role: "user",
      content: "ما هو الاعتماد البرامجي؟",
      sourcesUsed: [],
      createdAt: now,
    })
  );
  await assertSucceeds(
    studentDb.collection("chat_sessions").doc("sess_1").collection("messages").where("userId", "==", STUDENT_UID).get()
  );
  await assertFails(
    otherDb.collection("chat_sessions").doc("sess_1").collection("messages").where("userId", "==", STUDENT_UID).get()
  );
});
