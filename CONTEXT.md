# Vocabulary

**The rule this file exists to enforce: one concept, one word, everywhere.** The entity, the DAO, the
route key, the string resource and the sentence in the UI all use it. When the domain word and the
user-facing word genuinely differ, both are written here with the difference stated.

## The domain

| Term | Means | Not |
| --- | --- | --- |
| **Darek** | the assistant: the name users speak and the voice that answers, and the default Persona. Also the app's name, whichever Persona is chosen | the bot, the AI, JARVIS |
| **Persona** | who answers: Darek or Daria, chosen in Settings. It sets the name every Command starts with, the voice and the grammatical gender of every line it speaks and of the UI that names it (ADR-0016). Built into the app, never a fucha. In Polish UI: *kto odpowiada* | character, profile, assistant, voice pack |
| **Command** | one fixed Polish phrase Darek acts on, with its **Reply** — *"Darek, otwórz bramę"*. A Command either **calls** its Gate's **Number** or **only replies** — *"Darek, powiedz coś"* (ADR-0013). Commands come in fuchy (ADR-0015): Darek's own (*powiedz coś*, *otwórz bramę*), each with Decoys tuned for it, and the ones the user installs. The user gives each one that calls its own Number, which is what switches it on, but never types a phrase into Darek (ADR-0009). Spoken, never translated (ADR-0012). In Polish UI: *komenda* | wake word, hotword, skill, intent, trigger |
| **Gate** | what a Command opens by being called: a GSM gate opener's SIM. A Command for a garage or a wicket is still a Gate in code; the UI uses the Command's own word for it. In Polish UI: *brama* | device, relay, contact |
| **Number** | the phone number a Command that calls dials, typed in by the user for that Command alone, when its fucha is switched on or from *Set the number* in *Your gigs* or on the fuchy page, and kept in that fucha's state. Stored without spaces, dashes or brackets: 3 to 15 digits, with at most a leading `+`. A Command that calls is on only while its fucha is on and it has one. In Polish UI: *numer* | contact, recipient |
| **Reply** | what the chosen Persona says aloud in the Persona's own voice (ADR-0014, ADR-0016) and shows when a Command fires, before the dial if it calls; only shown if the voice fails (ADR-0011) — *"Otwieram bramę"*, *„Co tam, mordo?"*. Either the fucha's own, in the Persona's gender, or the user's own text, written in *Your gigs* for any Command whose Reply is spoken as written (not the weather's or *zaktualizuj fuchy*'s), up to 200 characters, spoken as written by whichever Persona is chosen and kept in that fucha's state. Characters the voice cannot say are left out. In Polish UI: *odpowiedź* | response, answer, confirmation |
| **Listening** | the state in which the microphone is open and Commands can fire. Started and stopped only by the user: on Home, from the Quick Settings tile, or from the notification after a reboot. In phase 1 it lasted while Home was on screen; from phase 2 it is the microphone service and outlives the screen (ADR-0010). It needs the app's notifications: with them off, Darek does not listen. In Polish UI: *Darek słucha*, or *Daria słucha* with Daria chosen | always-on, hotword detection, recording |
| **Hej** | the word said directly before the Persona's name that every answer other than a Command needs: *„Hej Darek"* gets *„No?"*, *„Darek"* alone, from a TV or a friend, gets nothing (ADR-0009). A Command needs no *Hej* | wake word, hotword |
| **Decoy** | a word in the recogniser's grammar that exists only so a near-miss (*Marek*, *Jarek*) has somewhere to land instead of matching a Command (ADR-0009). Never shown in the UI | filler, garbage word |
| **Fucha** | plural *fuchy*: a file of Commands, with their Replies, that the user installs into Darek from his fuchy page or from a file. Darek ships one fucha of his own, holding *powiedz coś* and *otwórz bramę*, which can be switched off but not removed. A fucha is data, never code: it can only use what Darek already does, and it declares every permission, address and value it sends, which the user sees before installing. It never carries a Number; the user types one for each Command in it that calls. The word in docs, code and Polish UI (*fucha*, *fuchy*, the *Fuchy* page); English UI alone says *Gig*, *Gigs* | pack, plugin, mod, extension, skill |
| **Approved** | said of a fucha MaksForge reviewed and signed, which is every fucha on Darek's fuchy page, and of Darek's own, approved by being inside the APK rather than signed. It carries the MaksForge badge; a fucha without it came from somewhere else and is installed only after a strong warning. In Polish UI: *zatwierdzona* | official, verified, trusted |
| **Configured** | said of the Persona while an enabled Command calls or any enabled Command comes from a fucha the user installed; Darek's own Commands that only reply never count (ADR-0015, *Consequences*). Until then *„Hej Darek"* gets *„Stary, nie mam żadnej fuchy."* and Home shows *„Co ma robić Darek?"*, which opens the fuchy page | set up, onboarded, activated |
| **Tip** | a one-off payment to the developer through Google Play that **unlocks nothing** (ADR-0007). The home screen mentions it once per install; Help and feedback offers it for good | donation, support the project, premium, supporter |

## Words we deliberately avoid

- **"Recording"** — Darek never records. Audio is consumed frame by frame and never stored
  (ADR-0008); the UI and the listing say *listening*, never *recording*.
- **"Wake word"** — there is none. The whole Command is matched, not "Darek" followed by anything; a
  person saying "Darek" to a friend named Darek does nothing.
- **"Open the gate"** as a promise — Darek *calls* the Gate. Whether the opener accepts the caller is
  the opener's configuration; copy says *dzwonię do bramy* where the difference matters.

## Naming conventions in code

Some names in this codebase are deliberately generic — `AppDatabase`, `AppTheme`, `AppPreferences`,
`AppContainer`, `MainApplication`, `MainActivity`. They stay correct whatever the app is called, so
renaming the app is a package move rather than a repo-wide find-and-replace. Don't rename them to
match the product; name the *domain* types after the domain instead.
