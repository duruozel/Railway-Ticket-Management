// Tüm sayfaların ortak kullandığı yardımcı fonksiyonlar

// Şu an giriş yapmış kullanıcıyı getirir, giriş yapılmamışsa null döner
async function getCurrentUser() {
    const response = await fetch("/api/auth/me");
    if (!response.ok) {
        return null;
    }
    return response.json();
}

// Giriş gerektiren sayfaların başında çağrılır. Giriş yoksa login sayfasına gönderir.
async function requireUser() {
    const user = await getCurrentUser();
    if (user === null) {
        window.location.href = "/login.html";
        return null;
    }
    renderNav(user);
    return user;
}

// Sadece admin'in açabileceği sayfaların başında çağrılır
async function requireAdmin() {
    const user = await getCurrentUser();
    if (user === null || user.role !== "ADMIN") {
        window.location.href = "/login.html";
        return null;
    }
    renderNav(user);
    return user;
}

// Üst menüyü role göre oluşturur. Sayfada <header id="nav"></header> olmalı.
function renderNav(user) {
    let links = [["/", "Ana Sayfa"]];

    if (user.role === "ADMIN") {
        links.push(["/trains.html", "Trenler"], ["/stations.html", "İstasyonlar"],
            ["/trips.html", "Seferler"], ["/reservations.html", "Rezervasyonlar"],
            ["/admins.html", "Yöneticiler"]);
    } else {
        links.push(["/my-tickets.html", "Biletlerim"], ["/pnr.html", "PNR Sorgula"]);
    }

    // Bulunduğumuz sayfanın linkini vurgula
    const current = window.location.pathname;
    let html = "";
    for (const [href, text] of links) {
        const active = (href === current || (href === "/" && current === "/index.html")) ? "active" : "";
        html += `<a class="${active}" href="${href}">${text}</a>`;
    }

    const initials = user.firstName.charAt(0) + user.lastName.charAt(0);

    document.getElementById("nav").innerHTML = `
        <div style="display:flex; align-items:center">
            <span style="font-size:22px; margin-right:6px">🚄</span><span class="brand">Rayla</span>
            <nav>${html}</nav>
        </div>
        <div class="user-chip">
            <span class="avatar">${initials}</span>
            <span>${user.firstName}</span>
            <button class="ghost" onclick="logout()">Çıkış</button>
        </div>`;
}

// Giriş yapmamış ziyaretçiler için sade üst menü (PNR sorgulama gibi herkese açık sayfalar)
function renderGuestNav() {
    document.getElementById("nav").innerHTML = `
        <div style="display:flex; align-items:center">
            <span style="font-size:22px; margin-right:6px">🚄</span><span class="brand">Rayla</span>
        </div>
        <div class="user-chip">
            <a href="/register.html">Kayıt Ol</a>
            <button class="small" onclick="location.href='/login.html'">Giriş Yap</button>
        </div>`;
}

// JSON gönderen istekler için ortak fonksiyon (POST, PUT)
// Hata varsa sunucunun mesajını fırlatır, başarılıysa cevabı döner
async function sendJson(url, method, data) {
    const options = { method: method, headers: { "Content-Type": "application/json" } };
    if (data !== undefined) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);
    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message);
    }
    return response.json();
}

// Silme isteği
async function sendDelete(url) {
    const response = await fetch(url, { method: "DELETE" });
    if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message);
    }
}

// "2026-12-19T08:00:00" -> "19.12.2026 08:00"
function formatDateTime(value) {
    const date = new Date(value);
    return date.toLocaleDateString("tr-TR") + " " +
        date.toLocaleTimeString("tr-TR", { hour: "2-digit", minute: "2-digit" });
}

// "2026-12-19T08:00:00" -> "08:00"
function formatTime(value) {
    return new Date(value).toLocaleTimeString("tr-TR", { hour: "2-digit", minute: "2-digit" });
}

// 748 -> "748 ₺", 199.9 -> "199,90 ₺"
function formatPrice(value) {
    return Number(value).toLocaleString("tr-TR", { minimumFractionDigits: 0, maximumFractionDigits: 2 }) + " ₺";
}

// Varış ertesi gün(ler)deyse "+1 gün" gibi bir not döner
function dayDifference(departure, arrival) {
    const start = new Date(departure.substring(0, 10));
    const end = new Date(arrival.substring(0, 10));
    const days = Math.round((end - start) / (24 * 60 * 60 * 1000));
    return days > 0 ? ` <small style="color:#ec4899; font-size:13px">+${days} gün</small>` : "";
}

// Rezervasyon durumlarının Türkçe karşılığı
function statusText(status) {
    const texts = {
        PENDING_PAYMENT: "Ödeme bekleniyor",
        CONFIRMED: "Onaylandı",
        CANCELLED: "İptal edildi",
        FAILED: "Başarısız"
    };
    return texts[status];
}

// Durum rozeti: <span class="badge CONFIRMED">Onaylandı</span>
function statusBadge(status) {
    return `<span class="badge ${status}">${statusText(status)}</span>`;
}

// Çıkış yapar ve giriş sayfasına yönlendirir
async function logout() {
    await fetch("/api/auth/logout", { method: "POST" });
    window.location.href = "/login.html";
}
