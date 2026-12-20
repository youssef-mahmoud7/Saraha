const $ = (id) => document.getElementById(id);
const favIds = new Set();
let alertTimer;

const EMPTY_RE = /^(no\b|empty\b|none\b|nothing\b|your contacts list is empty\b|لا\s*يوجد)/i;
const NOT_FOUND_RE = /^not\s+found\b/i;async function api(url, data = {}, silent = false) {
    if (!silent) document.body.classList.add("loading");
    try {
        const res = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams(data)
        });
        return await res.json();
    } catch {
        return { ok: false, message: "Connection error. Please try again." };
    } finally {
        if (!silent) document.body.classList.remove("loading");
    }
}

function splitItems(raw) {
    if (!raw) return [];
    if (Array.isArray(raw)) {
        return raw.map((x) => (typeof x === "string" ? x : JSON.stringify(x, null, 2)).trim()).filter(Boolean);
    }
    const text = typeof raw === "string" ? raw.trim() : JSON.stringify(raw, null, 2);
    if (!text) return [];
    return (/\r?\n-{3,}\r?\n|(?:\r?\n){2,}/.test(text)
            ? text.split(/\r?\n-{3,}\r?\n|(?:\r?\n){2,}/)
            : text.split(/\r?\n/)
    ).map((s) => s.trim()).filter(Boolean);
}

function splitFavorites(raw) {
    if (!raw) return [];
    if (Array.isArray(raw)) {
        return raw.map((x) => (typeof x === "string" ? x : JSON.stringify(x, null, 2)).trim()).filter(Boolean);
    }
    const text = typeof raw === "string" ? raw.trim() : JSON.stringify(raw, null, 2);
    if (!text || EMPTY_RE.test(text)) return [];
    return text
        .split(/\r?\n(?=Msg ID:\s*\d+\s*\|\s*From User ID:\s*\d+\s*\|\s*Text:)/i)
        .map((s) => s.trim())
        .filter(Boolean);
}

function countItems(r, mode = "") {
    if (!r) return "–";
    if (!r.ok) return EMPTY_RE.test(r.message || "") ? 0 : "–";
    if (Array.isArray(r.data)) return r.data.length;
    const text = typeof r.data === "string" ? r.data.trim() : "";
    if (!text || EMPTY_RE.test(text)) return 0;
    return (mode === "favorites" ? splitFavorites(text) : splitItems(text)).length;
}

async function loadStats() {
    const [contacts, received, sent, favorites] = await Promise.all([
        api("/api/contacts/sorted", {}, true),
        api("/api/messages/received", {}, true),
        api("/api/messages/sent", {}, true),
        api("/api/favorites", {}, true)
    ]);
    if ($("dashboard").hidden) return;

    $("statContacts").textContent = countItems(contacts);
    $("statReceived").textContent = countItems(received);
    $("statSent").textContent = countItems(sent);

    $("statFavorites").textContent = countItems(favorites, "favorites");

    if (favorites.ok || EMPTY_RE.test(favorites.message || "")) {
        favIds.clear();
        if (favorites.ok) {
            splitFavorites(favorites.data).forEach((s) => {
                const id = extractId(s);
                if (id) favIds.add(id);
            });
        }
    }
}


function renderMessageList(messages, mode, ok = true, message = "") {
    const box = $("messageList");
    const title = $("messageListTitle");
    const count = $("messageListCount");
    if (!box) return;

    box.textContent = "";
    title.textContent = mode === "sent" ? "Sent Messages" : "Received Messages";

    if (!ok) {
        count.textContent = "Unavailable";
        renderEmptyState(box, message || "Could not load messages.", "error");
        return;
    }

    const list = Array.isArray(messages) ? messages : [];
    count.textContent = `${list.length} ${list.length === 1 ? "message" : "messages"}`;
    if (list.length === 0) {
        renderEmptyState(box, mode === "sent"
            ? "You have not sent any messages yet."
            : "You have not received any messages yet.");
        return;
    }

    list.forEach((msg) => {
        const card = createMessageCard(msg, mode);
        const id = String(msg.id);
        const isFav = favIds.has(id);
        const star = document.createElement("button");
        star.type = "button";
        star.className = `star-btn${isFav ? " fav" : ""}`;
        star.textContent = isFav ? "★" : "☆";
        star.title = isFav ? "Remove from favorites" : "Add to favorites";        star.setAttribute("aria-label", star.title);
        star.onclick = () => starMsg(id, star);

        const actions = document.createElement("div");
        actions.className = "message-actions";
        actions.appendChild(star);
        card.appendChild(actions);
        box.appendChild(card);
    });
}

function renderEmptyState(box, message, type = "empty") {
    const empty = document.createElement("div");
    empty.className = `empty-state${type === "error" ? " error-state" : ""}`;
    const icon = document.createElement("span");
    icon.className = "empty-state-icon";
    icon.textContent = type === "error" ? "!" : "✉";
    const text = document.createElement("p");
    text.textContent = message;
    empty.appendChild(icon);
    empty.appendChild(text);
    box.appendChild(empty);
}

function renderData(raw, mode, ok) {
    const box = $("resultData");
    box.textContent = "";
    if (mode === "favorites" && ok) favIds.clear();

    const text = typeof raw === "string" ? raw.trim() : (raw ? JSON.stringify(raw, null, 2) : "");
    if (!text) return;

    if (!ok) {
        renderEmptyState(box, text, "error");
        return;
    }

    if (EMPTY_RE.test(text) || NOT_FOUND_RE.test(text)) {
        renderEmptyState(box, text, "empty");
        return;
    }

    const items = mode === "text"
        ? [text]
        : mode === "favorites"
            ? splitFavorites(raw)
            : splitItems(raw);

    items.forEach((s) => {
        const row = document.createElement("div");
        row.className = `res-item${mode === "contacts" ? " contact" : mode === "favorites" ? " fav-item" : ""}`;
        const body = document.createElement("div");
        body.className = "res-text";
        body.textContent = s;
        row.appendChild(body);
        const id = extractId(s);

        if (id && mode === "favorites") {
            favIds.add(id);
            const star = document.createElement("button");
            star.type = "button";
            star.className = "star-btn fav";
            star.textContent = "★";
            star.title = "Remove from favorites";
            star.setAttribute("aria-label", star.title);
            star.onclick = async () => {
                const r = await api("/api/favorites/remove", { msgId: id });
                toast(r);
                if (r.ok) {
                    favIds.delete(id);
                    row.remove();
                    if (!$("resultData").children.length) {
                        renderData("No favorite messages.", "favorites", true);
                        $("resultMessage").textContent = "Empty";
                        $("resultMessage").className = "status-pill";
                    }
                    loadStats();
                }
            };
            row.appendChild(star);
        } else if (id && mode === "contacts") {
            const go = document.createElement("button");
            go.type = "button";
            go.className = "mini-btn soft-b";
            go.textContent = "Message";
            go.onclick = () => {
                $("receiverId").value = id;
                showView("messages");
                $("messageContent").focus();
            };
            row.appendChild(go);
        }
        box.appendChild(row);
    });
}
function resetResultCard(title = "Results", status = "Your results will appear here.") {
    $("resultTitle").textContent = title;
    const msg = $("resultMessage");
    msg.textContent = status;
    msg.className = "status-pill";
    $("resultData").textContent = "";
}

function showView(name) {
    document.querySelectorAll(".view-section").forEach((el) => { el.hidden = el.dataset.view !== name; });
    document.querySelectorAll(".nav-item").forEach((btn) => btn.classList.toggle("active", btn.dataset.target === name));
    toggleMenu(false);

    const card = $("resultCard");
    if (name === "contacts") {
        card.hidden = false;
        resetResultCard("Contacts", "Click Sort All or Search to view results.");
    } else if (name === "favorites") {
        card.hidden = false;
        resetResultCard("Favorites", "Click View All to view your favorites.");
    } else {
        card.hidden = true;
        resetResultCard();
    }

    if (name === "profile" && !$("dashboard").hidden) loadStats();
}

async function logout() {
    showResult(await api("/api/logout"));
    favIds.clear();
    ["statContacts", "statReceived", "statSent", "statFavorites"].forEach((id) => { $(id).textContent = "–"; });
    resetResultCard();
    $("resultCard").hidden = true;    if ($("messageList")) $("messageList").textContent = "";
    if ($("messageListCount")) $("messageListCount").textContent = "0 messages";
    setAuthView(false);
}
function toast(result) {
    const box = $("alert");
    box.textContent = result.message || (result.ok ? "Success" : "Error");
    box.className = `show ${result.ok ? "success" : "error"}`;
    clearTimeout(alertTimer);
    alertTimer = setTimeout(() => box.classList.remove("show"), 4000);
}

function extractId(text) {
    const m = text.match(/(?:(?:msg|message)\s*id|\bid)\s*[:=#]\s*(\d+)/i)
        || text.match(/^\s*(?:\[(\d+)\]|#(\d+)\b|(\d+)(?:\)|:|\.|\s-\s))/);
    return m ? (m[1] || m[2] || m[3]) : null;
}

function createMessageCard(msg, mode) {
    const card = document.createElement("article");
    card.className = `message-card ${mode === "received" ? "received-card" : "sent-card"}`;

    const header = document.createElement("div");
    header.className = "message-header";
    const identity = document.createElement("div");
    identity.className = "message-identity";
    const id = document.createElement("span");
    id.className = "message-id";
    id.textContent = `Message #${msg.id}`;
    const direction = document.createElement("span");
    direction.className = `message-direction ${mode}`;
    direction.textContent = mode === "received" ? "Received" : "Sent";
    identity.appendChild(id);
    identity.appendChild(direction);
    header.appendChild(identity);

    const content = document.createElement("p");
    content.className = "message-content";
    content.textContent = msg.content || "";
    const footer = document.createElement("div");
    footer.className = "message-footer";
    const details = document.createElement("span");
    details.className = "message-details";
    details.textContent = mode === "received"
        ? `From User #${msg.senderId}`
        : `To User #${msg.receiverId}`;
    footer.appendChild(details);
    card.appendChild(header);
    card.appendChild(content);
    card.appendChild(footer);
    return card;
}
function showResult(result, mode = "text") {
    if (mode === "received" || mode === "sent") {
        renderMessageList(result.data, mode, result.ok, result.message);
        toast(result);
        return;
    }

    const rawText = typeof result.data === "string" ? result.data.trim() : "";
    const isNotFound = result.ok && NOT_FOUND_RE.test(rawText);
    const isEmpty = result.ok && EMPTY_RE.test(rawText);

    const msg = $("resultMessage");
    $("resultTitle").textContent = result.message || "Result";
    msg.textContent = !result.ok ? "Failed" : isNotFound ? "Not found" : isEmpty ? "Empty" : "Updated";
    msg.className = `status-pill ${!result.ok ? "err" : (isNotFound || isEmpty) ? "" : "ok"}`;
    renderData(result.data, mode, result.ok);
    toast(result);
}

async function starMsg(id, btn) {
    const isFav = favIds.has(id);

    const result = await api(
        isFav ? "/api/favorites/remove" : "/api/favorites/add",
        { msgId: id }
    );

    toast(result);

    if (result.ok) {
        if (isFav) {
            favIds.delete(id);
            btn.classList.remove("fav");
            btn.textContent = "☆";
            btn.title = "Add to favorites";
        } else {
            favIds.add(id);
            btn.classList.add("fav");
            btn.textContent = "★";
            btn.title = "Remove from favorites";
        }
        btn.setAttribute("aria-label", btn.title);
        loadStats();
    }
}
function togglePass(btn) {
    const input = $("password");
    const hide = input.type === "password";
    input.type = hide ? "text" : "password";
    btn.textContent = hide ? "Hide" : "Show";
}

function toggleMenu(force) {
    const menu = $("navMenu");
    const open = typeof force === "boolean" ? force : !menu.classList.contains("open");
    menu.classList.toggle("open", open);
    $("menuBtn").setAttribute("aria-expanded", open);
}

function setAuthView(loggedIn, title) {
    $("authSection").hidden = loggedIn;
    $("siteHeader").hidden = loggedIn;
    $("navbar").hidden = !loggedIn;
    $("dashboard").hidden = !loggedIn;
    if (loggedIn) {
        if (title) $("userInfo").textContent = title;
        showView("profile");
    } else {
        toggleMenu(false);
    }
}

document.addEventListener("click", (e) => { if (!$("navbar").contains(e.target)) toggleMenu(false); });
document.addEventListener("keydown", (e) => { if (e.key === "Escape") toggleMenu(false); });

async function login() {
    const r = await api("/api/login", { username: $("username").value, password: $("password").value });
    if (r.ok) {
        $("password").value = "";
        setAuthView(true, r.message);
        await loadStats();
        await receivedMessages();
    } else {
        toast(r);
    }
}

async function register() {
    showResult(await api("/api/register", { username: $("username").value, password: $("password").value }));
}

async function addContact() { showResult(await api("/api/contacts/add", { targetId: $("contactId").value })); }
async function removeContact() { showResult(await api("/api/contacts/remove", { targetId: $("contactId").value })); }
async function searchContact() { showResult(await api("/api/contacts/search", { targetId: $("contactId").value }), "contacts"); }
async function sortedContacts() { showResult(await api("/api/contacts/sorted"), "contacts"); }

async function sendMessage() {
    const r = await api("/api/messages/send", {
        receiverId: $("receiverId").value,
        content: $("messageContent").value
    });
    toast(r);
    if (r.ok) {
        $("messageContent").value = "";
        await sentMessages();
        loadStats();
    }
}

async function undoMessage() {
    const r = await api("/api/messages/undo");
    toast(r);
    if (r.ok) {
        await sentMessages();
        loadStats();
    }
}
async function receivedMessages() {
    showResult(await api("/api/messages/received"), "received");
}
async function sentMessages() {
    showResult(await api("/api/messages/sent"), "sent");
}
async function receivedFrom() {
    showResult(
        await api("/api/messages/received-from", {
            senderId: $("senderId").value
        }),
        "received"
    );
}
async function addFavorite() {
    const id = $("favoriteId").value.trim();
    const r = await api("/api/favorites/add", { msgId: id });
    if (r.ok && id) favIds.add(id);
    showResult(r);
}
async function viewFavorites() { showResult(await api("/api/favorites"), "favorites"); }
async function removeOldestFavorite() { showResult(await api("/api/favorites/remove-oldest")); }

async function checkCurrentUser() {
    const r = await api("/api/me");
    if (r.ok) {
        setAuthView(true, r.message);
        await loadStats();
        await receivedMessages();
    }
}

checkCurrentUser();