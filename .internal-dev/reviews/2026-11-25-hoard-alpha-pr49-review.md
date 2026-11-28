# Hoard alpha PR #49 review

## Scope
GPT-6.2 Astra High reviewed the 150-file committed diff from `dc53bf29` to `d1d2bd0`. The [full GitHub review](https://github.com/dhickel/lute/pull/49#pullrequestreview-6075831141) includes exact line references and five inline comments.

## Findings
Missing delayed-spawn dependencies can crash an active run, and deferred kill events can award the next round's XP. The crosshair fixture fails on the PR head but passes on the exact merge base. The catalog and melee tests disagree with provisioned content, and the arena provisioning guide cannot produce a valid map and catalog. Other findings cover authored-enemy bounty, launch override precedence, arrow interception, repeated roster staging, fixed-step ownership, and editor geometry duplication.

## Risk Assessment
Request changes. Focused menu, arena, and editor tests passed with provisioned assets, but those runs do not establish a reproducible clean checkout or a green suite.

## Recommendations
Validate all arena dependencies before mount, price kills at impact, restore the affected test fixtures, and consolidate the provisioning instructions around an identifiable asset pack.

## Follow-ups
Rerun the failing tasks and add a kill-on-rollover regression before approval. No code fixes or merge were part of this review.
