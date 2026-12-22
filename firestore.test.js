const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_guild_01";
const BOB_UID = "bob_guild_02";
const SCAMMER_UID = "scammer_uid_99";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validDerbyPayload(ownerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    ownerId,
    authorName: "Capitão Alice",
    guildName: "Tropa do Fogo",
    title: "Derby Semanal Squad Raiz",
    prizeLabel: "R$ 300 PIX",
    prizeValueCents: 30000,
    entryFeeLabel: "Grátis",
    mode: "DERBY",
    region: "BR",
    scheduleDate: "28/12/2026",
    scheduleTime: "20:00",
    platform: "DISCORD",
    registrationUrl: "https://discord.gg/tropadofogo",
    description: "Regras oficiais: sem emulador, pontuação LBFF.",
    visibility: "public",
    status: "OPEN",
    verifiedBadge: false,
    aiVerdict: "TRUSTED",
    aiRiskScore: 15,
    aiSummary: "Prêmio realista, inscrição gratuita e sem pedido de senha.",
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("verified_tournaments").where("verified", "==", true).get());
  await assertFails(unauthDb.collection("community_derbys").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("banned_alerts").where("status", "==", "BANNED").get());
  await assertFails(unauthDb.collection("organizer_bans").doc(SCAMMER_UID).get());
  await assertFails(unauthDb.collection("scam_reports").where("reporterId", "==", ALICE_UID).get());
});

test("Community derby create, AI fields, ban removal, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("community_derbys").doc("derby_alice").set(validDerbyPayload(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("community_derbys").doc("derby_spoof").set(
      validDerbyPayload(ALICE_UID, { verifiedBadge: true })
    )
  );
  await assertFails(
    aliceDb.collection("community_derbys").doc("derby_http").set(
      validDerbyPayload(ALICE_UID, { registrationUrl: "http://golpe.example/login" })
    )
  );
  await assertSucceeds(
    bobDb.collection("community_derbys").where("visibility", "==", "public").get()
  );
  await assertFails(bobDb.collection("community_derbys").get());
  await assertFails(
    bobDb.collection("community_derbys").doc("derby_alice").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Mark as BANNED and removed
  await assertSucceeds(
    aliceDb.collection("community_derbys").doc("derby_alice").update({
      status: "BANNED",
      visibility: "removed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Cannot reopen a BANNED tournament
  await assertFails(
    aliceDb.collection("community_derbys").doc("derby_alice").update({
      status: "OPEN",
      visibility: "public",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Permanent organizer ban blocks creating tournaments and cannot be deleted or edited", async () => {
  const scammerDb = testEnv.authenticatedContext(SCAMMER_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Can read own ban status even when absent
  await assertSucceeds(scammerDb.collection("organizer_bans").doc(SCAMMER_UID).get());

  // Record permanent ban
  await assertSucceeds(
    scammerDb.collection("organizer_bans").doc(SCAMMER_UID).set({
      userId: SCAMMER_UID,
      organizerName: "Fake Cup",
      bannedTournamentTitle: "Torneio 50K Grátis Senha",
      reason: "Pediu senha da conta Free Fire e taxa antecipada abusiva.",
      evidenceSummary: "Veredito IA: 96% de risco de golpe comprovado.",
      aiRiskScore: 96,
      status: "PERMANENT_BANNED",
      createdAt: now,
    })
  );

  // Scammer is PERMANENTLY blocked from creating new tournaments!
  await assertFails(
    scammerDb.collection("community_derbys").doc("derby_after_ban").set(validDerbyPayload(SCAMMER_UID))
  );

  // Scammer STILL CAN browse verified and public tournaments as a player!
  await assertSucceeds(
    scammerDb.collection("community_derbys").where("visibility", "==", "public").get()
  );
  await assertSucceeds(
    scammerDb.collection("verified_tournaments").where("verified", "==", true).get()
  );

  // Scammer cannot edit or delete their permanent ban
  await assertFails(
    scammerDb.collection("organizer_bans").doc(SCAMMER_UID).update({ status: "ACTIVE" })
  );
  await assertFails(
    scammerDb.collection("organizer_bans").doc(SCAMMER_UID).delete()
  );

  // Community can list banned organizers wall
  await assertSucceeds(
    aliceDb.collection("organizer_bans").where("status", "==", "PERMANENT_BANNED").get()
  );
  await assertFails(aliceDb.collection("organizer_bans").get());
});

test("Banned alerts wall requires high AI risk score and is immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Reject low-risk alert
  await assertFails(
    aliceDb.collection("banned_alerts").doc("alert_low").set({
      reporterId: ALICE_UID,
      tournamentName: "Torneio Normal",
      organizerName: "Org X",
      reason: "Apenas dúvida simples sobre horário.",
      aiRiskScore: 30,
      aiSummary: "Baixo risco identificado pela IA.",
      status: "BANNED",
      createdAt: now,
    })
  );

  // Valid high-risk confirmed scam alert
  await assertSucceeds(
    aliceDb.collection("banned_alerts").doc("alert_high").set({
      reporterId: ALICE_UID,
      tournamentName: "Copa PIX Fake 10K",
      organizerName: "Canal Golpista",
      suspiciousUrl: "https://golpe-fake.example",
      reason: "Prometeu R$ 10.000 cobrando R$ 80 antes e pediu senha da conta.",
      testimonial: "Paguei a taxa e fui bloqueado no grupo.",
      aiRiskScore: 95,
      aiSummary: "Múltiplos sinais críticos de golpe confirmados pela IA.",
      status: "BANNED",
      createdAt: now,
    })
  );

  // Other users can read public alerts wall with aligned query
  await assertSucceeds(
    bobDb.collection("banned_alerts").where("status", "==", "BANNED").get()
  );
  await assertFails(bobDb.collection("banned_alerts").get());
  await assertFails(aliceDb.collection("banned_alerts").doc("alert_high").delete());
});

test("Scam reports support AI analysis fields and remain reporter-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("scam_reports").doc("rep_ai_1").set({
      reporterId: ALICE_UID,
      tournamentName: "Copa Suspeita FF",
      organizerName: "Org Nova",
      suspiciousUrl: "https://suspeita.example",
      reason: "Cobrou inscrição cara e pediu login da conta.",
      hasProofImage: true,
      aiVerdict: "SCAM_PROVEN",
      aiRiskScore: 92,
      aiSummary: "Pedido de login social e taxa alta detectados na análise.",
      status: "BANNED_CONFIRMED",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("scam_reports").where("reporterId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("scam_reports").doc("rep_ai_1").get());
});
