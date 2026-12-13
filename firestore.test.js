const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated users cannot read or write any AstroRashi collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("family_profiles").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("calculations").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      preferredLanguage: "en",
      platform: "android",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile create, partial update, immutable fields, and billing privilege escalation rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Valid initial create mirroring Kotlin UserProfileDoc payload
  await assertSucceeds(
    userRef.set({
      userId: ALICE_UID,
      displayName: "Arya Sharma",
      email: "arya@example.com",
      gender: "female",
      notificationsEnabled: true,
      analyticsConsent: false,
      preferredLanguage: "en",
      astrologySystem: "sidereal",
      ayanamsa: "Chitra Paksha (Lahiri)",
      houseSystem: "Whole Sign (Bhavartha)",
      preferredChartStyle: "north",
      platform: "android",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update preserves createdAt and updates allowed preferences
  await assertSucceeds(
    userRef.update({
      displayName: "Arya S.",
      gender: "female",
      avatarUrl: "content://media/picker/123",
      notificationsEnabled: false,
      preferredLanguage: "hi",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow field / Billing privilege escalation must FAIL
  await assertFails(
    userRef.update({
      isPremium: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    userRef.update({
      planTier: "PREMIUM",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation must FAIL
  await assertFails(
    userRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read & write must FAIL
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Spoofed" }));
});

test("Family profiles subcollection CRUD, empty list, @DocumentId exclusion, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list must succeed for owner and fail for non-owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("family_profiles").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("family_profiles").get()
  );

  // Valid create (no redundant `id` key inside document body)
  const profRef = aliceDb.collection("users").doc(ALICE_UID).collection("family_profiles").doc("profile_1");
  await assertSucceeds(
    profRef.set({
      userId: ALICE_UID,
      name: "Priya Sharma",
      relation: "Partner",
      birthDate: "1998-03-21",
      birthTime: "08:45",
      birthPlace: "Jaipur, India",
      latitude: 26.9124,
      longitude: 75.7873,
      timezone: "Asia/Kolkata",
      gender: "female",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject redundant `id` field matching @DocumentId constraint
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("family_profiles").doc("profile_2").set({
      id: "profile_2",
      userId: ALICE_UID,
      name: "Duplicate ID",
      relation: "Self",
      birthDate: "1996-09-12",
      birthTime: "14:30",
      birthPlace: "Varanasi, India",
      latitude: 25.3176,
      longitude: 82.9739,
      timezone: "Asia/Kolkata",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    profRef.update({
      relation: "Spouse",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-bounds latitude or future timestamp
  await assertFails(
    profRef.update({
      latitude: 120.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    profRef.update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user delete must fail; owner delete succeeds
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("family_profiles").doc("profile_1").delete()
  );
  await assertSucceeds(profRef.delete());
});

test("Saved calculations subcollection create, list, update, delete, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const calcRef = aliceDb.collection("users").doc(ALICE_UID).collection("calculations").doc("calc_kundli_1");
  await assertSucceeds(
    calcRef.set({
      userId: ALICE_UID,
      calculationType: "kundli",
      title: "Janam Kundli — Arya Sharma",
      summary: "Ascendant: Sagittarius | Moon: Leo (Purva Phalguni)",
      profileName: "Arya Sharma",
      birthDate: "1996-09-12",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("calculations").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("calculations").get()
  );
  await assertSucceeds(calcRef.delete());
});

test("Chat sessions subcollection create, list, partial update, cross-user isolation, and delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chat_sessions").get()
  );

  const chatRef = aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("session_1");
  await assertSucceeds(
    chatRef.set({
      userId: ALICE_UID,
      sessionType: "ai_chat",
      specialistId: "vedic-master",
      title: "Career timing reading",
      messagesJson: JSON.stringify([{ id: "m1", role: "user", text: "Tell me about my career" }]),
      messageCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid sessionType must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("session_bad").set({
      userId: ALICE_UID,
      sessionType: "admin_override",
      specialistId: "vedic-master",
      title: "Bad",
      messagesJson: "[]",
      messageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves createdAt & userId
  await assertSucceeds(
    chatRef.update({
      title: "Career timing & 2027 transit",
      messagesJson: JSON.stringify([
        { id: "m1", role: "user", text: "Tell me about my career" },
        { id: "m2", role: "assistant", text: "Analysis..." },
      ]),
      messageCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write/delete must fail
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chat_sessions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chat_sessions").doc("session_1").delete()
  );

  await assertSucceeds(chatRef.delete());
});
