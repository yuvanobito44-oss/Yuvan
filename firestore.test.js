const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast(msAgo = 1000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users are denied on all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").where("discoverable", "==", true).get());
  await assertFails(db.collection("posts").where("visibility", "==", "public").get());
  await assertFails(db.collection("stories").where("visibility", "==", "public").get());
  await assertFails(db.collection("conversations").where("participantIds", "array-contains", ALICE_UID).get());
});

test("User profile create/update & private PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice_vibe",
      displayName: "Alice",
      bio: "Midnight photography",
      avatarPreset: "magenta",
      discoverable: true,
      verified: false,
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject self-verified privilege escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verified: true,
      updatedAt: nowPast(1000),
    })
  );

  // Reject writing PII ghost field on public profile
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "bob_vibe",
      displayName: "Bob",
      bio: "Sound designer",
      email: "bob@example.com",
      discoverable: true,
      verified: false,
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Private PII doc allowed for owner, denied for other users
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("account").set({
      userId: ALICE_UID,
      email: "alice@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("account").get()
  );

  // Bob can increment Alice's followersCount by +1 only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).update({
      followersCount: 1,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      followersCount: 99,
      updatedAt: nowPast(200),
    })
  );

  // Filtered discoverable list succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("users").where("discoverable", "==", true).get());
  await assertFails(aliceDb.collection("users").get());
});

test("Posts, likes, comments & query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(10000);

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_vibe",
      authorAvatarPreset: "magenta",
      caption: "Late night rain in Shibuya",
      location: "Tokyo",
      mediaType: "PHOTO",
      mediaPreset: "cyber_city",
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject extra @DocumentId `id` field
  await assertFails(
    aliceDb.collection("posts").doc("post_2").set({
      id: "post_2",
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_vibe",
      caption: "Invalid id field",
      mediaType: "PHOTO",
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("posts").doc("post_future").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "alice_vibe",
      caption: "Future",
      mediaType: "PHOTO",
      visibility: "public",
      likesCount: 0,
      commentsCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Query alignment: public visibility filter succeeds, unfiltered fails
  await assertSucceeds(bobDb.collection("posts").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("posts").get());

  // Bob likes Alice's post
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("liked").doc("post_1").set({
      userId: BOB_UID,
      postId: "post_1",
      createdAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: nowPast(900),
    })
  );

  // Bob cannot delete Alice's post or edit caption
  await assertFails(bobDb.collection("posts").doc("post_1").delete());
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      caption: "Hacked",
      updatedAt: nowPast(800),
    })
  );

  // Bob comments on Alice's post
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob",
      authorHandle: "bob_vibe",
      authorAvatarPreset: "cyan",
      text: "Unreal atmosphere!",
      visibility: "public",
      createdAt: nowPast(500),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      commentsCount: 1,
      updatedAt: nowPast(400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").collection("comments").where("visibility", "==", "public").get()
  );
});

test("Direct messages are isolated strictly to participants", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = nowPast(5000);
  const convId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("conversations").doc(convId).set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      participantHandles: { [ALICE_UID]: "alice_vibe", [BOB_UID]: "bob_vibe" },
      lastMessage: "Hey!",
      lastSenderId: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc(convId).collection("messages").doc("m_1").set({
      participantIds: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      text: "Hey!",
      createdAt: ts,
    })
  );

  // Bob can query conversation and messages
  await assertSucceeds(
    bobDb.collection("conversations").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("conversations").doc(convId).collection("messages").where("participantIds", "array-contains", BOB_UID).get()
  );

  // Charlie cannot read Alice/Bob's conversation or message, list unfiltered, or write into it
  await assertFails(charlieDb.collection("conversations").doc(convId).get());
  await assertFails(
    charlieDb.collection("conversations").doc(convId).collection("messages").doc("m_1").get()
  );
  await assertFails(
    charlieDb.collection("conversations").doc(convId).collection("messages").get()
  );
  await assertFails(
    charlieDb.collection("conversations").doc(convId).collection("messages").doc("m_spoof").set({
      participantIds: [ALICE_UID, BOB_UID],
      senderId: CHARLIE_UID,
      text: "Intruder!",
      createdAt: ts,
    })
  );
});

test("Notifications inbox allows actor create and recipient read/mark-read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(2000);

  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").set({
      recipientId: ALICE_UID,
      actorId: BOB_UID,
      actorName: "Bob",
      actorHandle: "bob_vibe",
      type: "LIKE",
      summary: "liked your post",
      targetId: "post_1",
      read: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read Alice's inbox
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );

  // Alice can read & mark read
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n_1").update({
      read: true,
      updatedAt: nowPast(500),
    })
  );
});
