const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "raghuveerpai@gmail.com";
const ADMIN_UID = "admin_001";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function adminDb() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedAdminDb() {
  return testEnv.authenticatedContext("spoof_999", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("songs").where("isActive", "==", true).get());
  await assertFails(unauth.collection("categories").where("isActive", "==", true).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("notifications").get());
});

test("New user profile creation enforces USER role & ACTIVE status and blocks escalation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Valid Kotlin-aligned user profile creation
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      fullName: "Alice Devotee",
      email: "alice@example.com",
      mobile: "+919876543210",
      role: "USER",
      accountStatus: "ACTIVE",
      photoUrl: "",
      totalListeningSeconds: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-assigning ADMIN on create must fail
  await assertFails(
    alice.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      fullName: "Evil Admin",
      email: "evil@example.com",
      role: "ADMIN",
      accountStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Updating own role or accountStatus must fail
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Updating own fullName & mobile succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      fullName: "Alice Updated",
      mobile: "+919000000000",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("PII isolation: Bob cannot read Alice's profile or list all users", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const now = new Date(Date.now() - 5000);
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID, fullName: "Alice", email: "alice@example.com",
      role: "USER", accountStatus: "ACTIVE", createdAt: now, updatedAt: now,
    });
  });

  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());
  await assertSucceeds(adminDb().collection("users").get());
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const now = new Date(Date.now() - 2000);
  await assertFails(
    spoofedAdminDb().collection("categories").doc("cat_test").set({
      name: "Spoofed", language: "Sanskrit", isActive: true, displayOrder: 1,
      createdAt: now, updatedAt: now,
    })
  );
});

test("Admin manages categories & songs; regular users read active items and increment playCount by +1 only", async () => {
  const now = new Date(Date.now() - 5000);
  const adm = adminDb();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    adm.collection("categories").doc("cat_bhajan").set({
      name: "Hindi Bhajans", description: "Soulful bhajans", imageUrl: "",
      artworkKey: "bhajan", language: "Hindi", isActive: true, displayOrder: 1,
      createdAt: now, updatedAt: now,
    })
  );

  await assertSucceeds(
    adm.collection("songs").doc("song_1").set({
      title: "Sacred Tanpura", artist: "Naman Studio", album: "Peace",
      categoryIds: ["cat_bhajan"], language: "Instrumental", description: "Drone",
      coverImageUrl: "", artworkKey: "mandala", audioUrl: "https://example.com/a.mp3",
      audioStoragePath: "audio/song_1.mp3", durationSeconds: 120, lyrics: "Om",
      releaseDate: "2026-01-01", playCount: 10, isFeatured: true, isDailySong: true,
      isActive: true, isDemoPreview: false, createdAt: now, updatedAt: now,
    })
  );

  // Regular user cannot create songs or delete categories
  await assertFails(
    alice.collection("songs").doc("song_hack").set({
      title: "Hack", artist: "Bad", categoryIds: ["cat_bhajan"], language: "Hindi",
      playCount: 0, isFeatured: false, isDailySong: false, isActive: true,
      isDemoPreview: true, createdAt: now, updatedAt: now,
    })
  );
  await assertFails(alice.collection("categories").doc("cat_bhajan").delete());

  // Aligned active queries succeed; unfiltered queries fail for non-admin
  await assertSucceeds(alice.collection("categories").where("isActive", "==", true).get());
  await assertSucceeds(alice.collection("songs").where("isActive", "==", true).get());
  await assertFails(alice.collection("songs").get());

  // Play count +1 succeeds; +10 or title tampering fails
  await assertSucceeds(alice.collection("songs").doc("song_1").update({ playCount: 11 }));
  await assertFails(alice.collection("songs").doc("song_1").update({ playCount: 99 }));
  await assertFails(alice.collection("songs").doc("song_1").update({ title: "Hijacked" }));
});

test("Future timestamp and ghost field are rejected", async () => {
  const adm = adminDb();
  const future = new Date(Date.now() + 120000);
  await assertFails(
    adm.collection("categories").doc("cat_future").set({
      name: "Future", language: "Sanskrit", isActive: true, displayOrder: 1,
      createdAt: future, updatedAt: future,
    })
  );

  const now = new Date(Date.now() - 2000);
  await assertFails(
    adm.collection("categories").doc("cat_ghost").set({
      name: "Ghost", language: "Sanskrit", isActive: true, displayOrder: 1,
      ghostField: true, createdAt: now, updatedAt: now,
    })
  );
});

test("Favorites, playlists, and listening history are isolated to the owner", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("favorites").doc("song_1").set({
      songId: "song_1", createdAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("playlists").doc("pl_1").set({
      userId: ALICE_UID, name: "Morning Pooja", description: "Dawn prayers",
      songIds: ["song_1"], createdAt: now, updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("listeningHistory").doc("hist_1").set({
      userId: ALICE_UID, songId: "song_1", songTitle: "Sacred Tanpura",
      artist: "Naman Studio", listeningDurationSeconds: 45, playedAt: now,
    })
  );

  // Bob cannot read or mutate Alice's favorites, playlists, or history
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("playlists").doc("pl_1").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("listeningHistory").get());
});
