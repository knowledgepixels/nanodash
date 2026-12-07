# Views & presets as space-maintained resources

> **Naming (2026-10-23).** What this document calls a definition's *kind* — the object of
> `dct:isVersionOf` — is now called the **version-independent IRI**, or simply the view or
> template itself, with the per-nanopub node named `…Version` (`<np>/templateVersion`,
> `<np>/viewVersion`). "Kind" read as a type, which is the one relation this is not.
> Already-minted `…Kind` IRIs keep their names — nothing reads the suffix — and the `kind=`
> parameter of `get-latest-governed-version` keeps its name as a wire name. The wording
> below is left as the record of the design.

**Status:** design / not yet implemented

## Goal

Let a space **govern a definition** — decide which version of a view or preset is
authoritative — instead of leaving definitions as free-floating nanopubs anyone can fork.

## Core idea

1. A definition's **kind** IRI (its `dct:isVersionOf` target) is declared a maintained
   resource of a space: `<kind> a gen:MaintainedResource ; gen:isMaintainedBy <space>`. The
   existing materializer already validates this (admin-gated) and emits a governing
   space-ref. It also appears in the space's maintained-resources listing.
2. The **canonical version** is the newest one signed by a representative (admin/maintainer)
   of the **defining** space — authority-scoped latest-wins. No `npx:supersedes` chain needed
   (versions that don't opt into space governance keep today's supersedes/same-pubkey
   resolution; see below).

Two distinct spaces are involved: the **defining** space (D) governs which version is
authoritative; the **applying** resource (R) where a definition is assigned is gated
separately by R's own admin. Roles a preset grants land on R, not D — so the signer tier on
D's side is about *who speaks for D*, not privilege amplification.

## Per-pair governance & commit-at-assignment

A kind can be maintained by several spaces **side by side**, so the durable unit is the
`(kind, space)` pair — not the kind alone. Resolving "latest" against the union of every
maintaining space's members would be wrong: a member of D2 could override a definition meant
to be governed by D1. Each version must therefore name the space that governs it.

**The pin lives in the view definition, not the assignment.** A view version nanopub
self-describes its pair: `dct:isVersionOf → kind` and `gen:governedBy → space`. The publisher —
a member of that space — declares it once at publish time, and every assignment that pins the
version inherits the pair for free. An assignment (view display) still just references a
concrete version IRI and carries no space triple. Latest-resolution then floats **within
`(kind, space)`**: the newest version of the kind that names the same space and is signed by a
member+ of it. (This replaces the earlier idea of pinning the space on the assignment, which
would let two assignments of the same version disagree about its governance.)

**`gen:governedBy` is a label, not a grant.** A self-declared space must never be
self-authorizing — otherwise anyone forks a version, stamps it "governed by ⟨a space I
control⟩," and wins. Two independent, already-validated anchors keep it honest:
1. `<kind> gen:isMaintainedBy <space>` — admin-gated and materialized — confirms the space is
   entitled to govern the kind.
2. the winning version is signed by a member+ of that space.
The `gen:governedBy` triple only selects *which* pair; authority comes entirely from (1)+(2).
A version naming a space that doesn't maintain the kind, or signed by a non-member, is skipped.

**Membership is checked at resolution time.** The winning version must be signed by someone
who is *currently* a member+ of the governing space, not someone who was at publish time. A
publisher leaving the space de-canonicalizes their versions from then on; resolution falls
back to the newest remaining valid version, or ultimately to the pin. This avoids needing
historical membership snapshots, at the cost of resolution results shifting when membership
changes.

**The pin is the floor.** If no valid floating candidate exists, the assignment's pinned
version stands — without re-validating the pin itself. Its legitimacy comes from the gated
assignment (R's admin chose it), not from the space-based checks; those only decide whether
anything *newer* may replace it.

**`gen:governedBy` points at the space ID, not a space-ref (root-def-pinned).** The link
records the durable space IRI and defers root-def resolution to *resolution time*. A space may
legitimately need to change its root definition (e.g. after proving control of its URL
domain); if every view definition had frozen the old root-def ref, all those links would break
on migration. Instead, resolution maps the space IRI → its currently-authoritative root def,
then gates on that root's membership. The cost: that mapping must be trustworthy — today it
leans on the materialized representative root; the intent is to ground it more solidly later
(domain-control proof) so a conflicting claimant can't hijack the IRI. This is the one
deliberately-deferred piece.

**Two resolution modes, chosen by the version.** If the pinned version declares
`gen:governedBy`, resolution is space-based as above. If it doesn't, the existing mechanism
applies unchanged: follow the `npx:supersedes` chain restricted to the same pubkey. Space
governance is thus strictly opt-in per version — it is never inferred from the kind's
maintainer set. (Inferring it would be fragile: a maintenance claim is gated only by the
*claiming* space's admin, so a later, unrelated claim on the kind could silently change how
already-published versions resolve.) So R's admin, by pinning a declared version, delegates
update authority to the named space's members without ever risking a cross-space override;
by pinning an undeclared version they delegate to the original publisher's key, as today.

**A kind the space doesn't maintain doesn't freeze the pin.** A declared `gen:governedBy`
only takes effect once `<kind> gen:isMaintainedBy <space>` is validated. Until then — and
again if that declaration is withdrawn — the pinned version resolves like an undeclared one:
along its own same-key `npx:supersedes` chain, with the same single-head rule as
`get-latest-version-of-np`. Only a kind the space maintains switches to space-based
resolution, where the pin is the floor. (The first resolver returned nothing for a kind the
space didn't maintain, so the pin stood even against same-key supersedes, and declaring
`gen:governedBy` before the space maintained the kind was worse than not declaring it.
`get-latest-governed-version` now takes the pinned nanopub as a third parameter and answers
both cases.)

**A hand-over along a supersedes chain is followed.** A definition can change hands on its
own chain: its key supersedes an ungoverned version with one declaring `gen:governedBy
<space>`, or, after a space stopped maintaining the kind, with one naming another space.
Wherever a supersedes step lands on such a version — the head of an ungoverned pin's chain,
or the head the governed-version query falls back to — and that version declares a pair other
than the one just resolved, resolution carries on within that version's pair, which takes
effect only once the receiving space maintains the kind (`GovernedVersions.resolve` of
nanopub-java, which Nanodash calls through `CachedGovernedVersions`). Each
hand-over is signed off by whoever controlled the definition at that point, i.e. the key
that published the version, and accepted by the receiving space's admin through the
maintained-resource declaration. This is not inferring governance from the kind: an unrelated
claim on the kind still changes nothing, because it takes the key's own governed version. And
it widens nothing a pin delegated: pinning an undeclared version delegates to the publisher's
key, including that key's decision to pass the definition on to a space. A space that
maintains the kind keeps it, though. A governed result is final, so a member's version naming
another space moves no pin: several spaces may maintain a kind side by side, and otherwise
any member could take a definition away from its space for good. To pass a definition on, the
space's admins first stop maintaining the kind. Before this, references to a view handed over
to a space disagreed: `get-view-displays` resolves a pin's supersedes chain server-side and
Nanodash then resolved the governed head within its space, so maintained-resource and user
pages followed that hand-over, while space pages (which resolve their displays client-side),
presets and template references stopped at the head of the chain. A hand-over from one space
to another stopped at the head everywhere.

**Not yet listed as maintained resources.** A space's About tab lists, first in its "📦
Maintained resources" list (view `RAid3m--zOJ1OL4eNfDz3JpoSfhodtYsG2_1gz_cSrx48`, query
`RAWZab2iKc3cB6TwqHdUEn1ZgMh817nfiwFKAVMrypVlI/list-maintained-and-not-yet-listed-resources`,
sources in `docs/queries/`), the kinds whose versions name the space in `gen:governedBy` but that
the space doesn't list as maintained resources yet, marked "⏳ not listed yet": the newest version
of each kind signed by a member of the space, leaving out kinds a version re-minted (whose minting
nanopub supersedes a version of another kind). Each shows the label it gets when listed. An admin
either lists one as a maintained resource — the "Defining a maintained resource" form, pre-filled
with the kind (locked), its label and description, declares it a maintained resource of the
space, so its `gen:governedBy` takes effect and the row loses its marker — or dismisses it, which
records an `npx:disapprovesOf` verdict with the general "Approving or disapproving of a
nanopublication" template and only takes that version off the list: only admins' verdicts count,
the latest one wins, and a newer version of the kind shows up again. (The form is the prefix-free
`RAuoIiBP…` version: the governed one mints under `~~SPACE~~/r/`, and a dynamic prefix ignores a
pre-filled IRI.) Members and bots can publish governed versions, but only an admin can list their
kind as a maintained resource of the space, so this is where such versions wait. The space's "🧩
Maintained templates" and "🖼️ Maintained views" listings mark the same kinds as not listed yet and
offer the same action.

**"Latest" is a claim by the space, not a verifiable ordering.** Without a supersedes chain,
any member+ of the governing space can republish older content with a fresh timestamp and win
resolution. That is inside the stated trust boundary — members speak for the space — and the
registry's rejection of future-dated nanopubs limits timestamp games, but "canonical" should
be read as *what the space currently endorses*, not as a tamper-proof version order.

## Views vs presets — the one real difference

- **Views are display-only.** "Latest authorized version" can be resolved at render time
  (client-side / a query). **Zero materializer change.**
- **Presets grant roles = server-conferred authority.** The materializer expands a preset
  into real role grants that drive tiers and admin closures, so the authorized-version
  decision must be enforced **where the grant is produced**. Auto-updating presets therefore
  needs a small materializer change; without auto-update, presets can stay pinned and adopt
  new versions via a normal (gated) re-assignment — also zero materializer change.

## Minimal materializer change (presets, auto-update only)

The float machinery mostly exists already. The additions: (1) gate the winning declaration on
the **maintaining space's** admins (today it's ungoverned — safe only because presets don't
float yet); (2) revoke role grants dropped by a new authoritative version, not just add new
ones; (3) stamp the publisher on the declaration so (1) can check it.

## Minimal implementation (views)

Views only; presets and the materializer are untouched (pinned presets keep working via the
existing supersedes path).

1. **Vocabulary** (1 line): add `GOVERNED_BY` (`gen:governedBy`) to `KPXL_TERMS.java`, next
   to the existing `MAINTAINED_RESOURCE`.
2. **Parse it in `View`** (~5 lines): in the constructor's statement loop (where
   `dct:isVersionOf` → `viewKind` is parsed), also capture `gen:governedBy` → a
   `governingSpace` IRI field + getter. `ViewDisplay` stays untouched — assignments carry no
   space triple.
3. **One new published query — `get-latest-governed-version(kind, space)`.** The whole
   resolver lives here; returns at most one row:
   1. resolve the space IRI → its representative root ref via the spaces graph
      (`npa:viaNanopub` → `npa:forSpaceRef` → `npa:rootNanopub`);
   2. check `<kind> gen:isMaintainedBy <space>` against the materialized
      maintained-resources state (anchor 1);
   3. among versions with `dct:isVersionOf <kind>` + `gen:governedBy <space>`, keep those
      whose signer pubkey is a validated member+ (admin/maintainer/member — not observer) of
      that ref (anchor 2);
   4. `ORDER BY DESC(?created) LIMIT 1`.

   Host it on the spaces repo with a SERVICE clause out to the main repo for the
   version/pubkey lookup — ref-resolution and role filtering stay local, and both parameters
   are bound, so the federated scan is narrow. Plus a constant in `QueryApiAccess`.
   (Fallback if the query planner chokes: split into two cheap queries and join in Java.)
4. **Resolution branch in `View.resolveLatestVersion`** (~15 lines); the surrounding
   stale-while-revalidate memo machinery is reused unchanged:
   - load the pinned version first (load-then-resolve instead of today's resolve-then-load,
     to read `governedBy` off the pin);
   - no `governedBy` → existing supersedes-chain path, verbatim;
   - has `governedBy` → call the query; row → use that version; empty/error/timeout → pin
     stands, un-revalidated ("pin is the floor", fails closed).
5. **Publishing side — nanopub changes, no code**: supersede the view-creation/supersede
   template to add an optional `sub:view gen:governedBy <space>` statement; optionally
   pre-fill the space when "add view" is launched from a space context. Declaring the kind
   as maintained needs nothing new — the existing admin-gated `gen:isMaintainedBy`
   assignment and materializer validation already cover it.

Out of scope for the minimal version: preset auto-update (the materializer additions above),
grounding the space-IRI→root-ref mapping beyond the representative root (the
deliberately-deferred piece; the query reuses today's representative root), and UI surfacing
of "this view floats under space X".

Deployable in any order except: the query must be live before any view version carries
`gen:governedBy` — and since no existing version does, current behavior is unchanged from
day one.

## Big picture

One model — *definition kind = space-maintained resource, canonical = latest authorized
version, assignment commits to a `(kind, space)` pair*. Views ride it entirely client-side;
presets ride it too, plus one small server-side gate because they confer authority.
