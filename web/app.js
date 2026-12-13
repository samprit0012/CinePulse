"use strict";

const state = {
    account: null,
    movies: [],
    adminMovies: [],
    users: [],
    plan: null,
    filter: "All",
    currentMovie: null,
    currentPlayerType: "video",
    featuredMovie: null,
    csrfToken: "",
    previewRemaining: -1,
    paywallActive: false,
    heartbeatTimer: 0,
    previewTimer: 0,
    toastTimer: 0,
    passwordResetToken: ""
};

const elements = {
    authView: document.getElementById("auth-view"),
    appView: document.getElementById("app-view"),
    authError: document.getElementById("auth-error"),
    catalogGrid: document.getElementById("catalog-grid"),
    favoritesGrid: document.getElementById("favorites-grid"),
    playerModal: document.getElementById("player-modal"),
    subscriptionModal: document.getElementById("subscription-modal"),
    detailsModal: document.getElementById("details-modal"),
    video: document.getElementById("video-player"),
    youtubePlayer: document.getElementById("youtube-player"),
    videoStatus: document.getElementById("video-status"),
    toast: document.getElementById("toast")
};

class ApiError extends Error {
    constructor(message, status) {
        super(message);
        this.status = status;
    }
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, (character) => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        "\"": "&quot;",
        "'": "&#39;"
    })[character]);
}

async function refreshCsrfToken() {
    const response = await fetch("/api/csrf", { credentials: "same-origin" });
    if (!response.ok) {
        throw new Error("Could not initialize secure sign-in. Refresh the page and try again.");
    }
    const payload = await response.json();
    state.csrfToken = payload.token;
}

async function api(path, options) {
    const request = options || {};
    const method = (request.method || "GET").toUpperCase();
    const headers = new Headers(request.headers || {});
    headers.set("Accept", "application/json");

    if (method !== "GET" && method !== "HEAD") {
        if (!state.csrfToken) {
            await refreshCsrfToken();
        }
        headers.set("X-XSRF-TOKEN", state.csrfToken);
        if (request.body && !(request.body instanceof FormData)) {
            headers.set("Content-Type", "application/json");
        }
    }

    const response = await fetch(path, {
        ...request,
        method,
        headers,
        credentials: "same-origin"
    });
    const contentType = response.headers.get("content-type") || "";
    const payload = contentType.includes("application/json") ? await response.json() : null;
    if (!response.ok) {
        const message = payload && payload.error ? payload.error : `Request failed (${response.status}).`;
        throw new ApiError(message, response.status);
    }
    return payload;
}

function showToast(message) {
    elements.toast.textContent = message;
    elements.toast.classList.add("visible");
    window.clearTimeout(state.toastTimer);
    state.toastTimer = window.setTimeout(() => elements.toast.classList.remove("visible"), 3200);
}

function setAuthMessage(message) {
    elements.authError.textContent = message;
    elements.authError.hidden = !message;
    elements.authError.classList.remove("success");
}

function setAuthSuccess(message) {
    setAuthMessage(message);
    elements.authError.classList.add("success");
}

function setSubscriptionMessage(message) {
    const element = document.getElementById("subscription-error");
    element.textContent = message;
    element.hidden = !message;
}

function switchAuthTab(tab) {
    const isLogin = tab === "login";
    document.querySelector(".auth-tabs").hidden = false;
    document.getElementById("login-form").hidden = !isLogin;
    document.getElementById("register-form").hidden = isLogin;
    document.getElementById("password-reset-request-form").hidden = true;
    document.getElementById("password-reset-form").hidden = true;
    document.querySelector(".secure-note").hidden = false;
    document.getElementById("login-tab").classList.toggle("active", isLogin);
    document.getElementById("register-tab").classList.toggle("active", !isLogin);
    document.getElementById("login-tab").setAttribute("aria-selected", String(isLogin));
    document.getElementById("register-tab").setAttribute("aria-selected", String(!isLogin));
    document.getElementById("auth-title").textContent = isLogin ? "Sign in to CinePulse" : "Create your account";
    setAuthMessage("");
}

function showPasswordResetRequest() {
    setAuthMessage("");
    document.querySelector(".auth-tabs").hidden = true;
    document.getElementById("login-form").hidden = true;
    document.getElementById("register-form").hidden = true;
    document.getElementById("password-reset-request-form").hidden = false;
    document.getElementById("password-reset-form").hidden = true;
    document.querySelector(".secure-note").hidden = true;
    document.getElementById("reset-request-status").textContent = "";
    document.getElementById("reset-email").value = document.getElementById("login-email").value.trim();
}

function showPasswordResetForm(token) {
    state.passwordResetToken = token;
    elements.authView.hidden = false;
    elements.appView.hidden = true;
    document.querySelector(".auth-tabs").hidden = true;
    document.getElementById("login-form").hidden = true;
    document.getElementById("register-form").hidden = true;
    document.getElementById("password-reset-request-form").hidden = true;
    document.getElementById("password-reset-form").hidden = false;
    document.querySelector(".secure-note").hidden = true;
    setAuthMessage("");
}

function clearResetTokenFromUrl() {
    state.passwordResetToken = "";
    window.history.replaceState({}, "", window.location.pathname);
}

async function signIn(email, password) {
    await api("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({ email, password })
    });
    state.account = await api("/api/auth/me");
    await enterApp();
}

async function enterApp() {
    elements.authView.hidden = true;
    elements.appView.hidden = false;
    updateAccountHeader();
    await loadMovies();
    if (state.account.role === "ADMIN") {
        document.getElementById("admin-nav").hidden = false;
        await loadAdmin();
    } else {
        document.getElementById("admin-nav").hidden = true;
        await loadPlan();
    }
    showView("discover");
}

function updateAccountHeader() {
    const account = state.account;
    document.getElementById("profile-name").textContent = account.displayName;
    document.getElementById("profile-avatar").textContent = (account.displayName || "U").slice(0, 1).toUpperCase();
    const isPremium = account.role === "USER" && account.subscribed;
    const plan = document.getElementById("account-plan");
    plan.textContent = account.role === "ADMIN" ? "ADMIN" : (isPremium ? "PREMIUM" : "FREE");
    plan.classList.toggle("premium", isPremium);
    document.getElementById("subscribe-nav").hidden = account.role === "ADMIN" || isPremium;
}

async function loadMovies() {
    state.movies = await api("/api/movies");
    renderFilters();
    renderCatalog();
    renderFeatured();
}

function artClass(movie) {
    const title = movie.title.toLowerCase();
    if (title.includes("bunny")) return "art-bunny";
    if (title.includes("sintel")) return "art-sintel";
    if (title.includes("elephant")) return "art-elephants";
    if (movie.genre.toLowerCase().includes("sci")) return "art-elephants";
    if (movie.genre.toLowerCase().includes("fantasy")) return "art-sintel";
    return "art-bunny";
}

function formatDuration(seconds) {
    const minutes = Math.max(1, Math.round(seconds / 60));
    const hours = Math.floor(minutes / 60);
    const remaining = minutes % 60;
    return hours > 0 ? `${hours}h ${remaining}m` : `${minutes} min`;
}

function formatDate(value) {
    if (!value) return "—";
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? "—" : date.toLocaleDateString();
}

function renderFilters() {
    const genres = [...new Set(state.movies.map((movie) => movie.genre))].sort();
    const filters = [
        { value: "All", label: "All movies" },
        { value: "__free", label: "Free to watch" },
        { value: "__premium", label: "Premium previews" },
        { value: "Favorites", label: "My favorites" },
        ...genres.map((genre) => ({ value: genre, label: genre }))
    ];
    document.getElementById("filter-row").innerHTML = filters.map((filter) => `
        <button class="filter-chip${state.filter === filter.value ? " selected" : ""}" type="button" data-filter="${escapeHtml(filter.value)}">${escapeHtml(filter.label)}</button>
    `).join("");
}

function cardMarkup(movie) {
    const art = artClass(movie);
    const access = movie.premium ? "15 min free preview" : "Free";
    const rating = Number(movie.rating);
    return `
        <article class="movie-card">
            ${movie.premium ? '<span class="premium-ribbon">PREMIUM</span>' : ""}
            <button class="poster" type="button" data-action="play" data-id="${escapeHtml(movie.id)}" aria-label="Play ${escapeHtml(movie.title)}">
                <span class="poster-art ${art}" aria-hidden="true"></span>
                ${movie.posterUrl ? `<img class="poster-image" src="${escapeHtml(movie.posterUrl)}" alt="" loading="lazy">` : ""}
                <span class="poster-wordmark" aria-hidden="true">${escapeHtml(movie.title)}</span>
                <span class="poster-label">${escapeHtml(movie.genre.toUpperCase())}</span>
                <span class="poster-play" aria-hidden="true">▶</span>
            </button>
            <div class="card-body">
                <div class="card-title-row">
                    <h3 class="card-title">${escapeHtml(movie.title)}</h3>
                    <button class="favorite-button${movie.favorite ? " saved" : ""}" type="button" data-action="favorite" data-id="${escapeHtml(movie.id)}" aria-label="${movie.favorite ? "Remove from" : "Add to"} favorites" aria-pressed="${movie.favorite}">${movie.favorite ? "♥" : "♡"}</button>
                </div>
                <p class="card-meta"><span>${movie.releaseYear}</span><span>·</span><span>${formatDuration(movie.durationSeconds)}</span><span>·</span><span class="card-rating">${rating > 0 ? `★ ${rating.toFixed(1)}` : "Unrated"}</span></p>
                <p class="card-license"><span class="movie-access${movie.premium ? " premium" : ""}">${access}</span><button class="details-link" type="button" data-action="details" data-id="${escapeHtml(movie.id)}">Details</button></p>
            </div>
        </article>`;
}

function bindArtworkFallbacks(root) {
    root.querySelectorAll(".poster-image").forEach((image) => {
        image.addEventListener("error", () => image.remove(), { once: true });
    });
}

function newestFirst(movies) {
    return [...movies].sort((left, right) =>
        right.releaseYear - left.releaseYear
        || Number(right.rating) - Number(left.rating)
        || left.title.localeCompare(right.title));
}

function renderShelf(gridId, emptyId, movies) {
    const grid = document.getElementById(gridId);
    grid.innerHTML = movies.map(cardMarkup).join("");
    bindArtworkFallbacks(grid);
    document.getElementById(emptyId).hidden = movies.length > 0;
}

function renderShelves(query) {
    const visible = state.filter === "All" && !query;
    ["latest-shelf", "free-shelf", "premium-shelf"].forEach((id) => {
        document.getElementById(id).hidden = !visible;
    });
    if (!visible) return;

    renderShelf("latest-grid", "latest-empty", newestFirst(state.movies).slice(0, 8));
    renderShelf("free-grid", "free-empty",
        newestFirst(state.movies.filter((movie) => !movie.premium)).slice(0, 8));
    renderShelf("premium-grid", "premium-empty",
        newestFirst(state.movies.filter((movie) => movie.premium)).slice(0, 8));
}

function renderCatalog() {
    const query = document.getElementById("search-input").value.trim().toLowerCase();
    const matchingMovies = state.movies.filter((movie) => {
        const matchesFilter = state.filter === "All"
            || (state.filter === "Favorites" ? movie.favorite
                : state.filter === "__free" ? !movie.premium
                    : state.filter === "__premium" ? movie.premium
                        : movie.genre === state.filter);
        const matchesSearch = !query
            || `${movie.title} ${movie.genre} ${movie.synopsis}`.toLowerCase().includes(query);
        return matchesFilter && matchesSearch;
    });
    elements.catalogGrid.innerHTML = matchingMovies.map(cardMarkup).join("");
    bindArtworkFallbacks(elements.catalogGrid);
    renderShelves(query);
    document.getElementById("empty-results").hidden = matchingMovies.length > 0;
}

function renderFeatured() {
    const movie = newestFirst(state.movies)[0];
    state.featuredMovie = movie || null;
    const title = document.getElementById("featured-title");
    const description = document.getElementById("featured-description");
    const meta = document.getElementById("featured-meta");
    const backdrop = document.getElementById("featured-backdrop");
    if (!movie) {
        title.textContent = "More stories coming soon.";
        description.textContent = "The admin can add films to the catalog from Admin studio.";
        meta.replaceChildren();
        backdrop.hidden = true;
        backdrop.removeAttribute("src");
        document.getElementById("featured-play").disabled = true;
        document.getElementById("featured-info").disabled = true;
        return;
    }
    if (movie.backdropUrl) {
        backdrop.src = movie.backdropUrl;
        backdrop.hidden = false;
    } else {
        backdrop.removeAttribute("src");
        backdrop.hidden = true;
    }
    title.textContent = movie.title;
    description.textContent = movie.synopsis;
    document.getElementById("featured-kicker").textContent = movie.premium ? "PREMIUM FEATURE" : "FEATURED FILM";
    document.getElementById("featured-credit").textContent = movie.premium
        ? "15 minutes free on this title · Subscription continues the story"
        : "Included for all CinePulse viewers";
    meta.innerHTML = `
        <span class="rating-chip">${Number(movie.rating) > 0 ? `★ ${Number(movie.rating).toFixed(1)}` : "Unrated"}</span>
        <span>${movie.releaseYear}</span>
        <span>${formatDuration(movie.durationSeconds)}</span>
        <span class="quality-chip">${movie.premium ? "PREMIUM" : "FREE"}</span>
        <span class="genre-chip">${escapeHtml(movie.genre)}</span>`;
    document.getElementById("featured-play").disabled = false;
    document.getElementById("featured-info").disabled = false;
}

function showView(view) {
    document.getElementById("discover-view").hidden = view !== "discover";
    document.getElementById("favorites-view").hidden = view !== "favorites";
    document.getElementById("profile-view").hidden = view !== "profile";
    document.getElementById("admin-view").hidden = view !== "admin";
    document.querySelectorAll(".nav-link[data-view]").forEach((button) => {
        button.classList.toggle("active", button.dataset.view === view);
    });
    if (view === "favorites") {
        renderFavorites();
    } else if (view === "profile") {
        populateProfileForm();
    } else if (view === "admin" && state.account.role === "ADMIN") {
        loadAdmin().catch((error) => showToast(error.message));
    }
}

function populateProfileForm() {
    document.getElementById("profile-display-name").value = state.account.displayName || "";
    document.getElementById("profile-email").value = state.account.email || "";
    document.getElementById("profile-mobile").value = state.account.mobileNumber || "";
    document.getElementById("profile-language").value = state.account.preferredLanguage || "en";
}

async function saveProfile(event) {
    event.preventDefault();
    const button = event.currentTarget.querySelector('button[type="submit"]');
    button.disabled = true;
    try {
        state.account = await api("/api/auth/profile", {
            method: "PUT",
            body: JSON.stringify({
                displayName: document.getElementById("profile-display-name").value.trim(),
                mobileNumber: document.getElementById("profile-mobile").value.trim(),
                preferredLanguage: document.getElementById("profile-language").value
            })
        });
        updateAccountHeader();
        showToast("Profile saved.");
    } catch (error) {
        showToast(error.message);
    } finally {
        button.disabled = false;
    }
}

async function changePassword(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const button = form.querySelector('button[type="submit"]');
    const newPassword = document.getElementById("new-password").value;
    if (newPassword !== document.getElementById("new-password-confirm").value) {
        showToast("The new passwords do not match.");
        return;
    }
    button.disabled = true;
    try {
        await api("/api/auth/change-password", {
            method: "POST",
            body: JSON.stringify({
                currentPassword: document.getElementById("current-password").value,
                newPassword
            })
        });
        form.reset();
        showToast("Password updated.");
    } catch (error) {
        showToast(error.message);
    } finally {
        button.disabled = false;
    }
}

function renderFavorites() {
    const favorites = state.movies.filter((movie) => movie.favorite);
    elements.favoritesGrid.innerHTML = favorites.map(cardMarkup).join("");
    bindArtworkFallbacks(elements.favoritesGrid);
    document.getElementById("favorites-empty").hidden = favorites.length > 0;
}

async function toggleFavorite(movieId) {
    const movie = state.movies.find((item) => item.id === movieId);
    if (!movie) return;
    await api(`/api/me/favorites/${encodeURIComponent(movieId)}`, {
        method: movie.favorite ? "DELETE" : "PUT"
    });
    await loadMovies();
    if (!document.getElementById("favorites-view").hidden) {
        renderFavorites();
    }
    showToast(movie.favorite ? "Removed from favorites." : "Added to favorites.");
}

function openDetails(movie) {
    state.detailsMovie = movie;
    document.getElementById("details-art").className = `details-art ${artClass(movie)}`;
    const poster = document.getElementById("details-poster");
    poster.hidden = !movie.backdropUrl && !movie.posterUrl;
    if (movie.backdropUrl || movie.posterUrl) {
        poster.src = movie.backdropUrl || movie.posterUrl;
    } else {
        poster.removeAttribute("src");
    }
    document.getElementById("details-title").textContent = movie.title;
    document.getElementById("details-kicker").textContent = `${movie.genre.toUpperCase()} · CINEPULSE COLLECTION`;
    const rating = Number(movie.rating);
    document.getElementById("details-meta").textContent =
        `${movie.releaseYear}  ·  ${formatDuration(movie.durationSeconds)}  ·  ${rating > 0 ? `★ ${rating.toFixed(1)}` : "Unrated"}`;
    document.getElementById("details-description").textContent = movie.synopsis;
    document.getElementById("details-access").textContent = movie.premium
        ? "Premium title · 15-minute free preview per account"
        : "Free title · Included with every CinePulse account";
    const favoriteButton = document.getElementById("details-favorite");
    favoriteButton.textContent = movie.favorite ? "♥ In favorites" : "＋ Favorite";
    elements.detailsModal.hidden = false;
    document.body.classList.add("modal-open");
}

function closeDetails() {
    elements.detailsModal.hidden = true;
    updateModalBodyState();
}

function updateModalBodyState() {
    const isOpen = !elements.playerModal.hidden || !elements.subscriptionModal.hidden || !elements.detailsModal.hidden;
    document.body.classList.toggle("modal-open", isOpen);
}

async function openPlayer(movie) {
    try {
        const access = await api(`/api/playback/${encodeURIComponent(movie.id)}/start`, { method: "POST" });
        state.currentMovie = movie;
        state.currentPlayerType = access.playerType || "video";
        state.previewRemaining = access.remainingSeconds;
        state.paywallActive = false;
        document.getElementById("player-title").textContent = movie.title;
        document.getElementById("player-description").textContent = movie.synopsis;
        document.getElementById("preview-clock").textContent = access.remainingSeconds >= 0
            ? `Free preview · ${formatClock(access.remainingSeconds)} remaining`
            : (movie.premium ? "Premium subscription active" : "Free title");
        elements.videoStatus.textContent = "Connecting to your stream…";
        elements.videoStatus.classList.remove("is-hidden");
        elements.playerModal.hidden = false;
        document.body.classList.add("modal-open");
        if (state.currentPlayerType === "youtube") {
            elements.video.pause();
            elements.video.removeAttribute("src");
            elements.video.load();
            elements.video.hidden = true;
            elements.youtubePlayer.hidden = false;
            elements.youtubePlayer.src = access.streamUrl;
            elements.videoStatus.classList.add("is-hidden");
            return;
        }
        elements.youtubePlayer.removeAttribute("src");
        elements.youtubePlayer.hidden = true;
        elements.video.hidden = false;
        elements.video.src = access.streamUrl;
        elements.video.load();
        if (access.remainingSeconds >= 0) {
            startPreviewTimers();
        }
        try {
            await elements.video.play();
        } catch (error) {
            if (error.name === "NotAllowedError" || error.name === "AbortError") {
                elements.videoStatus.textContent = "Press play in the video controls to start.";
            } else {
                throw error;
            }
        }
    } catch (error) {
        if (error.status === 402) {
            showSubscription(movie);
            return;
        }
        showToast(error.message);
    }
}

function formatClock(seconds) {
    const safeSeconds = Math.max(0, seconds);
    const minutes = Math.floor(safeSeconds / 60);
    const remaining = safeSeconds % 60;
    return `${String(minutes).padStart(2, "0")}:${String(remaining).padStart(2, "0")}`;
}

function startPreviewTimers() {
    stopPreviewTimers();
    state.heartbeatTimer = window.setInterval(sendHeartbeat, 5000);
    state.previewTimer = window.setInterval(() => {
        if (!elements.video.paused && state.previewRemaining > 0) {
            state.previewRemaining -= 1;
            document.getElementById("preview-clock").textContent =
                `Free preview · ${formatClock(state.previewRemaining)} remaining`;
            if (state.previewRemaining <= 0) {
                enforcePaywall();
            }
        }
    }, 1000);
}

function stopPreviewTimers() {
    window.clearInterval(state.heartbeatTimer);
    window.clearInterval(state.previewTimer);
    state.heartbeatTimer = 0;
    state.previewTimer = 0;
}

async function sendHeartbeat() {
    const movie = state.currentMovie;
    if (!movie || state.previewRemaining < 0 || state.paywallActive) return;
    try {
        const result = await api(`/api/playback/${encodeURIComponent(movie.id)}/heartbeat`, {
            method: "POST",
            body: JSON.stringify({ playing: !elements.video.paused && !elements.video.ended })
        });
        state.previewRemaining = result.remainingSeconds;
        if (!result.allowed) {
            enforcePaywall();
        }
    } catch (error) {
        if (error.status === 401) {
            stopPlayer();
            showAuth();
            setAuthMessage("Your session ended. Sign in again to continue watching.");
        } else {
            showToast(error.message);
        }
    }
}

function enforcePaywall() {
    if (!state.currentMovie || state.paywallActive) return;
    state.paywallActive = true;
    stopPreviewTimers();
    elements.video.pause();
    showSubscription(state.currentMovie);
}

function stopPlayer() {
    stopPreviewTimers();
    elements.video.pause();
    elements.video.removeAttribute("src");
    elements.video.load();
    elements.youtubePlayer.removeAttribute("src");
    elements.youtubePlayer.hidden = true;
    elements.video.hidden = false;
    elements.playerModal.hidden = true;
    state.currentMovie = null;
    state.currentPlayerType = "video";
    state.previewRemaining = -1;
    state.paywallActive = false;
    updateModalBodyState();
}

async function loadPlan() {
    state.plan = await api("/api/subscription/plan");
    document.getElementById("subscription-price").textContent = `₹${state.plan.monthlyPriceRupees}`;
}

async function showSubscription(movie) {
    if (movie) state.currentMovie = movie;
    setSubscriptionMessage("");
    elements.subscriptionModal.hidden = false;
    document.body.classList.add("modal-open");
    try {
        await loadPlan();
        document.getElementById("subscription-title").textContent =
            state.currentMovie ? "Your preview is over." : "Go Premium.";
    } catch (error) {
        setSubscriptionMessage(error.message);
    }
}

function closeSubscription() {
    elements.subscriptionModal.hidden = true;
    if (state.currentMovie && state.previewRemaining > 0 && !state.account.subscribed) {
        state.paywallActive = false;
        startPreviewTimers();
    }
    updateModalBodyState();
}

function loadRazorpayCheckout() {
    if (window.Razorpay) return Promise.resolve();
    return new Promise((resolve, reject) => {
        const script = document.createElement("script");
        script.src = "https://checkout.razorpay.com/v1/checkout.js";
        script.onload = resolve;
        script.onerror = () => reject(new Error("Razorpay Checkout could not be loaded. Check your internet connection."));
        document.head.appendChild(script);
    });
}

async function beginSubscription() {
    const button = document.getElementById("subscription-button");
    button.disabled = true;
    setSubscriptionMessage("");
    try {
        await loadRazorpayCheckout();
        const order = await api("/api/subscription/order", { method: "POST" });
        const checkout = new window.Razorpay({
            key: order.keyId,
            amount: order.amount,
            currency: order.currency,
            name: "CinePulse",
            description: `${order.planName} · monthly`,
            order_id: order.orderId,
            prefill: {
                name: state.account.displayName,
                email: state.account.email
            },
            theme: { color: "#ed3448" },
            handler: async (response) => {
                try {
                    state.account = await api("/api/subscription/verify", {
                        method: "POST",
                        body: JSON.stringify({
                            razorpayOrderId: response.razorpay_order_id,
                            razorpayPaymentId: response.razorpay_payment_id,
                            razorpaySignature: response.razorpay_signature
                        })
                    });
                    closeSubscription();
                    updateAccountHeader();
                    await loadMovies();
                    showToast("Payment verified. CinePulse Premium is active for 30 days.");
                    if (state.currentMovie && !elements.playerModal.hidden) {
                        state.previewRemaining = -1;
                        state.paywallActive = false;
                        document.getElementById("preview-clock").textContent = "Premium subscription active";
                        await elements.video.play();
                    }
                } catch (error) {
                    setSubscriptionMessage(`Payment was received, but verification did not complete: ${error.message} Contact support before paying again.`);
                }
            },
            modal: {
                ondismiss: () => showToast("Checkout closed. No subscription was activated.")
            }
        });
        checkout.on("payment.failed", (event) => {
            const reason = event.error && event.error.description
                ? event.error.description
                : "Payment was not completed.";
            setSubscriptionMessage(reason);
        });
        checkout.open();
    } catch (error) {
        setSubscriptionMessage(error.message);
    } finally {
        button.disabled = false;
    }
}

async function loadAdmin() {
    if (state.account.role !== "ADMIN") return;
    const [stats, users, movies] = await Promise.all([
        api("/api/admin/stats"),
        api("/api/admin/users"),
        api("/api/admin/movies")
    ]);
    state.users = users;
    state.adminMovies = movies;
    renderAdminStats(stats);
    renderUsers();
    renderAdminMovies();
}

function renderAdminStats(stats) {
    const items = [
        ["Registered users", stats.users],
        ["Active accounts", stats.activeUsers],
        ["Visible movies", stats.movies],
        ["Premium titles", stats.premiumMovies]
    ];
    document.getElementById("admin-stats").innerHTML = items.map(([label, value]) => `
        <article class="admin-stat"><span>${escapeHtml(label)}</span><strong>${Number(value)}</strong></article>
    `).join("");
}

function renderUsers() {
    const table = document.getElementById("users-table");
    table.innerHTML = state.users.map((user) => `
        <tr>
            <td><strong>${escapeHtml(user.displayName)}</strong><small>${escapeHtml(user.email)}</small></td>
            <td>${formatDate(user.createdAt)}</td>
            <td>${user.subscribed ? `Premium · until ${formatDate(user.subscriptionExpiresAt)}` : "Free"}</td>
            <td><span class="status-chip${user.enabled ? "" : " disabled"}">${user.enabled ? "Active" : "Disabled"}</span></td>
            <td><button class="table-action${user.enabled ? " danger" : ""}" type="button" data-action="user-status" data-id="${user.id}" data-enabled="${!user.enabled}">${user.enabled ? "Disable" : "Enable"}</button></td>
        </tr>
    `).join("");
    document.getElementById("users-empty").hidden = state.users.length > 0;
}

function renderAdminMovies() {
    const table = document.getElementById("movies-table");
    table.innerHTML = state.adminMovies.map((movie) => `
        <tr>
            <td><strong>${escapeHtml(movie.title)}</strong><small>${escapeHtml(movie.genre)} · ${movie.releaseYear}</small></td>
            <td>${formatDuration(movie.durationSeconds)}</td>
            <td><span class="access-pill${movie.premium ? " premium" : ""}">${movie.premium ? "Premium · 15m preview" : "Free"}</span></td>
            <td>${Number(movie.favoriteCount)}</td>
            <td><span class="status-chip${movie.active ? "" : " disabled"}">${movie.active ? "Visible" : "Hidden"}</span></td>
            <td><button class="table-action" type="button" data-action="edit-movie" data-id="${escapeHtml(movie.id)}">Edit</button> <button class="table-action danger" type="button" data-action="delete-movie" data-id="${escapeHtml(movie.id)}">Remove</button></td>
        </tr>
    `).join("");
    document.getElementById("movies-empty").hidden = state.adminMovies.length > 0;
}

function resetMovieForm() {
    const form = document.getElementById("movie-form");
    form.reset();
    document.getElementById("movie-id").value = "";
    document.getElementById("movie-year").value = new Date().getFullYear();
    document.getElementById("movie-duration").value = 90;
    document.getElementById("movie-rating").value = 7.0;
    document.getElementById("movie-active").checked = true;
    form.hidden = true;
}

function editMovie(movieId) {
    const movie = state.adminMovies.find((item) => item.id === movieId);
    if (!movie) return;
    document.getElementById("movie-id").value = movie.id;
    document.getElementById("movie-title").value = movie.title;
    document.getElementById("movie-genre").value = movie.genre;
    document.getElementById("movie-year").value = movie.releaseYear;
    document.getElementById("movie-duration").value = Math.max(1, Math.round(movie.durationSeconds / 60));
    document.getElementById("movie-rating").value = movie.rating;
    document.getElementById("movie-url").value = movie.streamUrl;
    document.getElementById("movie-poster-url").value = movie.posterUrl || "";
    document.getElementById("movie-backdrop-url").value = movie.backdropUrl || "";
    document.getElementById("movie-synopsis").value = movie.synopsis;
    document.getElementById("movie-premium").checked = movie.premium;
    document.getElementById("movie-active").checked = movie.active;
    document.getElementById("movie-form").hidden = false;
    document.getElementById("movie-form").scrollIntoView({ behavior: "smooth", block: "start" });
}

async function saveMovie(event) {
    event.preventDefault();
    const id = document.getElementById("movie-id").value;
    const payload = {
        title: document.getElementById("movie-title").value.trim(),
        genre: document.getElementById("movie-genre").value.trim(),
        releaseYear: Number(document.getElementById("movie-year").value),
        durationSeconds: Number(document.getElementById("movie-duration").value) * 60,
        rating: Number(document.getElementById("movie-rating").value),
        streamUrl: document.getElementById("movie-url").value.trim(),
        posterUrl: document.getElementById("movie-poster-url").value.trim(),
        backdropUrl: document.getElementById("movie-backdrop-url").value.trim(),
        synopsis: document.getElementById("movie-synopsis").value.trim(),
        premium: document.getElementById("movie-premium").checked,
        active: document.getElementById("movie-active").checked
    };
    try {
        await api(id ? `/api/admin/movies/${encodeURIComponent(id)}` : "/api/admin/movies", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });
        resetMovieForm();
        await loadAdmin();
        await loadMovies();
        showToast(id ? "Movie updated." : "Movie added to the catalog.");
    } catch (error) {
        showToast(error.message);
    }
}

async function changeUserStatus(userId, enabled) {
    const user = state.users.find((item) => String(item.id) === String(userId));
    if (!user) return;
    const action = enabled ? "enable" : "disable";
    if (!window.confirm(`${action[0].toUpperCase()}${action.slice(1)} access for ${user.email}?`)) return;
    await api(`/api/admin/users/${encodeURIComponent(userId)}/status`, {
        method: "PATCH",
        body: JSON.stringify({ enabled })
    });
    await loadAdmin();
    showToast(`Account ${enabled ? "enabled" : "disabled"}.`);
}

async function removeMovie(movieId) {
    const movie = state.adminMovies.find((item) => item.id === movieId);
    if (!movie || !window.confirm(`Remove "${movie.title}" from the catalog?`)) return;
    await api(`/api/admin/movies/${encodeURIComponent(movieId)}`, { method: "DELETE" });
    await loadAdmin();
    await loadMovies();
    showToast("Movie removed.");
}

function showAuth(message) {
    stopPlayer();
    elements.appView.hidden = true;
    elements.authView.hidden = false;
    state.account = null;
    clearResetTokenFromUrl();
    switchAuthTab("login");
    if (message) setAuthMessage(message);
}

async function signOut() {
    try {
        await api("/api/auth/logout", { method: "POST" });
    } finally {
        showAuth("");
        showToast("Signed out.");
    }
}

document.getElementById("login-tab").addEventListener("click", () => switchAuthTab("login"));
document.getElementById("register-tab").addEventListener("click", () => switchAuthTab("register"));
document.getElementById("forgot-password-button").addEventListener("click", showPasswordResetRequest);
document.getElementById("reset-request-back").addEventListener("click", () => switchAuthTab("login"));
document.getElementById("login-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.currentTarget.querySelector('button[type="submit"]');
    const label = button.querySelector(".login-submit-label");
    button.disabled = true;
    button.classList.add("is-loading");
    button.setAttribute("aria-busy", "true");
    label.textContent = "Signing in...";
    setAuthMessage("");
    try {
        await signIn(
            document.getElementById("login-email").value.trim(),
            document.getElementById("login-password").value);
    } catch (error) {
        setAuthMessage(error.message);
    } finally {
        button.disabled = false;
        button.classList.remove("is-loading");
        button.removeAttribute("aria-busy");
        label.textContent = "Sign in";
    }
});
document.getElementById("password-reset-request-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.currentTarget.querySelector('button[type="submit"]');
    const status = document.getElementById("reset-request-status");
    button.disabled = true;
    status.textContent = "";
    status.classList.remove("visible");
    setAuthMessage("");
    try {
        const result = await api("/api/auth/password-reset/request", {
            method: "POST",
            body: JSON.stringify({ email: document.getElementById("reset-email").value.trim() })
        });
        status.textContent = result.message;
        status.classList.add("visible");
    } catch (error) {
        setAuthMessage(error.message);
    } finally {
        button.disabled = false;
    }
});
document.getElementById("password-reset-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.currentTarget.querySelector('button[type="submit"]');
    const newPassword = document.getElementById("reset-password").value;
    if (newPassword !== document.getElementById("reset-password-confirm").value) {
        setAuthMessage("The passwords do not match.");
        return;
    }
    button.disabled = true;
    setAuthMessage("");
    try {
        await api("/api/auth/password-reset/confirm", {
            method: "POST",
            body: JSON.stringify({ token: state.passwordResetToken, newPassword })
        });
        clearResetTokenFromUrl();
        switchAuthTab("login");
        setAuthSuccess("Password reset. You can now sign in.");
    } catch (error) {
        setAuthMessage(error.message);
    } finally {
        button.disabled = false;
    }
});
document.getElementById("register-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.currentTarget.querySelector('button[type="submit"]');
    button.disabled = true;
    setAuthMessage("");
    const email = document.getElementById("register-email").value.trim();
    const password = document.getElementById("register-password").value;
    if (password !== document.getElementById("register-password-confirm").value) {
        setAuthMessage("The passwords do not match.");
        button.disabled = false;
        return;
    }
    try {
        await api("/api/auth/register", {
            method: "POST",
            body: JSON.stringify({
                displayName: document.getElementById("register-name").value.trim(),
                mobileNumber: document.getElementById("register-mobile").value.trim(),
                email,
                preferredLanguage: document.getElementById("register-language").value,
                password
            })
        });
        await signIn(email, password);
        showToast("Your CinePulse account is ready.");
    } catch (error) {
        setAuthMessage(error.message);
    } finally {
        button.disabled = false;
    }
});

document.querySelectorAll(".nav-link[data-view]").forEach((button) => {
    button.addEventListener("click", () => showView(button.dataset.view));
});
document.getElementById("filter-row").addEventListener("click", (event) => {
    const button = event.target.closest("button[data-filter]");
    if (!button) return;
    state.filter = button.dataset.filter;
    renderFilters();
    renderCatalog();
});
document.getElementById("search-input").addEventListener("input", renderCatalog);
document.getElementById("catalog-grid").addEventListener("click", handleMovieAction);
document.getElementById("favorites-grid").addEventListener("click", handleMovieAction);
["latest-grid", "free-grid", "premium-grid"].forEach((id) => {
    document.getElementById(id).addEventListener("click", handleMovieAction);
});

function handleMovieAction(event) {
    const button = event.target.closest("button[data-action]");
    if (!button) return;
    const movie = state.movies.find((item) => item.id === button.dataset.id);
    if (!movie) {
        showToast("That movie is no longer available.");
        return;
    }
    if (button.dataset.action === "favorite") {
        toggleFavorite(movie.id).catch((error) => showToast(error.message));
    } else if (button.dataset.action === "details") {
        openDetails(movie);
    } else {
        openPlayer(movie);
    }
}

document.getElementById("featured-play").addEventListener("click", () => {
    if (state.featuredMovie) openPlayer(state.featuredMovie);
});
document.getElementById("featured-info").addEventListener("click", () => {
    if (state.featuredMovie) openDetails(state.featuredMovie);
});
document.getElementById("details-play").addEventListener("click", () => {
    if (!state.detailsMovie) return;
    const movie = state.detailsMovie;
    closeDetails();
    openPlayer(movie);
});
document.getElementById("details-favorite").addEventListener("click", () => {
    if (state.detailsMovie) {
        toggleFavorite(state.detailsMovie.id).catch((error) => showToast(error.message));
        closeDetails();
    }
});
document.querySelector(".close-details").addEventListener("click", closeDetails);
elements.detailsModal.addEventListener("click", (event) => {
    if (event.target === elements.detailsModal) closeDetails();
});
document.getElementById("featured-backdrop").addEventListener("error", (event) => {
    event.currentTarget.hidden = true;
});
document.getElementById("details-poster").addEventListener("error", (event) => {
    event.currentTarget.hidden = true;
});
document.querySelector(".close-player").addEventListener("click", stopPlayer);
elements.playerModal.addEventListener("click", (event) => {
    if (event.target === elements.playerModal) stopPlayer();
});
document.getElementById("subscribe-nav").addEventListener("click", () => showSubscription(null));
document.getElementById("subscription-button").addEventListener("click", beginSubscription);
document.querySelector(".close-subscription").addEventListener("click", closeSubscription);
elements.subscriptionModal.addEventListener("click", (event) => {
    if (event.target === elements.subscriptionModal) closeSubscription();
});
document.getElementById("signout-button").addEventListener("click", () => {
    signOut().catch((error) => showToast(error.message));
});
document.getElementById("profile-form").addEventListener("submit", saveProfile);
document.getElementById("change-password-form").addEventListener("submit", changePassword);

document.getElementById("admin-users-panel").addEventListener("click", (event) => {
    const button = event.target.closest('button[data-action="user-status"]');
    if (button) {
        changeUserStatus(button.dataset.id, button.dataset.enabled === "true")
            .catch((error) => showToast(error.message));
    }
});
document.getElementById("admin-movies-panel").addEventListener("click", (event) => {
    const button = event.target.closest("button[data-action]");
    if (!button) return;
    if (button.dataset.action === "edit-movie") {
        editMovie(button.dataset.id);
    } else if (button.dataset.action === "delete-movie") {
        removeMovie(button.dataset.id).catch((error) => showToast(error.message));
    }
});
document.getElementById("new-movie-button").addEventListener("click", () => {
    resetMovieForm();
    document.getElementById("movie-form").hidden = false;
    document.getElementById("movie-form").scrollIntoView({ behavior: "smooth", block: "start" });
});
document.getElementById("cancel-movie-edit").addEventListener("click", resetMovieForm);
document.getElementById("movie-form").addEventListener("submit", saveMovie);
document.querySelectorAll(".admin-tab").forEach((button) => {
    button.addEventListener("click", () => {
        const panel = button.dataset.adminPanel;
        document.getElementById("admin-users-panel").hidden = panel !== "users";
        document.getElementById("admin-movies-panel").hidden = panel !== "movies";
        document.querySelectorAll(".admin-tab").forEach((tab) => tab.classList.toggle("active", tab === button));
    });
});

elements.video.addEventListener("playing", () => {
    elements.videoStatus.classList.add("is-hidden");
    if (state.currentMovie && state.previewRemaining >= 0 && !state.paywallActive && !state.heartbeatTimer) {
        startPreviewTimers();
    }
});
elements.video.addEventListener("waiting", () => {
    elements.videoStatus.textContent = "Buffering your stream…";
    elements.videoStatus.classList.remove("is-hidden");
});
elements.video.addEventListener("canplay", () => {
    if (!elements.video.paused) elements.videoStatus.classList.add("is-hidden");
});
elements.video.addEventListener("error", () => {
    if (state.currentMovie && !elements.video.hidden) {
        elements.videoStatus.textContent = "This video could not be played. Try again, or contact the administrator if it continues.";
        elements.videoStatus.classList.remove("is-hidden");
    }
});
elements.youtubePlayer.addEventListener("load", () => elements.videoStatus.classList.add("is-hidden"));
elements.video.addEventListener("pause", () => {
    if (state.currentMovie && state.previewRemaining >= 0) sendHeartbeat();
});
elements.video.addEventListener("ended", () => {
    stopPreviewTimers();
    showToast("You reached the end of this title.");
});
document.getElementById("fullscreen-button").addEventListener("click", async () => {
    const frame = document.getElementById("video-frame");
    try {
        if (document.fullscreenElement) {
            await document.exitFullscreen();
        } else if (frame.requestFullscreen) {
            await frame.requestFullscreen();
        } else {
            showToast("Fullscreen is not supported by this browser.");
        }
    } catch (error) {
        showToast(`Could not change fullscreen mode: ${error.message}`);
    }
});

document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
        if (!elements.subscriptionModal.hidden) closeSubscription();
        else if (!elements.playerModal.hidden) stopPlayer();
        else if (!elements.detailsModal.hidden) closeDetails();
    }
    if (event.key === "/" && document.activeElement !== document.getElementById("search-input")
            && !elements.appView.hidden && !document.getElementById("discover-view").hidden) {
        event.preventDefault();
        document.getElementById("search-input").focus();
    }
});

function initializeCursorEffects() {
    const effects = document.getElementById("cursor-effects");
    const cursor = document.getElementById("cursor-orb");
    const finePointer = window.matchMedia("(hover: hover) and (pointer: fine)");
    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
    if (!finePointer.matches || reducedMotion.matches || !cursor || !effects) return;

    document.documentElement.classList.add("custom-cursor-enabled");
    let pointerX = -100;
    let pointerY = -100;
    let frame = 0;
    let lastBubbleAt = 0;
    let lastBubbleX = -100;
    let lastBubbleY = -100;
    const bubbleColors = ["#ff4964", "#48e0bd", "#a982ff", "#ffd166"];

    document.addEventListener("pointermove", (event) => {
        if (event.pointerType !== "mouse") return;
        pointerX = event.clientX;
        pointerY = event.clientY;
        if (!frame) {
            frame = window.requestAnimationFrame(() => {
                cursor.style.transform = `translate3d(${pointerX}px,${pointerY}px,0) translate(-50%,-50%)`;
                cursor.classList.add("visible");
                frame = 0;
            });
        }

        const distance = Math.hypot(pointerX - lastBubbleX, pointerY - lastBubbleY);
        const now = performance.now();
        if (distance > 8 && now - lastBubbleAt > 55) {
            const activeBubbles = effects.querySelectorAll(".cursor-bubble");
            if (activeBubbles.length >= 20) activeBubbles[0].remove();
            const bubble = document.createElement("span");
            bubble.className = "cursor-bubble";
            bubble.style.left = `${pointerX}px`;
            bubble.style.top = `${pointerY}px`;
            bubble.style.setProperty("--bubble-color", bubbleColors[Math.floor(Math.random() * bubbleColors.length)]);
            bubble.style.setProperty("--bubble-size", `${7 + Math.random() * 9}px`);
            bubble.style.setProperty("--bubble-drift", `${(Math.random() - 0.5) * 44}px`);
            bubble.addEventListener("animationend", () => bubble.remove(), { once: true });
            effects.append(bubble);
            lastBubbleAt = now;
            lastBubbleX = pointerX;
            lastBubbleY = pointerY;
        }

        const hero = event.target instanceof Element ? event.target.closest(".hero") : null;
        if (hero) {
            const bounds = hero.getBoundingClientRect();
            hero.style.setProperty("--pointer-x", `${event.clientX - bounds.left}px`);
            hero.style.setProperty("--pointer-y", `${event.clientY - bounds.top}px`);
        }
    });

    document.addEventListener("pointerover", (event) => {
        if (event.pointerType !== "mouse" || !(event.target instanceof Element)) return;
        cursor.classList.toggle("hovering", Boolean(event.target.closest("a, button, input, textarea, select, [role='button']")));
    });
    document.addEventListener("pointerdown", (event) => {
        if (event.pointerType === "mouse") cursor.classList.add("pressed");
    });
    document.addEventListener("pointerup", () => cursor.classList.remove("pressed"));
    document.addEventListener("pointerout", (event) => {
        if (event.pointerType === "mouse" && !event.relatedTarget) {
            cursor.classList.remove("visible", "hovering", "pressed");
        }
    });
}

initializeCursorEffects();

async function initialize() {
    try {
        await refreshCsrfToken();
        const resetToken = new URLSearchParams(window.location.hash.slice(1)).get("resetToken");
        if (resetToken) {
            showPasswordResetForm(resetToken);
            return;
        }
        state.account = await api("/api/auth/me");
        await enterApp();
    } catch (error) {
        elements.appView.hidden = true;
        elements.authView.hidden = false;
        if (error.status && error.status !== 401) {
            setAuthMessage(error.message);
        }
    }
}

initialize();
