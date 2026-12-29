/* Emoji wrapping — no jQuery dependency, runs on DOMContentLoaded and
   also called from updateElements() for AJAX-loaded content. */
function wrapLeadingEmoji() {
  document.querySelectorAll("h1, h2, h3, h4, h5, h6").forEach(function (el) {
    if (el.querySelector(".emoji")) return;
    var walker = document.createTreeWalker(el, NodeFilter.SHOW_TEXT);
    var node = walker.nextNode();
    if (!node) return;
    var match = node.textContent.match(/^\s*((?:\p{Extended_Pictographic}|[\u{13000}-\u{1342F}])\uFE0F?)/u);
    if (!match) return;
    var span = document.createElement("span");
    span.className = "emoji";
    span.textContent = match[1].replace(/\uFE0F/g, "");
    node.textContent = node.textContent.slice(match[0].indexOf(match[1]) + match[1].length);
    node.parentNode.insertBefore(span, node);
  });
}
/* Strip the U+FE0F variation selector from EVERY emoji inside result-table body
   cells and the entries of list and item-list views, so the ✅/⚠️ key-approval
   annotations (and any other emoji in a query result) render in the monochrome
   Noto Emoji font that leads our font stacks instead of the system color font.
   Without this, an emoji whose default presentation is text (e.g. ℹ U+2139) shows
   in color wherever the data carries the selector, next to monochrome ones that
   don't. No wrapper element or class is added, so they keep the entry's own text
   color and size. Idempotent: once stripped the replace is a no-op, so re-running
   after Wicket AJAX is safe. */
var EMOJI_PATTERN = "(?:\\p{Extended_Pictographic}|[\\u{13000}-\\u{1342F}])\\uFE0F?";
function wrapCellEmoji() {
  document.querySelectorAll(".result-table td, .inline-list > li, .item-list > li").forEach(function (cell) {
    var re = new RegExp(EMOJI_PATTERN, "u");
    var walker = document.createTreeWalker(cell, NodeFilter.SHOW_TEXT);
    var nodes = [];
    var node;
    while ((node = walker.nextNode())) {
      if (re.test(node.textContent)) nodes.push(node);
    }
    nodes.forEach(function (n) {
      var stripped = n.textContent.replace(/\uFE0F/g, "");
      if (stripped !== n.textContent) n.textContent = stripped;
    });
  });
}
/* Friendly date rendering — turns <time class="friendly-date" datetime="..."> into a
   relative form ("10 minutes ago") in the viewer's local timezone, with the absolute
   date-time in the tooltip. Falls back silently to the server-rendered text if the value
   does not parse. No jQuery dependency; safe to call repeatedly (idempotent). */
function friendlyRelative(date, absDateFallback) {
  var diffSec = Math.round((date.getTime() - Date.now()) / 1000); // negative = past
  if (Math.abs(diffSec) < 45) return "just now";
  if (typeof Intl === "undefined" || !Intl.RelativeTimeFormat) return absDateFallback;
  var rtf = new Intl.RelativeTimeFormat(undefined, { numeric: "auto" });
  var min = Math.round(diffSec / 60);
  if (Math.abs(min) < 60) return rtf.format(min, "minute");
  var hr = Math.round(diffSec / 3600);
  if (Math.abs(hr) < 24) return rtf.format(hr, "hour");
  var day = Math.round(diffSec / 86400);
  if (Math.abs(day) < 7) return rtf.format(day, "day");
  return absDateFallback; // older than a week → absolute date
}

/* The dates in a piece of text that is built outside the DOM, such as a dropdown entry's note,
   which is assembled as one string and so cannot carry a <time> element: rendered in the same
   short relative form ("3 days ago") and the viewer's own timezone as the elements above. */
function friendlyDateTextIn(text) {
  return text.replace(/\d{4}-\d{2}-\d{2}T[\d:.]+(?:Z|[+-]\d{2}:\d{2})?/g, function (value) {
    var d = new Date(value);
    if (isNaN(d.getTime())) return value;
    return friendlyRelative(d, d.toLocaleDateString(undefined, { dateStyle: "medium" }));
  });
}

/* A date without a time ("2026-09-17", optionally with a zone as xsd:date allows) names a
   calendar day, not an instant: new Date() would read it as midnight UTC, so a talk later
   today showed as "8 hours ago". It is compared by day in the viewer's calendar instead. */
function renderFriendlyDay(el, value) {
  var m = /^(\d{4})-(\d{2})-(\d{2})(Z|[+-]\d{2}:\d{2})?$/.exec(value);
  if (!m) return false;
  el.dataset.friendlyRendered = "1";
  var d = new Date(+m[1], +m[2] - 1, +m[3]);
  var now = new Date();
  var today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
  var days = Math.round((d.getTime() - today.getTime()) / 86400000); // round absorbs DST shifts
  var absDate = d.toLocaleDateString(undefined, { dateStyle: "medium" });
  el.setAttribute("title", d.toLocaleDateString(undefined, { dateStyle: "full" }));
  if (Math.abs(days) < 7 && typeof Intl !== "undefined" && Intl.RelativeTimeFormat) {
    el.textContent = new Intl.RelativeTimeFormat(undefined, { numeric: "auto" }).format(days, "day");
  } else {
    el.textContent = absDate;
  }
  return true;
}

function renderFriendlyDates(root) {
  var scope = root || document;
  scope.querySelectorAll("time.friendly-date[datetime]").forEach(function (el) {
    if (el.dataset.friendlyRendered === "1") return;
    if (renderFriendlyDay(el, el.getAttribute("datetime"))) return;
    var d = new Date(el.getAttribute("datetime"));
    if (isNaN(d.getTime())) return; // unparseable → leave server-rendered text as-is
    el.dataset.friendlyRendered = "1";
    // Full, pretty tooltip: weekday + full date + time with seconds and timezone,
    // e.g. "Thursday, 16 April 2026 at 10:27:12 CEST".
    var absFull = d.toLocaleString(undefined, { dateStyle: "full", timeStyle: "long" });
    var absDate = d.toLocaleDateString(undefined, { dateStyle: "medium" });
    el.setAttribute("title", absFull);
    el.textContent = friendlyRelative(d, absDate);
  });
}

/* The address of the page as it is worth sending to somebody else. Two things Wicket
   puts there belong to the current visit only and are left out:
   - the counter for the page instance it is serving, at the front of the query string
     as a parameter with no value: ".../space?3&id=...". Any other valueless number
     goes the same way; nanodash's own parameters all have names.
   - the session id, which Wicket writes into the path as ";jsessionid=..." when the
     visitor has cookies disabled: ".../space;jsessionid=79B384...?id=...". Sending
     that on would hand the recipient a live session. */
function shareableUrl() {
  var url = window.location.href.split("#")[0];
  var queryStart = url.indexOf("?");
  var path = (queryStart === -1 ? url : url.slice(0, queryStart))
      .replace(/;jsessionid=[^/]*/gi, "");
  if (queryStart === -1) return path;
  var params = url.slice(queryStart + 1).split("&").filter(function (param) {
    return !/^[0-9]+$/.test(param);
  });
  return path + (params.length ? "?" + params.join("&") : "");
}

/* Section anchors — every view display of a page carries a fragment identifier
   (server-side, see ViewAnchors): on its wrapping .listview element where ViewList
   renders it, and on the panel itself (.view-section) on the pages that build their
   view panels directly. Either way a single section can be linked to:
   ".../space?id=...#messages". Here we make that linkable from the page: a "#" handle
   next to each section title that both navigates to the section and copies the full
   link. Idempotent, so it can re-run after Wicket AJAX has added more sections. */
function addSectionAnchors(root) {
  var scope = root || document;
  scope.querySelectorAll(".view-group > .listview[id], .view-section[id]").forEach(function (section) {
    // A section without a real fragment identifier gets no handle: a "#" whose href is
    // the bare "#" would look like a section link and jump to the top of the page.
    if (!section.id) return;
    // The panel's own title row; the fallback catches title markup we don't know about.
    var heading = section.querySelector(".paneltitlerow > h3, .paneltitlerow > h4, .paneltitlerow > h5, .view-header-titlerow > h3")
        || section.querySelector("h3, h4, h5");
    if (!heading || heading.querySelector(".section-anchor")) return;
    var link = document.createElement("a");
    link.className = "section-anchor";
    link.href = "#" + section.id;
    link.title = "Link to this section";
    link.setAttribute("aria-label", "Link to this section");
    link.textContent = "#";
    link.addEventListener("click", function () {
      // The href already moves the browser to the section; additionally put the full
      // link on the clipboard, which is what one actually wants it for.
      if (!navigator.clipboard) return;
      var url = shareableUrl() + "#" + section.id;
      navigator.clipboard.writeText(url).then(function () {
        showToast("Link to section copied to clipboard!");
      }, function () { /* clipboard denied: the plain link still works */ });
    });
    heading.appendChild(link);
  });
}

/* SVG views are fitted to the panel they sit in (max-width:100%), which keeps a wide
   figure whole but shrinks its text with it: a conference day with thirteen parallel
   rooms came to 2346 units and landed at 0.55 in a 1320px panel, so its 10px type
   rendered at 5.5px. The container has always been scrollable (overflow-x:auto on
   .svg-view-content), it simply never had anything to scroll, because the figure was
   never allowed to exceed it. So a figure that is being shrunk gets a control to show
   it at its own size instead, and scroll. Idempotent, and re-run on resize, since the
   same figure fits one window and not the next. */
function svgNaturalWidth(svg) {
  var w = parseFloat(svg.getAttribute("width"));
  if (w > 0) return w;
  var box = (svg.getAttribute("viewBox") || "").split(/[\s,]+/);
  return box.length === 4 ? parseFloat(box[2]) : 0;
}

function addSvgZoomControls(root) {
  var scope = root || document;
  scope.querySelectorAll(".svg-view-content").forEach(function (content) {
    var svg = content.querySelector("svg");
    var figure = content.parentElement;
    var buttons = figure ? figure.querySelector(".paragraph-header .buttons") : null;
    if (!svg || !buttons) return;
    var existing = buttons.querySelector(".svg-zoom-toggle");
    var natural = svgNaturalWidth(svg);
    // A figure that fits, or comes within a twentieth of fitting, is left alone: a
    // control that gains the reader a few percent is just one more thing in the header.
    var shrunk = natural > 0 && content.clientWidth > 0 && natural > content.clientWidth * 1.05;
    if (!shrunk && !content.classList.contains("svg-natural")) {
      if (existing) existing.remove();
      return;
    }
    if (existing) return;
    var button = document.createElement("button");
    button.type = "button";
    button.className = "svg-zoom-toggle";
    setSvgZoomLabel(button, false);
    button.addEventListener("click", function () {
      setSvgZoomLabel(button, content.classList.toggle("svg-natural"));
    });
    buttons.appendChild(button);
  });
}

function setSvgZoomLabel(button, natural) {
  button.textContent = natural ? "⤡ fit" : "⤢ full size";
  button.title = natural ? "Fit this figure to the panel" : "Show this figure at its own size";
}

var svgZoomTimer = null;
window.addEventListener("resize", function () {
  if (svgZoomTimer) clearTimeout(svgZoomTimer);
  svgZoomTimer = setTimeout(addSvgZoomControls, 200);
});

/* Figures as files (issue #1000). An SVG view's figure and a network view's diagram can be
   taken away as an SVG file, from a "download as SVG" entry in the menu beside them. Nothing
   is asked of the server: what is saved is what is on the page, which for a network is the
   layout the reader is looking at, dragged nodes and all. Delegated from the document, so
   views arriving with a Wicket AJAX response are covered without any wiring of their own. */
var XLINK_NS = "http://www.w3.org/1999/xlink";

/* A figure embedded in a page leans on the page: for the font its text is set in, and for
   what its links are relative to — a path on this site, or a section of this page. A copy
   that is to stand alone gets both written into it, the links against the address the page
   can be shared under rather than the one this visit happens to have. */
function standaloneSvg(svg) {
  var copy = svg.cloneNode(true);
  var style = window.getComputedStyle(svg);
  if (!copy.hasAttribute("font-family")) copy.setAttribute("font-family", style.fontFamily);
  if (!copy.hasAttribute("font-size")) copy.setAttribute("font-size", style.fontSize);
  var base = shareableUrl();
  copy.querySelectorAll("a").forEach(function (a) {
    var href = a.getAttribute("href");
    if (href) a.setAttribute("href", new URL(href, base).href);
    var xlinkHref = a.getAttributeNS(XLINK_NS, "href");
    if (xlinkHref) a.setAttributeNS(XLINK_NS, "xlink:href", new URL(xlinkHref, base).href);
  });
  return copy;
}

/* What the file is called: the figure's own heading where it has one, otherwise that of
   the view it belongs to — the nearest panel around it — reduced to what is safe and
   pleasant in a file name. */
function figureFileName(scope) {
  var title = "";
  var own = scope.querySelector("h5");
  if (own) title = own.textContent.trim();
  for (var el = scope; el && !title; el = el.parentElement) {
    if (!el.querySelector(":scope > .paneltitlerow")) continue;
    var heading = el.querySelector(":scope > .paneltitlerow h4");
    if (heading) title = sectionTitle(heading);
    break;
  }
  var slug = title.toLowerCase().replace(/[^\p{L}\p{N}]+/gu, "-").replace(/^-+|-+$/g, "").slice(0, 80);
  return (slug || "figure") + ".svg";
}

function saveSvg(svg, fileName) {
  var source = '<?xml version="1.0" encoding="UTF-8"?>\n' + new XMLSerializer().serializeToString(svg);
  var url = URL.createObjectURL(new Blob([source], {type: "image/svg+xml"}));
  var link = document.createElement("a");
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(function () {
    URL.revokeObjectURL(url);
  }, 1000);
}

document.addEventListener("click", function (event) {
  var link = event.target.closest ? event.target.closest("a.svg-download") : null;
  if (!link) return;
  event.preventDefault();
  /* The entry says nothing about which figure it is for; it is the one it sits beside,
     which is the first thing found on the way out from it. */
  for (var scope = link.parentElement; scope; scope = scope.parentElement) {
    var network = scope.querySelector(".network-view-content");
    var figure = scope.querySelector(".svg-view-content svg");
    if (!network && !figure) continue;
    /* A network is drawn on a canvas, so its SVG has to be made: network.js, which drew
       it, does that. It has nothing to give for a diagram that is still loading. */
    var svg = figure ? standaloneSvg(figure)
        : (typeof networkToSvg === "function" ? networkToSvg(network) : null);
    if (svg) saveSvg(svg, figureFileName(scope));
    else showToast("This diagram is not drawn yet");
    return;
  }
});

/* Scrolling to a section that isn't there yet. Most view displays load over Ajax after
   the initial render, so at the moment the browser handles the fragment its target
   often does not exist. We therefore keep re-scrolling to it as sections arrive, until
   the page settles (ANCHOR_SETTLE_MS) or the user scrolls somewhere themselves. */
var ANCHOR_SETTLE_MS = 15000;
var anchorTarget = null;
var anchorDeadline = 0;

function startAnchorTracking() {
  var hash = window.location.hash.slice(1);
  if (!hash) {
    anchorTarget = null;
    return;
  }
  try {
    anchorTarget = decodeURIComponent(hash);
  } catch (e) {
    anchorTarget = hash;
  }
  anchorDeadline = Date.now() + ANCHOR_SETTLE_MS;
  scrollToAnchor();
}

function scrollToAnchor() {
  if (!anchorTarget) return;
  if (Date.now() > anchorDeadline) {
    anchorTarget = null;
    return;
  }
  var el = document.getElementById(anchorTarget);
  if (el) el.scrollIntoView();
}

/* Any deliberate scrolling by the user wins over the pending anchor. */
["wheel", "touchmove", "keydown"].forEach(function (evt) {
  window.addEventListener(evt, function () { anchorTarget = null; }, { passive: true });
});
window.addEventListener("hashchange", startAnchorTracking);

/* Publishing takes a moment — the nanopublication is signed and sent to the registry — and
   the form is submitted the plain way, so the page stays as it is until the server answers.
   The button says what is going on for that while, and stops taking clicks: a second one
   would submit the form again and publish twice. Returns false so the click itself does not
   submit on top of the submit below. */
function startPublishing(button) {
  if (button.disabled) return false;
  showPublishing(button);
  button.form.submit();
  return false;
}

/* The look of startPublishing(), for a publish button whose form Wicket submits over AJAX
   (an inline response form, issue #937). If the server answers with the form again instead of
   leaving for the published nanopublication, the buttons come back with it, and
   publishingStopped() is called. */
function showPublishing(button) {
  button.textContent = "Publishing";
  button.insertBefore(makeSpinner(), button.firstChild);
  button.classList.add("publishing");
  // Every button of the form, so the preview button cannot be used to leave mid-publish.
  button.form.querySelectorAll("button, input[type=submit]").forEach(function (b) { b.disabled = true; });
  // Publishing leaves the page if it goes through; nothing is being thrown away then.
  publishingUnderway = true;
}

var publishingUnderway = false;

function publishingStopped() {
  publishingUnderway = false;
}

/* Inline response forms of thread views (issues #937/#938). Opening one closes any other, and
   folding a branch or loading more responses rebuilds the forms below; that should not throw
   away a response someone has started writing without asking. A form counts as started once
   something in it was changed (or it was previewed: markThreadFormDirty); what it came filled
   in with does not count. */
$(document).on("input change", ".thread-form :input", function () {
  $(this).closest(".thread-form").attr("data-dirty", "1");
});

function markThreadFormDirty(boxId) {
  var box = document.getElementById(boxId);
  if (box) box.setAttribute("data-dirty", "1");
}

/* Precondition of the thread links that would close or rebuild response forms (see
   ThreadNodePanel.askBeforeDiscarding): which ones, seen from the link, is the scope. */
function threadFormsMayClose(link, scope) {
  var root;
  if (scope === "page") root = document;
  else if (scope === "box") root = link.closest(".thread-form");
  else if (scope === "children") root = link.closest(".thread-children");
  else root = link.closest(".thread-node");
  if (!root) return true;
  var started = root.matches && root.matches(".thread-form[data-dirty]")
      ? root : root.querySelector(".thread-form[data-dirty]");
  if (!started) return true;
  return window.confirm("Discard the response you started writing?");
}

/* Leaving the page throws such a response away too, so the browser asks first. */
window.addEventListener("beforeunload", function (e) {
  if (publishingUnderway || !document.querySelector(".thread-form[data-dirty]")) return;
  e.preventDefault();
  e.returnValue = "";
});

function makeSpinner() {
  var spinner = document.createElement("span");
  spinner.className = "refresh-spinner";
  return spinner;
}

/* The client-side half of the "an update is happening" indicator. Ajax updates started
   from inside a view panel — filtering, paging, sorting — get the same spinner in the
   panel's left gutter that the server puts there while a view loads or refreshes
   (LoadingResultPanel / RefreshingResultPanel), so every kind of update looks alike.
   Shown only after a delay: these round trips normally take tens of milliseconds, and a
   spinner flashing on every keystroke would be worse than none. */
var UPDATE_SPINNER_DELAY_MS = 250;
/* Backstop for a call that never reports completion, so a spinner cannot get stuck. */
var UPDATE_SPINNER_MAX_MS = 30000;
/* An update the user explicitly asked for — a view's "refresh now" — is the exception to
   the delay above: it shows at once and stays long enough to be read. The delay is there so
   that updates happening *incidentally*, as a side effect of typing or paging, do not
   flicker; a refresh someone clicked for is the opposite case, and answering it with
   nothing visible reads as a click that did nothing. Most of these round trips finish in
   about a tenth of a second, which is why the delay alone left them silent. */
var REQUESTED_SPINNER_MIN_MS = 600;
var updatingPanels = new Map();
/* The panel each call in flight was started from, remembered by the id of the control that
   triggered it. The control itself can be gone by the time the call completes — a table
   re-renders its own header and paging links with fresh ids — and looking the panel up
   again would then find nothing, leaving the spinner turning until the backstop. */
var pendingCalls = new Map();

function isVisible(el) {
  return !!(el.offsetWidth || el.offsetHeight || el.getClientRects().length);
}

/* The title rows a spinner can go in: a regular view panel's, and a header view's, which
   is built differently (an h3 under a rule rather than an h4) but sits in the same place
   and means the same thing. */
var TITLE_ROW_SELECTOR = ".paneltitlerow, .view-header-titlerow";
var TITLE_SELECTOR = "h4, h3";

/* Whether an Ajax call came from a control the user clicked to ask for a refresh, as
   opposed to one where updating is a side effect (a filter field, a paging link). The
   markup says so: "refresh now" carries the class. */
function isRequestedRefresh(attributes) {
  var id = attributes && attributes.c;
  if (!id || typeof id !== "string") return false;
  var el = document.getElementById(id);
  return !!(el && el.classList.contains("refresh-request"));
}

/* Whether an Ajax call is a table reordering a column header was clicked for. The rows
   are already on the page and no query is made; the round trip only re-renders them in a
   different order. Answering that with the "updating" spinner suggested data was being
   fetched, and made a reordering look like a refresh (issue #673), so these calls stay
   out of the indicator. Header sort links are the only Ajax triggers inside a <th>. */
function isTableReordering(attributes) {
  var id = attributes && attributes.c;
  if (!id || typeof id !== "string") return false;
  var el = document.getElementById(id);
  return !!(el && el.closest("th"));
}

/* The view panel an Ajax call was triggered from, or null for calls that belong to no
   single panel — the page-wide lazy-load and refresh-poll timers among them, which is
   why they never light up every panel on the page. */
function findUpdatingPanel(attributes) {
  var id = attributes && attributes.c;
  if (!id || typeof id !== "string") return null;
  var el = document.getElementById(id);
  if (!el) return null;
  var panel = el.closest('[class*="col-"]');
  // A view panel is a column with a title row; anything else (a page-level column, a
  // form) is left alone, since the gutter position is meaningless there.
  return panel && panel.querySelector(TITLE_ROW_SELECTOR) ? panel : null;
}

function showUpdateSpinner(panel) {
  var state = updatingPanels.get(panel);
  if (!state || state.spinner || !panel.isConnected) return;
  // A spinner the server already put there (the view is loading or refreshing) says the
  // same thing; a second one would only be noise, and removing it later is not ours to do.
  var existing = panel.querySelector(".refresh-spinner");
  if (existing && isVisible(existing)) return;
  // Right after the title, where the view's own spinner goes; the title row's layout keeps
  // it clear of the title icon and of the filter and menu on the right.
  var titleRow = panel.querySelector(TITLE_ROW_SELECTOR);
  if (!titleRow) return;
  var title = titleRow.querySelector(TITLE_SELECTOR);
  var spinner = makeSpinner();
  spinner.title = "Updating...";
  panel.classList.add("view-refreshing");
  titleRow.insertBefore(spinner, title ? title.nextSibling : titleRow.firstChild);
  state.spinner = spinner;
}

function hideUpdateSpinner(panel) {
  var state = updatingPanels.get(panel);
  if (!state) return;
  // An explicitly requested refresh keeps its spinner until it has been visible long
  // enough to register, however quickly the server answered.
  if (state.minUntil) {
    var left = state.minUntil - performance.now();
    if (left > 0) {
      state.minUntil = null;
      setTimeout(function () { hideUpdateSpinner(panel); }, left);
      return;
    }
  }
  updatingPanels.delete(panel);
  if (state.showTimer) clearTimeout(state.showTimer);
  if (state.maxTimer) clearTimeout(state.maxTimer);
  if (!state.spinner) return;
  state.spinner.remove();
  // Only ours to take back: the class may equally have come from the server-rendered
  // loading state, which removes it itself.
  if (!panel.querySelector(".refresh-spinner")) {
    panel.classList.remove("view-refreshing");
  }
}

function onUpdateStart(panel, requested) {
  var state = updatingPanels.get(panel);
  if (state) {
    state.count++;
    return;
  }
  state = {count: 1, spinner: null, showTimer: null, maxTimer: null, minUntil: null};
  updatingPanels.set(panel, state);
  state.maxTimer = setTimeout(function () { hideUpdateSpinner(panel); }, UPDATE_SPINNER_MAX_MS);
  if (requested) {
    state.minUntil = performance.now() + REQUESTED_SPINNER_MIN_MS;
    showUpdateSpinner(panel);
  } else {
    state.showTimer = setTimeout(function () { showUpdateSpinner(panel); }, UPDATE_SPINNER_DELAY_MS);
  }
}

function onUpdateEnd(panel) {
  var state = updatingPanels.get(panel);
  if (!state) return;
  state.count--;
  if (state.count <= 0) hideUpdateSpinner(panel);
}

function trackAjaxUpdates() {
  if (typeof Wicket === "undefined" || !Wicket.Event) return;
  Wicket.Event.subscribe("/ajax/call/before", function (jqEvent, attributes) {
    if (isTableReordering(attributes)) return;
    var panel = findUpdatingPanel(attributes);
    if (!panel) return;
    var id = attributes && attributes.c;
    if (typeof id === "string") pendingCalls.set(id, panel);
    onUpdateStart(panel, isRequestedRefresh(attributes));
  });
  Wicket.Event.subscribe("/ajax/call/complete", function (jqEvent, attributes) {
    if (isTableReordering(attributes)) return;
    var id = attributes && attributes.c;
    var panel = null;
    if (typeof id === "string" && pendingCalls.has(id)) {
      panel = pendingCalls.get(id);
      pendingCalls.delete(id);
    } else {
      panel = findUpdatingPanel(attributes);
    }
    if (panel) onUpdateEnd(panel);
  });
}

/* Site mode (issue #692): a link that leaves the site opens in a new tab, so the site stays
   where it was. In-app links are relative; an absolute address on another origin is one that
   leaves. Decided at click time, on the document, so content loaded by AJAX is covered too. */
function openOutboundLinksInNewTab() {
  if (!document.body.classList.contains("site")) return;
  document.addEventListener("click", function (event) {
    var link = event.target.closest ? event.target.closest("a[href]") : null;
    if (!link || link.target) return;
    if (!/^https?:\/\//i.test(link.getAttribute("href"))) return;
    if (link.origin === window.location.origin) return;
    link.target = "_blank";
    link.rel = "noopener";
  });
}

function buildHomeSectionNav() {
  var nav = document.querySelector("nav.home-section-nav");
  if (!nav) return;
  var links = topLevelSections().map(sectionNavLink);
  nav.replaceChildren.apply(nav, links);
  nav.hidden = links.length < 2;
}

function topLevelSections() {
  var sections = [];
  groupsBelowTheFirst().forEach(function (group) {
    var groupSections = Array.prototype.filter.call(group.querySelectorAll(":scope > .listview[id]"), function (section) {
      return section.id && sectionHeading(section);
    });
    var headedSections = groupSections.filter(function (section) {
      return sectionHeading(section).tagName === "H3";
    });
    sections.push.apply(sections, headedSections.length ? headedSections : groupSections.slice(0, 1));
  });
  return sections;
}

function groupsBelowTheFirst() {
  return Array.prototype.slice.call(document.querySelectorAll(".view-group"), 1);
}

function sectionHeading(section) {
  return section.querySelector(".view-header-titlerow > h3, .paneltitlerow > h3, .paneltitlerow > h4, h3, h4");
}

function sectionNavLink(section) {
  var link = document.createElement("a");
  link.href = "#" + section.id;
  link.textContent = sectionTitle(sectionHeading(section));
  return link;
}

function sectionTitle(heading) {
  return Array.prototype.filter.call(heading.childNodes, function (node) {
    return !(node.classList && node.classList.contains("section-anchor"));
  }).map(function (node) {
    return node.textContent;
  }).join("").trim();
}

document.addEventListener("DOMContentLoaded", function() {
  openOutboundLinksInNewTab();
  startTransientMessages();
  wrapLeadingEmoji();
  wrapCellEmoji();
  renderFriendlyDates();
  addSectionAnchors();
  buildHomeSectionNav();
  addSvgZoomControls();
  adjustLongLiterals();
  startAnchorTracking();
  trackAjaxUpdates();
  // Re-run after Wicket AJAX calls complete (dynamically loaded content)
  if (typeof Wicket !== "undefined" && Wicket.Event) {
    Wicket.Event.subscribe("/ajax/call/complete", function() {
      wrapLeadingEmoji();
      wrapCellEmoji();
      renderFriendlyDates();
      addSectionAnchors();
      buildHomeSectionNav();
      addSvgZoomControls();
      adjustLongLiterals();
      scrollToAnchor();
    });
  }
});

function getMaxWidth(el, type, limit) {
  max = 0;
  $(el).find(type).each(function () {
    w = parseInt($(this).width());
    if (w > max && w < limit) {
      max = w;
    }
  });
  return max;
}

$(window).on('load', updateElements);

function updateClearStatementButtons() {
  $('.clear-statement').each(function () {
    var ids = ($(this).attr('data-fields') || '').split(' ').filter(Boolean);
    var filled = ids.some(function (id) {
      var value = $(document.getElementById(id)).val();
      return value !== null && value !== undefined && String(value).trim() !== '';
    });
    $(this).toggleClass('empty', !filled);
  });
}

$(document).on('input change', 'input, textarea, select', updateClearStatementButtons);

function updateElements() {
  updateClearStatementButtons();
  wrapLeadingEmoji();
  wrapCellEmoji();
  renderFriendlyDates();
  addSectionAnchors();
  addSvgZoomControls();
  adjustValueWidths();
  adjustLongLiterals();
  setCollapseOverflow();
  collapseNanopubAssertions();
  scrollToAnchor();
};

/* Kendo's date and time pickers only open their popup from the button beside the field, so
   clicking the field itself does nothing visible. Clicking a date or time field looks like it
   should offer the calendar or the clock, so here it does. Delegated from the document, so
   pickers that arrive with a Wicket AJAX response are covered too. */
$(document).on('click', 'input.k-input-inner', function () {
  var field = $(this);
  var picker = field.data('kendoDatePicker') || field.data('kendoTimePicker') || field.data('kendoDateTimePicker');
  if (!picker || typeof picker.open !== 'function') return;
  if (picker.popup && picker.popup.visible()) return;
  picker.open();
});

/* A hover-over box opens from the left edge of what it belongs to, so one on a right-hand
   column reaches past the content: it would widen the document and leave a white band
   beside the striped sections while it is up (issue #783). Narrow screens get a box that
   spans the viewport; wider ones get it pulled back just far enough to fit. */
$(document).on('mouseenter', '.tooltip, .expltooltip', function () {
  var tip = $(this).children('.tooltiptext, .expltooltiptext');
  if (!tip.length) return;
  var el = tip[0];
  // Before measuring, as the button takes up room on the IRI's line.
  addUriCopyButton(el);
  // Back to the stylesheet's own placement first, so an earlier hover's numbers are
  // not what gets measured here.
  el.style.position = '';
  el.style.left = '';
  el.style.right = '';
  el.style.top = '';
  el.style.width = '';
  el.style.maxWidth = '';
  el.style.minWidth = '';
  el.style.transform = '';
  var parent = this.getBoundingClientRect();
  if (window.innerWidth <= 768) {
    el.style.position = 'fixed';
    el.style.left = '5px';
    el.style.right = '5px';
    el.style.top = Math.min(parent.bottom + 2, window.innerHeight - 200) + 'px';
    el.style.width = 'auto';
    el.style.maxWidth = 'none';
    el.style.minWidth = '0';
    return;
  }
  var rect = el.getBoundingClientRect();
  if (!rect.width) return;
  // Shifted, not re-anchored: a transform leaves the layout alone and still counts
  // against the scrollable area, so nothing is left sticking out.
  var overshoot = rect.right - (document.documentElement.clientWidth - 5);
  var shift = Math.min(overshoot, Math.max(0, rect.left - 5));
  if (shift > 0) el.style.transform = 'translateX(-' + Math.round(shift) + 'px)';
});

/* The hint under a text field of the publish form (FieldHint, .field-hint in style.css) is put
   right under the field and kept within the page. Its anchor is an inline element, whose box is
   only as tall as a line of text rather than the field in it, so the stylesheet alone puts the
   box only roughly there; and a field near the right edge would push it out past the page.
   Shown by the stylesheet on focus (and on hover when the field is marked invalid), placed here
   when that happens, when typing changes whether it is shown, and when it is rendered again
   with what it says (FieldHint#refresh). Does nothing for a hint not shown. */
function placeFieldHint(hint) {
  if (!hint) return;
  hint.style.top = '';
  hint.style.left = '';
  var field = hint.previousElementSibling;
  var anchor = hint.offsetParent;
  if (!field || !anchor) return;
  var f = field.getBoundingClientRect();
  var a = anchor.getBoundingClientRect();
  var left = f.left - a.left;
  hint.style.top = Math.round(f.bottom - a.top) + 'px';
  hint.style.left = Math.round(left) + 'px';
  // Pulled back by moving it rather than by a transform: a transformed box still widens the
  // page by where it would be without the transform.
  var rect = hint.getBoundingClientRect();
  var overshoot = rect.right - (document.documentElement.clientWidth - 5);
  var shift = Math.min(overshoot, Math.max(0, rect.left - 5));
  if (shift > 0) hint.style.left = Math.round(left - shift) + 'px';
}

$(document).on('focusin input', 'input, textarea', function () {
  placeFieldHint($(this).next('.field-hint')[0]);
});

$(document).on('mouseenter', 'input.invalid, textarea.invalid', function () {
  placeFieldHint($(this).next('.field-hint')[0]);
});

/* A copy button in front of the IRI that a hover-over box spells out, so that a term's IRI
   can be taken along straight from a list, without opening its page or right-clicking the
   link. The IRI shown is often abbreviated; the one copied is always whole. In front of it
   rather than after, because that is where the pointer enters the box. Added on the first
   hover rather than in the markup, so that it serves every box showing an IRI (view links,
   statements, form fields) and stays out of what crawlers and document exports get.
   Nothing is added where there is no IRI to copy: a local name has an empty href. */
function addUriCopyButton(tip) {
  $(tip).children('a.uri').each(function () {
    if (!this.getAttribute('href') || !this.textContent.trim()) return;
    var line = document.createElement('span');
    line.className = 'uri-line';
    var button = document.createElement('button');
    button.type = 'button';
    button.className = 'uri-copy';
    button.title = 'Copy link';
    button.setAttribute('aria-label', 'Copy link');
    button.textContent = '⧉';
    this.parentNode.insertBefore(line, this);
    line.appendChild(button);
    line.appendChild(this);
  });
}

$(document).on('click', '.uri-copy', function (e) {
  // Inside a form, or a table row with its own click handling: this click is only ours.
  e.preventDefault();
  e.stopPropagation();
  // The attribute, not the property: the browser would normalize the latter.
  var uri = $(this).siblings('a.uri').attr('href');
  if (!uri || !navigator.clipboard) return;
  navigator.clipboard.writeText(uri).then(function () {
    showToast('Link copied to clipboard!');
  }, function () { /* clipboard denied: the link itself can still be copied */ });
});

$(document).on('mouseenter', '.actionmenu', function () {
  var content = $(this).children('.actionmenu-content');
  if (!content.length) return;
  var el = content[0];
  el.style.left = '';
  el.style.right = '';
  el.style.position = '';
  el.style.top = '';
  var rect = this.getBoundingClientRect();
  var spaceRight = window.innerWidth - rect.left;
  var spaceLeft = rect.right;
  // The chevron sits at the right of its row, so prefer opening leftward
  // (right-aligned); only fall back to opening rightward when the left lacks room.
  if (spaceLeft >= 250) {
    el.style.left = 'auto';
    el.style.right = '0';
  } else if (spaceRight >= 250) {
    el.style.left = '0';
    el.style.right = 'auto';
  } else {
    el.style.position = 'fixed';
    el.style.left = '5px';
    el.style.right = '5px';
    el.style.top = rect.bottom + 'px';
  }
});

// A submenu flyout (e.g. the calendar menu's groups) opens to the right of its
// parent menu; flip it leftward when the right edge of the viewport lacks room.
$(document).on('mouseenter', '.actionmenu-subitem', function () {
  var content = $(this).children('.actionmenu-subcontent');
  if (!content.length) return;
  var el = content[0];
  el.style.left = '';
  el.style.right = '';
  var rect = this.getBoundingClientRect();
  var spaceRight = window.innerWidth - rect.right;
  if (spaceRight >= 250 || spaceRight >= rect.left) {
    el.style.left = '100%';
    el.style.right = 'auto';
  } else {
    el.style.left = 'auto';
    el.style.right = '100%';
  }
});

function adjustValueWidths(root) {
  if (window.innerWidth <= 768) return;
  limit = 251;
  $(root || document).find(".nanopub-graph").each(function () {
    updateNanopubGraph(this);
  });
}

/* What updateElements() does for a form that comes with the page, for one that arrives
   later with an AJAX response, such as the inline response form of a thread view (#938).
   Only within that element: running it again over content already laid out would undo
   that, e.g. lose the expand button of a description that is already collapsed. */
function updateInsertedForm(rootId) {
  var root = document.getElementById(rootId);
  if (!root) return;
  adjustValueWidths(root);
  setCollapseOverflow(root);
}

function setCollapseOverflow(root) {
  $(root || document).find(".collapse-overflow").each(function () {
    p = $(this).find('.collapse-content')[0];
    if ($(p).height() > 45) {
      $(p).css('max-height', '36px');
    } else {
      $($(this).find(".expand")[0]).hide();
    }
  });
}

function expandOverflow(el) {
  $($(el).closest('.collapse-overflow').find('.collapse-content')[0]).css('max-height', 'none');
  $(el).hide();
  $($(el).closest('.collapse-overflow').find(".collapse")[0]).show();
}

function collapseOverflow(el) {
  $($(el).closest('.collapse-overflow').find('.collapse-content')[0]).css('max-height', '36px');
  $(el).hide();
  $($(el).closest('.collapse-overflow').find(".expand")[0]).show();
}

function updateNanopubGraph(el) {
  // Reset widths so they can be recalculated based on current visibility
  $(el).find(".nanopub-statement .subj, .nanopub-statement .pred").each(function () {
    $(this).css('width', 'auto');
  });

  maxs = getMaxWidth(el, ".nanopub-statement .subj", limit);
  maxp = getMaxWidth(el, ".nanopub-statement .pred", limit);
  $(el).find(".nanopub-statement").each(function () {
    limitExceeded = false;
    if (maxs > 0) {
      $(this).find(".subj").each(function () {
        if ($(this).width() < limit) {
          $(this).width(maxs + 1);
        } else {
          limitExceeded = true;
        }
      });
    }
    if (maxp > 0) {
      $(this).find(".pred").each(function () {
        if ($(this).width() < limit && !limitExceeded) {
          $(this).width(maxp + 1);
        }
      });
    }
  });
}

function updateNanopubGraphForId(id) {
  updateNanopubGraph($('#' + id).closest('.nanopub-graph'));
}

function expandPubinfo(el) {
  $(el).parent().find('.nanopub-pubinfo').each(function () {
    $(this).show();
  });
  $(el).hide();
  $($(el).parent().find('.collapse')[0]).show();
  $(el).parent().find(".nanopub-graph").each(function () {
    updateNanopubGraph(this);
  });
}

function collapsePubinfo(el) {
  first = true;
  $(el).parent().find('.nanopub-pubinfo').each(function () {
    if (!first) {
      $(this).hide();
    }
    first = false;
  });
  $(el).hide();
  $($(el).parent().find('.expand')[0]).show();
}

function expandAssertion(el) {
  $(el).closest('.nanopub-assertion').find('.nanopub-statement, .nanopub-group, hr').each(function () {
    $(this).show();
  });
  $(el).hide();
  $($(el).parent().find('.collapse')[0]).show();
  $(el).parent().find(".nanopub-graph").each(function () {
    updateNanopubGraph(this);
  });
}

function collapseAssertion(el) {
  collapseNanopubAssertion($(el).closest('.nanopub-view'));
  $(el).hide();
  $($(el).parent().find('.expand')[0]).show();
}

function collapseNanopubAssertions() {
  $(".nanopub-view").each(function () {
    collapseNanopubAssertion($(this));
  });
}

function collapseNanopubAssertion(el) {
  a = $(el).find(".nanopub-assertion")[0];
  n = $(a).find(".nanopub-statement").length;
  $
  if (n < 10) return;
  $($(a).find(".expand")[0]).show();
  c = 0;
  $(a).find(".nanopub-statement, .nanopub-group, hr").each(function () {
    if (c > 5) {
      $(this).hide();
    } else {
      $(this).show();
    }
    if ($(this).hasClass("nanopub-statement")) {
      c = c + 1;
    }
  });
}

/* A long literal is cut off with a fade-out and a "show more" arrow. Whether it is long is
   decided on the server by counting characters, which says nothing about how many lines they
   take at this width: a sentence that fits on one line was being covered by the fade-out with
   the arrow sitting on top of it. So whatever fits is shown whole, and only what really
   doesn't fit is cut off. Re-run whenever the width changes, since that changes the answer. */
function adjustLongLiterals() {
  document.querySelectorAll('.long-literal').forEach(function (el) {
    if (el.classList.contains('expanded')) return;
    el.classList.remove('fits');
    el.classList.add('collapsed');
    var fits = el.scrollHeight <= el.clientHeight + 1;
    if (fits) {
      el.classList.remove('collapsed');
      el.classList.add('fits');
    }
    var arrow = el.parentElement && el.parentElement.querySelector('.show-more');
    if (arrow) arrow.style.display = fits ? 'none' : '';
  });
}

var longLiteralAdjustment;
window.addEventListener('resize', function () {
  clearTimeout(longLiteralAdjustment);
  longLiteralAdjustment = setTimeout(adjustLongLiterals, 150);
});

function showMore(el) {
  const $longLiteral = $(el).siblings('.long-literal');
  let maxHeight = '80px'; // if you update this also update it in the style.css file

  if ($longLiteral.hasClass('collapsed')) {
    $longLiteral.css('max-height', 'none');
    $longLiteral.removeClass('collapsed').addClass('expanded');
    $(el).css('transform', 'scale(1 ,-1');
  } else {
    $longLiteral.css('max-height', maxHeight);
    $longLiteral.removeClass('expanded').addClass('collapsed');
    $(el).css('transform', 'scale(1, 1)');
  }
}

// Show a transient, auto-dismissing message at the top of the viewport, styled
// like the post-publish confirmation box. Used e.g. for the "link copied"
// feedback instead of a blocking alert().
function showToast(message) {
  var existing = document.getElementById('nanodash-toast');
  if (existing) existing.remove();
  var toast = document.createElement('div');
  toast.id = 'nanodash-toast';
  toast.className = 'nanodash-toast';
  toast.textContent = message;
  document.body.appendChild(toast);
  // Trigger the fade-in on the next frame so the transition runs.
  requestAnimationFrame(function () {
    toast.classList.add('nanodash-toast-visible');
  });
  setTimeout(function () {
    toast.classList.remove('nanodash-toast-visible');
    setTimeout(function () { toast.remove(); }, 400);
  }, 2500);
}

/* A message that reports what has already happened (the post-publish confirmation) does not
   need to be dismissed by hand: it counts down and goes, with the time left drawn as a ring
   around its close symbol (issue #777). Five seconds is what toast libraries settled on, and
   is long enough to read one sentence and reach for the link in it. Hovering or focusing the
   message holds the countdown, so it is never pulled away mid-reach; the ring holds with it,
   which is also what keeps timed content accessible. */
var TRANSIENT_MESSAGE_MS = 5000;
// As long as the fade-out of .titlebar-message-box-transient in style.css takes.
var TRANSIENT_MESSAGE_FADE_MS = 400;

/* The "just-published" parameter says that this page load is the one right after
   publishing, and the message above is all it is for (nothing else reads it back off the
   URL). Once the message is on screen the parameter has done its job, so it is taken out of
   the address bar: otherwise reloading the page — or coming back to it from the history, or
   opening a link someone copied out of the address bar — would announce a publication that
   happened long ago. Only that one parameter goes; the rest of the query string is left
   byte for byte as Wicket wrote it. */
function dropJustPublishedParam() {
  if (!window.history || !window.history.replaceState) return;
  var params = window.location.search.replace(/^\?/, "").split("&");
  var kept = params.filter(function (p) {
    return p !== "" && p.split("=")[0] !== "just-published";
  });
  if (kept.length === params.filter(function (p) { return p !== ""; }).length) return;
  var search = kept.length ? "?" + kept.join("&") : "";
  window.history.replaceState(window.history.state, "",
      window.location.pathname + search + window.location.hash);
}

function startTransientMessages() {
  document.querySelectorAll(".titlebar-message-box-transient").forEach(function (box) {
    // Wicket can re-render the box; only one countdown should ever run on it.
    if (box.dataset.countdown) return;
    box.dataset.countdown = "running";
    dropJustPublishedParam();

    // The script owns the countdown length, so the ring is told the same one.
    var sweep = box.querySelector(".titlebar-message-timer-sweep");
    if (sweep) sweep.style.animationDuration = TRANSIENT_MESSAGE_MS + "ms";
    box.classList.add("titlebar-message-timed");

    var remaining = TRANSIENT_MESSAGE_MS;
    var startedAt = Date.now();
    var timer = setTimeout(dismiss, remaining);
    var holds = 0;

    function dismiss() {
      timer = null;
      box.classList.add("titlebar-message-box-fading");
      setTimeout(function () {
        box.classList.add("titlebar-message-box-dismissed");
      }, TRANSIENT_MESSAGE_FADE_MS);
    }

    function hold() {
      holds++;
      if (holds > 1 || timer === null) return;
      clearTimeout(timer);
      timer = null;
      remaining -= Date.now() - startedAt;
      box.classList.add("titlebar-message-box-held");
    }

    function release() {
      holds = Math.max(0, holds - 1);
      if (holds > 0 || timer !== null) return;
      box.classList.remove("titlebar-message-box-held");
      if (remaining <= 0) {
        dismiss();
        return;
      }
      startedAt = Date.now();
      timer = setTimeout(dismiss, remaining);
    }

    /* The ring is a CSS animation, which the browser suspends in a background tab, while
       the timer below keeps running: left alone, the message would be gone before it was
       ever on screen. So a hidden tab holds the countdown too, which both keeps the ring
       honest and makes sure the confirmation is actually seen. */
    var heldHidden = false;

    function syncVisibility() {
      if (document.hidden === heldHidden) return;
      heldHidden = document.hidden;
      if (heldHidden) hold(); else release();
    }

    box.addEventListener("mouseenter", hold);
    box.addEventListener("mouseleave", release);
    box.addEventListener("focusin", hold);
    box.addEventListener("focusout", release);
    document.addEventListener("visibilitychange", syncVisibility);
    syncVisibility();
  });
}

function toggleView() {
  $('.view-selector .list').on('click', function () {
    $('.flex-container').addClass('list-view').removeClass('grid-view');
  });
  $('.view-selector .grid').on('click', function () {
    $('.flex-container').addClass('grid-view').removeClass('list-view');
  });
}

function toggleMode() {
  var body = document.body;
  var toggleButton = document.getElementById('mode-toggle');
  var toggleText = toggleButton.querySelector('.mode-toggle-text');

  if (body.classList.contains('mode-advanced')) {
    body.classList.remove('mode-advanced');
    toggleText.textContent = 'show more';
  } else {
    body.classList.add('mode-advanced');
    toggleText.textContent = 'show less';
  }

  // Recalculate layout after visibility changes have been applied
  requestAnimationFrame(function () {
    requestAnimationFrame(function () {
      updateElements();
    });
  });
}

/* Clears the browser's own tooltips of the selection fields, which would cover Nanodash's. */
function disableTooltips() {
  $('.select2-selection__rendered').prop('title', '');
}

/* What an element does when it is clicked or when the pointer enters it, by the name in its
   data-on-click or data-on-enter attribute. The pages carry no script of their own (no
   onclick="..." and no <script> block), so that the content security policy can refuse
   every script that does not come with Nanodash. */
var elementActions = {
  expandOverflow: expandOverflow,
  collapseOverflow: collapseOverflow,
  expandAssertion: expandAssertion,
  collapseAssertion: collapseAssertion,
  expandPubinfo: expandPubinfo,
  collapsePubinfo: collapsePubinfo,
  showMore: showMore,
  toggleMode: function () { toggleMode(); },
  disableTooltips: function () { disableTooltips(); },
  /* Both submit the form themselves, so that the button can be disabled before. */
  startPublishing: function (button, event) {
    event.preventDefault();
    startPublishing(button);
  },
  submitOnce: function (button, event) {
    event.preventDefault();
    button.value = "Publishing\u2026";
    button.disabled = true;
    button.form.submit();
  },
  /* Copies the text of the element named in data-copy-from. */
  copyLink: function (button) {
    var source = document.getElementById(button.getAttribute("data-copy-from"));
    if (!source) return;
    navigator.clipboard.writeText(source.textContent);
    button.textContent = "Copied";
    setTimeout(function () { button.textContent = "Copy Link"; }, 1000);
  }
};

function runElementAction(element, attribute, event) {
  var name = element.getAttribute(attribute);
  if (Object.prototype.hasOwnProperty.call(elementActions, name)) elementActions[name](element, event);
}

document.addEventListener("click", function (event) {
  var element = event.target.closest ? event.target.closest("[data-on-click]") : null;
  if (element) runElementAction(element, "data-on-click", event);
});

$(document).on("mouseenter", "[data-on-enter]", function (event) {
  runElementAction(this, "data-on-enter", event);
});
