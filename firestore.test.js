const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hero_1";
const BOB_UID = "bob_hero_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validHeroPayload(uid, ts) {
  return {
    userId: uid,
    heroName: "Luneth",
    jobId: "onion_knight",
    level: 1,
    xp: 0,
    gil: 250,
    statPoints: 3,
    skillPoints: 2,
    strStat: 10,
    agiStat: 10,
    vitStat: 10,
    intStat: 10,
    sprStat: 10,
    currentHp: 140,
    currentMp: 45,
    mapX: 5,
    mapY: 9,
    storyChapter: 1,
    soloPartyMode: false,
    equippedWeaponId: "bronze_sword",
    equippedArmorId: "traveler_tunic",
    equippedAccessoryId: "wind_charm",
    unlockedJobs: ["onion_knight", "warrior", "monk", "white_mage", "black_mage"],
    jobLevels: { onion_knight: 1 },
    skillRanks: { blade_flurry: 1, crystal_spark: 1 },
    equippedSkillIds: ["blade_flurry", "crystal_spark"],
    inventory: { bronze_sword: 1, potion: 5, iron_ore: 4 },
    gearTiers: {},
    gearElements: {},
    activeQuests: ["q_ur_goblins", "q_first_forge"],
    completedQuests: [],
    questProgress: {},
    weather: "CLEAR",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPartyPayload(hostUid, code, ts) {
  return {
    hostId: hostUid,
    roomCode: code,
    title: "Wind Raid",
    status: "LOBBY",
    memberUids: [hostUid],
    members: {
      [hostUid]: {
        heroName: "Luneth",
        jobId: "onion_knight",
        level: 3,
        hp: 160,
        maxHp: 160,
        mp: 50,
        maxMp: 50,
        ready: true,
      },
    },
    bossId: "djinn_gales",
    bossName: "Djinn of Gales",
    bossHp: 460,
    bossMaxHp: 460,
    weather: "CLEAR",
    turnCount: 0,
    lastEvent: "Luneth opened party!",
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied on users and parties", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, ts))
  );
  await assertFails(unauthDb.collection("parties").doc("WIND42").get());
  await assertFails(unauthDb.collection("parties").get());
});

test("Owner can create and partially update HeroSave; cross-user and ghost writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validHeroPayload(ALICE_UID, created))
  );

  // Partial update mirroring CrystalRepository.saveHeroProgress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      strStat: 12,
      statPoints: 1,
      mapX: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      gil: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt tamper denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Co-Op PartyRoom create, join, battle turn, and aligned list query succeed; unfiltered list fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 8000);

  await assertSucceeds(
    aliceDb.collection("parties").doc("WIND42").set(validPartyPayload(ALICE_UID, "WIND42", ts))
  );

  // Aligned list query succeeds
  await assertSucceeds(
    aliceDb.collection("parties").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Unfiltered list query denied
  await assertFails(aliceDb.collection("parties").get());

  // Bob joins room
  await assertSucceeds(
    bobDb.collection("parties").doc("WIND42").update({
      memberUids: [ALICE_UID, BOB_UID],
      members: {
        [ALICE_UID]: { heroName: "Luneth", jobId: "onion_knight", level: 3, hp: 160, maxHp: 160, mp: 50, maxMp: 50, ready: true },
        [BOB_UID]: { heroName: "Refia", jobId: "white_mage", level: 3, hp: 130, maxHp: 130, mp: 70, maxMp: 70, ready: false },
      },
      lastEvent: "Refia joined the party!",
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Host starts battle
  await assertSucceeds(
    aliceDb.collection("parties").doc("WIND42").update({
      status: "BATTLE",
      bossId: "djinn_gales",
      bossName: "Djinn of Gales",
      bossHp: 736,
      bossMaxHp: 736,
      weather: "THUNDERSTORM",
      turnCount: 0,
      lastEvent: "Battle begins!",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob executes co-op turn
  await assertSucceeds(
    bobDb.collection("parties").doc("WIND42").update({
      bossHp: 620,
      turnCount: 1,
      status: "BATTLE",
      lastEvent: "Refia struck for 116!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-host cannot disband/delete party
  await assertFails(bobDb.collection("parties").doc("WIND42").delete());
});
