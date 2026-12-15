const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pavilion_123";
const BOB_UID = "bob_pavilion_456";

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

function validCareerPayload(uid, ts) {
  return {
    userId: uid,
    playerName: "Aarav Sharma",
    nationality: "India",
    role: "ALL_ROUNDER",
    battingHand: "RIGHT",
    bowlingStyle: "MEDIUM_PACE",
    currentClub: "Mumbai XI Academy",
    nationalTeamId: "ind",
    seasonYear: 1,
    age: 19,
    battingSkill: 63,
    bowlingSkill: 62,
    fieldingSkill: 65,
    stamina: 70,
    xpPoints: 150,
    matchesPlayed: 0,
    runsScored: 0,
    wicketsTaken: 0,
    centuries: 0,
    fiveWicketHauls: 0,
    morale: 78,
    reputation: 25,
    contractLeague: "Club & Domestic Trials",
    status: "ACTIVE",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTournamentPayload(uid, ts) {
  return {
    userId: uid,
    competitionId: "icc_t20_wc",
    title: "ICC Men's T20 World Cup",
    category: "ICC_TROPHY",
    format: "T20",
    selectedTeamId: "ind",
    currentRound: 1,
    totalRounds: 5,
    userWins: 0,
    userLosses: 0,
    userPoints: 0,
    leaderTeamId: "ind",
    status: "ACTIVE",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTrophyPayload(uid, ts) {
  return {
    userId: uid,
    competitionId: "icc_t20_wc",
    title: "ICC Men's T20 World Cup",
    category: "ICC_TROPHY",
    format: "T20",
    wonWithTeam: "India",
    winCount: 1,
    lastWonYear: 2026,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPreferencesPayload(uid, ts) {
  return {
    userId: uid,
    language: "EN",
    difficulty: "PRO",
    aiCommentaryEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: denied across all user-scoped collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 5000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("careers").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("careers").doc("c1").set(validCareerPayload(ALICE_UID, ts))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tournaments").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("trophies").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences").get());
});

test("Careers: Kotlin create, partial update, validation bounds, and RETIRED terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const careerRef = aliceDb.collection("users").doc(ALICE_UID).collection("careers").doc("career_1");

  // Valid create matching CareerProfile.toCreateMap()
  await assertSucceeds(careerRef.set(validCareerPayload(ALICE_UID, created)));

  // List query matching CricketRepository.observeCareers()
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("careers").get());

  // Valid partial update matching PavilionViewModel.upgradeCareerSkill & recordMatchCompletion
  await assertSucceeds(
    careerRef.update({
      battingSkill: 65,
      xpPoints: 50,
      matchesPlayed: 1,
      runsScored: 74,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Reject immutable createdAt / userId tampering
  await assertFails(
    careerRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    careerRef.update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId `id` leaked into map or future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("careers").doc("career_2").set({
      id: "career_2",
      ...validCareerPayload(ALICE_UID, created),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("careers").doc("career_3").set(
      validCareerPayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Transition to RETIRED succeeds, then subsequent mutations fail
  await assertSucceeds(
    careerRef.update({
      status: "RETIRED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    careerRef.update({
      xpPoints: 999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Tournaments: create without championTeamId, advance & complete, then reject edits after COMPLETED", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const tourRef = aliceDb.collection("users").doc(ALICE_UID).collection("tournaments").doc("tour_1");

  await assertSucceeds(tourRef.set(validTournamentPayload(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tournaments").get());

  // Complete tournament matching CricketRepository.updateTournament()
  await assertSucceeds(
    tourRef.update({
      currentRound: 5,
      userWins: 4,
      userLosses: 1,
      userPoints: 8,
      leaderTeamId: "ind",
      status: "COMPLETED",
      championTeamId: "ind",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal lock rejects updates once COMPLETED
  await assertFails(
    tourRef.update({
      userWins: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Trophies & Preferences: create and partial updates match Kotlin repositories", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const trophyRef = aliceDb.collection("users").doc(ALICE_UID).collection("trophies").doc("icc_t20_wc");
  await assertSucceeds(trophyRef.set(validTrophyPayload(ALICE_UID, created)));
  await assertSucceeds(
    trophyRef.update({
      wonWithTeam: "Mumbai Indians",
      winCount: 2,
      lastWonYear: 2026,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const prefsRef = aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("preferences");
  await assertSucceeds(prefsRef.set(validPreferencesPayload(ALICE_UID, created)));
  await assertSucceeds(
    prefsRef.update({
      language: "HI",
      difficulty: "LEGEND",
      aiCommentaryEnabled: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid language code
  await assertFails(
    prefsRef.update({
      language: "FR",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read or modify Bob's data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobDb = ctx.firestore();
    await bobDb.collection("users").doc(BOB_UID).collection("careers").doc("b_car").set(validCareerPayload(BOB_UID, created));
    await bobDb.collection("users").doc(BOB_UID).collection("trophies").doc("b_trp").set(validTrophyPayload(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("careers").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("careers").doc("b_car").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("careers").doc("b_car").update({
      xpPoints: 500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("trophies").doc("b_trp").delete());
});
