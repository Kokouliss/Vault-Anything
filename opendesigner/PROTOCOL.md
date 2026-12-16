# Protocol

How work runs in this project. Every agent follows it. Written by OpenDesigner on 2026-12-06; edit it to fit.

<!-- od:now: the engine rewrites this block after each command that changes the system; engine.py status prints it -->
**Now:** step 1 Discover. **Waiting for the owner:** a yes at gate 1 on the brief. **Next:** engine.py research plan (or research skip --why "..."). Last engine command: `build` (2026-12-16).
<!-- /od:now -->

After a context reset or in a new session, read the Now line first. The engine keeps it current; everything else here is yours to edit.

## Six steps, each ending at a gate
Show what the gate names, get the owner's yes, tick the box with the date, then start the next step. Skip a step only when the owner says so ("just do it" counts); name the steps you skip, in one line.

| Step | Do | Show at the gate | Gate |
|---|---|---|---|
| 1 Discover | Read the repo and the owner's documents. Fill in the brief (below). A built product starts with the audit | The brief | [ ] |
| 2 Research | Shipped references for each section (Mobbin when connected; live sites measured with opendesigner-extract). The users and the market (`engine.py research plan`, `research market`) | The competitor table, the positioning the owner confirmed, and the direction board (`research directions board`) | [ ] |
| 3 System | The OpenDesigner sketch (it may come earlier, as a draft), then the areas that matter. `engine.py build` | The overview, as screenshots or an artifact | [ ] |
| 4 Structure | Pages, section order, the parts each needs, grey wireframes built from tokens | Wireframes at desktop and phone | [ ] |
| 5 Build | Parts first, then pages. Every value from `opendesigner/build/` | Every round (below) | [ ] |
| 6 Verify | The milestone checks (below) on every page | The audit and its fixes | [ ] |

## Every round
1. Read this file (the Now line first), `RULES.md`, `DESIGN.md` and `decisions.md`.
2. Take every value from the tokens. A value the system lacks becomes a decision (`engine.py set`), never a literal.
3. Render it. Run `engine.py review`, opendesigner-review on each changed page, and opendesigner-preflight before anything is shared.
4. Screenshot desktop (1440) and phone (390).
5. Show the screenshots or an artifact, before and after, with each check and its result. Never only a local link.

Nothing is done until 3 to 5 have run.

## At each milestone
- Full audit: the opendesigner skill's `references/audit.md`, on every page.
- Clean up: dead CSS, stale drafts, options nobody picked. `engine.py review` then says "DESIGN.md matches state.json" and prints no "Tokens are" or "behind the code" line.
- Ask about deploying here, once. Never every round.

## Owner notes
Record each one: `engine.py feedback "<the rule, one line>" --kind note`. Said twice, it is a rule in `RULES.md`: apply it everywhere, in every later round.

## Brief
- What it is: a family document vault for Android that looks like a family's document box on the table, the fourth of the six AnyKind apps.
- Who it's for: Panos's family and the people he knows, in Greek and English; sellable later.
- The one action: put a document in the family's box in two seconds, and find it again, from any phone.
- Proof we can show: not on Google Play yet (the application id is still free to change); every pull request builds an APK and a screenshot of every screen.
- Words we never use: "Preferences" for Settings, marketing talk, a sentence glued from parts, a word inside a picture, "vault" for a bank's strongroom (it is a box, not a safe).

A site that persuades also gets the site brief (Q-site-01 to 05: goal, roles, proof, how it is found, page families). Record it with `engine.py pick`; PRODUCT.md shows it, and step 4 builds one layout per page family.

## Answered
Read before asking anything. Add every answer given outside the interview. Never ask one again.

| Date | Question | Answer |
|---|---|---|
| 2026-12-16 | Which folder look should replace the dossier on the home screen? (card: A file folder with a tab, B wallet with button and string, C lever-arch binders on a shelf, none) | A. File folder with a tab |
