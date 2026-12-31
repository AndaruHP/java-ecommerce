const KEYCLOAK = "http://localhost:8180";
const REALM = "marketplace";
const CLIENT_ID = "storefront";
const API = "/api/1.0";
const REDIRECT_PATH = "/";

const $ = (sel, root = document) => root.querySelector(sel);

function h(value) {
	return String(value ?? "").replace(/[&<>"']/g, (ch) =>
		({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[ch],
	);
}

function money(amount, currency) {
	const n = Number(amount);
	if (Number.isNaN(n)) {
		return String(amount ?? "");
	}
	try {
		return new Intl.NumberFormat("id-ID", {
			style: "currency",
			currency: currency || "IDR",
		}).format(n);
	} catch {
		return `${amount} ${currency || ""}`.trim();
	}
}

function when(iso) {
	if (!iso) {
		return "";
	}
	return new Intl.DateTimeFormat("id-ID", {
		dateStyle: "medium",
		timeStyle: "short",
		timeZone: "Asia/Jakarta",
	}).format(new Date(iso));
}

function randomUrl(bytes) {
	const buf = new Uint8Array(bytes);
	crypto.getRandomValues(buf);
	return btoa(String.fromCharCode(...buf))
		.replace(/\+/g, "-")
		.replace(/\//g, "_")
		.replace(/=+$/g, "");
}

async function sha256Base64Url(text) {
	const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
	return btoa(String.fromCharCode(...new Uint8Array(digest)))
		.replace(/\+/g, "-")
		.replace(/\//g, "_")
		.replace(/=+$/g, "");
}

function parseJwt(token) {
	if (!token) {
		return null;
	}
	try {
		const payload = token.split(".")[1];
		const padded = payload.replace(/-/g, "+").replace(/_/g, "/") + "===".slice((payload.length + 3) % 4);
		return JSON.parse(atob(padded));
	} catch {
		return null;
	}
}

function tokenStore(key, value) {
	if (value === undefined) {
		return sessionStorage.getItem(key);
	}
	if (value === null) {
		sessionStorage.removeItem(key);
		return;
	}
	sessionStorage.setItem(key, value);
}

function accessToken() {
	return tokenStore("sf.access");
}

function claims() {
	return parseJwt(accessToken());
}

function roles() {
	const realm = claims()?.realm_access?.roles;
	return Array.isArray(realm) ? realm : [];
}

function hasRole(name) {
	return roles().includes(name);
}

function username() {
	const c = claims();
	return c?.preferred_username || c?.sub || "";
}

function isLoggedIn() {
	return Boolean(accessToken());
}

function isCustomer() {
	return hasRole("customer");
}

function tokenExpired() {
	const exp = claims()?.exp;
	return typeof exp === "number" && exp * 1000 <= Date.now() + 15000;
}

async function ensureSession() {
	if (!accessToken()) {
		return;
	}
	if (tokenExpired()) {
		await refreshAccess();
	}
}

function flash(message, into = $("#main")) {
	if (!into) {
		return;
	}
	const el = document.createElement("p");
	el.className = "flash";
	el.textContent = message;
	into.prepend(el);
}

function problemMessage(body, fallback) {
	if (body && typeof body === "object" && (body.title || body.detail)) {
		return [body.title, body.detail].filter(Boolean).join(" — ");
	}
	return fallback;
}

async function api(path, options = {}) {
	const headers = new Headers(options.headers || {});
	const token = accessToken();
	if (token) {
		headers.set("Authorization", "Bearer " + token);
	}
	if (options.body && !headers.has("Content-Type") && !(options.body instanceof FormData)) {
		headers.set("Content-Type", "application/json");
	}
	let res;
	try {
		res = await fetch(API + path, { ...options, headers });
	} catch {
		throw new Error("The shop API is unreachable. Start the gateway on port 8080.");
	}
	if (res.status === 401 && token) {
		const refreshed = await refreshAccess();
		if (refreshed) {
			headers.set("Authorization", "Bearer " + accessToken());
			try {
				return await fetch(API + path, { ...options, headers });
			} catch {
				throw new Error("The shop API is unreachable. Start the gateway on port 8080.");
			}
		}
		renderNav();
	}
	return res;
}

async function apiJson(path, options) {
	const res = await api(path, options);
	const text = await res.text();
	let body = null;
	if (text) {
		try {
			body = JSON.parse(text);
		} catch {
			body = text;
		}
	}
	if (!res.ok) {
		throw new Error(problemMessage(body, res.status + " " + res.statusText));
	}
	return body;
}

async function beginLogin() {
	const verifier = randomUrl(48);
	const state = randomUrl(16);
	tokenStore("sf.verifier", verifier);
	tokenStore("sf.state", state);
	tokenStore("sf.return", location.pathname + location.search);
	const challenge = await sha256Base64Url(verifier);
	const redirectUri = location.origin + REDIRECT_PATH;
	const url = new URL(`${KEYCLOAK}/realms/${REALM}/protocol/openid-connect/auth`);
	url.searchParams.set("client_id", CLIENT_ID);
	url.searchParams.set("response_type", "code");
	url.searchParams.set("scope", "openid");
	url.searchParams.set("redirect_uri", redirectUri);
	url.searchParams.set("code_challenge", challenge);
	url.searchParams.set("code_challenge_method", "S256");
	url.searchParams.set("state", state);
	location.href = url.toString();
}

async function exchangeCode(code, state) {
	if (state !== tokenStore("sf.state")) {
		throw new Error("Login state mismatch. Try logging in again.");
	}
	const verifier = tokenStore("sf.verifier");
	if (!verifier) {
		throw new Error("Missing PKCE verifier. Start login from this shop, not a pasted URL.");
	}
	const body = new URLSearchParams({
		grant_type: "authorization_code",
		client_id: CLIENT_ID,
		code,
		redirect_uri: location.origin + REDIRECT_PATH,
		code_verifier: verifier,
	});
	const res = await fetch(`${KEYCLOAK}/realms/${REALM}/protocol/openid-connect/token`, {
		method: "POST",
		headers: { "Content-Type": "application/x-www-form-urlencoded" },
		body,
	});
	const json = await res.json();
	if (!res.ok) {
		throw new Error(json.error_description || json.error || "Token exchange failed");
	}
	saveTokens(json);
	tokenStore("sf.verifier", null);
	tokenStore("sf.state", null);
	const back = tokenStore("sf.return") || "/";
	tokenStore("sf.return", null);
	history.replaceState({}, "", REDIRECT_PATH);
	if (back !== "/" && back !== "/index.html") {
		location.replace(back);
		return;
	}
	location.replace("/");
}

function saveTokens(json) {
	tokenStore("sf.access", json.access_token);
	tokenStore("sf.refresh", json.refresh_token || null);
	tokenStore("sf.id", json.id_token || null);
}

async function refreshAccess() {
	const refresh = tokenStore("sf.refresh");
	if (!refresh) {
		return false;
	}
	const body = new URLSearchParams({
		grant_type: "refresh_token",
		client_id: CLIENT_ID,
		refresh_token: refresh,
	});
	const res = await fetch(`${KEYCLOAK}/realms/${REALM}/protocol/openid-connect/token`, {
		method: "POST",
		headers: { "Content-Type": "application/x-www-form-urlencoded" },
		body,
	});
	if (!res.ok) {
		clearTokens();
		return false;
	}
	saveTokens(await res.json());
	return true;
}

function clearTokens() {
	["sf.access", "sf.refresh", "sf.id", "sf.verifier", "sf.state"].forEach((k) => tokenStore(k, null));
}

function logout() {
	const id = tokenStore("sf.id");
	clearTokens();
	const url = new URL(`${KEYCLOAK}/realms/${REALM}/protocol/openid-connect/logout`);
	url.searchParams.set("client_id", CLIENT_ID);
	url.searchParams.set("post_logout_redirect_uri", location.origin + "/");
	if (id) {
		url.searchParams.set("id_token_hint", id);
	}
	location.href = url.toString();
}

function renderNav() {
	const header = $("#header");
	if (!header) {
		return;
	}
	const who = isLoggedIn()
		? `<span class="who">${h(username())} (${h(roles().filter((r) => r !== "offline_access" && r !== "uma_authorization").join(", "))})</span>
			<a href="/account.html">Account</a>
			<a href="#" data-logout>Log out</a>`
		: `<span class="who muted">Guest</span><a href="#" data-login>Log in</a>`;
	header.innerHTML = `<nav>
		<a href="/">Catalog</a>
		<a href="/search.html">Search</a>
		${isCustomer() ? `<a href="/cart.html">Cart</a><a href="/orders.html">Orders</a>` : ""}
		${hasRole("seller") || hasRole("admin") ? `<a href="/seller.html">Seller</a>` : ""}
		${hasRole("admin") ? `<a href="/admin.html">Admin</a>` : ""}
		${who}
	</nav>
	<p class="muted login-note">${isLoggedIn() ? "" : "Log in opens Keycloak. The shop never asks for your password."}</p>`;
	header.querySelector("[data-login]")?.addEventListener("click", (e) => {
		e.preventDefault();
		beginLogin();
	});
	header.querySelector("[data-logout]")?.addEventListener("click", (e) => {
		e.preventDefault();
		logout();
	});
}

function pageName() {
	const path = location.pathname;
	if (path === "/" || path === "/index.html") {
		return "index";
	}
	return path.replace(/^\//, "").replace(/\.html$/, "");
}

async function catalogPage() {
	const q = new URLSearchParams(location.search).get("q") || "";
	$("#main").innerHTML = `
		<section>
			<h1>Catalog</h1>
			<form id="search-form">
				<label>Search <input name="q" value="${h(q)}"></label>
				<button type="submit">Search</button>
			</form>
		</section>
		<section id="trending"><h2>Trending</h2><p class="muted">Loading…</p></section>
		<section id="products"><h2>Products</h2><p class="muted">Loading…</p></section>`;
	$("#search-form").addEventListener("submit", (e) => {
		e.preventDefault();
		const query = new FormData(e.target).get("q");
		location.href = "/search.html?q=" + encodeURIComponent(query);
	});
	try {
		const rec = await apiJson("/recommendations/trending");
		const skus = rec?.skus || rec?.items || [];
		$("#trending").innerHTML =
			"<h2>Trending</h2>" +
			(skus.length
				? `<ul>${skus.map((s) => `<li><a href="/product.html?sku=${encodeURIComponent(s.sku || s)}">${h(s.sku || s)}</a></li>`).join("")}</ul>`
				: "<p class=\"muted\">No trending SKUs yet.</p>");
	} catch (err) {
		$("#trending").innerHTML = `<h2>Trending</h2><p class="muted">${h(err.message)}</p>`;
	}
	try {
		const page = await apiJson("/products?page=0&size=20");
		const items = page.items || [];
		$("#products").innerHTML =
			"<h2>Products</h2>" +
			(items.length
				? `<ul>${items
						.map((p) => {
							const sku = p.skus?.[0];
							const price = sku?.price;
							return `<li><a href="/product.html?id=${h(p.id)}">${h(p.name)}</a> — ${h(sku?.code || "")} — ${h(money(price?.amount, price?.currency))}</li>`;
						})
						.join("")}</ul>`
				: "<p class=\"muted\">No products yet. A seller can add one after login.</p>");
	} catch (err) {
		$("#products").innerHTML = `<h2>Products</h2><p>${h(err.message)}</p>`;
	}
}

async function searchPage() {
	const q = new URLSearchParams(location.search).get("q") || "";
	$("#main").innerHTML = `
		<h1>Search</h1>
		<form id="search-form">
			<label>Query <input name="q" value="${h(q)}"></label>
			<button type="submit">Search</button>
		</form>
		<div id="results"></div>`;
	$("#search-form").addEventListener("submit", (e) => {
		e.preventDefault();
		location.href = "/search.html?q=" + encodeURIComponent(new FormData(e.target).get("q"));
	});
	if (!q) {
		$("#results").innerHTML = "<p class=\"muted\">Type a query.</p>";
		return;
	}
	try {
		const data = await apiJson("/search?q=" + encodeURIComponent(q));
		const hits = data.items || data.hits || data.products || [];
		$("#results").innerHTML = hits.length
			? `<ul>${hits
					.map((p) => {
						const id = p.id || p.productId || "";
						const sku = p.sku || p.code || p.skus?.[0] || "";
						const href = id ? `/product.html?id=${encodeURIComponent(id)}` : `/product.html?sku=${encodeURIComponent(sku)}`;
						return `<li><a href="${href}">${h(p.name || sku || id)}</a>${sku ? ` — ${h(sku)}` : ""}</li>`;
					})
					.join("")}</ul>`
			: "<p class=\"muted\">No hits.</p>";
	} catch (err) {
		flash(err.message);
	}
}

async function loadProduct() {
	const params = new URLSearchParams(location.search);
	const id = params.get("id");
	const sku = params.get("sku");
	if (id) {
		return apiJson("/products/" + encodeURIComponent(id));
	}
	if (sku) {
		return apiJson("/products/sku/" + encodeURIComponent(sku));
	}
	throw new Error("Missing product id or sku");
}

async function productPage() {
	$("#main").innerHTML = "<p class=\"muted\">Loading product…</p>";
	try {
		const product = await loadProduct();
		const sku = product.skus?.[0]?.code;
		const price = product.skus?.[0]?.price;
		let stockLabel = "unknown";
		if (sku) {
			try {
				const stock = await apiJson("/stock/" + encodeURIComponent(sku));
				stockLabel = String(stock.available ?? stock.quantity ?? JSON.stringify(stock));
			} catch (err) {
				stockLabel = err.message;
			}
		}
		let reviews = [];
		if (sku) {
			try {
				reviews = await apiJson("/reviews?sku=" + encodeURIComponent(sku));
			} catch {
				reviews = [];
			}
		}
		async function recBlock(title, path) {
			try {
				const rec = await apiJson(path);
				const skus = rec?.skus || rec?.items || [];
				return `<section><h2>${h(title)}</h2>${
					skus.length
						? `<ul>${skus.map((s) => `<li><a href="/product.html?sku=${encodeURIComponent(s.sku || s)}">${h(s.sku || s)}</a></li>`).join("")}</ul>`
						: "<p class=\"muted\">None yet.</p>"
				}</section>`;
			} catch (err) {
				return `<section><h2>${h(title)}</h2><p class="muted">${h(err.message)}</p></section>`;
			}
		}
		const together = sku ? await recBlock("Bought together", "/recommendations/bought-together?sku=" + encodeURIComponent(sku)) : "";
		const similar = sku ? await recBlock("Similar", "/recommendations/similar?sku=" + encodeURIComponent(sku)) : "";
		$("#main").innerHTML = `
			<h1>${h(product.name)}</h1>
			<p>SKU ${h(sku)} — ${h(money(price?.amount, price?.currency))} — stock ${h(stockLabel)}</p>
			${
				isCustomer()
					? `<form id="add-cart"><label>Quantity <input name="qty" type="number" min="1" value="1"></label><button type="submit">Add to cart</button></form>`
					: `<p class="muted">${isLoggedIn() ? "Only a customer account can add this to a cart. Alice is the seeded customer." : "Log in as a customer to add this to a cart."}</p>`
			}
			<section><h2>Reviews</h2>${
				reviews.length
					? `<ul>${reviews.map((r) => `<li>${h(r.rating)}/5 — ${h(r.comment || "")}</li>`).join("")}</ul>`
					: "<p class=\"muted\">No reviews.</p>"
			}</section>
			${together}${similar}`;
		$("#add-cart")?.addEventListener("submit", async (e) => {
			e.preventDefault();
			try {
				await apiJson("/cart/items", {
					method: "POST",
					body: JSON.stringify({ sku, quantity: Number(new FormData(e.target).get("qty")) }),
				});
				location.href = "/cart.html";
			} catch (err) {
				flash(err.message);
			}
		});
	} catch (err) {
		$("#main").innerHTML = `<p>${h(err.message)}</p>`;
	}
}

async function cartPage() {
	if (!isCustomer()) {
		$("#main").innerHTML = `<p>${isLoggedIn() ? "Cart is only for a customer account." : "Log in to see your cart."}</p>`;
		return;
	}
	try {
		const cart = await apiJson("/cart");
		const items = cart.items || [];
		const total = items.reduce((sum, i) => sum + Number(i.unitAmount || 0) * Number(i.quantity || 0), 0);
		const currency = items[0]?.currency || "IDR";
		$("#main").innerHTML = `
			<h1>Cart</h1>
			${items.length ? `<table><thead><tr><th>SKU</th><th>Qty</th><th>Price</th><th>Line</th><th></th></tr></thead><tbody>${items
				.map(
					(i) =>
						`<tr><td>${h(i.sku)}</td><td>${h(i.quantity)}</td><td>${h(money(i.unitAmount, i.currency))}</td><td>${h(money(Number(i.unitAmount) * Number(i.quantity), i.currency))}</td><td><button data-sku="${h(i.sku)}">Remove</button></td></tr>`,
				)
				.join("")}</tbody></table>
				<p>Total ${h(money(total, currency))}</p>
				${items.length === 1 ? `<p><a href="/checkout.html">Checkout</a></p>` : `<p class="muted">Checkout accepts one SKU. Remove the extra line first.</p>`}
				<p><button data-clear>Clear cart</button></p>` : "<p class=\"muted\">Cart is empty.</p>"}`;
		$("#main").querySelectorAll("[data-sku]").forEach((btn) => {
			btn.addEventListener("click", async () => {
				try {
					await apiJson("/cart/items/" + encodeURIComponent(btn.dataset.sku), { method: "DELETE" });
					cartPage();
				} catch (err) {
					flash(err.message);
				}
			});
		});
		$("[data-clear]")?.addEventListener("click", async () => {
			try {
				await apiJson("/cart", { method: "DELETE" });
				cartPage();
			} catch (err) {
				flash(err.message);
			}
		});
	} catch (err) {
		$("#main").innerHTML = `<p>${h(err.message)}</p>`;
	}
}

async function checkoutPage() {
	if (!isCustomer()) {
		$("#main").innerHTML = `<p>${isLoggedIn() ? "Checkout is only for a customer account." : "Log in to check out."}</p>`;
		return;
	}
	let cart;
	try {
		cart = await apiJson("/cart");
	} catch (err) {
		$("#main").innerHTML = `<p>${h(err.message)}</p>`;
		return;
	}
	const items = cart.items || [];
	if (items.length !== 1) {
		$("#main").innerHTML = `<h1>Checkout</h1><p>${items.length ? "Checkout accepts one SKU. Fix the cart first." : "Cart is empty."}</p><p><a href="/cart.html">Back to cart</a></p>`;
		return;
	}
	const line = items[0];
	const subtotal = Number(line.unitAmount || 0) * Number(line.quantity || 0);
	$("#main").innerHTML = `
		<h1>Checkout</h1>
		<p>${h(line.sku)} × ${h(line.quantity)} — ${h(money(subtotal, line.currency))}</p>
		<p class="muted">Payment and shipping are mocked and succeed on this form. Voucher SAVE10 takes 10% off.</p>
		<form id="place">
			<label>Voucher <input name="voucher" placeholder="SAVE10"></label>
			<button type="submit">Place order</button>
		</form>`;
	$("#place").addEventListener("submit", async (e) => {
		e.preventDefault();
		const button = e.target.querySelector("button");
		button.disabled = true;
		const voucher = String(new FormData(e.target).get("voucher") || "").trim();
		const headers = {
			"Idempotency-Key": crypto.randomUUID(),
			"X-Mock-Payment": "SUCCESS",
			"X-Mock-Shipping": "SUCCESS",
		};
		if (voucher) {
			headers["X-Voucher"] = voucher;
		}
		try {
			const order = await apiJson("/orders", { method: "POST", headers });
			location.href = "/order.html?id=" + encodeURIComponent(order.id);
		} catch (err) {
			button.disabled = false;
			flash(err.message);
		}
	});
}

async function ordersPage() {
	if (!isCustomer()) {
		$("#main").innerHTML = `<p>${isLoggedIn() ? "Orders are listed for a customer account." : "Log in to see orders."}</p>`;
		return;
	}
	try {
		const orders = await apiJson("/orders");
		$("#main").innerHTML = `<h1>My orders</h1>${
			orders.length
				? `<table><thead><tr><th>Id</th><th>SKU</th><th>Status</th></tr></thead><tbody>${orders
						.map(
							(o) =>
								`<tr><td><a href="/order.html?id=${h(o.id)}">${h(o.id)}</a></td><td>${h(o.sku)}</td><td>${h(o.status)}</td></tr>`,
						)
						.join("")}</tbody></table>`
				: "<p class=\"muted\">No orders yet.</p>"
		}`;
	} catch (err) {
		$("#main").innerHTML = `<p>${h(err.message)}</p>`;
	}
}

async function orderPage() {
	const id = new URLSearchParams(location.search).get("id");
	if (!id) {
		$("#main").innerHTML = "<p>Missing order id.</p>";
		return;
	}
	try {
		const order = await apiJson("/orders/" + encodeURIComponent(id));
		let sagaHtml = "";
		try {
			const saga = await apiJson("/orders/" + encodeURIComponent(id) + "/saga");
			sagaHtml = `<section><h2>Saga</h2><p>${h(saga.status)} — last ${h(saga.lastStep)} — ${h(when(saga.startedAt))}</p></section>`;
		} catch (err) {
			sagaHtml = `<section><h2>Saga</h2><p class="muted">${h(err.message)}</p></section>`;
		}
		const canReview = isCustomer() && String(order.status).toUpperCase() === "PAID";
		$("#main").innerHTML = `
			<h1>Order</h1>
			<p>${h(order.sku)} × ${h(order.quantity)} — ${h(order.status)}</p>
			<p>Payable ${h(money(order.payableAmount, order.currency))}</p>
			${order.voucherCode ? `<p>Voucher ${h(order.voucherCode)}</p>` : ""}
			${sagaHtml}
			<section id="shipment"><h2>Shipment</h2><p class="muted">Loading…</p></section>
			<section id="notification"><h2>Notification</h2><p class="muted">Loading…</p></section>
			${
				canReview
					? `<section><h2>Review</h2><form id="review">
						<label>Rating <input name="rating" type="number" min="1" max="5" value="5"></label>
						<label>Comment <textarea name="comment"></textarea></label>
						<button type="submit">Submit review</button>
					</form></section>`
					: `<p class="muted">${String(order.status).toUpperCase() === "PAID" ? "Only the customer who bought this order can review it." : "A review can be sent after the order is PAID."}</p>`
			}`;
		try {
			const shipment = await apiJson("/orders/" + encodeURIComponent(id) + "/shipment");
			$("#shipment").innerHTML = `<h2>Shipment</h2><p>${h(shipment.courier)} — ${h(shipment.status)}</p>`;
		} catch (err) {
			$("#shipment").innerHTML = `<h2>Shipment</h2><p class="muted">${h(err.message)}</p>`;
		}
		try {
			const note = await apiJson("/orders/" + encodeURIComponent(id) + "/notification");
			$("#notification").innerHTML = `<h2>Notification</h2><p>Sent to ${h(note.to)} at ${h(when(note.sentAt))}</p>`;
		} catch (err) {
			$("#notification").innerHTML = `<h2>Notification</h2><p class="muted">${h(err.message)}</p>`;
		}
		$("#review")?.addEventListener("submit", async (e) => {
			e.preventDefault();
			const data = new FormData(e.target);
			try {
				await apiJson("/reviews", {
					method: "POST",
					body: JSON.stringify({
						orderId: id,
						rating: Number(data.get("rating")),
						comment: data.get("comment"),
					}),
				});
				flash("Review saved.");
				e.target.reset();
			} catch (err) {
				flash(err.message);
			}
		});
	} catch (err) {
		$("#main").innerHTML = `<p>${h(err.message)}</p>`;
	}
}

async function accountPage() {
	if (!isLoggedIn()) {
		$("#main").innerHTML = "<p>Log in to manage your profile.</p>";
		return;
	}
	try {
		const me = await apiJson("/me");
		$("#main").innerHTML = `
			<h1>Account</h1>
			<p>Display name ${h(me.displayName)} — seller ${h(me.sellerStatus || "none")}</p>
			<form id="rename">
				<label>Display name <input name="displayName" value="${h(me.displayName || "")}"></label>
				<button type="submit">Save name</button>
			</form>
			<section>
				<h2>Addresses</h2>
				<ul>${(me.addresses || []).map((a) => `<li>${h(a.line1)}, ${h(a.city)} ${h(a.postalCode)}</li>`).join("") || "<li class=\"muted\">None</li>"}</ul>
				<form id="address">
					<label>Line 1 <input name="line1" required></label>
					<label>City <input name="city" required></label>
					<label>Postal code <input name="postalCode" required></label>
					<button type="submit">Add address</button>
				</form>
			</section>
			<section>
				<h2>Become a seller</h2>
				<p class="muted">After Carol approves, log out and log in again so the new seller role is on your token.</p>
				<button type="button" id="apply">Apply as seller</button>
			</section>`;
		$("#rename").addEventListener("submit", async (e) => {
			e.preventDefault();
			try {
				await apiJson("/me", {
					method: "PUT",
					body: JSON.stringify({ displayName: new FormData(e.target).get("displayName") }),
				});
				accountPage();
			} catch (err) {
				flash(err.message);
			}
		});
		$("#address").addEventListener("submit", async (e) => {
			e.preventDefault();
			const data = Object.fromEntries(new FormData(e.target).entries());
			try {
				await apiJson("/me/addresses", { method: "POST", body: JSON.stringify(data) });
				accountPage();
			} catch (err) {
				flash(err.message);
			}
		});
		$("#apply").addEventListener("click", async () => {
			try {
				await apiJson("/me/seller-application", { method: "POST" });
				accountPage();
			} catch (err) {
				flash(err.message);
			}
		});
	} catch (err) {
		$("#main").innerHTML = `<p>${h(err.message)}</p>`;
	}
}

async function sellerPage() {
	if (!hasRole("seller") && !hasRole("admin")) {
		$("#main").innerHTML = "<p>Seller role required. Apply from Account, then wait for admin approval (and a new login so the JWT picks up the role).</p>";
		return;
	}
	$("#main").innerHTML = `
		<h1>Seller desk</h1>
		<form id="create">
			<h2>New product</h2>
			<label>Name <input name="name" required></label>
			<label>SKU <input name="sku" required></label>
			<label>Price amount <input name="amount" value="75000.00" required></label>
			<label>Currency <input name="currency" value="IDR" maxlength="3" required></label>
			<label>Stock <input name="stock" type="number" min="0" value="10"></label>
			<button type="submit">Create</button>
		</form>
		<form id="stock">
			<h2>Set stock</h2>
			<label>SKU <input name="sku" required></label>
			<label>Available <input name="available" type="number" min="0" required></label>
			<button type="submit">Update stock</button>
		</form>
		<section id="mine"><h2>Your products</h2><p class="muted">Loading…</p></section>
		<section id="incoming"><h2>Incoming orders</h2><p class="muted">Loading…</p></section>`;
	$("#create").addEventListener("submit", async (e) => {
		e.preventDefault();
		const data = Object.fromEntries(new FormData(e.target).entries());
		try {
			const created = await apiJson("/products", {
				method: "POST",
				body: JSON.stringify({
					name: data.name,
					skus: [{ code: data.sku, price: { amount: data.amount, currency: data.currency } }],
				}),
			});
			await apiJson("/stock/" + encodeURIComponent(data.sku), {
				method: "PUT",
				body: JSON.stringify({ available: Number(data.stock) }),
			});
			flash("Created " + created.id);
			sellerPage();
		} catch (err) {
			flash(err.message);
		}
	});
	$("#stock").addEventListener("submit", async (e) => {
		e.preventDefault();
		const data = Object.fromEntries(new FormData(e.target).entries());
		try {
			await apiJson("/stock/" + encodeURIComponent(data.sku), {
				method: "PUT",
				body: JSON.stringify({ available: Number(data.available) }),
			});
			flash("Stock updated");
		} catch (err) {
			flash(err.message);
		}
	});
	try {
		const page = await apiJson("/products?page=0&size=50");
		const sub = claims()?.sub;
		const mine = (page.items || []).filter((p) => p.sellerId === sub);
		$("#mine").innerHTML =
			"<h2>Your products</h2>" +
			(mine.length
				? `<ul>${mine
						.map((p) => {
							const sku = p.skus?.[0];
							return `<li><a href="/product.html?id=${h(p.id)}">${h(p.name)}</a> — ${h(sku?.code || "")} — ${h(money(sku?.price?.amount, sku?.price?.currency))}</li>`;
						})
						.join("")}</ul>`
				: "<p class=\"muted\">No visible products for this seller on the first page.</p>");
	} catch (err) {
		$("#mine").innerHTML = `<h2>Your products</h2><p>${h(err.message)}</p>`;
	}
	try {
		const incoming = await apiJson("/orders/incoming");
		$("#incoming").innerHTML =
			"<h2>Incoming orders</h2>" +
			(incoming.length
				? `<ul>${incoming.map((o) => `<li>${h(o.sku)} × ${h(o.quantity)} — ${h(o.status)} — ${h(money(o.payableAmount, o.currency))}</li>`).join("")}</ul>`
				: "<p class=\"muted\">No orders for your shop yet.</p>");
	} catch (err) {
		$("#incoming").innerHTML = `<h2>Incoming orders</h2><p>${h(err.message)}</p>`;
	}
}

async function adminPage() {
	if (!hasRole("admin")) {
		$("#main").innerHTML = "<p>Admin role required (user carol).</p>";
		return;
	}
	$("#main").innerHTML = `
		<h1>Admin</h1>
		<section id="sellers"><h2>Seller applications</h2><p class="muted">Loading…</p></section>
		<form id="hide">
			<h2>Hide product</h2>
			<label>Product id <input name="id" required></label>
			<button type="submit">Hide</button>
		</form>
		<form id="unhide">
			<h2>Unhide product</h2>
			<label>Product id <input name="id" required></label>
			<button type="submit">Unhide</button>
		</form>
		<section id="catalog"><h2>Visible products</h2><p class="muted">Loading…</p></section>
		<section id="payouts"><h2>Payouts</h2><p class="muted">Loading…</p></section>`;
	$("#hide").addEventListener("submit", async (e) => {
		e.preventDefault();
		const id = new FormData(e.target).get("id");
		try {
			const res = await api("/admin/products/" + encodeURIComponent(id) + "/hide", { method: "POST" });
			if (!res.ok) {
				const body = await res.json().catch(() => ({}));
				throw new Error(problemMessage(body, res.statusText));
			}
			flash("Hidden");
		} catch (err) {
			flash(err.message);
		}
	});
	$("#unhide").addEventListener("submit", async (e) => {
		e.preventDefault();
		const id = new FormData(e.target).get("id");
		try {
			const res = await api("/admin/products/" + encodeURIComponent(id) + "/unhide", { method: "POST" });
			if (!res.ok) {
				const body = await res.json().catch(() => ({}));
				throw new Error(problemMessage(body, res.statusText));
			}
			flash("Visible again");
		} catch (err) {
			flash(err.message);
		}
	});
	try {
		const apps = await apiJson("/admin/seller-applications");
		$("#sellers").innerHTML =
			"<h2>Seller applications</h2>" +
			(apps.length
				? `<table><thead><tr><th>Name</th><th>Application</th><th>Status</th><th></th></tr></thead><tbody>${apps
						.map(
							(a) =>
								`<tr><td>${h(a.displayName)}</td><td>${h(a.sellerApplicationId)}</td><td>${h(a.sellerStatus)}</td><td>
								<button data-approve="${h(a.sellerApplicationId)}">Approve</button>
								<button data-reject="${h(a.sellerApplicationId)}">Reject</button></td></tr>`,
						)
						.join("")}</tbody></table>`
				: "<p class=\"muted\">None pending.</p>");
		$("#sellers").querySelectorAll("[data-approve]").forEach((btn) => {
			btn.addEventListener("click", async () => {
				try {
					await apiJson("/admin/seller-applications/" + btn.dataset.approve + "/approve", { method: "POST" });
					adminPage();
				} catch (err) {
					flash(err.message);
				}
			});
		});
		$("#sellers").querySelectorAll("[data-reject]").forEach((btn) => {
			btn.addEventListener("click", async () => {
				try {
					await apiJson("/admin/seller-applications/" + btn.dataset.reject + "/reject", { method: "POST" });
					adminPage();
				} catch (err) {
					flash(err.message);
				}
			});
		});
	} catch (err) {
		$("#sellers").innerHTML = `<h2>Seller applications</h2><p>${h(err.message)}</p>`;
	}
	try {
		const page = await apiJson("/products?page=0&size=50");
		const items = page.items || [];
		$("#catalog").innerHTML =
			"<h2>Visible products</h2>" +
			(items.length
				? `<table><thead><tr><th>Name</th><th>Id</th><th></th></tr></thead><tbody>${items
						.map(
							(p) =>
								`<tr><td>${h(p.name)}</td><td>${h(p.id)}</td><td><button data-hide="${h(p.id)}">Hide</button></td></tr>`,
						)
						.join("")}</tbody></table>`
				: "<p class=\"muted\">No visible products.</p>");
		$("#catalog").querySelectorAll("[data-hide]").forEach((btn) => {
			btn.addEventListener("click", async () => {
				try {
					const res = await api("/admin/products/" + encodeURIComponent(btn.dataset.hide) + "/hide", { method: "POST" });
					if (!res.ok) {
						const body = await res.json().catch(() => ({}));
						throw new Error(problemMessage(body, res.statusText));
					}
					adminPage();
				} catch (err) {
					flash(err.message);
				}
			});
		});
	} catch (err) {
		$("#catalog").innerHTML = `<h2>Visible products</h2><p>${h(err.message)}</p>`;
	}
	try {
		const report = await apiJson("/admin/payouts");
		const lines = report.payments || [];
		$("#payouts").innerHTML = `<h2>Payouts</h2>
			<p>Gross ${h(money(report.totalGross, report.currency))} — commission ${h(money(report.totalCommission, report.currency))} — payout ${h(money(report.totalPayout, report.currency))}</p>
			${
				lines.length
					? `<table><thead><tr><th>Payment</th><th>Payout</th></tr></thead><tbody>${lines
							.map((l) => `<tr><td>${h(l.paymentId || l.id)}</td><td>${h(money(l.payout, l.currency || report.currency))}</td></tr>`)
							.join("")}</tbody></table>`
					: "<p class=\"muted\">No succeeded payments.</p>"
			}`;
	} catch (err) {
		$("#payouts").innerHTML = `<h2>Payouts</h2><p>${h(err.message)}</p>`;
	}
}

const pages = {
	index: catalogPage,
	search: searchPage,
	product: productPage,
	cart: cartPage,
	checkout: checkoutPage,
	orders: ordersPage,
	order: orderPage,
	account: accountPage,
	seller: sellerPage,
	admin: adminPage,
};

async function boot() {
	if (location.origin !== "http://localhost:8080") {
		$("#main").innerHTML =
			"<p>Open the shop at <a href=\"http://localhost:8080/\">http://localhost:8080/</a>. The gateway serves these pages. Opening index.html, the IntelliJ preview, or port 3000 calls the wrong server, so login is rejected and the catalog returns 404.</p>";
		return;
	}
	const params = new URLSearchParams(location.search);
	if (params.get("code")) {
		$("#main").textContent = "Finishing login…";
		try {
			await exchangeCode(params.get("code"), params.get("state"));
		} catch (err) {
			renderNav();
			$("#main").innerHTML = `<p>${h(err.message)}</p>`;
		}
		return;
	}
	await ensureSession();
	renderNav();
	const run = pages[pageName()];
	if (run) {
		await run();
	} else {
		$("#main").innerHTML = "<p>Unknown page.</p>";
	}
}

document.addEventListener("DOMContentLoaded", boot);
