const $ = (selector) => document.querySelector(selector);

const el = (tag, props = {}, children = []) => {
  const node = document.createElement(tag);
  Object.assign(node, props);
  children.forEach((child) => node.append(child));
  return node;
};

const state = {
  merchant: null,
  keys: [],
};

const api = async (path, options = {}) => {
  const response = await fetch("/api" + path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  const text = await response.text();
  let body = null;
  try {
    body = text ? JSON.parse(text) : null;
  } catch (error) {
    body = null;
  }
  if (!response.ok) {
    const failure = new Error((body && body.detail) || "Request failed with status " + response.status + ".");
    failure.problem = body;
    throw failure;
  }
  return body;
};

const formatDate = (value) => (value ? new Date(value).toLocaleString() : "\u2014");

const showNotice = (message, ok = false) => {
  const notice = $("#notice");
  notice.textContent = message;
  notice.classList.toggle("ok", ok);
  notice.hidden = false;
};

const clearNotice = () => {
  $("#notice").hidden = true;
};

const showView = (name) => {
  ["merchants", "onboard", "keys"].forEach((view) => {
    $("#view-" + view).hidden = view !== name;
  });
  const activeTab = name === "keys" ? "merchants" : name;
  document.querySelectorAll(".tab").forEach((tab) => {
    tab.classList.toggle("active", tab.dataset.view === activeTab);
  });
};

const statusPill = (label, ok) => el("span", { className: ok ? "pill ok" : "pill", textContent: label });

const fillSelect = (select, options, placeholder) => {
  select.append(el("option", { value: "", textContent: placeholder }));
  options.forEach((option) => select.append(el("option", { value: option.value, textContent: option.label })));
};

const renderMerchants = (merchants) => {
  const rows = $("#merchant-rows");
  rows.replaceChildren();
  $("#merchants-empty").hidden = merchants.length > 0;
  merchants.forEach((merchant) => {
    const keysButton = el("button", { type: "button", className: "button secondary small", textContent: "Keys" });
    keysButton.addEventListener("click", () => openKeys(merchant));
    rows.append(
      el("tr", {}, [
        el("td", { className: "mono", textContent: merchant.merchant_code }),
        el("td", {}, [merchant.legal_name, el("small", { textContent: merchant.display_name })]),
        el("td", {}, [statusPill(merchant.status, merchant.status === "active")]),
        el("td", { textContent: formatDate(merchant.created_at) }),
        el("td", { className: "right" }, [keysButton]),
      ])
    );
  });
};

const loadMerchants = async () => {
  try {
    renderMerchants(await api("/v1/merchants"));
  } catch (error) {
    showNotice("Could not load merchants. " + error.message);
  }
};

const renderKeys = (keys) => {
  const rows = $("#key-rows");
  rows.replaceChildren();
  $("#keys-empty").hidden = keys.length > 0;
  keys.forEach((key) => {
    rows.append(
      el("tr", {}, [
        el("td", { className: "mono", textContent: key.prefix + "\u2026" + key.last4 }),
        el("td", { textContent: key.type }),
        el("td", { textContent: key.mode }),
        el("td", {}, [statusPill(key.revoked_at ? "Revoked" : "Active", !key.revoked_at)]),
        el("td", { textContent: formatDate(key.created_at) }),
        el("td", { textContent: formatDate(key.revoked_at) }),
      ])
    );
  });
};

const loadKeys = async () => {
  try {
    state.keys = await api("/v1/merchants/" + state.merchant.id + "/api-keys");
    renderKeys(state.keys);
  } catch (error) {
    showNotice("Could not load keys. " + error.message);
  }
};

const openKeys = async (merchant) => {
  state.merchant = merchant;
  state.keys = [];
  $("#keys-title").textContent = merchant.legal_name;
  $("#keys-subtitle").textContent = merchant.merchant_code + " \u00b7 " + merchant.id;
  $("#secret-panel").hidden = true;
  $("#secret-value").value = "";
  renderKeys([]);
  showView("keys");
  await loadKeys();
};

const generateKey = async (event) => {
  event.preventDefault();
  clearNotice();
  const form = event.target;
  const type = form.elements.type.value;
  const mode = form.elements.mode.value;
  const existing = state.keys.some((key) => key.type === type && key.mode === mode && !key.revoked_at);
  if (existing && !window.confirm("This merchant already has a working " + type + " " + mode + " key. Generating a new one revokes it immediately. Continue?")) {
    return;
  }
  const button = form.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    const created = await api("/v1/merchants/" + state.merchant.id + "/api-keys", {
      method: "POST",
      body: JSON.stringify({ type, mode }),
    });
    $("#secret-value").value = created.secret;
    $("#secret-panel").hidden = false;
    $("#copy-secret").textContent = "Copy";
    await loadKeys();
  } catch (error) {
    showNotice("Could not generate the key. " + error.message);
  } finally {
    button.disabled = false;
  }
};

const copySecret = async () => {
  const input = $("#secret-value");
  input.select();
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(input.value);
    } else {
      document.execCommand("copy");
    }
    $("#copy-secret").textContent = "Copied";
  } catch (error) {
    showNotice("Copy failed. Select the key and copy it manually.");
  }
};

const clearFieldErrors = (form) => {
  form.querySelectorAll(".field").forEach((field) => {
    field.classList.remove("invalid");
    const message = field.querySelector(".error");
    if (message) {
      message.textContent = "";
    }
  });
};

const showFieldErrors = (form, errors) => {
  const unmatched = [];
  errors.forEach((error) => {
    const input = form.elements[error.field];
    const field = input && input.closest ? input.closest(".field") : null;
    if (!field) {
      unmatched.push(error.field + " " + error.message);
      return;
    }
    field.classList.add("invalid");
    field.querySelector(".error").textContent = error.message;
  });
  return unmatched;
};

const buildMerchantPayload = (form) => {
  const data = new FormData(form);
  const value = (name) => {
    const text = (data.get(name) || "").trim();
    return text === "" ? undefined : text;
  };
  const upper = (name) => {
    const text = value(name);
    return text ? text.toUpperCase() : undefined;
  };
  const gstin = upper("gstin");
  const selectedState = STATES.find((item) => item.code === value("address.state"));
  return {
    legal_name: value("legal_name"),
    display_name: value("display_name"),
    business_type: value("business_type"),
    mcc: value("mcc"),
    pan: upper("pan"),
    gstin,
    state_code: gstin || !selectedState ? undefined : selectedState.gst,
    email: value("email"),
    phone: value("phone"),
    website: value("website"),
    address: {
      line1: value("address.line1"),
      line2: value("address.line2"),
      city: value("address.city"),
      state: value("address.state"),
      postal_code: value("address.postal_code"),
    },
    country: "IN",
    default_currency: value("default_currency"),
  };
};

const onboardMerchant = async (event) => {
  event.preventDefault();
  clearNotice();
  const form = event.target;
  clearFieldErrors(form);
  const payload = buildMerchantPayload(form);
  const button = form.querySelector("button[type=submit]");
  button.disabled = true;
  try {
    const created = await api("/v1/merchants", { method: "POST", body: JSON.stringify(payload) });
    form.reset();
    loadMerchants();
    await openKeys({
      id: created.id,
      merchant_code: created.merchant_code,
      legal_name: payload.legal_name,
      display_name: payload.display_name,
      status: created.status,
      created_at: created.created_at,
    });
    showNotice("Merchant " + created.merchant_code + " onboarded. Generate its first key below.", true);
  } catch (error) {
    const errors = (error.problem && error.problem.errors) || [];
    const unmatched = showFieldErrors(form, errors);
    const summary = errors.length > 0 ? "Fix the highlighted fields." : error.message;
    showNotice([summary].concat(unmatched).join(" "));
  } finally {
    button.disabled = false;
  }
};

const start = () => {
  const form = $("#onboard-form");
  fillSelect(form.elements.business_type, BUSINESS_TYPES.map((item) => ({ value: item.code, label: item.name })), "Select a business type");
  fillSelect(form.elements.mcc, MCC_CODES.map((item) => ({ value: item.code, label: item.code + " \u00b7 " + item.name })), "Select a category");
  fillSelect(form.elements["address.state"], STATES.map((item) => ({ value: item.code, label: item.name })), "Select a state");

  document.querySelectorAll(".tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      clearNotice();
      showView(tab.dataset.view);
      if (tab.dataset.view === "merchants") {
        loadMerchants();
      }
    });
  });

  $("#refresh-merchants").addEventListener("click", () => {
    clearNotice();
    loadMerchants();
  });
  $("#back-to-merchants").addEventListener("click", () => {
    clearNotice();
    showView("merchants");
    loadMerchants();
  });
  $("#copy-secret").addEventListener("click", copySecret);
  $("#generate-form").addEventListener("submit", generateKey);
  form.addEventListener("submit", onboardMerchant);

  loadMerchants();
};

start();
