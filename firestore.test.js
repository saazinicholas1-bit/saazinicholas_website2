const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_educator_123";
const BOB_UID = "bob_educator_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validUserProfile(uid) {
  const ts = pastTimestamp(10000);
  return {
    userId: uid,
    displayName: "Tr. Herbert Musoke",
    email: "musoke@kampalahigh.ac.ug",
    lastSyncSummary: "Synced 24 learners & 96 grades",
    syncedStudentsCount: 24,
    syncedRecordsCount: 96,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validStudentPayload(uid, includePhoto = true) {
  const ts = pastTimestamp(10000);
  const payload = {
    userId: uid,
    localId: 1,
    lin: "UG-2026-S2-001",
    fullName: "Kato Ivan Mukasa",
    gender: "Male",
    classLevel: "S.2",
    stream: "North",
    schoolLevel: "SECONDARY",
    guardianName: "Mukasa Charles",
    guardianContact: "+256 772 441122",
    combinationCode: "",
    principalSubjects: "",
    subsidiarySubjects: "General Paper, Subsidiary ICT",
    createdAt: ts,
    updatedAt: ts,
  };
  if (includePhoto) {
    payload.photoUri = "drawable/img_learner_avatar_boy";
  }
  return payload;
}

function validSubjectPayload(uid) {
  const ts = pastTimestamp(10000);
  return {
    userId: uid,
    localId: 10,
    code: "MTC-S",
    name: "Mathematics",
    schoolLevel: "SECONDARY",
    coreSubject: true,
    principalSubject: false,
    subsidiarySubject: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validAoIPayload(uid) {
  const ts = pastTimestamp(10000);
  return {
    userId: uid,
    localId: 101,
    studentLocalId: 1,
    studentLin: "UG-2026-S2-001",
    subjectLocalId: 10,
    subjectCode: "MTC-S",
    subjectSchoolLevel: "SECONDARY",
    term: "TERM_1",
    year: 2026,
    topicTitle: "Investigating Water Purification Techniques",
    genericSkill: "Critical Thinking & Reasoning",
    scoreOutOf3: 2.8,
    teacherRemarks: "Strong analytical application.",
    dateMillis: Date.now() - 20000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validExamPayload(uid) {
  const ts = pastTimestamp(10000);
  return {
    userId: uid,
    localId: 201,
    studentLocalId: 1,
    studentLin: "UG-2026-S2-001",
    subjectLocalId: 10,
    subjectCode: "MTC-S",
    subjectSchoolLevel: "SECONDARY",
    term: "TERM_1",
    year: 2026,
    examType: "EOT",
    marksObtained: 84.5,
    totalMarks: 100.0,
    dateMillis: Date.now() - 20000,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validGradingConfigPayload(uid) {
  const ts = pastTimestamp(10000);
  return {
    userId: uid,
    secondaryAoiWeightPercent: 20.0,
    secondaryExamWeightPercent: 80.0,
    secondaryProjectWeightPercent: 0.0,
    secondaryLevel3MinScore: 2.5,
    secondaryLevel2MinScore: 1.5,
    secondaryPassThresholdPercent: 50.0,
    primaryBotWeightPercent: 15.0,
    primaryMotWeightPercent: 15.0,
    primaryEotWeightPercent: 70.0,
    primaryD1Min: 90.0,
    primaryD2Min: 80.0,
    primaryC3Min: 70.0,
    primaryC4Min: 60.0,
    primaryC5Min: 55.0,
    primaryC6Min: 50.0,
    primaryP7Min: 45.0,
    primaryP8Min: 40.0,
    primaryPassThresholdPercent: 50.0,
    presetName: "MoES / NCDC Standard",
    updatedBy: "Tr. Herbert Musoke",
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated user cannot read or write any cloud sync collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("aoi_records").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("exam_records").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("students").doc("UG-2026-S2-001").set(validStudentPayload(ALICE_UID))
  );
});

test("Authenticated owner can create, update, list, and delete student profiles and sync metadata", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Create root sync profile
  await assertSucceeds(userRef.set(validUserProfile(ALICE_UID)));

  // Create student with photoUri and without photoUri
  const stu1Ref = userRef.collection("students").doc("UG-2026-S2-001");
  const stu2Ref = userRef.collection("students").doc("UG-2026-S2-002");
  await assertSucceeds(stu1Ref.set(validStudentPayload(ALICE_UID, true)));
  await assertSucceeds(stu2Ref.set(validStudentPayload(ALICE_UID, false)));

  // Partial update preserving immutable createdAt & userId
  await assertSucceeds(
    stu1Ref.update({
      fullName: "Kato Ivan Mukasa Jr.",
      classLevel: "S.3",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Owner list queries succeed (including empty grading_configs subcollection)
  await assertSucceeds(userRef.collection("students").get());
  await assertSucceeds(userRef.collection("grading_configs").get());

  // Delete succeeds
  await assertSucceeds(stu2Ref.delete());
});

test("Authenticated owner can create and update subjects, AoI grades, exam grades, and grading configs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  const subjectRef = userRef.collection("subjects").doc("SECONDARY_MTC-S");
  await assertSucceeds(subjectRef.set(validSubjectPayload(ALICE_UID)));
  await assertSucceeds(subjectRef.update({ name: "Mathematics (NCDC)", updatedAt: pastTimestamp(1000) }));

  const aoiRef = userRef.collection("aoi_records").doc("aoi_UG-2026-S2-001_MTC-S_TERM_1_2026_101");
  await assertSucceeds(aoiRef.set(validAoIPayload(ALICE_UID)));
  await assertSucceeds(aoiRef.update({ scoreOutOf3: 3.0, updatedAt: pastTimestamp(1000) }));

  const examRef = userRef.collection("exam_records").doc("exam_UG-2026-S2-001_MTC-S_TERM_1_2026_EOT_201");
  await assertSucceeds(examRef.set(validExamPayload(ALICE_UID)));
  await assertSucceeds(examRef.update({ marksObtained: 88.0, updatedAt: pastTimestamp(1000) }));

  const configRef = userRef.collection("grading_configs").doc("default");
  await assertSucceeds(configRef.set(validGradingConfigPayload(ALICE_UID)));
  await assertSucceeds(
    configRef.update({
      secondaryAoiWeightPercent: 30.0,
      secondaryExamWeightPercent: 70.0,
      updatedAt: pastTimestamp(1000),
    })
  );

  // List subcollections
  await assertSucceeds(userRef.collection("subjects").get());
  await assertSucceeds(userRef.collection("aoi_records").get());
  await assertSucceeds(userRef.collection("exam_records").get());
  await assertSucceeds(userRef.collection("grading_configs").get());
});

test("Cross-user isolation blocks Bob from reading, listing, or modifying Alice's cloud data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    const aliceRef = adminDb.collection("users").doc(ALICE_UID);
    await aliceRef.set(validUserProfile(ALICE_UID));
    await aliceRef.collection("students").doc("UG-2026-S2-001").set(validStudentPayload(ALICE_UID));
    await aliceRef.collection("exam_records").doc("exam_1").set(validExamPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceByBob = bobDb.collection("users").doc(ALICE_UID);

  await assertFails(aliceByBob.get());
  await assertFails(aliceByBob.collection("students").get());
  await assertFails(aliceByBob.collection("students").doc("UG-2026-S2-001").get());
  await assertFails(aliceByBob.collection("students").doc("UG-2026-S2-001").update({ fullName: "Hijacked" }));
  await assertFails(aliceByBob.collection("exam_records").doc("exam_1").delete());
  await assertFails(aliceByBob.collection("students").doc("injected_stu").set(validStudentPayload(BOB_UID)));
});

test("Security rules reject @DocumentId ghost fields, immutable mutation, future timestamps, and out-of-range grades", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // 1. Reject extra ghost key / @DocumentId key
  const withGhost = { ...validStudentPayload(ALICE_UID), docId: "UG-2026-S2-001", isVerified: true };
  await assertFails(userRef.collection("students").doc("stu_ghost").set(withGhost));

  // 2. Reject invalid schoolLevel enum
  const badEnum = { ...validStudentPayload(ALICE_UID), schoolLevel: "UNIVERSITY" };
  await assertFails(userRef.collection("students").doc("stu_bad_enum").set(badEnum));

  // 3. Reject out-of-bounds AoI score (> 3.0)
  const badAoI = { ...validAoIPayload(ALICE_UID), scoreOutOf3: 4.5 };
  await assertFails(userRef.collection("aoi_records").doc("aoi_bad_score").set(badAoI));

  // 4. Reject out-of-bounds Exam marks (> 100)
  const badExam = { ...validExamPayload(ALICE_UID), marksObtained: 120.0 };
  await assertFails(userRef.collection("exam_records").doc("exam_bad_score").set(badExam));

  // 5. Reject future timestamp (clock skew tamper test)
  const futurePayload = {
    ...validStudentPayload(ALICE_UID),
    createdAt: new Date(Date.now() + 60000),
    updatedAt: new Date(Date.now() + 60000),
  };
  await assertFails(userRef.collection("students").doc("stu_future").set(futurePayload));

  // 6. Reject immutable createdAt / userId modification on update
  const stuRef = userRef.collection("students").doc("UG-2026-S2-001");
  await assertSucceeds(stuRef.set(validStudentPayload(ALICE_UID)));
  await assertFails(
    stuRef.update({
      createdAt: pastTimestamp(500),
      updatedAt: pastTimestamp(500),
    })
  );
  await assertFails(
    stuRef.update({
      userId: BOB_UID,
      updatedAt: pastTimestamp(500),
    })
  );
});
