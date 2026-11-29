# Phase 3 — A stranger sets up their own gate and Darek calls it

Sequence lives in [`PLAN.md`](PLAN.md); the live worklist lives in [`DOD.md`](DOD.md). This phase
builds the rest of ADR-0011 (the Gate call in the release), lifts ADR-0015's last fence (a fucha from
outside may call), and uses ADR-0014's promise that any Polish text can be spoken. It leans on
ADR-0009 (the grammar and the hold), ADR-0010 (Listening as a service) and ADR-0016 (both Personas).
[`CONTEXT.md`](../CONTEXT.md) is owed two entries in B and D: *Number* is typed for a Command that
calls when its fucha is switched on or from *Set the number*, and kept with that fucha; *Reply* can
be the user's own text.

**What closing this phase means.** Today a release can do everything but call: *„otwórz bramę"* is in
Darek's own fucha, but only the debug build has a Number field and `CALL_PHONE`. After this phase a
stranger who installs Darek from Play is led from Home to the Fuchy page, taps *Set the number* on
*otwórz bramę* or switches on an approved fucha that calls, types the gate's Number there, and
*„Darek, otwórz bramę"* calls it with the screen off, after the Reply and the cancel window. Every
Command's Reply can be rewritten.
A device is asked: on a fresh install of the release, with only that path followed, does the phrase
end in an outgoing call to the typed Number, and does *„anuluj"* in the window stop it?

**Where `PLAN.md`'s paragraph is already wrong.** Three decisions taken while planning (the owner,
2026-11-29) narrow it:

- **A different Command is a different fucha.** Darek's own fucha keeps *powiedz coś*, *otwórz
  bramę* and *zaktualizuj fuchy*, and gains nothing. A garage or a wicket is an approved fucha on the
  page that calls a Number the user types. PLAN's *"Numbers for the built-in Commands"* is one Number
  for one built-in Command, and the same field for every fucha that calls.
- **The recognition readings owed before a Command that calls can fire are dropped.** `DOD.md` owed
  four: R1 finished, R2, Daria's name and Decoys with `GATE` in the grammar, and the hold read
  against a Command in a second voice. The owner, from daily use: the voice Commands work well, and
  each new Command should be a fucha that is simple to add, not a new round of readings. What stands
  between a misheard phrase and a call is what ADR-0011 already built: the Reply, then about 2 s in
  which *„anuluj"* stops it. ADR-0009's hold stays as it is, Commands that call included.
- **The first run is the Fuchy page.** No wizard: Home shows one card, *„Co ma robić Darek?"*, until
  Darek counts as configured, and it opens the Fuchy page, where *otwórz bramę* sits beside the
  fuchy from maksforge.com (section 5).

---

## 0. What this phase inherits

- **The Number is debug-only and single.** `app/src/debug/.../listen/GateNumber.kt` holds one Number
  in `SharedPreferences`; `src/release` has a stub that returns none. `enabledCommands(on, number)`
  drops every Command that calls when that one Number is missing, so every Command that calls shares
  it. `CALL_PHONE` is in `app/src/debug/AndroidManifest.xml` only, and `scripts/aab-permissions.py`
  keeps it out of the release.
- **Calling is Darek's own.** `Action.CALL` is `ownOnly`, so a fucha from outside that declares it is
  greyed out, *„Wymaga nowszej wersji Darka"* (phase F, section 2). `Permission.CALL` and its line on
  the install screen (*„Dzwonienie pod numer"*) already exist.
- **A fucha's per-user state is `FuchaState`** in `Fuchy.kt`: on or off, the grants, and the
  weather's city. A fresh install (a new signature over an approved fucha, ADR-0015) starts it empty.
  ADR-0015 says that clears the Numbers too; with Numbers in `FuchaState` it does so for free.
- **The dial path is built and read.** The cancel window, `CANNOT_HEAR`, the spoken refusal, and the
  pause around the call (`AudioManager.getMode()`) are phase 1's and 2's, read on the emulators from
  API 26 to 37 with the app swiped away and the screen asleep (phase 2, *The verdict*).
- **Two things are still unread, both owed to the owner's phone.** Whether HyperOS on Android 16 lets
  `placeCall` go through from the Listening service with the screen off (ADR-0011, *Consequences*;
  `DOD.md`, *Owed to the owner's phone*), and ADR-0011's open case: a Command that calls whose Reply
  failed to play while nobody is looking at the screen.
- **The asymmetry that shapes the phase:** the internal track is only the owner (`RELEASING.md`), so a
  release is the cheapest way to put the real path on his phone. Every checkpoint ships to internal
  as it merges, and checkpoint A's reading is taken from that build rather than from a debug install.

## What is in, and what is deliberately not

**In:** a Number per Command that calls, typed when its fucha is switched on or from *Set the
number*, and kept in its fucha's state; `CALL_PHONE` in the release, asked when the first Number is
saved; the debug Number field and its store removed; a fucha from outside may call; ADR-0011's
unheard-Reply rule decided and built; the user's own Reply for every Command whose Reply is spoken;
the first-run card and Darek's own fucha on the Fuchy page; the first approved fucha that calls, in
`darek-fuchy`; the privacy policy, Data safety and the listing for the call.

**Not in, and each with a reason rather than a phase:**

- **Garaż and furtka in Darek's own fucha.** The owner: a different Command is a different fucha
  (above). Each phrase inside the APK would need its Decoys tuned and shipped with a release.
- **A link from maksforge.com that opens Darek** (an App Link on `maksforge.com/darek-fuchy/...`, a
  page per fucha with *„Zainstaluj w Darku"*). It is about sharing fuchy, not about a stranger's
  first run, and it needs a page per fucha in `darek-fuchy`, an `assetlinks.json` on the site and a
  verified link in the manifest. Its own small phase after this one (the owner, 2026-11-29).
- **A contact picker for the Number.** `ACTION_PICK` on phone numbers needs no `READ_CONTACTS`, but
  ADR-0011 says Darek never reads contacts, and a gate opener's SIM is rarely a saved contact. A gate
  Number is typed once.
- **A Number list shared between Commands.** ADR-0015 says the user *picks one of their own
  Numbers*; a list to pick from is a second screen for a case nobody has (two Commands calling one
  SIM). Each Command that calls has its own field; ADR-0015 is reworded in B.
- **Hanging up** (`endCall`, `ANSWER_PHONE_CALLS`) for openers that answer. ADR-0011 defers it until
  an opener needs it; none has.
- **A SIM per Command.** Dual-SIM phones dial on the default SIM (ADR-0011).
- **A first-run wizard.** The microphone is asked on the first *Słuchaj* (`PLAN.md` rule 4), the
  Persona is a Settings row, and the Number is asked where its fucha is switched on. A wizard would
  ask all three before the user has chosen to do anything.

**The tempting one: letting the user type their own phrase.** The editor for the Reply sits right
next to where a phrase would go, and it looks like one more field. ADR-0009 and ADR-0013 refuse it:
Vosk drops words outside its model, and a phrase nobody chose Decoys for is a false call waiting to
happen. A new phrase is a new fucha, which passes the vocabulary check at install.

---

## Checkpoints

| | Checkpoint | Merges | Depends on |
| --- | --- | --- | --- |
| **A** | **The gate** — a dial from the Listening service with the screen off on HyperOS, Android 16 | no commit if verdict 1 | B's internal release |
| **B** | **The Number**: per Command, in `FuchaState`, asked when a fucha holding one is switched on or *Set the number* is tapped; `CALL_PHONE` in the release; the unheard-Reply rule; the debug Number goes | `feat:` | — |
| **C** | **Fuchy that call**: `Action.CALL` no longer own-only; the install screen and updates for it; the first approved fucha that calls, in `darek-fuchy` | `feat:` | B |
| **D** | **Your own Reply**: an editor per Command whose Reply is spoken, with *restore* | `feat:` | — |
| **E** | **The first run**: the card on Home, Darek's own fucha on the Fuchy page with *Set the number* for *otwórz bramę* | `feat:` | B |

**Why the gate comes after B and not before it.** The gate cannot be read on any phone that is easy to
reach: the test phone has no SIM and the emulators do not run HyperOS. The cheapest build that puts
the release's own path on the owner's phone is B's internal release, which the owner installs from
Play like a stranger would. B is small and every verdict below keeps it (the Number and the editor
are needed whichever way the dial goes), so building it first spends nothing on a bet.

**C, D and E do not wait for A.** Every verdict keeps them: fuchy that call and the card are needed
whichever way the dial goes, and under verdict 2 they are what ADR-0011's new path dials from.

**D and E are independent of each other.** D needs no Number and can merge first; E needs B because
its card's condition, *configured*, depends on a Command that calls having a Number.

---

## 1. The gate: does HyperOS let Darek dial from the background?

### The question, in the form that can be measured

On the owner's phone (`132bc856`, API 36, HyperOS), with the internal release that ships B, a Number
saved for *otwórz bramę*, Listening started and then the app swiped away and the screen off for at
least a minute: does *„Darek, otwórz bramę"* end in an outgoing call, read as `cancel window=DIAL` in
`DarekListen` and the call in `adb shell dumpsys telecom`? And does *„anuluj"* in the window end in
`cancel window=CANCELLED` and no call? **Each dial opens the owner's gate, so each try needs his
go-ahead in chat** (`CLAUDE.md`). The owner may instead take it himself at his gate and report what
happened; that is a reading too, with the log pulled afterwards.

### The apparatus

The release build, `adb logcat -s DarekListen DarekVoice`, `adb shell dumpsys telecom`. Nothing new.

### The verdicts, decided now rather than argued about later

1. **The call goes out, and *„anuluj"* stops it** → A closes.
2. **HyperOS blocks or delays `placeCall` from the service** (no outgoing call, or one only once the
   screen is on) → ADR-0011 is reopened with the owner before more code. The likely way through is a
   full-screen notification the user taps to dial, which changes what *with the screen off* promises
   in the listing and the policy.
3. **The call goes out but the cancel window cannot hear** (`CANNOT_HEAR` with the screen off) →
   autostart and the battery exemption are re-read with `scripts/device-gate.py`; if they are granted,
   the same as verdict 2.

### The verdict, taken *(date)*

*(Not yet taken.)*

## 2. The Number (B)

**Where it lives.** `FuchaState` gains `numbers: Map<String, String>`, a Command's ID to its Number,
stored with the rest of the state under the fuchy key. Darek's own fucha has a `FuchaState` like any
other. A missing state is created as `on = fucha.bundled` wherever it is created (`FuchyStore.edit`
today writes `on = false`), so saving the gate's Number or a Reply on a fresh install leaves Darek's
own fucha on. A fresh install starts the map empty (ADR-0015); an ordinary update keeps the Numbers
of Commands it still has and drops the rest.

**What a Number is.** What the user typed, with spaces, dashes and brackets removed: digits, and one
`+` in front. At least 3 digits, at most 15 (E.164). Nothing else is checked: whether the opener's SIM
answers is the opener's business, and a premium-rate check would need a list per country. Stored as
normalised, shown as typed.

**There is no switch per Command.** A Command that calls is enabled exactly when its fucha is on and
it has a Number; clearing the Number switches that Command off.

**When it is asked.** Switching on a fucha that holds a Command that calls, or tapping *Set the
number*, opens a sheet with a Number field per Command that calls and has none. *Save* stores them
and, if `CALL_PHONE` is not granted, asks for it there (rule 4's table already says so). Any fucha,
approved or not, switches on without a Number: its Commands that call stay out of `enabledCommands`
(as today), and *Your gigs* shows each with *„Brak numeru"* and a tap to set it, until one is typed.
A refused Number (above) shows its error under the field, as the field's error state, which TalkBack
announces: *„Type 3 to 15 digits, with + in front if you need it."* *Save* stays enabled, and
tapping it shows the error. An empty field is not refused: *Save* clears that Command's Number,
which switches it off, as clearing does from *Your gigs*. Denying `CALL_PHONE` keeps the Number: the
dial then fails as ADR-0011 says, spoken (*„Nie udało się zadzwonić"*) and shown in the notification
as well, so a refused dial is never voice-only, and Settings shows a `WarningBanner` while a Command
that calls is on and the permission is missing.

**Where it is changed.** *Your gigs* → the fucha → each Command that calls, with its Number and an
edit button.

**Each control names its Command.** Every per-Command control carries the Command in its accessible
name, as `fuchy_remove` already names its fucha (copy below). The phrase is inserted as an
`AnnotatedString` span with `SpanStyle(localeList = LocaleList("pl"))`, so TalkBack reads it in
Polish inside the English string.

**`enabledCommands`** takes the states instead of one Number: a Command that calls is enabled only
with its own Number. `Listening.dial()` takes the firing Command's Number.

**The debug Number goes.** `GateNumber` in `src/debug` and `src/release`, and the debug Settings
field, are deleted. The debug build reaches the same sheet as the release.

**The unheard Reply (ADR-0011's open case).** A Command that calls whose Reply could not be played
(the voice failed to load, synthesis or playback failed) dials only if Darek's own screen is in the
foreground when the cancel window ends. Otherwise it does not dial, and the notification says so:
*„Nie zadzwoniłem: nie mogłem powiedzieć, co robię."* A call nobody heard announced is exactly the
silent dial ADR-0011's consent line rules out. A pure function decides it (Tests).

Copy (English, translated per `translator-brief.md`):

- Sheet title: *„Phone number for {command}"*; field label *„Phone number"*, with *„Phone number for
  {command}"* as its accessible label, so the name starts with the visible label; helper *„The
  number of your gate opener's SIM. Darek calls it when you say the Command."*; error *„Type 3 to 15
  digits, with + in front if you need it."*; buttons *„Save"*, *„Not now"*.
- *Your gigs*: *„No number"*; *„Set the number"*, named *„Set the number for {command}"*.
- Banner: *„Darek can't call: allow calls for Darek."* with *„Allow"*.
- Notification on the unheard Reply: *„I didn't call: I couldn't say what I was doing."*
- Notification on a refused dial: *„I couldn't call."*

## 3. Fuchy that call (C)

- **`Action.CALL` loses `ownOnly`.** A fucha from outside may declare it, and so `Permission.CALL`.
  The grant is asked like any other at switch-on (phase F), and the Number sheet follows it.
- **The install screen** already lists *„Dzwonienie pod numer"*. It gains one line under it:
  *„Dzwoni tylko pod numer wpisany przez ciebie."* (English: *„It only calls a number you type in
  yourself."*), true by construction, since a fucha never carries a Number (ADR-0015).
- **An unapproved fucha that calls** installs behind the strong warning, as any unapproved fucha
  does, and switches on like any other (section 2). Nothing more: the Number is the consent
  (ADR-0011), and the user typed it.
- **The clash rules** need nothing new: the containment rule (*„otwórz bramę dwa"* holds *„otwórz
  bramę"*) already keeps two calling phrases from both being on.
- **The first approved fucha that calls** is written in `darek-fuchy` (outside this repo): *Bramy*,
  with *„otwórz garaż"* and *„otwórz furtkę"*, each its own Reply and Decoys, passing that repo's
  vocabulary check and signed like *Pogoda*. It is what E's card shows a stranger next to *otwórz
  bramę*.
- **The full description** gets back the sentence B left out, in both languages: *„A garage or a
  wicket is a gig from the gig page, with a number of its own."* (`store-listing.md`).

**As built.** The Polish line avoids *sam wpiszesz*, which would give the user a gender
(`translator-brief.md` 6.2). *Uprawnienia fuch* lists calling beside the internet, with its default
and its exceptions, so a grant of `call` is taken back there like any other and the grant dialog's
*„You can take this back in Settings"* holds for it; taken back, the fucha is off and keeps its
Numbers. `update_fuchy` stays Darek's own. An update that newly declares `call` waits for the user on
the page, as any update that asks for more. Grants govern the fuchy the user installs, so *Never
allow* does not stop Darek's own *otwórz bramę*: the calling section says so, and that one is
switched off by clearing its Number (section 2).

## 4. Your own Reply (D)

- **Which Commands.** Every Command whose Reply is spoken as written (`Action.speaksReply`): *powiedz
  coś*, *otwórz bramę*, any fucha's. Not the weather or *zaktualizuj fuchy*, which build what they say.
- **Where it lives.** `FuchaState` gains `replies: Map<String, String>`. Empty means the fucha's own
  Reply, in the Persona's gender as now. The user's text is one text, spoken by whichever Persona is
  chosen: the user wrote it, so its grammar is theirs.
- **The editor.** *Your gigs* → the fucha → each Command: its phrase, its Reply in a text field, a
  *Play* button that speaks it in the chosen Persona's voice, and *Restore* back to the fucha's own.
  At most 200 characters: a Reply is an acknowledgement, and the cancel window waits for it to end.
- **Speaking it.** ADR-0014's rules read any Polish text, numbers included. Characters the rules
  cannot voice are dropped, not spoken as noise. The editor shows them under the field, *„Darek will
  skip: {characters}"* (*Daria* when chosen), so they are seen as well as heard through *Play*.
- **The watchdog** already scales with the clip (`ReplyEnd`, phase 1), so a longer Reply is not cut
  off.

Copy: *„Reply"*, *„What Darek says when this Command fires"* (*Daria* when chosen), *„Play"*,
*„Restore"*, *„Up to 200 characters."*, *„Darek will skip: {characters}"*. Accessible names, each
with the phrase in Polish (section 2): *„Reply of {command}"* for the field, so the name starts with
its visible label, *„Play the Reply of {command}"*, *„Restore the Reply of {command}"*.

**As built.** The Reply is saved as it is typed, so the editor has no *Save*; a blank field, or the
fucha's own Reply typed back, is the fucha's own again. Listening reads the user's Reply when the
Command fires, so an edit needs no restart. *Play* never speaks into an open microphone: it ends a
recording that is only waiting, waits for a Command already being answered, and Listening records
again after it (`Airtime`), so a Reply that says *„Darek, otwórz bramę"* cannot fire the gate. *Will
skip* lists what the voice drops although a reader would expect it said (`%`, `@`, `é`, an emoji);
quotes, brackets, dashes and the signs read beside a number are not listed. A Reply with nothing the
voice can say plays nothing, and a Command that calls then follows the unheard-Reply rule (section
2).

## 5. The first run (E)

- **The card.** Home shows *„Co ma robić Darek?"* (*Daria* when chosen; English *„What should Darek
  do?"*) with *„Choose"*, above everything but the Listening switch, while Darek does not count as
  configured (ADR-0015, *Consequences*: an enabled Command that calls, or any enabled Command from a
  fucha the user installed). It goes the moment he does, with no dismiss button: a stranger who only
  wants *powiedz coś* still sees where the rest is.
- **It opens the Fuchy page**, which gains Darek's own fucha at the top, marked *„Wbudowana"*, with
  *otwórz bramę* and a *Set the number* button, not a switch (section 2: there is no switch per
  Command), so the gate and the fuchy from maksforge.com are one list. The button opens the Number
  sheet; once the Number is saved, *otwórz bramę* is on. The page still needs the network for
  the rest of the list; offline, Darek's own fucha shows alone with the page's usual offline line.
- ***„Stary, nie mam żadnej fuchy."*** stays as it is: it is already the answer while Darek is not
  configured, and the card is where it points.

Built as follows. The card sits directly under *Słuchaj*, above the last Reply and the warnings; the
tip's one ask keeps its place at the top. *Configured* is one function, `configured()` in
`CommandMatch.kt`, read by both the answer and the card. On the page, Darek's own fucha shows its
name, *„Wbudowana"*, its description and each Command that calls as in *Your gigs* (*No number* and
*Set the number*, or the Number and its edit button); if the user switched it off in *Your gigs*,
it gets the page's usual *Switch it on in Your gigs*, since the page has no switch.

---

## Tests

`PLAN.md` rule 3's second clause:

- **Number normalisation.** Spaces, dashes and brackets go; one leading `+` stays; fewer than 3 or
  more than 15 digits, or anything else, is refused. Fails towards dialling something the user did
  not type.
- **`enabledCommands` per Command.** A Command that calls is enabled only with its own Number;
  another Command's Number never enables it. Fails towards calling a Number meant for another gate.
- **Numbers across an update.** A fresh install clears them; an ordinary update keeps those of
  Commands it still has, by ID, and drops the rest. Fails towards a new signature inheriting the
  user's gate.
- **The unheard-Reply rule.** Reply failed and Darek's screen not in the foreground → no dial; Reply
  played → dial; Reply failed with the screen in the foreground → dial. Fails towards a silent call.
- **A missing `FuchaState` defaults to `on = fucha.bundled`.** Saving a Number or a Reply on a fresh
  install leaves Darek's own fucha on. Fails towards switching off *powiedz coś* with the gate.
- **The card's condition** is *configured* and nothing else: `powiedz coś` alone keeps it, *otwórz
  bramę* with a Number or the weather removes it. Fails towards hiding the way in from a stranger.

## Documents this phase amends

- **ADR-0011**: the unheard-Reply rule (section 2); calls come from any fucha, with a Number typed
  per Command.
- **ADR-0015**: a Command that calls gets a Number typed for it, not picked from a list; `call` is
  open to every fucha.
- **ADR-0009**: the hold's reading is dropped by the owner (2026-11-29), and Commands that call keep
  the hold.
- **ADR-0016**: its reading of Daria's name and Decoys before she is trusted to call is dropped with
  the others (the owner, 2026-11-29).
- **`CONTEXT.md`**: *Number*, *Reply* (above).
- **`PLAN.md`**: phase 3's paragraph; the website link as its own phase.
- **`DOD.md`**: the *Owed before a Command that calls can fire* list replaced by the owner's
  reason; the gate reading joins *Owed to the owner's phone*.
- **The privacy policy** and **`play-app-content.md`**: `CALL_PHONE` in the release; the Number is
  stored on the phone, included in Android's own backup like every setting (ADR-0005), and leaves it
  only as the call itself. Data safety: still no phone numbers collected, since none is sent to
  anyone but the phone network as a call the user asked for; re-read against Play's definitions in B.
- **`store-listing.md`**: the full description says how to set up the gate.
- **`scripts/aab-permissions.py`**: `CALL_PHONE` is added to `EXPECTED` in B. It was never in
  `FORBIDDEN`; leaving it out of `EXPECTED` is what keeps it out today, and B's bundle check fails
  without it.

## Known gaps, deliberately

- **No recognition reading before calling.** Dropped by the owner (above). A false match costs a
  Reply and a 2 s window, and then a call to the user's own gate.
- **A premium-rate Number is not detected.** The user typed it; the consent is theirs (ADR-0011).
- **The unheard-Reply rule reads the foreground, not the user's eyes.** A screen on in a pocket with
  Darek in front would dial. Closing it would need the proximity sensor; the case is rare.

## Readings

`PLAN.md` rule 3. The owner's phone needs autostart and the battery exemption re-read before A
(`scripts/device-gate.py`; autostart lapses on its own), and every dial needs his go-ahead.

| # | Reading | Command | Result |
| --- | --- | --- | --- |
| R1 | A: the background dial on HyperOS (section 1) | `adb logcat -s DarekListen`, `adb shell dumpsys telecom` | *(not yet taken)* |
| R2 | A stranger's path on a fresh emulator: card → Fuchy page → *Set the number* on *otwórz bramę* → Number → `CALL_PHONE` → the phrase → `cancel window=DIAL` | `emulator-test`, the phrase by `injectAudio` | *(not yet taken)* |
| R3 | A fucha that calls, from the page, on an emulator: grant, Number, its phrase dials | the same | **Pass** on `pixel-api36`: *Bramy* installed from the page under its approved badge, switched on in *Your gigs* → the `call` grant → one Number sheet for *otwórz garaż* and *otwórz furtkę* → `CALL_PHONE` allowed, and Home's card gone; *„Darek, otwórz garaż"* by voice ended in an outgoing call to the typed Number; on a second boot *„anuluj"* in the window stopped it, with no call (2026-11-29) |
| R4 | Your own Reply under both Personas, with digits in it | the same, `DarekVoice`; the speaker by gRPC `streamAudio`, read back with the host's `vosk` | **Pass** on `pixel-api36`: *„Brama otwarta o 7:30, numer 12."* on *powiedz coś*, no *will skip* line; *Play* said *„brama otwarta o siódmej trzydzieści numer dwanaście"* as Darek (f0 ≈ 110 Hz) and as Daria (≈ 218 Hz); the phrase by voice spoke it and Home showed it (2026-11-29) |
| R5 | *Play* never speaks into an open microphone: Listening on, *powiedz coś*'s Reply *„Darek, powiedz coś."*, *Play* | `dumpsys audio` (recording and playback events), `DarekListen`, the phrase by `injectAudio` after | **Pass** on `pixel-api36`: the recording stopped before *Play* spoke and started again 11 ms after it ended, nothing fired; the phrase said next fired at once (2026-11-29) |

**R3, the lines.** Numbers typed: 123456789 for *otwórz garaż*, 987654321 for *otwórz furtkę*.
First boot: `reaction=bramy/garage` 18:33:01.481, `reply … end=MARKER` 02.860, `cancel window
open startup=6ms` 02.865, `cancel window=DIAL` 04.903, `paused for a call` 05.719;
`dumpsys telecom`: `CallTC@1 (MO - outgoing)`, `CREATED (com.maksforge.darek.debug…)` 04.917,
`To address: tel:*********`; hung up, the call log read `number=123456789, type=2` and
`DarekListen` `call ended, listening again`. Second boot, whose times read earlier because the
emulator's clock restarts near 18:27 on every boot: `reaction=bramy/garage` 18:30:19.120,
`cancel window open` 20.136, *„anuluj"*, `cancel window=CANCELLED` 21.188; no `MO` entry and no
new call-log row ten seconds on. Two *anuluj* on the first boot came too late and dialled: in
its default mode the emulator queues the stream while the guest is not recording, so the lag
grew with each fire (the reaction 1.0 s, 2.3 s, then 3.8 s after the clip) until *anuluj*
landed after the window; a fresh boot starts with none. Seen on the way: the grant dialog for a
fucha with no addresses showed *„Łączy się tylko z:"* with nothing after it, fixed in 0.18.1.

**R4, the lines.** `persona=DAREK`, then *Play*: `rec stop` 19:00:29.355, `player started`
29.555, `stopped` 32.671; `vosk` free heard *gama otwartość siedem trzydzieści numer dwanaście*,
and against a grammar also holding *siedem* and *siódma* it chose *siódmej*; a second take, free,
gave *brama otwarta o siódmej trzydzieści numer dwanaście*. Then `persona=DARIA ready=785ms`,
the hint *„Co Daria mówi…"*, *Play*: `player started` 19:02:14.695, `stopped` 18.108; `vosk`
free: the same seven words, conf 1.00. Back on Darek, the phrase injected:
`reaction=SAY_SOMETHING`, `reply reaction=SAY_SOMETHING end=MARKER` after 3 s (the fucha's own
*„Co tam, mordo?"* takes 1.2 s), Home's last Reply *„Brama otwarta o 7:30, numer 12."*, and the
speaker said the same seven words. It was heard 13 s after it was sent: the emulator had queued
the stream through the *Play*s before it. The Play path writes nothing to `DarekVoice`; the
speaker and `dumpsys audio` are what read it.

**R5, the lines.** `rec stop riid:199` 19:04:49.523 → `player piid:207 … USAGE_ASSISTANT
started` 49.650 → `stopped` 51.470 → `rec update riid:215` 51.481; `DarekListen` empty; the
speaker: *darek powiedz coś*. The phrase injected at 19:05:19.712: `reaction=SAY_SOMETHING`
21.331, its Reply between `rec stop` 21.330 and `rec update` 23.138, no second reaction. Each
*Play* in R4 kept the same order. An emulator has no path from speaker to microphone, so the
reading is the microphone closed, not an echo ignored; a phrase injected during *Play* is queued
by the emulator and heard after it, so none was.
