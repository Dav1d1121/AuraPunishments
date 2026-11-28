# The offense list (2.1.0) - from the TotemMC Network rulebook v1.0

What staff choose on the **Choose the offense** screen of a case, drawn as four coloured rows. Every offense carries its **class** (rulebook 7.03: I Minor, II Moderate, III Major, IV Critical), the **rulebook sections** it comes from (network rules 2.xx, Survival 3.xx, Towny 4.xx, Skyblock 5.xx, Discord 6.xx), what it **may lead to**, how long a timed punishment may be, the evidence a case needs, and a **suggested** punishment by number of earlier punishments for the same offense. **The suggestions are starting points, never rules**: staff weigh severity, intent, history, harm, evidence and cooperation (7.05), and the rulebook leaves sentencing guidelines to your internal documents (8.06). Edit `offenses.yml` and `/ap reload` to change any of it.

Discord conduct (Article VI) is covered by the same offenses (harassment, spam, advertising, impersonation, raids, ...): the plugin records and enforces in-game, it does not act on Discord.

**Installing it on an existing server:** your `plugins/AuraPunishments/offenses.yml` is never overwritten. Back it up, copy `config/offenses.yml` from the release zip over it, and run `/ap reload`. Cases that already exist keep working: every offense they used still exists (two, *Towny Rule Violation* and *Severe Malicious Activity*, are hidden from the screen but still show their name on old cases).

## Conduct & Communication

Chat, behaviour towards others, names and content.

| Offense | Class | Rulebook | May lead to | Longest | Evidence | First offense (suggested) |
|---|---|---|---|---|---|---|
| Chat Misconduct & Spam | I - Minor | 2.03 · 6.03 | Warning, Mute, Jail | 7d | 0 | Warning |
| Inappropriate Language & Content | II - Moderate | 2.02 · 6.02 | Warning, Mute, Ban, Jail | 14d | 1 | Warning |
| Harassment & Bullying | II - Moderate | 2.01 · 6.01 · 6.07 | Warning, Mute, Ban, Jail | 30d | 1 | Mute (1d) |
| Hate Speech & Discrimination | III - Major | 2.01 · 6.01 | Warning, Mute, Ban | permanent | 1 | Mute (7d) |
| Advertising & Recruitment | I - Minor | 2.04 · 6.05 | Warning, Mute, Ban | 14d | 0 | Warning |
| Inappropriate Names & Content | I - Minor | 2.20 | Warning, Mute, Ban | 14d | 1 | Warning |
| Impersonation | II - Moderate | 2.17 · 6.10 | Warning, Mute, Ban | 30d | 1 | Warning |
| Staff Obstruction & False Reports | II - Moderate | 2.21 · 2.22 · 6.11 · 6.12 | Warning, Mute, Ban, Jail | 30d | 1 | Warning |

## Fair Play & Economy

Cheating, exploits, automation, fraud and the economy.

| Offense | Class | Rulebook | May lead to | Longest | Evidence | First offense (suggested) |
|---|---|---|---|---|---|---|
| Cheating / Hacked Client | III - Major | 2.05 · 2.06 | Warning, Ban, IP Ban | permanent | 1 | Ban (14d) |
| Macros, Bots & Automation | II - Moderate | 2.07 · 5.10 · 5.11 | Warning, Ban, Jail | 30d | 1 | Warning |
| Exploit & Bug Abuse | III - Major | 2.08 · 2.09 · 3.11 · 5.09 · 5.15 | Warning, Ban, IP Ban, Jail | permanent | 1 | Ban (7d) |
| Scamming & Fraud | III - Major | 2.12 · 5.14 · 6.10 | Warning, Ban, IP Ban | permanent | 1 | Ban (7d) |
| Economy Manipulation | III - Major | 2.13 · 5.12 | Warning, Ban, IP Ban | permanent | 1 | Ban (7d) |
| Real-Money Trading | III - Major | 2.14 · 5.14 · 6.16 | Warning, Ban, IP Ban | permanent | 1 | Ban (14d) |
| Leaderboard & Progression Manipulation | II - Moderate | 3.15 · 5.07 · 5.12 · 5.13 · 5.15 · 5.17 | Warning, Ban, Jail | 30d | 1 | Warning |
| Lag Machines & Server Disruption | II - Moderate | 2.15 · 3.14 · 5.10 | Warning, Ban, Jail | 30d | 1 | Warning |

## Property, Territory & PvP

Griefing, theft, claims, towns and islands, combat.

| Offense | Class | Rulebook | May lead to | Longest | Evidence | First offense (suggested) |
|---|---|---|---|---|---|---|
| Griefing | II - Moderate | 3.03 · 4.04 · 5.04 | Warning, Ban, Jail | 30d | 1 | Jail (3h) |
| Theft | II - Moderate | 3.04 · 4.04 · 5.05 | Warning, Ban, Jail | 30d | 1 | Jail (3h) |
| Claim & Territory Abuse | II - Moderate | 3.02 · 3.13 · 4.02 · 4.05 · 4.17 · 5.16 | Warning, Ban, Jail | 30d | 1 | Warning |
| Trust & Membership Abuse | II - Moderate | 3.05 · 3.12 · 4.08 · 4.10 · 5.03 | Warning, Ban, Jail | 30d | 1 | Warning |
| Town / Island Leadership Abuse | II - Moderate | 4.06 · 4.07 · 4.09 · 4.15 · 5.02 · 5.06 | Warning, Ban | 30d | 1 | Warning |
| Combat Logging | II - Moderate | 3.08 · 4.12 | Warning, Ban, Jail | 14d | 1 | Warning |
| Peacekeeper & PvP Protection Violation | II - Moderate | 3.07 · 4.11 · 6.07 | Warning, Ban, Jail | 30d | 1 | Warning |
| Spawn Killing, Traps & Event Cheating | II - Moderate | 3.09 · 3.10 · 3.15 · 4.12 | Warning, Ban, Jail | 30d | 1 | Warning |

## Accounts & Safety

Evasion, access, privacy, safety and attacks on the network.

| Offense | Class | Rulebook | May lead to | Longest | Evidence | First offense (suggested) |
|---|---|---|---|---|---|---|
| Punishment Evasion | III - Major | 1.07 · 2.10 · 2.11 · 6.12 | Warning, Ban, IP Ban | permanent | 1 | Ban (30d) |
| Alternate Account Abuse | II - Moderate | 2.10 · 5.08 | Warning, Ban, IP Ban | 90d | 1 | Warning |
| Unauthorized Access | III - Major | 2.16 · 5.16 | Warning, Ban, IP Ban | permanent | 1 | Ban (14d) |
| Doxxing, Phishing & Privacy Violations | IV - Critical | 2.18 · 6.06 · 6.10 | Mute, Ban, IP Ban | permanent | 1 | Ban (permanent) |
| Child Safety & Grooming | IV - Critical | 2.19 · 6.18 | Ban, IP Ban | permanent | 1 | Ban (permanent) |
| Credible Threats & Self-Harm Encouragement | IV - Critical | 2.01 · 6.01 · 6.18 | Mute, Ban, IP Ban | permanent | 1 | Ban (30d) |
| Server Attacks & Raids | IV - Critical | 2.15 · 6.14 | Ban, IP Ban | permanent | 1 | Ban (permanent) |
| Rule Circumvention & Assisting Violations | II - Moderate | 2.23 · 2.24 · 6.15 | Warning, Mute, Ban, Jail | 30d | 1 | Warning |

## Other / Custom

Anything that does not fit a listed category: name the underlying concern and describe it fully. (rulebook 8.01: management may address materially harmful conduct not expressly listed, and the underlying concern must be identified and documented). Shown at the bottom right of the screen.

## Notes

* *Evidence* is the number of items a case needs before it can be opened; punishments that need evidence by default (bans, IP bans: `punishments.quick.require-evidence`) still do, and evidence already on the case counts.
* **Direct punishment** (only while the judicial system is on) is possible for the Class III and IV offenses.
* The four groups of eight fit the screen exactly. A file with different groups still works: anything that does not fit is drawn as one plain grid.
* `hidden: true` removes an offense from the screen without touching the cases that used it.
