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
const ADMIN_EMAIL = "karnajoydas@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("chats").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("listings").where("active", "==", true).get());
  await assertFails(unauthDb.collection("statuses").where("privacy", "==", "PUBLIC").get());
});

test("Users: owner create & partial update succeed; cross-user & ghost field writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav",
      bio: "Coffee & late night talks",
      gender: "Man",
      age: 25,
      city: "Bengaluru",
      relationshipStatus: "Single",
      interests: ["Music", "Travel"],
      avatarColorHex: "#7C3AED",
      onlineStatus: "Online",
      verified: false,
      showInMatchZone: true,
      allowAudioCalls: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update without verified escalation (including discovery/call toggles)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Updated bio",
      showInMatchZone: false,
      allowAudioCalls: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Self-verify escalation blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user write blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      bio: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Private settings PII isolation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      email: "aarav@example.com",
      chatLockPin: "1234",
      languageCode: "en",
      blockedUserIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("settings").get()
  );

  // Match Zone query alignment
  await assertSucceeds(
    bobDb.collection("users").where("relationshipStatus", "==", "Single").get()
  );
  await assertFails(bobDb.collection("users").get());
});

test("Chats and messages: member access succeeds; non-member access fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const now = new Date(Date.now() - 2000);
  const chatId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).set({
      memberUids: [ALICE_UID, BOB_UID],
      lastMessage: "Hey there!",
      lastMessageType: "TEXT",
      lastSenderId: ALICE_UID,
      pinnedBy: [],
      archivedBy: [],
      lockedBy: [],
      mutedBy: [],
      disappearingSeconds: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      text: "Hey there!",
      mediaType: "TEXT",
      forwarded: false,
      starredBy: [],
      deletedFor: [],
      deletedForEveryone: false,
      readBy: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_voice").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      text: "Voice note (0:14)",
      mediaType: "AUDIO",
      mediaLabel: "voice_1.m4a",
      mediaUrl: "file:///data/user/0/com.example/files/bondchat_media/voice_1.m4a",
      mediaDurationMs: 14000,
      forwarded: false,
      starredBy: [],
      deletedFor: [],
      deletedForEveryone: false,
      readBy: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").get()
  );
  await assertFails(
    charlieDb.collection("chats").doc(chatId).collection("messages").get()
  );

  // Multi-member group chat (3+ members) with groupChat, groupTitle, senderName
  const groupChatId = "group_weekend_crew";
  await assertSucceeds(
    aliceDb.collection("chats").doc(groupChatId).set({
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      groupChat: true,
      groupTitle: "Weekend Crew",
      lastMessage: "Hey everyone!",
      lastMessageType: "TEXT",
      lastSenderId: ALICE_UID,
      pinnedBy: [],
      archivedBy: [],
      lockedBy: [],
      mutedBy: [],
      disappearingSeconds: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc(groupChatId).collection("messages").doc("msg_grp_1").set({
      senderId: ALICE_UID,
      senderName: "Aarav",
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      text: "Welcome to Weekend Crew!",
      mediaType: "TEXT",
      forwarded: false,
      starredBy: [],
      deletedFor: [],
      deletedForEveryone: false,
      readBy: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    charlieDb.collection("chats").doc(groupChatId).collection("messages")
      .where("memberUids", "array-contains", "charlie_789").get()
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(groupChatId).collection("messages").doc("msg_poll_1").set({
      senderId: ALICE_UID,
      senderName: "Aarav",
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      text: "Where should we meet?",
      mediaType: "POLL",
      mediaLabel: "poll_json",
      forwarded: false,
      starredBy: [],
      deletedFor: [],
      deletedForEveryone: false,
      readBy: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(groupChatId).collection("media").doc("media_voice_1").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      mimeType: "audio/mp4",
      extension: "m4a",
      dataBase64: "AAAAFGZ0eXBNNEEg",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc(groupChatId).collection("media").doc("media_voice_1").get()
  );
  const outsiderDb = testEnv.authenticatedContext("outsider_000").firestore();
  await assertFails(
    outsiderDb.collection("chats").doc(groupChatId).get()
  );
  await assertFails(
    outsiderDb.collection("chats").doc(groupChatId).collection("media").doc("media_voice_1").get()
  );

  // Sender can edit own message with edited=true; non-sender cannot edit someone else's message
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").update({
      text: "Hey there! (edited)",
      edited: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").update({
      text: "Tampered text",
      edited: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Safe image media allowed; executable/SVG media blocked
  await assertSucceeds(
    aliceDb.collection("chats").doc(groupChatId).collection("media").doc("media_img_ok").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      mimeType: "image/jpeg",
      extension: "jpg",
      dataBase64: "/9j/4AAQSkZJRg==",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("chats").doc(groupChatId).collection("media").doc("media_exe_bad").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      mimeType: "application/x-msdownload",
      extension: "exe",
      dataBase64: "TVqQAAMAAAA=",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("chats").doc(groupChatId).collection("media").doc("media_svg_bad").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID, "charlie_789"],
      mimeType: "image/svg+xml",
      extension: "svg",
      dataBase64: "PHN2Zz48L3N2Zz4=",
      createdAt: now,
    })
  );
});

test("Companion listings, bookings terminal lock, and admin reports", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_1").set({
      sellerId: ALICE_UID,
      sellerName: "Ananya",
      title: "Weekend Cafe & Bookshop Companion",
      category: "Event Partner",
      city: "Mumbai",
      hourlyRateInr: 799,
      dailyRateInr: 4500,
      description: "Friendly conversation and event companion.",
      services: ["Cafe Meetup", "City Walk"],
      availability: "Weekends 4 PM - 9 PM",
      verified: false,
      rating: 4.9,
      reviewCount: 12,
      viewCount: 145,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Rent Hub property listing succeeds
  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_home_1").set({
      sellerId: ALICE_UID,
      sellerName: "Suman Roy",
      title: "Furnished 1BHK Flat",
      category: "Home & Rooms",
      city: "Agartala",
      hourlyRateInr: 12500,
      dailyRateInr: 25000,
      description: "Sunlit 1BHK in Krishnanagar with WiFi and AC.",
      services: ["WiFi", "AC", "Furnished"],
      availability: "Available Now",
      verified: true,
      rating: 4.8,
      reviewCount: 4,
      viewCount: 30,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Seller can pause/resume and update own listing, and query own listings even when paused
  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_1").update({
      active: false,
      hourlyRateInr: 899,
      updatedAt: new Date(Date.now() - 1500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("listings").where("sellerId", "==", ALICE_UID).get()
  );

  await assertSucceeds(
    bobDb.collection("bookings").doc("booking_1").set({
      listingId: "listing_1",
      listingTitle: "Weekend Cafe & Bookshop Companion",
      sellerId: ALICE_UID,
      sellerName: "Ananya",
      buyerId: BOB_UID,
      buyerName: "Kabir",
      dateLabel: "20 Dec 2026 • 5:00 PM",
      hours: 2,
      totalInr: 1598,
      advancePaidInr: 499,
      paymentMethod: "UPI",
      paymentRef: "UPI-9928172",
      status: "CONFIRMED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reschedule confirmed booking
  await assertSucceeds(
    bobDb.collection("bookings").doc("booking_1").update({
      dateLabel: "21 Dec 2026 • 7:00 PM",
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Mark booking COMPLETED
  await assertSucceeds(
    aliceDb.collection("bookings").doc("booking_1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Buyer submits rating, compliment chips, and review text on COMPLETED booking
  await assertSucceeds(
    bobDb.collection("bookings").doc("booking_1").update({
      reviewRating: 5,
      reviewCompliments: ["Great Listener", "Punctual", "Friendly"],
      reviewText: "Warm conversation and always on time!",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Terminal state lock: cannot revert COMPLETED to CANCELLED
  await assertFails(
    bobDb.collection("bookings").doc("booking_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Report creation & admin resolution
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_1").set({
      reporterId: BOB_UID,
      targetId: ALICE_UID,
      targetType: "USER",
      reason: "Verification check",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("reports").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("reports").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Friend requests: sender create, recipient accept, and third-party denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const now = new Date(Date.now() - 2000);
  const reqId = `${ALICE_UID}_${BOB_UID}`;

  await assertSucceeds(
    aliceDb.collection("friend_requests").doc(reqId).set({
      fromUserId: ALICE_UID,
      toUserId: BOB_UID,
      fromName: "Aarav",
      toName: "Ananya",
      fromCity: "Bengaluru",
      fromAge: 25,
      mutualCount: 3,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-participant denied
  await assertFails(
    charlieDb.collection("friend_requests").doc(reqId).get()
  );

  // Recipient can accept
  await assertSucceeds(
    bobDb.collection("friend_requests").doc(reqId).update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Statuses: video story with 24h expiresAt and contacts privacy succeeds; >45s duration fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const now = new Date(Date.now() - 2000);
  const expiresAt = new Date(Date.now() + 24 * 3600 * 1000);

  await assertSucceeds(
    aliceDb.collection("statuses").doc("vid_status_1").set({
      userId: ALICE_UID,
      authorName: "Aarav",
      content: "Sunset coffee reel",
      mediaType: "VIDEO",
      mediaUrl: "file:///data/user/0/com.example/files/bondchat_media/clip.mp4",
      mediaDurationMs: 22000,
      backgroundHex: "#7C3AED",
      privacy: "CONTACTS",
      allowedViewerIds: [BOB_UID],
      viewedBy: [],
      viewOnce: false,
      replyCount: 0,
      expiresAt,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Contact in allowedViewerIds can list; non-contact fails
  await assertSucceeds(
    bobDb.collection("statuses").where("allowedViewerIds", "array-contains", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("statuses").doc("vid_status_1").get()
  );

  // Video over 45s rejected
  await assertFails(
    aliceDb.collection("statuses").doc("vid_status_too_long").set({
      userId: ALICE_UID,
      authorName: "Aarav",
      content: "Too long clip",
      mediaType: "VIDEO",
      mediaUrl: "file:///clip.mp4",
      mediaDurationMs: 60000,
      backgroundHex: "#7C3AED",
      privacy: "PUBLIC",
      allowedViewerIds: [],
      viewedBy: [],
      viewOnce: false,
      replyCount: 0,
      expiresAt,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Calls: 1:1 WebRTC signaling lifecycle, ICE candidates, terminal lock, and third-party isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const now = new Date(Date.now() - 2000);
  const callId = "call_alice_bob_1";

  await assertSucceeds(
    aliceDb.collection("calls").doc(callId).set({
      callerId: ALICE_UID,
      callerName: "Aarav",
      receiverId: BOB_UID,
      receiverName: "Ananya",
      memberUids: [ALICE_UID, BOB_UID],
      offerSdp: "v=0\r\no=- 123 2 IN IP4 127.0.0.1\r\n",
      status: "RINGING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Caller adds offer ICE candidate
  await assertSucceeds(
    aliceDb.collection("calls").doc(callId).collection("offerCandidates").doc("cand_1").set({
      senderId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      sdpMid: "0",
      sdpMLineIndex: 0,
      candidate: "candidate:1 1 UDP 2122252543 192.168.1.2 50000 typ host",
      createdAt: now,
    })
  );

  // Receiver observes incoming ringing call
  await assertSucceeds(
    bobDb.collection("calls").where("receiverId", "==", BOB_UID).where("status", "==", "RINGING").get()
  );

  // Third-party denied
  await assertFails(charlieDb.collection("calls").doc(callId).get());
  await assertFails(charlieDb.collection("calls").doc(callId).collection("offerCandidates").get());

  // Receiver answers call
  await assertSucceeds(
    bobDb.collection("calls").doc(callId).update({
      answerSdp: "v=0\r\no=- 456 2 IN IP4 127.0.0.1\r\n",
      status: "ONGOING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Receiver adds answer ICE candidate
  await assertSucceeds(
    bobDb.collection("calls").doc(callId).collection("answerCandidates").doc("cand_2").set({
      senderId: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      sdpMid: "0",
      sdpMLineIndex: 0,
      candidate: "candidate:2 1 UDP 2122252543 192.168.1.3 50001 typ host",
      createdAt: new Date(Date.now() - 900),
    })
  );

  // Caller ends call
  await assertSucceeds(
    aliceDb.collection("calls").doc(callId).update({
      status: "ENDED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal lock prevents re-opening ENDED call
  await assertFails(
    bobDb.collection("calls").doc(callId).update({
      status: "ONGOING",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Call logs: participants can create and read call logs; non-participants are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("call_logs").doc("log_1").set({
      callerId: ALICE_UID,
      callerName: "Aarav",
      receiverId: BOB_UID,
      receiverName: "Ananya",
      memberUids: [ALICE_UID, BOB_UID],
      callType: "AUDIO",
      status: "COMPLETED",
      durationSec: 268,
      isCompanionCall: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("call_logs").where("memberUids", "array-contains", ALICE_UID).get()
  );

  await assertFails(charlieDb.collection("call_logs").doc("log_1").get());
});

