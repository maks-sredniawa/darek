---
layout: default
title: Privacy Policy
---

# Privacy Policy

_Effective date: 29 November 2026_

Darek is a Polish voice assistant for Android. While you have him listening, he waits for one of a
few fixed spoken Commands, such as *"Darek, otwórz bramę"*, answers out loud, and then calls the
phone number you gave that Command, which is how a GSM gate opener is driven. More Commands come as
*fuchy* (gigs) you install, such as the weather. This policy describes
what the app does with information about you. It is short because the app does very little.

## What leaves your phone

Darek has no account, no sign-in and no server of his own, and **nothing he hears ever leaves your
phone**: no audio, and no text of what you said. He connects to the internet only in the two ways
below, and only over HTTPS:

- **The fuchy page.** When you open *Strona z fuchami* (the gig page) or say *„Darek, zaktualizuj
  fuchy"*, and at most once a day when a fucha from the page is installed and automatic updates are
  on, Darek downloads the list of fuchy MaksForge approved, and the fuchy themselves, from
  maksforge.com. The request carries nothing about you. Like any request on the internet it reaches
  the site with your IP address, which the site's host, Cloudflare, may keep in its logs. A fresh
  install connects nowhere until you open the page.
- **A fucha's own addresses, only after you allow it.** A fucha may use the internet only once you
  have allowed it, only to the addresses its install screen showed you, and it may send only the
  values that screen named. The weather fucha (*Pogoda*) sends the city name you type, when you
  choose your city, to Open-Meteo's place search, and then the coordinates of the city you picked to
  Open-Meteo's forecast each time you ask *„Darek, jaka pogoda?"*. [Open-Meteo](https://open-meteo.com)
  receives those requests with your IP address, under its own terms, and says it deletes its server
  logs, which may hold the coordinates, after 90 days. You can take the permission back in the app at
  any time, which switches the fucha off.

The one other thing that leaves your phone, at the app's request, is the call a Command places: to
the number you typed for it, through your own mobile operator, from your own number, as described
below.

There is no advertising, no analytics, no crash reporting of its own, and no third-party SDK that
phones home. The Google Play Billing library, which handles the optional tip, carries usage logging
of its own; the part that would upload it is left out of the app, so it sends nothing, and Android's
backup leaves it out.

## What the app can access, and why

- **The microphone, only while you have Listening on.** You start Listening yourself, in the app, from
  its notification or from its Quick Settings tile, and you stop it the same way; it never starts by
  itself, not even after the phone restarts. While it is on, a notification says that Darek
  is listening, and the app does not listen while its notifications are off. The sound is processed **on your phone, frame by frame**, by an offline speech
  recogniser that comes inside the app, and the only thing kept is the text of a Command it
  recognised, in memory, long enough to act on it. **Audio is never recorded, never stored and never
  sent anywhere.** Listening pauses while Darek speaks a reply and while his call is in progress. The
  one line he says with the microphone open is *„No?"* (Polish for "yes?"), his answer to hearing his
  name while you may still be saying a Command. It is processed like any other sound and, like it,
  never leaves your phone.
- **Phone calls, only to the numbers you enter.** Darek comes with no phone numbers and never reads
  your contacts or your call log. You type a number for each Command that calls, and the app asks
  Android's permission to make phone calls when you save the first one. The number is kept on your
  phone and used for one thing: placing the call that Command asks for, after Darek has said his
  reply and given you a moment to cancel. If he could not say the reply out loud and his screen is
  not in front of you, he does not call, and his notification says so. The call goes through your
  phone's own calling service on your own SIM, like a call you dial yourself: it appears in your
  phone's call log, and your mobile operator carries it. The number leaves your phone only as that
  call, and in Android's own backup like every setting (below).
- **The internet**, for the fuchy page and for a fucha you allowed it to, as described above.
- **Notifications**, for the Listening notification, and after a restart for the one that offers to
  start Listening again.
- **Google Play billing**, which lets the app ask the Google Play app for the price of a tip and open
  its payment sheet. It gives the app nothing about you.

**Darek's voice.** Darek speaks his replies in his own voice, made by a speech synthesiser that
comes inside the app and runs on your phone. No other app is given the reply, and what he says is
never recorded or sent.

On some phones, Xiaomi's among them, the app may also send you to two of your phone's own Settings
screens, so that the phone does not stop Listening in the background: **battery use** and
**autostart**. It asks for neither as a permission and keeps nothing from either.

The app stores its settings on your phone: the numbers you entered, the fuchy you installed and which
are on, what you allowed each of them, the city you chose for the weather, and your theme and
language choices.

## When you write to the developer

**Help and feedback** in the app has a row to report a problem and one to suggest a feature, and the
language settings have **Something read wrong?**, and every installed fucha has **Zgłoś fuchę**
(report the gig), whose draft also names that fucha and its version. Each opens **your own email app** with a draft
addressed to **darek.support@maksforge.com**. The draft carries the app's version, your Android
version, your phone's make and model, and the language you are reading the app in, so a report can be
acted on. You see every line before sending, can change or delete any of it, and nothing is sent
unless you send it yourself. A sent email reaches the support mailbox and is used only to answer you.
The row for rating the app opens Google Play and sends no mail.

## The things that happen outside the app

These are done by the operating system or by Google, not by Darek, but they are the honest answer to
"where could my data be":

1. **Android's automatic backup.** If it is enabled on your phone, Android backs up the app's
   settings, including the numbers you entered and the city you chose, to your own Google account, in a space that does not
   count against your storage quota and that Google states apps cannot read; Android's own
   phone-to-phone transfer carries them to a new phone the same way. Databases are excluded from
   both. You can turn backup off in your phone's settings.
2. **Google Play.** Installing and updating an app is a transaction between your phone and Google,
   with its own privacy policy. The developer of this app receives aggregate, anonymous statistics —
   install counts, crash rates, country-level breakdowns — and no information about individuals.

   **A tip, if you leave one, is paid to Google Play under Google's terms.** It is optional and
   unlocks nothing. The app asks the Play app on your phone for the prices and opens Play's own
   payment sheet; your payment details go to Google and never to the app, and the app keeps no record
   of a tip. The developer receives the payment and Google's order reports, which show for each tip
   the product, the price, your country, state and postcode, and the model of your phone — and your
   city, in the few countries where the developer rather than Google is the seller — but not your name
   or payment details. The developer uses them only for accounting.

## Children

Darek is meant for adults. It is not directed at children.

## Deleting your data

Uninstalling the app removes everything it stored on the phone, including the numbers you entered
and the city you chose. A copy can be in three other places:

- **Android's backup in your Google account**, if backup is on. It outlives an uninstall, which is how
  a reinstall gets your settings back. To remove it at once, turn backup off in your phone's
  settings, or delete it under Backups in Google Drive, which deletes your phone's whole backup, not
  only Darek's settings. If Darek is still installed, clearing its data in your phone's settings
  also works: Android's next backup, at most a day later, replaces the copy with the cleared
  settings.
- **An email you sent the developer.** It is kept in the support mailbox, with your email address and
  what the draft carried, until you ask for it to be deleted. Write to the address below and it will
  be.
- **Open-Meteo's server logs**, if you used the weather fucha. They may hold the coordinates of your
  city, and Open-Meteo says it deletes them after 90 days. The developer never receives the city or
  its coordinates, so cannot delete them for you; to ask Open-Meteo sooner, write to
  info@open-meteo.com, the address its terms give.

## Changes

If this policy changes, the date at the top changes with it, and the history of this file is public
in the repository.

## Contact

**darek.support@maksforge.com**
