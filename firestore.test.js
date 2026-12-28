const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_alice_123";
const STUDENT_B = "student_bob_456";
const ADMIN_UID = "admin_manjit_789";
const ADMIN_EMAIL = "manjitswami8@gmail.com";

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

test("Unauthenticated users cannot read or write student data or curriculum", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("boards").get());
  await assertFails(unauthDb.collection("users").doc(STUDENT_A).get());
  await assertFails(unauthDb.collection("subjects").get());
});

test("Student can create & partially update own profile; cannot read another student's profile", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_A, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(STUDENT_B, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).set({
      userId: STUDENT_A,
      displayName: "Alice Sharma",
      email: "alice@example.com",
      boardId: "cbse",
      classLevel: 10,
      medium: "English",
      selectedSubjectIds: ["cbse_c10_math", "cbse_c10_science"],
      dailyGoalMinutes: 45,
      streakDays: 3,
      darkThemeMode: "SYSTEM",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).update({
      classLevel: 11,
      dailyGoalMinutes: 60,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation must fail
  await assertFails(
    aliceDb.collection("users").doc(STUDENT_A).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read must fail
  await assertFails(bobDb.collection("users").doc(STUDENT_A).get());
  await assertFails(aliceDb.collection("users").get());
});

test("Student subcollections: progress, bookmarks, quiz_attempts, tutor_messages stay owner-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const bobDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).collection("progress").doc("cbse_c10_math_ch1").set({
      chapterId: "cbse_c10_math_ch1",
      subjectId: "cbse_c10_math",
      completed: true,
      masteryPercent: 100,
      timeSpentMinutes: 15,
      completedAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).collection("bookmarks").doc("cbse_c10_math_ch1").set({
      targetId: "cbse_c10_math_ch1",
      targetType: "CHAPTER",
      title: "Real Numbers",
      subjectName: "Mathematics",
      classLevel: 10,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).collection("quiz_attempts").doc("att_1").set({
      quizId: "cbse_c10_quiz_math",
      quizTitle: "Class 10 Mathematics Mastery Quiz",
      subjectId: "cbse_c10_math",
      score: 4,
      totalQuestions: 5,
      timeTakenSeconds: 120,
      passed: true,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).collection("tutor_messages").doc("msg_1").set({
      role: "user",
      text: "Explain quadratic equations",
      language: "en",
      createdAt: ts,
    })
  );

  // Owner list queries succeed
  await assertSucceeds(aliceDb.collection("users").doc(STUDENT_A).collection("progress").get());
  await assertSucceeds(aliceDb.collection("users").doc(STUDENT_A).collection("bookmarks").get());
  await assertSucceeds(aliceDb.collection("users").doc(STUDENT_A).collection("quiz_attempts").get());
  await assertSucceeds(aliceDb.collection("users").doc(STUDENT_A).collection("tutor_messages").get());

  // Cross-user list/read/write denied
  await assertFails(bobDb.collection("users").doc(STUDENT_A).collection("progress").get());
  await assertFails(bobDb.collection("users").doc(STUDENT_A).collection("tutor_messages").get());
});

test("Curriculum: regular students can read; only verified admins can write; unverified admin email spoof fails", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_A, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);

  const boardPayload = {
    name: "CBSE",
    code: "CBSE",
    description: "Central Board of Secondary Education",
    region: "National",
    officialUrl: "https://cbseacademic.nic.in/",
    verified: true,
    createdAt: ts,
    updatedAt: ts,
  };

  // Student and unverified email spoof MUST fail
  await assertFails(studentDb.collection("boards").doc("cbse").set(boardPayload));
  await assertFails(spoofAdminDb.collection("boards").doc("cbse").set(boardPayload));

  // Verified admin succeeds
  await assertSucceeds(adminDb.collection("boards").doc("cbse").set(boardPayload));
  await assertSucceeds(studentDb.collection("boards").doc("cbse").get());
  await assertSucceeds(studentDb.collection("boards").get());

  // Admin can publish chapter with https PDF; rejects non-https URL
  await assertFails(
    adminDb.collection("chapters").doc("ch_bad_url").set({
      subjectId: "cbse_c10_math",
      boardId: "cbse",
      classLevel: 10,
      chapterNumber: 1,
      title: "Real Numbers",
      summary: "Test chapter",
      pdfUrl: "javascript:alert(1)",
      contentStatus: "OFFICIAL_SYLLABUS",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("chapters").doc("cbse_c10_math_ch1").set({
      subjectId: "cbse_c10_math",
      boardId: "cbse",
      classLevel: 10,
      chapterNumber: 1,
      title: "Real Numbers",
      summary: "Fundamental Theorem of Arithmetic",
      pdfUrl: "https://ncert.nic.in/textbook.php",
      contentStatus: "OFFICIAL_SYLLABUS",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
