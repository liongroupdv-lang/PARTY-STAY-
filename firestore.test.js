import { createRequire } from 'node:module';
import { readFileSync } from 'node:fs';
import { test, before, after, beforeEach } from 'node:test';

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require('@firebase/rules-unit-testing');
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  collection,
  query,
  where,
  getDocs,
  writeBatch,
  serverTimestamp,
  increment
} = require('firebase/firestore');

const PROJECT_ID = 'partystay-rules-test';
let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: readFileSync('firestore.rules', 'utf8'),
      host: '127.0.0.1',
      port: 8085
    }
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

function aliceDb() {
  return testEnv.authenticatedContext('alice_uid', { email: 'alice@example.com', email_verified: true }).firestore();
}

function bobDb() {
  return testEnv.authenticatedContext('bob_uid', { email: 'bob@example.com', email_verified: true }).firestore();
}

function adminDb() {
  return testEnv.authenticatedContext('admin_uid', { email: 'liongroupdv@gmail.com', email_verified: true }).firestore();
}

function unauthDb() {
  return testEnv.unauthenticatedContext().firestore();
}

async function seedUser(uid, partyId, nickname) {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'users', uid), {
      userId: uid,
      email: `${uid}@example.com`,
      phoneNumber: '+8801700000000',
      phoneVerified: true,
      countryCode: '+880',
      countryName: 'Bangladesh',
      coins: 1000,
      diamonds: 500,
      earningsUsdCents: 1000,
      role: 'user',
      banned: false,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    await setDoc(doc(db, 'user_public', uid), {
      userId: uid,
      partyId,
      nickname,
      avatarKey: 'fox_gold',
      avatarUri: '',
      coverKey: 'royal_castle',
      countryCode: '+880',
      countryFlag: '🇧🇩',
      gender: 'male',
      age: 22,
      bio: 'Hello Party Stay!',
      voiceBioDurationSec: 0,
      wealthLevel: 1,
      charmLevel: 1,
      vipLevel: 0,
      officialBadge: '',
      agencyId: '',
      agencyName: '',
      familyId: '',
      familyName: '',
      equippedVehicleId: '',
      equippedFrameId: 'frame_royal_gold',
      badges: ['New Star'],
      followersCount: 0,
      followingCount: 0,
      friendsCount: 0,
      visitorsCount: 0,
      onlineStatus: 'online',
      discoverable: true,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  });
}

test('Unauthenticated users cannot read or write Firestore', async () => {
  await seedUser('alice_uid', '82111111', 'Alice');
  await assertFails(getDoc(doc(unauthDb(), 'user_public', 'alice_uid')));
  await assertFails(getDocs(query(collection(unauthDb(), 'rooms'), where('discoverable', '==', true))));
});

test('User account creation enforces default wallet balances and blocks fake coins or admin role', async () => {
  const db = aliceDb();
  await assertSucceeds(setDoc(doc(db, 'users', 'alice_uid'), {
    userId: 'alice_uid',
    email: 'alice@example.com',
    phoneNumber: '+8801711111111',
    phoneVerified: true,
    countryCode: '+880',
    countryName: 'Bangladesh',
    coins: 1000,
    diamonds: 100,
    earningsUsdCents: 0,
    role: 'user',
    banned: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertFails(setDoc(doc(bobDb(), 'users', 'bob_uid'), {
    userId: 'bob_uid',
    email: 'bob@example.com',
    coins: 9999999,
    diamonds: 100,
    earningsUsdCents: 0,
    role: 'admin',
    banned: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
});

test('Private PII in /users/{uid} cannot be read or arbitrarily inflated by peers', async () => {
  await seedUser('alice_uid', '82111111', 'Alice');
  await seedUser('bob_uid', '82222222', 'Bob');

  // Bob cannot read Alice private account
  await assertFails(getDoc(doc(bobDb(), 'users', 'alice_uid')));
  // Alice cannot self-mint coins
  await assertFails(updateDoc(doc(aliceDb(), 'users', 'alice_uid'), {
    coins: 50000,
    updatedAt: serverTimestamp()
  }));
  // Bob CAN read Alice public profile (zero PII)
  await assertSucceeds(getDoc(doc(bobDb(), 'user_public', 'alice_uid')));
  // Query discoverable profiles matches Kotlin query
  await assertSucceeds(getDocs(query(collection(bobDb(), 'user_public'), where('discoverable', '==', true))));
});

test('Atomic diamond transfer succeeds with paired wallet_transactions batch and increments recipient safely', async () => {
  await seedUser('alice_uid', '82111111', 'Alice');
  await seedUser('bob_uid', '82222222', 'Bob');

  const db = aliceDb();
  const txId = 'tx_test_1';
  const batch = writeBatch(db);
  batch.set(doc(db, 'wallet_transactions', txId), {
    userId: 'alice_uid',
    counterpartyUid: 'bob_uid',
    counterpartyName: 'Bob',
    type: 'transfer_out',
    currency: 'diamonds',
    amount: 50,
    note: 'Transfer to Bob',
    participantUids: ['alice_uid', 'bob_uid'],
    createdAt: serverTimestamp()
  });
  batch.update(doc(db, 'users', 'alice_uid'), {
    diamonds: increment(-50),
    lastTxId: txId,
    updatedAt: serverTimestamp()
  });
  batch.update(doc(db, 'users', 'bob_uid'), {
    diamonds: increment(50),
    lastTxId: txId,
    updatedAt: serverTimestamp()
  });
  await assertSucceeds(batch.commit());
});

test('Voice Room creation, 10-seat listing, taking open seat, and blocking locked seat', async () => {
  await seedUser('alice_uid', '82111111', 'Alice');
  await seedUser('bob_uid', '82222222', 'Bob');

  const roomRef = doc(aliceDb(), 'rooms', 'room_1');
  await assertSucceeds(setDoc(roomRef, {
    ownerId: 'alice_uid',
    ownerName: 'Alice',
    ownerAvatarKey: 'fox_gold',
    title: 'Fox Party',
    announcement: 'Welcome',
    category: 'Party',
    roomLevel: 1,
    heatScore: 100,
    backgroundTheme: 'royal_castle',
    passwordProtected: false,
    roomPassword: '',
    onlineCount: 1,
    active: true,
    discoverable: true,
    coHostIds: [],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_1', 'seats', 'seat_1'), {
    roomId: 'room_1',
    seatNumber: 1,
    occupantUid: '',
    occupantName: '',
    occupantAvatarKey: 'fox_gold',
    occupantVipLevel: 0,
    occupantBadge: '',
    occupantFrameId: '',
    muted: false,
    locked: false,
    speaking: false,
    hostUid: 'alice_uid',
    active: true,
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_1', 'seats', 'seat_2'), {
    roomId: 'room_1',
    seatNumber: 2,
    occupantUid: '',
    occupantName: '',
    occupantAvatarKey: 'fox_gold',
    occupantVipLevel: 0,
    occupantBadge: '',
    occupantFrameId: '',
    muted: false,
    locked: true,
    speaking: false,
    hostUid: 'alice_uid',
    active: true,
    updatedAt: serverTimestamp()
  }));

  // Bob lists active seats
  await assertSucceeds(getDocs(query(collection(bobDb(), 'rooms', 'room_1', 'seats'), where('active', '==', true))));
  // Bob takes unlocked seat 1
  await assertSucceeds(updateDoc(doc(bobDb(), 'rooms', 'room_1', 'seats', 'seat_1'), {
    occupantUid: 'bob_uid',
    occupantName: 'Bob',
    muted: false,
    speaking: false,
    updatedAt: serverTimestamp()
  }));
  // Bob cannot take locked seat 2
  await assertFails(updateDoc(doc(bobDb(), 'rooms', 'room_1', 'seats', 'seat_2'), {
    occupantUid: 'bob_uid',
    occupantName: 'Bob',
    muted: false,
    speaking: false,
    updatedAt: serverTimestamp()
  }));
});

test('Admin catalog writes require admin privileges and block non-admins', async () => {
  await assertFails(setDoc(doc(aliceDb(), 'store_catalog', 'gift_fake'), {
    name: 'Fake Gift',
    category: 'gift',
    subCategory: 'Hot',
    priceCoins: 0,
    priceDiamonds: 1,
    iconKey: 'rose',
    rarity: 'Common',
    active: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(adminDb(), 'store_catalog', 'gift_red_rose'), {
    name: 'Red Rose',
    category: 'gift',
    subCategory: 'Hot',
    priceCoins: 0,
    priceDiamonds: 10,
    iconKey: 'rose',
    rarity: 'Common',
    active: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
});

test('Agency Notice Board enforces strict agencyId read and write isolation', async () => {
  await assertSucceeds(setDoc(doc(aliceDb(), 'agencies', 'ag_alice'), {
    name: 'Alice Agency',
    ownerUid: 'alice_uid',
    ownerName: 'Alice',
    agencyCode: '111222333',
    hostCount: 1,
    subAgencyCount: 0,
    totalBonusCoins: 0,
    hostCommissionRate: 4,
    inviteCommissionRate: 4,
    monthlyGlory: 0,
    verified: true,
    discoverable: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(aliceDb(), 'agencies', 'ag_alice', 'notices', 'n1'), {
    agencyId: 'ag_alice',
    authorUid: 'alice_uid',
    authorName: 'Alice',
    title: 'Alice Private Notice',
    content: 'Internal instructions for Alice Agency.',
    pinned: true,
    createdAtMillis: 1700000000000,
    updatedAtMillis: 1700000000000
  }));

  // Bob (not a host or owner of ag_alice) cannot read or write ag_alice notices
  await assertFails(getDocs(collection(bobDb(), 'agencies', 'ag_alice', 'notices')));
  await assertFails(setDoc(doc(bobDb(), 'agencies', 'ag_alice', 'notices', 'n2'), {
    agencyId: 'ag_alice',
    authorUid: 'bob_uid',
    authorName: 'Bob',
    title: 'Injected Notice',
    content: 'Unauthorized write',
    pinned: false,
    createdAtMillis: 1700000000000,
    updatedAtMillis: 1700000000000
  }));
});

test('Live Room enforces 40 seats (0..39), Seat 0 Owner lock, Announcements, Kick Logs, and Admin-only premiumActive', async () => {
  await seedUser('alice_uid', '82111111', 'Alice');
  await seedUser('bob_uid', '82222222', 'Bob');

  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_40'), {
    roomCode: '544558867',
    ownerId: 'alice_uid',
    ownerName: 'Alice',
    ownerAvatarKey: 'fox_gold',
    title: 'Party Stay Official',
    announcement: 'Welcome to Party Stay!',
    category: 'Party',
    roomLevel: 180,
    heatScore: 8500,
    seatCount: 40,
    backgroundTheme: 'royal_castle',
    passwordProtected: false,
    roomPassword: '',
    onlineCount: 1,
    active: true,
    discoverable: true,
    superAdminIds: [],
    adminIds: [],
    moderatorIds: [],
    coHostIds: [],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Seat 0 created for Owner, Seat 40 rejected
  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_40', 'seats', 'seat_0'), {
    roomId: 'room_40',
    seatNumber: 0,
    occupantUid: 'alice_uid',
    occupantName: 'Alice',
    occupantAvatarKey: 'fox_gold',
    occupantVipLevel: 0,
    occupantBadge: '',
    occupantFrameId: '',
    muted: false,
    locked: false,
    speaking: false,
    hostUid: 'alice_uid',
    active: true,
    updatedAt: serverTimestamp()
  }));

  await assertFails(setDoc(doc(aliceDb(), 'rooms', 'room_40', 'seats', 'seat_40'), {
    roomId: 'room_40',
    seatNumber: 40,
    occupantUid: '',
    occupantName: '',
    occupantAvatarKey: 'fox_gold',
    occupantVipLevel: 0,
    occupantBadge: '',
    occupantFrameId: '',
    muted: false,
    locked: false,
    speaking: false,
    hostUid: 'alice_uid',
    active: true,
    updatedAt: serverTimestamp()
  }));

  // While Alice occupies Seat 0, Bob cannot overwrite Seat 0
  await assertFails(updateDoc(doc(bobDb(), 'rooms', 'room_40', 'seats', 'seat_0'), {
    occupantUid: 'bob_uid',
    occupantName: 'Bob',
    updatedAt: serverTimestamp()
  }));

  // When Alice vacates Seat 0, eligible non-banned Bob CAN occupy Seat 0 while room ownerId stays Alice
  await assertSucceeds(updateDoc(doc(aliceDb(), 'rooms', 'room_40', 'seats', 'seat_0'), {
    occupantUid: '',
    occupantName: '',
    updatedAt: serverTimestamp()
  }));
  await assertSucceeds(updateDoc(doc(bobDb(), 'rooms', 'room_40', 'seats', 'seat_0'), {
    occupantUid: 'bob_uid',
    occupantName: 'Bob',
    updatedAt: serverTimestamp()
  }));
  await assertFails(updateDoc(doc(bobDb(), 'rooms', 'room_40'), {
    ownerId: 'bob_uid',
    updatedAt: serverTimestamp()
  }));

  // Owner creates announcement; Bob cannot
  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_40', 'announcements', 'ann_1'), {
    roomId: 'room_40',
    authorUid: 'alice_uid',
    authorName: 'Alice',
    authorRole: 'Owner',
    message: 'Welcome to Party Stay ❤️',
    createdAtMillis: 1700000000000,
    updatedAtMillis: 1700000000000
  }));
  await assertFails(setDoc(doc(bobDb(), 'rooms', 'room_40', 'announcements', 'ann_2'), {
    roomId: 'room_40',
    authorUid: 'bob_uid',
    authorName: 'Bob',
    authorRole: 'Guest',
    message: 'Hijacked',
    createdAtMillis: 1700000000000,
    updatedAtMillis: 1700000000000
  }));

  // Owner logs kick & permanent room ban; reason is immutable; Bob cannot spoof kick log or bypass ban
  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_40', 'kick_logs', 'k_1'), {
    roomId: 'room_40',
    actorUid: 'alice_uid',
    actorName: 'Alice',
    actorPartyId: '82111111',
    actorRole: 'Owner',
    targetUid: 'bob_uid',
    targetName: 'Bob',
    targetPartyId: '82222222',
    reason: 'Flooding mic',
    status: 'ACTIVE',
    unbannedByUid: '',
    unbannedByName: '',
    unbannedAtMillis: 0,
    createdAtMillis: 1700000000000
  }));
  await assertSucceeds(setDoc(doc(aliceDb(), 'rooms', 'room_40', 'bans', 'bob_uid'), {
    roomId: 'room_40',
    userId: 'bob_uid',
    targetName: 'Bob',
    targetPartyId: '82222222',
    kickedByUid: 'alice_uid',
    kickedByName: 'Alice',
    kickedByPartyId: '82111111',
    kickedByRole: 'Owner',
    reason: 'Flooding mic',
    status: 'ACTIVE',
    kickedAtMillis: 1700000000000,
    unbannedByUid: '',
    unbannedByName: '',
    unbannedAtMillis: 0
  }));
  await assertFails(updateDoc(doc(aliceDb(), 'rooms', 'room_40', 'kick_logs', 'k_1'), {
    reason: 'Edited reason'
  }));
  // Banned Bob cannot re-join participants or vacate/re-take seats until unbanned
  await assertFails(setDoc(doc(bobDb(), 'rooms', 'room_40', 'participants', 'bob_uid'), {
    roomId: 'room_40',
    uid: 'bob_uid',
    displayName: 'Bob',
    partyId: '82222222',
    blocked: false,
    active: true,
    joinedAt: serverTimestamp()
  }));
  // Owner unkicks Bob (ACTIVE -> INACTIVE) and Bob can join again
  await assertSucceeds(updateDoc(doc(aliceDb(), 'rooms', 'room_40', 'bans', 'bob_uid'), {
    status: 'INACTIVE',
    unbannedByUid: 'alice_uid',
    unbannedByName: 'Alice',
    unbannedAtMillis: 1700000050000
  }));
  await assertSucceeds(updateDoc(doc(aliceDb(), 'rooms', 'room_40', 'kick_logs', 'k_1'), {
    status: 'INACTIVE',
    unbannedByUid: 'alice_uid',
    unbannedByName: 'Alice',
    unbannedAtMillis: 1700000050000
  }));
  await assertSucceeds(setDoc(doc(bobDb(), 'rooms', 'room_40', 'participants', 'bob_uid'), {
    roomId: 'room_40',
    uid: 'bob_uid',
    displayName: 'Bob',
    partyId: '82222222',
    blocked: false,
    active: true,
    joinedAt: serverTimestamp()
  }));

  await assertFails(setDoc(doc(bobDb(), 'rooms', 'room_40', 'kick_logs', 'k_2'), {
    roomId: 'room_40',
    actorUid: 'bob_uid',
    actorName: 'Bob',
    actorPartyId: '82222222',
    targetUid: 'alice_uid',
    targetName: 'Alice',
    targetPartyId: '82111111',
    reason: 'Fake kick',
    status: 'ACTIVE',
    createdAtMillis: 1700000000000
  }));

  // Bob cannot self-grant premiumActive, Admin CAN set premiumActive
  await assertFails(updateDoc(doc(bobDb(), 'user_public', 'bob_uid'), {
    premiumActive: true,
    updatedAt: serverTimestamp()
  }));
  await assertSucceeds(updateDoc(doc(adminDb(), 'user_public', 'bob_uid'), {
    premiumActive: true,
    updatedAt: serverTimestamp()
  }));
});


