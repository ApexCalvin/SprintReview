import { useCallback, useEffect, useMemo, useRef, useState } from "react";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

function normalizeTag(value = "") {
  return value.trim().replace(/^#+/, "").toLowerCase();
}

function displayTagName(entries, normalizedName) {
  return entries.flatMap((entry) => entry.hashtags || [])
    .find((tag) => normalizeTag(tag) === normalizedName)
    || (normalizedName ? normalizedName[0].toUpperCase() + normalizedName.slice(1) : "");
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

async function apiRequest(path, options = {}) {
  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers: {
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...options.headers
      }
    });
  } catch {
    throw new Error("Could not reach the API. Make sure the backend is running at localhost:8080.");
  }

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

function BrandMark({ className = "" }) {
  return <img className={className} src="/assets/sprint-review-mark.svg" alt="" aria-hidden="true" />;
}

function Header({ entries, activeTag, onSearch, onClearTag }) {
  const [searchText, setSearchText] = useState("");
  const activeName = displayTagName(entries, activeTag);

  useEffect(() => {
    setSearchText(activeTag ? `#${activeName}` : "");
  }, [activeTag, activeName]);

  function handleSubmit(event) {
    event.preventDefault();
    onSearch(searchText);
  }

  function clearSearch() {
    setSearchText("");
    onClearTag();
  }

  return (
    <header className="topbar">
      <a className="brand" href="#top" aria-label="Sprint Review home">
        <BrandMark className="brand-mark" />
        <span className="brand-name">Sprint <strong>Review</strong></span>
      </a>

      <form className="tag-search glass" onSubmit={handleSubmit} role="search">
        <label className="sr-only" htmlFor="tag-search-input">Search work logs by technology tag</label>
        <span className="search-icon" aria-hidden="true">⌕</span>
        <input
          id="tag-search-input"
          type="search"
          value={searchText}
          onChange={(event) => {
            const value = event.target.value;
            setSearchText(value);
            if (!value.trim()) onClearTag();
          }}
          placeholder="Search tech tags  ·  #Java"
          autoComplete="off"
        />
        {searchText && <button className="search-clear" type="button" onClick={clearSearch} aria-label="Clear search">×</button>}
        <button className="search-submit" type="submit">Search</button>
      </form>

      <div className="topbar-note"><span className="status-dot" /> Your work, recorded</div>
      {activeTag && <button className="mobile-filter" type="button" onClick={clearSearch}>Filtering #{activeName} <span aria-hidden="true">×</span></button>}
    </header>
  );
}

function ProfilePanel({ entries, uniqueTagCount }) {
  return (
    <aside className="profile-pane" aria-labelledby="profile-title">
      <div className="profile-card glass">
        <div className="profile-orbit" aria-hidden="true">
          <span className="orbit-ring orbit-ring-one" />
          <span className="orbit-ring orbit-ring-two" />
          <BrandMark className="profile-avatar" />
          <span className="orbit-spark orbit-spark-one" />
          <span className="orbit-spark orbit-spark-two" />
        </div>
        <p className="eyebrow">YOUR WORK LOG <span className="eyebrow-line" /></p>
        <h1 id="profile-title">Your achievements,<br /><span>captured.</span></h1>
        <p className="profile-copy">A living record of the work, impact, and technologies behind every sprint.</p>
        <div className="profile-divider" />
        <div className="profile-stats">
          <div className="profile-stat">
            <span className="stat-icon entry-stat-icon" aria-hidden="true">✳</span>
            <span><strong>{entries.length}</strong><small>work log entries</small></span>
          </div>
          <div className="profile-stat">
            <span className="stat-icon tag-stat-icon" aria-hidden="true">#</span>
            <span><strong>{uniqueTagCount}</strong><small>technology tags</small></span>
          </div>
        </div>
      </div>
      <p className="privacy-note"><span aria-hidden="true">✧</span> Keep a record now. Revisit it when evaluation time comes.</p>
      <div className="profile-footer-label"><span className="footer-pulse" /> PERSONAL ARCHIVE · LOCAL WORKSPACE</div>
    </aside>
  );
}

function Hashtag({ name, isActive, onClick }) {
  return (
    <button className={`hashtag-chip${isActive ? " active" : ""}`} type="button" aria-pressed={isActive} onClick={() => onClick(name)}>
      <span className="tag-hash">#</span>{name}
    </button>
  );
}

function EntryCard({ entry, activeTag, onTagClick, onDelete }) {
  const tags = [...new Set(entry.hashtags || [])];
  return (
    <article className="entry-card glass" data-entry-id={entry.id}>
      <div className="entry-accent" aria-hidden="true" />
      <div className="entry-topline">
        <span className="entry-date"><span className="date-orbit" aria-hidden="true">◉</span><time dateTime={entry.createdAt || ""}>{formatDate(entry.createdAt)}</time></span>
        <button className="delete-entry" type="button" onClick={() => onDelete(entry)} aria-label={`Delete ${entry.title}`}>
          <span className="delete-icon" aria-hidden="true">⌫</span> Delete
        </button>
      </div>
      <h3 className="entry-title">{entry.title}</h3>
      <p className="entry-content">{entry.content}</p>
      {tags.length > 0 && (
        <div className="entry-tags" aria-label="Technology tags">
          {tags.map((tag) => <Hashtag key={`${entry.id}-${tag}`} name={tag} isActive={normalizeTag(tag) === activeTag} onClick={onTagClick} />)}
        </div>
      )}
      <div className="entry-card-footer"><span>SPRINT LOG</span><span>#{String(entry.id).padStart(3, "0")}</span></div>
    </article>
  );
}

function EntryComposer({ onClose, onSave }) {
  const [title, setTitle] = useState("");
  const [content, setContent] = useState("");
  const [tagText, setTagText] = useState("");
  const [saving, setSaving] = useState(false);
  const titleRef = useRef(null);

  useEffect(() => titleRef.current?.focus(), []);

  async function handleSubmit(event) {
    event.preventDefault();
    const cleanTitle = title.trim();
    const cleanContent = content.trim();
    if (!cleanTitle || !cleanContent) return;
    const names = tagText.split(/[\s,]+/).map((tag) => tag.trim().replace(/^#+/, "")).filter(Boolean);
    const hashtags = [...new Map(names.map((name) => [normalizeTag(name), name])).values()];
    setSaving(true);
    try {
      await onSave({ title: cleanTitle, content: cleanContent, hashtags });
    } finally {
      setSaving(false);
    }
  }

  return (
    <form className="composer-card glass" onSubmit={handleSubmit}>
      <div className="composer-heading">
        <div><p className="eyebrow">NEW WORK LOG <span className="eyebrow-line" /></p><h3>Log sprint work</h3></div>
        <button className="icon-button close-composer" type="button" onClick={onClose} aria-label="Close entry form">×</button>
      </div>
      <label className="field-label" htmlFor="entry-title">Sprint ID or board card</label>
      <input ref={titleRef} className="text-field" id="entry-title" maxLength={200} placeholder="e.g. SPR-142 · Improve API response time" value={title} onChange={(event) => setTitle(event.target.value)} required />
      <label className="field-label" htmlFor="entry-content">Work summary</label>
      <textarea className="text-field content-field" id="entry-content" rows={5} placeholder="What did you work on?" value={content} onChange={(event) => setContent(event.target.value)} required />
      <label className="field-label" htmlFor="entry-hashtags">Tech tags <span className="field-hint">optional · comma or space separated</span></label>
      <input className="text-field" id="entry-hashtags" placeholder="#Java, #SpringBoot, #MySQL" value={tagText} onChange={(event) => setTagText(event.target.value)} />
      <div className="composer-footer">
        <p className="composer-note"><span aria-hidden="true">✧</span> Tags are reused across entries.</p>
        <div className="form-actions">
          <button className="secondary-button" type="button" onClick={onClose}>Cancel</button>
          <button className="primary-button" type="submit" disabled={saving}><span aria-hidden="true">{saving ? "◌" : "＋"}</span> {saving ? "Saving…" : "Save work log"}</button>
        </div>
      </div>
    </form>
  );
}

function EmptyState({ activeTag, tagName, onWrite }) {
  if (activeTag) {
    return (
      <div className="empty-state glass">
        <div className="empty-orb" aria-hidden="true"><span>#</span></div>
        <p className="eyebrow">TAG SEARCH <span className="eyebrow-line" /></p>
        <h3>No work logs tagged <span>#{tagName}</span></h3>
        <p>Try another technology tag or clear the filter to view your sprint notes.</p>
      </div>
    );
  }
  return (
    <div className="empty-state glass">
      <div className="empty-orb" aria-hidden="true"><span>✦</span></div>
      <p className="eyebrow">YOUR NEXT MILESTONE <span className="eyebrow-line" /></p>
      <h3>Your next accomplishment starts here.</h3>
      <p>Capture the work while it’s fresh. Your future self will have the details ready when review season comes.</p>
      <button className="primary-button empty-write" type="button" onClick={onWrite}><span aria-hidden="true">＋</span> Log sprint work</button>
    </div>
  );
}

export default function App() {
  const [entries, setEntries] = useState([]);
  const [activeTag, setActiveTag] = useState("");
  const [composerOpen, setComposerOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [feedError, setFeedError] = useState("");
  const [toast, setToast] = useState(null);
  const toastTimer = useRef(null);

  const loadEntries = useCallback(async () => {
    setLoading(true);
    try {
      const result = await apiRequest("/entries");
      setEntries(Array.isArray(result) ? result : []);
      setFeedError("");
    } catch (error) {
      setEntries([]);
      setFeedError(error.message || "Could not load sprint entries.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadEntries(); }, [loadEntries]);
  useEffect(() => () => window.clearTimeout(toastTimer.current), []);

  const uniqueTagCount = useMemo(
    () => new Set(entries.flatMap((entry) => entry.hashtags || []).map(normalizeTag)).size,
    [entries]
  );
  const filteredEntries = useMemo(() => entries
    .filter((entry) => !activeTag || (entry.hashtags || []).some((tag) => normalizeTag(tag) === activeTag))
    .sort((left, right) => new Date(right.createdAt || 0) - new Date(left.createdAt || 0)), [entries, activeTag]);
  const activeName = displayTagName(entries, activeTag);

  function showToast(message, isError = false) {
    window.clearTimeout(toastTimer.current);
    setToast({ message, isError });
    toastTimer.current = window.setTimeout(() => setToast(null), 3800);
  }

  async function saveEntry(payload) {
    try {
      await apiRequest("/entries", { method: "POST", body: JSON.stringify(payload) });
      setComposerOpen(false);
      await loadEntries();
      showToast("Your work log entry is saved.");
    } catch (error) {
      showToast(error.message || "Could not save this work log.", true);
    }
  }

  async function deleteEntry(entry) {
    if (!window.confirm(`Delete “${entry.title}”? This cannot be undone.`)) return;
    try {
      await apiRequest(`/entries/${encodeURIComponent(entry.id)}`, { method: "DELETE" });
      setEntries((current) => current.filter((item) => String(item.id) !== String(entry.id)));
      showToast("Work log entry deleted.");
    } catch (error) {
      showToast(error.message || "Could not delete this work log.", true);
    }
  }

  return (
    <div className="app-shell" id="top">
      <div className="starfield starfield-one" aria-hidden="true" />
      <div className="starfield starfield-two" aria-hidden="true" />
      <div className="ambient-glow ambient-glow-violet" aria-hidden="true" />
      <div className="ambient-glow ambient-glow-blue" aria-hidden="true" />
      <Header entries={entries} activeTag={activeTag} onSearch={(value) => setActiveTag(normalizeTag(value))} onClearTag={() => setActiveTag("")} />

      <main className="page-shell">
        <ProfilePanel entries={entries} uniqueTagCount={uniqueTagCount} />
        <section className="journal-pane" aria-labelledby="feed-title">
          <div className="feed-heading">
            <div className="feed-heading-copy">
              <p className="eyebrow">SPRINT NOTES <span className="eyebrow-line" /></p>
              <h2 id="feed-title">Hi developer,<br /><span>what did you accomplish this sprint?</span></h2>
              <p className="feed-subtitle">
                {activeTag ? `${filteredEntries.length} ${filteredEntries.length === 1 ? "entry" : "entries"} tagged #${activeName}` : "A running record of your contributions, newest first."}
              </p>
            </div>
            <button className="primary-button write-button" type="button" onClick={() => setComposerOpen(true)}><span className="button-plus" aria-hidden="true">＋</span> Log sprint work</button>
          </div>

          {activeTag && (
            <div className="active-filter glass"><span className="filter-signal" /> Showing work tagged <strong>#{activeName}</strong><button type="button" onClick={() => setActiveTag("")} aria-label="Remove hashtag filter">×</button></div>
          )}

          {composerOpen && <EntryComposer onClose={() => setComposerOpen(false)} onSave={saveEntry} />}

          <div className="feed-status" role="status" aria-live="polite">
            {loading && <><span className="loading-orbit" /> Syncing your sprint log…</>}
            {!loading && feedError && <span className="status-error">{feedError} <button type="button" onClick={loadEntries}>Retry</button></span>}
          </div>

          {!loading && !feedError && (filteredEntries.length === 0 ? (
            <EmptyState activeTag={activeTag} tagName={activeName} onWrite={() => setComposerOpen(true)} />
          ) : (
            <div className="entries-list" aria-live="polite">
              {filteredEntries.map((entry) => <EntryCard key={entry.id} entry={entry} activeTag={activeTag} onTagClick={(tag) => setActiveTag(normalizeTag(tag))} onDelete={deleteEntry} />)}
            </div>
          ))}
          <footer className="feed-footer"><span className="footer-pulse" /> SPRINT REVIEW <span className="footer-separator">/</span> WORK ARCHIVE <span className="footer-right">FIELD NOTES FOR FUTURE YOU</span></footer>
        </section>
      </main>

      {toast && <div className={`toast${toast.isError ? " error" : ""}`} role="status" aria-live="polite">{toast.message}</div>}
    </div>
  );
}
