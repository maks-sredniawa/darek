# Changelog

## [0.18.1](https://github.com/maks-sredniawa/darek/compare/v0.18.0...v0.18.1) (2026-11-29)


### Bug Fixes

* hide the grant's address heading when a fucha connects nowhere ([95bbfbc](https://github.com/maks-sredniawa/darek/commit/95bbfbc0a3e0b259b06c36ab845fbcbb675473e4))

## [0.18.0](https://github.com/maks-sredniawa/darek/compare/v0.17.0...v0.18.0) (2026-11-29)


### Features

* let a fucha from outside call a Number ([141964b](https://github.com/maks-sredniawa/darek/commit/141964bdf50a7e22d1e27425710f0db2c84c683b))


### Bug Fixes

* name the built-in gate as a command on Gig permissions ([1921065](https://github.com/maks-sredniawa/darek/commit/1921065f63456b713d7a40ce02dd2c1cf3f052e1))
* say on Gig permissions that the built-in gate stops by clearing its number ([f507083](https://github.com/maks-sredniawa/darek/commit/f50708338a34717cd1391cb08cfe61a99c7007ba))

## [0.17.0](https://github.com/maks-sredniawa/darek/compare/v0.16.0...v0.17.0) (2026-11-29)


### Features

* let the user write a Command's Reply, with Play, Restore and the characters the voice will skip ([af2ca09](https://github.com/maks-sredniawa/darek/commit/af2ca096ff8dcf2d08b6002e8a9193bec404a2d7))
* show a first-run card on Home until Darek is configured, and Darek's own fucha on the gig page ([beb5724](https://github.com/maks-sredniawa/darek/commit/beb5724af8e6bcdd0f405180ed85600c43a03ae9))


### Bug Fixes

* drop a removed fucha's typed Replies ([346627e](https://github.com/maks-sredniawa/darek/commit/346627ee298fe7e0f48c56561632da69c1fc3459))
* keep focus on Restore and Play when they turn inactive ([1ab6883](https://github.com/maks-sredniawa/darek/commit/1ab688371305d85e752c837f68e48dda2dec3125))
* mark the first-run card's title as a heading for TalkBack ([60d49b6](https://github.com/maks-sredniawa/darek/commit/60d49b6d0e8694d34b212cbcf34b2e5a2eb06d1d))

## [0.16.0](https://github.com/maks-sredniawa/darek/compare/v0.15.2...v0.16.0) (2026-11-29)


### Features

* a Number per Command that calls, CALL_PHONE in the release and no dial after an unheard Reply ([aa1b8a5](https://github.com/maks-sredniawa/darek/commit/aa1b8a51ddfe6c23ed8fd91cd22ee62f6ef8124b))


### Bug Fixes

* announce a refused Number and start the field's name with its label ([5e12313](https://github.com/maks-sredniawa/darek/commit/5e123132127375188a3cee50ce465ef2c52d1b2e))
* let the store take only a normalised Number ([e170eb1](https://github.com/maks-sredniawa/darek/commit/e170eb1ea01ef18d016e91aabc2ee948e07af83b))

## [0.15.2](https://github.com/maks-sredniawa/darek/compare/v0.15.1...v0.15.2) (2026-11-29)


### Bug Fixes

* serialise the model unpack so debug callers cannot race it ([6171043](https://github.com/maks-sredniawa/darek/commit/61710436140f885618ed8a08cf973e8d1021db70))
* unpack the recogniser model again when a power cut left it half-written ([799f1df](https://github.com/maks-sredniawa/darek/commit/799f1df9aa87f6627a91d8cf3b9ada1ca547cce2))

## [0.15.1](https://github.com/maks-sredniawa/darek/compare/v0.15.0...v0.15.1) (2026-11-28)


### Bug Fixes

* keep the helpers heading in release builds, and check whole strings in aab-locale ([5c1b7ad](https://github.com/maks-sredniawa/darek/commit/5c1b7adbcb5670f2744e15e82807fd440bf06570))

## [0.15.0](https://github.com/maks-sredniawa/darek/compare/v0.14.0...v0.15.0) (2026-11-23)


### Features

* install and update fuchy from the fuchy page, with zaktualizuj fuchy and Zgłoś fuchę ([af12b5e](https://github.com/maks-sredniawa/darek/commit/af12b5e4c5f139f3501562b566168777852b9e47))


### Bug Fixes

* drop KDocs that only restate the name they sit on ([1afbb18](https://github.com/maks-sredniawa/darek/commit/1afbb18e5b1bc7d795b2e90a610891f15499f406))
* hold back an automatic update that clashes with a fucha already on ([ae371c3](https://github.com/maks-sredniawa/darek/commit/ae371c3fe58fcab5679457e084ffb1119f0759fe))
* offer switch-on from the fuchy page and announce its outcomes and report links to TalkBack ([135a7d5](https://github.com/maks-sredniawa/darek/commit/135a7d5a6bc56cdf3f9fd2c9fcc4fcd14b6967f7))
* refuse a page download that is not the fucha and version its listing names ([0dd7187](https://github.com/maks-sredniawa/darek/commit/0dd718709bbc5e7341f52119c2beacd576ec852d))

## [0.14.0](https://github.com/maks-sredniawa/darek/compare/v0.13.0...v0.14.0) (2026-11-17)


### Features

* tell the weather from the pogoda fucha, with its internet grant, its city and gig permissions ([70d471b](https://github.com/maks-sredniawa/darek/commit/70d471b0888cc4e7ef45cde8214129766968db76))


### Bug Fixes

* clash a switch-on against every fucha the user switched on, granted or not ([ea4fe20](https://github.com/maks-sredniawa/darek/commit/ea4fe201054c5da6a7f50b273b4cc357e14a73c9))
* close the keyboard on a city search and space the hand-given grants heading ([5544976](https://github.com/maks-sredniawa/darek/commit/55449764d89eaa8be0afb108c8c2bc8f46ba69a6))
* report switch-offs from the city screen and announce take-backs, search results and never-allowed fuchy ([153cdb0](https://github.com/maks-sredniawa/darek/commit/153cdb077eb29f842fcfa6694644aef4b8121eed))

## [0.13.0](https://github.com/maks-sredniawa/darek/compare/v0.12.0...v0.13.0) (2026-11-17)


### Features

* install a fucha from a file, switch fuchy on and off, and remove them ([c711de1](https://github.com/maks-sredniawa/darek/commit/c711de13184fd3c9805225c5968bf81ffe36622f))

## [0.12.0](https://github.com/maks-sredniawa/darek/compare/v0.11.0...v0.12.0) (2026-11-17)


### Features

* add the one HTTP client and its address allowlist ([e663c80](https://github.com/maks-sredniawa/darek/commit/e663c80153bd9d04fcc0de02c5d8e573df7f556a))
* declare INTERNET under ADR-0008's rules ([680b5de](https://github.com/maks-sredniawa/darek/commit/680b5de4c19b4b49558a09128cc306fb84dd6cff))


### Bug Fixes

* let cancelling a request close its connection and bound timeouts to whole milliseconds ([4de0212](https://github.com/maks-sredniawa/darek/commit/4de02123a2ecfb6820faa6fa73a005ee2c9f6deb))

## [0.11.0](https://github.com/maks-sredniawa/darek/compare/v0.10.0...v0.11.0) (2026-11-13)


### Features

* **support:** link licence terms and show licence names on Credits ([23fdaee](https://github.com/maks-sredniawa/darek/commit/23fdaee83ec459aacad1d37184cfda5cd79c5ef4))
* **support:** open Credits with the people who made the app ([28eca3c](https://github.com/maks-sredniawa/darek/commit/28eca3cff1ba6a9f8351905b9de2f39aa68a735d))


### Bug Fixes

* **support:** say when the language report finds no mail app, and keep the licence screen safe ([bf92b4a](https://github.com/maks-sredniawa/darek/commit/bf92b4a4ec0fc5e3f14fedfcca7e848d54d1b542))

## [0.10.0](https://github.com/maks-sredniawa/darek/compare/v0.9.0...v0.10.0) (2026-11-13)


### Features

* **support:** adopt the shared Help and feedback from android-starter ([c183a33](https://github.com/maks-sredniawa/darek/commit/c183a33bc6a347dc9f079eb7a688822066b24396))
* **support:** resync with android-starter for the address row, clearer report hint and neutral tip log tag ([edea3d0](https://github.com/maks-sredniawa/darek/commit/edea3d0421ef4fc2741f5469f4f3dab5dd84f124))


### Bug Fixes

* build Listening's notification in the app's language after a reboot on Android 13+ ([65e19c9](https://github.com/maks-sredniawa/darek/commit/65e19c9c5b4e64ce5891c9e66507fed252fbce21))
* refresh Listening's notification when the app language changes while it runs ([8b8a780](https://github.com/maks-sredniawa/darek/commit/8b8a7808cea80bf6f918b4bf066143781a975ed4))

## [0.9.0](https://github.com/maks-sredniawa/darek/compare/v0.8.0...v0.9.0) (2026-11-13)


### Features

* answer the name only when hailed with hej ([3fd08c1](https://github.com/maks-sredniawa/darek/commit/3fd08c13dc037819f903574298c16833d2156b46))
* listen through a microphone foreground service ([acc67c2](https://github.com/maks-sredniawa/darek/commit/acc67c2e350fafc0f4a1c9016b807235e8a354df))
* pause Listening during a call and listen again when it ends ([3c6a1ba](https://github.com/maks-sredniawa/darek/commit/3c6a1ba0999e577b4a161dd3da9d7aa912bea0e0))
* start Listening from the Quick Settings tile and after a reboot, and refuse to listen without notifications ([8b0c262](https://github.com/maks-sredniawa/darek/commit/8b0c2622cba3f474b1c6d6ffa8ddf3c7727c609c))


### Bug Fixes

* answer the name only once the hail holds still for 400 ms ([74d2a40](https://github.com/maks-sredniawa/darek/commit/74d2a40850a531b89276d217c952d19722d46263))
* give each name Decoy a whole phrase in front of every Command ([15771e8](https://github.com/maks-sredniawa/darek/commit/15771e8679e3f2ef9185c8b9dfd302cfd2116497))
* let the manifest test expect RECEIVE_BOOT_COMPLETED, which the reboot notification needs ([6a765c7](https://github.com/maks-sredniawa/darek/commit/6a765c781b7b124ea9cd30fc8093070a2209d876))
* point the persona hint and Hej comments at the Hej rule, and give ADR-0010 its consequence ([8493681](https://github.com/maks-sredniawa/darek/commit/84936812236fc5f9d4ef62ad4c0290caf1710702))
* show cannot hear and try again when the microphone cannot record, and give ADR-0010 and ADR-0011 the call pause as built ([3a824fa](https://github.com/maks-sredniawa/darek/commit/3a824fa86d725dbd075ed6142a73adb3a5aab999))
* start Listening only with the microphone granted, in the app's language ([30212fa](https://github.com/maks-sredniawa/darek/commit/30212fa655898b749cbef6be11143fde8084f9aa))

## [0.8.0](https://github.com/maksforge/darek/compare/v0.7.0...v0.8.0) (2026-11-02)


### Features

* answer the name with „No?" in place of the sound ([7486cb6](https://github.com/maksforge/darek/commit/7486cb63f2811526c3672b518ec92d299b8347d7))

## [0.7.0](https://github.com/maksforge/darek/compare/v0.6.0...v0.7.0) (2026-11-02)


### Features

* answer the name with a short sound, and let a user pause after it ([84b236c](https://github.com/maksforge/darek/commit/84b236c5abbfdd743cd357577dbca1769576b793))

## [0.6.0](https://github.com/maksforge/darek/compare/v0.5.0...v0.6.0) (2026-11-02)


### Features

* say "nie mam żadnej fuchy" when no Command is set up ([de1fdde](https://github.com/maksforge/darek/commit/de1fdde9b765d24c23aa8a69538735e2405bb8d7))

## [0.5.0](https://github.com/maksforge/darek/compare/v0.4.0...v0.5.0) (2026-11-01)


### Features

* give Daria's voice the noise settings that keep her from lisping ([5ecec1c](https://github.com/maksforge/darek/commit/5ecec1ca07cd65b23614921c4df20ab9ec3f6446))
* let the last of start, Persona switch and stop decide what Listening runs ([79c2771](https://github.com/maksforge/darek/commit/79c277123187b794424c76b3322cd005325610b6))
* let the user switch to Daria, with her own name, voice and feminine lines ([8ad3f76](https://github.com/maksforge/darek/commit/8ad3f763d5bd455e58632f31276a1df345f66f44))
* name the chosen Persona when the microphone is denied, and say Restore brings back Darek ([5c4a97a](https://github.com/maksforge/darek/commit/5c4a97aa77e3c4ee4b01b442caeaecfc96e935de))

## [0.4.0](https://github.com/maksforge/darek/compare/v0.3.0...v0.4.0) (2026-11-01)


### Features

* speak with the full-quality voice instead of its int8 quantisation ([532b6a1](https://github.com/maksforge/darek/commit/532b6a13985c8164595eb9decd260ee0ad669908))


### Bug Fixes

* put a clock hour in the case its preposition takes, o siódmej, na siódmą ([73f438e](https://github.com/maksforge/darek/commit/73f438e49f3d00435ef9062744e5f02d4a40ded2))
* read the hour after a form of godzina and in the second half of a range, and treat a no-break space as a space ([7301660](https://github.com/maksforge/darek/commit/7301660e55f1e38d15c3ca61ea7254f9aec88b89))

## [0.3.0](https://github.com/maksforge/darek/compare/v0.2.1...v0.3.0) (2026-11-01)


### Features

* ask to be set up first when Darek hears his name and nothing is configured ([460985a](https://github.com/maksforge/darek/commit/460985aa8661ee16d36ffdb01b1a459db649e79e))
* let Darek listen on Home and answer „Hej Darek, powiedz coś" out loud ([469d012](https://github.com/maksforge/darek/commit/469d0123e765253c2317b05747f42ad6e7802eb6))
* show when Darek hears his name, and say „Stary, nie rozumiem cię" when no Command follows ([71406b9](https://github.com/maksforge/darek/commit/71406b9a3d5ddbb9c3189143020e443a66674491))
* vary Darek's „nie rozumiem" answers, and bring the debug roast to Home ([e564ed9](https://github.com/maksforge/darek/commit/e564ed94e97b57a348dd6478c479dc8d46d97e84))


### Bug Fixes

* stop Listening when Home leaves, keep it through a rotation, and say when a start fails ([1794017](https://github.com/maksforge/darek/commit/1794017f9cfa11826ff6d2b3bc88c2aac22f9958))

## [0.2.1](https://github.com/maksforge/darek/compare/v0.2.0...v0.2.1) (2026-10-31)


### Bug Fixes

* switch to Polish from the first screen on Android 13 and later ([9e2e934](https://github.com/maksforge/darek/commit/9e2e934874d3cd95b996f7438196269b3de7a883))

## [0.2.0](https://github.com/maksforge/darek/compare/v0.1.0...v0.2.0) (2026-10-31)


### Features

* give Darek a cobalt and amber palette ([f224373](https://github.com/maksforge/darek/commit/f224373975ae465775627e8558fc9221c17cc835))
* open in Polish on first launch ([e31e0e6](https://github.com/maksforge/darek/commit/e31e0e6bf2df80d4e0e947f6f42516e8832f167d))
* restore default settings to Polish ([7862b6c](https://github.com/maksforge/darek/commit/7862b6c7257b999cf91edd115b6c77d5d186d3e5))


### Bug Fixes

* make Polish the listing's default language in the Play tooling ([7057f2d](https://github.com/maksforge/darek/commit/7057f2db915252f8da6074de3d143c5ae9f99056))

## Changelog

Nothing released yet.
