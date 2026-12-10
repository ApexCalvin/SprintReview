const API_BASE_URL = "http://localhost:8080/api";

const entryList = document.querySelector("#entries-list");
const feedStatus = document.querySelector("#feed-status");
const entryForm = document.querySelector("#entry-form");
const tagSearchForm = document.querySelector("#tag-search-form");
const tagSearchInput = document.querySelector("#tag-search-input");
const clearSearchButton = document.querySelector("#clear-search");
const activeFilter = document.querySelector("#active-filter");
const activeFilterName = document.querySelector("#active-filter-name");
const toast = document.querySelector("#toast");

let entries = [];
let activeTag = "";
let toastTimer;

function normalizeTag(value) {
  return value.trim().replace(/^#+/, "").toLowerCase();
}

function displayTagName(normalizedName) {
  const savedName = entries.flatMap((entry) => entry.hashtags || [])
    .find((tag) => normalizeTag(tag) === normalizedName);
  if (savedName) return savedName;
  return normalizedName ? normalizedName[0].toUpperCase() + normalizedName.slice(1) : "";
}

function escapeHtml(value = "") {
  return String(value).replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;"
  })[character]);
}

function formatDate(value) {
  if (!value) return "Date unavailable";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "Date unavailable";
  return new Intl.DateTimeFormat(undefined, {
    weekday: "long",
    month: "long",
    day: "numeric",
    year: "numeric"
  }).format(date);
}

function showToast(message, isError = false) {
  window.clearTimeout(toastTimer);
  toast.textContent = message;
  toast.classList.toggle("error", isError);
  toast.classList.add("visible");
  toastTimer = window.setTimeout(() => toast.classList.remove("visible"), 3800);
}

function setStatus(message = "", isError = false) {
  feedStatus.textContent = message;
  feedStatus.classList.toggle("error", isError);
}

function explainApiError(error) {
  if (error instanceof TypeError) {
    return "Could not reach the API. Make sure the Sprint Review backend is running at localhost:8080 and allows requests from this page.";
  }
  return error.message || "Something went wrong. Please try again.";
}

async function apiRequest(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers
    }
  });

  if (!response.ok) {
    let detail = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      detail = body.detail || body.message || body.error || detail;
    } catch {
      // Keep the status-based message when the server returns no JSON body.
    }
    throw new Error(detail);
  }

  if (response.status === 204) return null;
  return response.json();
}

function getFilteredEntries() {
  return entries
    .filter((entry) => !activeTag || (entry.hashtags || []).some((tag) => normalizeTag(tag) === activeTag))
    .sort((left, right) => new Date(right.createdAt || 0) - new Date(left.createdAt || 0));
}

function renderTag(tag) {
  const safeTag = escapeHtml(tag);
  const selected = normalizeTag(tag) === activeTag;
  return `<button class="hashtag-chip${selected ? " active" : ""}" type="button" data-tag="${safeTag}" aria-pressed="${selected}">#${safeTag}</button>`;
}

function renderEntry(entry) {
  const tags = [...new Set(entry.hashtags || [])];
  const tagMarkup = tags.length
    ? `<div class="entry-tags" aria-label="Hashtags">${tags.map(renderTag).join("")}</div>`
    : "";

  return `
    <article class="entry-card" data-entry-id="${escapeHtml(entry.id)}">
      <div class="entry-topline">
        <time class="entry-date" datetime="${escapeHtml(entry.createdAt || "")}">${escapeHtml(formatDate(entry.createdAt))}</time>
        <button class="delete-entry" type="button" data-delete-id="${escapeHtml(entry.id)}" aria-label="Delete ${escapeHtml(entry.title)}">Delete <span aria-hidden="true">×</span></button>
      </div>
      <h3 class="entry-title">${escapeHtml(entry.title)}</h3>
      <p class="entry-content">${escapeHtml(entry.content)}</p>
      ${tagMarkup}
    </article>`;
}

function renderEmptyState() {
  if (activeTag) {
    return `<div class="empty-state"><div class="empty-mark" aria-hidden="true">#</div><h3>No work logs tagged #${escapeHtml(displayTagName(activeTag))}</h3><p>Try another technology tag or clear your search to see all your sprint notes.</p></div>`;
  }
  return `<div class="empty-state"><div class="empty-mark" aria-hidden="true">✳</div><h3>Start recording your sprint work.</h3><p>Log accomplishments, decisions, challenges, and outcomes while they’re fresh. Your future self will thank you at evaluation time.</p><button class="primary-button empty-write" type="button">Log sprint work</button></div>`;
}

function render() {
  const filteredEntries = getFilteredEntries();
  const uniqueTags = new Set(entries.flatMap((entry) => entry.hashtags || []).map(normalizeTag));
  document.querySelector("#entry-total").textContent = entries.length;
  document.querySelector("#hashtag-total").textContent = uniqueTags.size;
  document.querySelector("#feed-subtitle").textContent = activeTag
    ? `${filteredEntries.length} ${filteredEntries.length === 1 ? "entry" : "entries"} tagged #${displayTagName(activeTag)}`
    : "A running record of your contributions, newest first.";
  activeFilter.hidden = !activeTag;
  activeFilterName.textContent = activeTag ? `#${displayTagName(activeTag)}` : "";
  clearSearchButton.hidden = !tagSearchInput.value;

  if (filteredEntries.length === 0) {
    entryList.innerHTML = renderEmptyState();
    return;
  }
  entryList.innerHTML = filteredEntries.map(renderEntry).join("");
}

async function loadEntries() {
  setStatus("Loading your entries…");
  try {
    const result = await apiRequest("/entries");
    entries = Array.isArray(result) ? result : [];
    setStatus("");
    render();
  } catch (error) {
    entries = [];
    render();
    setStatus(explainApiError(error), true);
  }
}

function setActiveTag(value) {
  activeTag = normalizeTag(value);
  tagSearchInput.value = activeTag ? `#${displayTagName(activeTag)}` : "";
  render();
}

function parseHashtags(value) {
  const names = value.split(/[\s,]+/).map((part) => part.trim().replace(/^#+/, "")).filter(Boolean);
  return [...new Map(names.map((name) => [normalizeTag(name), name])).values()];
}

function openComposer() {
  entryForm.hidden = false;
  document.querySelector("#entry-title").focus();
  entryForm.scrollIntoView({ behavior: "smooth", block: "center" });
}

function closeComposer() {
  entryForm.reset();
  entryForm.hidden = true;
}

document.querySelector("#open-composer").addEventListener("click", openComposer);
document.querySelector("#close-composer").addEventListener("click", closeComposer);
document.querySelector("#cancel-entry").addEventListener("click", closeComposer);

entryList.addEventListener("click", async (event) => {
  const tagButton = event.target.closest("[data-tag]");
  if (tagButton) {
    setActiveTag(tagButton.dataset.tag);
    return;
  }

  const deleteButton = event.target.closest("[data-delete-id]");
  if (!deleteButton) return;
  const entryId = deleteButton.dataset.deleteId;
  const entry = entries.find((item) => String(item.id) === String(entryId));
  if (!window.confirm(`Delete “${entry?.title || "this entry"}”? This cannot be undone.`)) return;

  deleteButton.disabled = true;
  try {
    await apiRequest(`/entries/${encodeURIComponent(entryId)}`, { method: "DELETE" });
    entries = entries.filter((item) => String(item.id) !== String(entryId));
    render();
    showToast("Work log entry deleted.");
  } catch (error) {
    deleteButton.disabled = false;
    showToast(explainApiError(error), true);
  }
});

entryList.addEventListener("click", (event) => {
  if (event.target.closest(".empty-write")) openComposer();
});

tagSearchForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const query = normalizeTag(tagSearchInput.value);
  if (!query) {
    setActiveTag("");
    return;
  }
  setActiveTag(query);
});

tagSearchInput.addEventListener("input", () => {
  clearSearchButton.hidden = !tagSearchInput.value;
  if (!tagSearchInput.value.trim()) setActiveTag("");
});

clearSearchButton.addEventListener("click", () => {
  setActiveTag("");
  tagSearchInput.focus();
});

document.querySelector("#remove-filter").addEventListener("click", () => setActiveTag(""));

entryForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const submitButton = document.querySelector("#submit-entry");
  const title = document.querySelector("#entry-title").value.trim();
  const content = document.querySelector("#entry-content").value.trim();
  const hashtags = parseHashtags(document.querySelector("#entry-hashtags").value);

  if (!title || !content) {
    showToast("Please add a sprint ID or card and a work summary.", true);
    return;
  }

  submitButton.disabled = true;
  submitButton.textContent = "Saving…";
  try {
    await apiRequest("/entries", {
      method: "POST",
      body: JSON.stringify({ title, content, hashtags })
    });
    closeComposer();
    await loadEntries();
    showToast("Your work log entry is saved.");
  } catch (error) {
    showToast(explainApiError(error), true);
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = "Save work log";
  }
});

loadEntries();
