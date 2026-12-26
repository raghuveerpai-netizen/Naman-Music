// Naman Music Admin Web Dashboard
// Uses the exact same Firebase project, named Firestore database, and Auth rules as the Android app.
// Paste your Firebase Web App credentials from Firebase Console -> Project Settings -> Your apps.

import { initializeApp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signOut,
} from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import {
  collection,
  deleteDoc,
  doc,
  getFirestore,
  onSnapshot,
  serverTimestamp,
  setDoc,
  updateDoc,
} from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";
import {
  getDownloadURL,
  getStorage,
  ref,
  uploadBytes,
} from "https://www.gstatic.com/firebasejs/11.1.0/firebase-storage.js";

const firebaseWebConfig = {
  // Replace with your Web App config from Firebase Console before deploying
  apiKey: "REPLACE_WITH_WEB_API_KEY",
  authDomain: "gen-lang-client-0707168950.firebaseapp.com",
  projectId: "gen-lang-client-0707168950",
  storageBucket: "gen-lang-client-0707168950.firebasestorage.app",
  appId: "REPLACE_WITH_WEB_APP_ID",
};

const DATABASE_ID = "ai-studio-android-namanmus-902c5147-09e6-4945-92aa-9945d6680a3b";

const app = initializeApp(firebaseWebConfig);
const auth = getAuth(app);
const db = getFirestore(app, DATABASE_ID);
const storage = getStorage(app);

const $ = (id) => document.getElementById(id);
let state = { songs: [], categories: [], collections: [], users: [], alerts: [] };
let unsubs = [];

function toast(msg) {
  const el = $("statusMsg");
  el.textContent = msg;
  el.classList.remove("hidden");
  setTimeout(() => el.classList.add("hidden"), 4000);
}

function makeRow(title, subtitle, actions = []) {
  const row = document.createElement("div");
  row.className = "row";
  const info = document.createElement("div");
  const strong = document.createElement("strong");
  strong.textContent = title;
  const sub = document.createElement("small");
  sub.textContent = subtitle;
  info.append(strong, sub);
  const act = document.createElement("div");
  act.className = "row-actions";
  actions.forEach((btn) => act.appendChild(btn));
  row.append(info, act);
  return row;
}

function makeBtn(label, cls, onClick) {
  const b = document.createElement("button");
  b.type = "button";
  b.className = `btn ${cls}`;
  b.textContent = label;
  b.addEventListener("click", onClick);
  return b;
}

function renderAll() {
  // Reports
  const totalPlays = state.songs.reduce((acc, s) => acc + (Number(s.playCount) || 0), 0);
  const totalSecs = state.users.reduce((acc, u) => acc + (Number(u.totalListeningSeconds) || 0), 0);
  const stats = [
    ["Users", state.users.length],
    ["Songs", state.songs.length],
    ["Categories", state.categories.length],
    ["Collections", state.collections.length],
    ["Total Plays", totalPlays],
    ["Listen Mins", Math.round(totalSecs / 60)],
  ];
  const grid = $("statsGrid");
  grid.replaceChildren(...stats.map(([label, val]) => {
    const c = document.createElement("div");
    c.className = "stat-card";
    const s = document.createElement("span");
    s.textContent = label;
    const v = document.createElement("strong");
    v.textContent = String(val);
    c.append(s, v);
    return c;
  }));

  const topSongs = [...state.songs].sort((a, b) => (b.playCount || 0) - (a.playCount || 0)).slice(0, 5);
  $("topSongsList").replaceChildren(...topSongs.map((s) =>
    makeRow(s.title, `${s.artist} • ${s.language} • ${s.playCount || 0} plays`),
  ));

  const topCats = state.categories.map((cat) => {
    const catSongs = state.songs.filter((s) => (s.categoryIds || []).includes(cat.id));
    return { name: cat.name, count: catSongs.length, plays: catSongs.reduce((a, s) => a + (s.playCount || 0), 0) };
  }).sort((a, b) => b.plays - a.plays).slice(0, 5);
  $("topCategoriesList").replaceChildren(...topCats.map((c) =>
    makeRow(c.name, `${c.count} songs • ${c.plays} plays`),
  ));

  // Songs
  $("songsTable").replaceChildren(...state.songs.map((s) =>
    makeRow(
      s.title,
      `${s.artist} • ${s.language} • ${s.audioUrl ? "Streaming Ready" : "Lyrics Preview"} • Active: ${s.isActive}`,
      [
        makeBtn(s.isActive ? "Deactivate" : "Activate", "btn-outline", () =>
          updateDoc(doc(db, "songs", s.id), { isActive: !s.isActive, updatedAt: serverTimestamp() })),
        makeBtn("Delete", "btn-danger", () => deleteDoc(doc(db, "songs", s.id))),
      ],
    ),
  ));

  // Categories
  $("categoriesTable").replaceChildren(...state.categories.map((c) =>
    makeRow(
      `${c.name} (${c.id})`,
      `${c.language} • Order ${c.displayOrder} • Active: ${c.isActive}`,
      [
        makeBtn(c.isActive ? "Hide" : "Show", "btn-outline", () =>
          updateDoc(doc(db, "categories", c.id), { isActive: !c.isActive, updatedAt: serverTimestamp() })),
        makeBtn("Delete", "btn-danger", () => deleteDoc(doc(db, "categories", c.id))),
      ],
    ),
  ));

  // Collections
  $("collectionsTable").replaceChildren(...state.collections.map((c) =>
    makeRow(
      c.title,
      `${c.type} • ${c.festivalName || "Curated"} • ${(c.songIds || []).length} songs • Published: ${c.isPublished}`,
      [
        makeBtn(c.isPublished ? "Unpublish" : "Publish", "btn-outline", () =>
          updateDoc(doc(db, "collections", c.id), { isPublished: !c.isPublished, updatedAt: serverTimestamp() })),
        makeBtn("Delete", "btn-danger", () => deleteDoc(doc(db, "collections", c.id))),
      ],
    ),
  ));

  // Users
  const q = ($("userSearch").value || "").toLowerCase();
  const filteredUsers = state.users.filter((u) =>
    !q || (u.fullName || "").toLowerCase().includes(q) || (u.email || "").toLowerCase().includes(q) || (u.mobile || "").toLowerCase().includes(q),
  );
  $("usersTable").replaceChildren(...filteredUsers.map((u) =>
    makeRow(
      `${u.fullName} (${u.role})`,
      `${u.email} • ${u.mobile || "No mobile"} • Status: ${u.accountStatus}`,
      [
        makeBtn(u.accountStatus === "ACTIVE" ? "Deactivate" : "Activate", "btn-outline", () =>
          updateDoc(doc(db, "users", u.id), {
            accountStatus: u.accountStatus === "ACTIVE" ? "INACTIVE" : "ACTIVE",
            updatedAt: serverTimestamp(),
          })),
      ],
    ),
  ));

  // Alerts
  $("alertsTable").replaceChildren(...state.alerts.map((n) =>
    makeRow(n.title, `${n.type} • ${n.targetAudience} — ${n.message}`, [
      makeBtn("Delete", "btn-danger", () => deleteDoc(doc(db, "notifications", n.id))),
    ]),
  ));
}

function attachListeners() {
  unsubs.forEach((fn) => fn());
  unsubs = [
    ["songs", "categories", "collections", "users", "notifications"].map((colName) =>
      onSnapshot(
        collection(db, colName),
        (snap) => {
          const key = colName === "notifications" ? "alerts" : colName;
          state[key] = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          renderAll();
        },
        (err) => toast(`Permission or load error on ${colName}: ${err.message}`),
      ),
    ),
  ].flat();
}

// Tabs
document.querySelectorAll(".tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab").forEach((t) => t.classList.remove("active"));
    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.add("hidden"));
    btn.classList.add("active");
    $(`tab-${btn.dataset.tab}`).classList.remove("hidden");
  });
});

$("userSearch").addEventListener("input", renderAll);

// Auth
$("signInBtn").addEventListener("click", async () => {
  try {
    await signInWithPopup(auth, new GoogleAuthProvider());
  } catch (err) {
    toast(`Sign-in error: ${err.message}`);
  }
});

$("signOutBtn").addEventListener("click", async () => {
  unsubs.forEach((fn) => fn());
  unsubs = [];
  await signOut(auth);
});

onAuthStateChanged(auth, (user) => {
  if (user) {
    $("signInBtn").classList.add("hidden");
    $("signOutBtn").classList.remove("hidden");
    $("adminBadge").textContent = user.email || user.uid;
    $("adminBadge").classList.remove("hidden");
    $("loginGate").classList.add("hidden");
    $("dashboard").classList.remove("hidden");
    attachListeners();
  } else {
    $("signInBtn").classList.remove("hidden");
    $("signOutBtn").classList.add("hidden");
    $("adminBadge").classList.add("hidden");
    $("loginGate").classList.remove("hidden");
    $("dashboard").classList.add("hidden");
  }
});

// Song upload & save (validates file type and size before Firebase Storage upload)
$("songForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const id = `song_${Date.now()}`;
    let audioUrl = $("songAudioUrl").value.trim();
    let audioStoragePath = "";
    let coverImageUrl = $("songCoverUrl").value.trim();

    const audioFile = $("songAudioFile").files[0];
    if (audioFile) {
      if (audioFile.size > 50 * 1024 * 1024) throw new Error("Audio file must be <= 50MB");
      const allowedAudio = ["audio/mpeg", "audio/mp3", "audio/wav", "audio/x-m4a", "audio/mp4"];
      if (!allowedAudio.includes(audioFile.type)) throw new Error("Unsupported audio format");
      audioStoragePath = `audio/${id}_${audioFile.name.replace(/[^a-zA-Z0-9._-]/g, "_")}`;
      const audioRef = ref(storage, audioStoragePath);
      await uploadBytes(audioRef, audioFile, { contentType: audioFile.type });
      audioUrl = await getDownloadURL(audioRef);
    }

    const coverFile = $("songCoverFile").files[0];
    if (coverFile) {
      if (coverFile.size > 5 * 1024 * 1024) throw new Error("Cover image must be <= 5MB");
      const allowedImg = ["image/jpeg", "image/png", "image/webp"];
      if (!allowedImg.includes(coverFile.type)) throw new Error("Unsupported image format");
      const coverPath = `covers/${id}_${coverFile.name.replace(/[^a-zA-Z0-9._-]/g, "_")}`;
      const coverRef = ref(storage, coverPath);
      await uploadBytes(coverRef, coverFile, { contentType: coverFile.type });
      coverImageUrl = await getDownloadURL(coverRef);
    }

    const categoryIds = $("songCategoryIds").value.split(",").map((s) => s.trim()).filter(Boolean).slice(0, 10);
    if (!categoryIds.length) throw new Error("Enter at least one category ID.");

    await setDoc(doc(db, "songs", id), {
      title: $("songTitle").value.trim(),
      artist: $("songArtist").value.trim(),
      album: $("songAlbum").value.trim(),
      categoryIds,
      language: $("songLanguage").value,
      description: $("songDescription").value.trim(),
      coverImageUrl,
      artworkKey: "hero",
      audioUrl,
      audioStoragePath,
      durationSeconds: Number($("songDuration").value || 0),
      lyrics: $("songLyrics").value,
      releaseDate: $("songReleaseDate").value.trim(),
      playCount: 0,
      isFeatured: $("songFeatured").checked,
      isDailySong: $("songDaily").checked,
      isActive: $("songActive").checked,
      isDemoPreview: !audioUrl,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
    e.target.reset();
    toast("Song saved to Firestore!");
  } catch (err) {
    toast(`Error: ${err.message}`);
  }
});

$("categoryForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const id = `cat_${Date.now()}`;
    await setDoc(doc(db, "categories", id), {
      name: $("catName").value.trim(),
      description: $("catDesc").value.trim(),
      imageUrl: $("catImageUrl").value.trim(),
      artworkKey: "temple",
      language: $("catLanguage").value.trim(),
      isActive: true,
      displayOrder: Number($("catOrder").value || 0),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
    e.target.reset();
    toast("Category created!");
  } catch (err) {
    toast(`Error: ${err.message}`);
  }
});

$("collectionForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const id = `col_${Date.now()}`;
    const songIds = $("colSongIds").value.split(",").map((s) => s.trim()).filter(Boolean).slice(0, 100);
    await setDoc(doc(db, "collections", id), {
      title: $("colTitle").value.trim(),
      description: $("colDesc").value.trim(),
      type: $("colType").value,
      festivalName: $("colFestival").value.trim(),
      coverImageUrl: "",
      artworkKey: "temple",
      songIds,
      isPublished: true,
      displayOrder: Number($("colOrder").value || 0),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
    e.target.reset();
    toast("Collection saved!");
  } catch (err) {
    toast(`Error: ${err.message}`);
  }
});

$("notifForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const id = `notif_${Date.now()}`;
    await setDoc(doc(db, "notifications", id), {
      title: $("notifTitle").value.trim(),
      message: $("notifMessage").value.trim(),
      type: $("notifType").value,
      targetAudience: $("notifAudience").value.trim() || "ALL",
      createdAt: serverTimestamp(),
    });
    e.target.reset();
    toast("Announcement published!");
  } catch (err) {
    toast(`Error: ${err.message}`);
  }
});
