# EasyReader – avtomatizirano funkcionalno testiranje (Android CI)

[![Android CI](https://github.com/Tonskii/AndroidPipeline/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Tonskii/AndroidPipeline/actions/workflows/android-ci.yml)

Android aplikacija **EasyReader** za evidenco črtnih kod (registracija, prijava, ročni vnos
EAN kod, zgodovina vnosov, profil) z avtomatiziranim funkcionalnim testiranjem v GitHub Actions.

## Funkcionalnosti aplikacije

| Zaslon | Kaj omogoča |
|---|---|
| Prijava / registracija | validacija vnosov, močno geslo, unikatno uporabniško ime, »Zapomni si uporabnika« |
| Glavni meni | pozdrav uporabnika, Profil, Info (verzija), Ročni vnos, Zgodovina vnosov, Odjava |
| **Ročni vnos** | vnos EAN-8 / EAN-13 kode s preverjanjem kontrolne števke, sprotni prikaz vrste kode, količina 1–99, opomba; ponovni vnos iste kode prišteje količino (največ 999 skupaj) |
| **Zgodovina vnosov** | samo vnosi prijavljenega uporabnika, najnovejši najprej, iskanje po kodi/opombi, povzetek (vnosi, kosi), brisanje s potrditvijo |
| **Profil** | urejanje imena in emaila, menjava gesla (trenutno geslo, pravila za močno geslo, ponovitev) |

## Orodja

| Namen | Orodje |
|---|---|
| Funkcionalni UI testi | **Espresso** (AndroidX Test, JUnit4) |
| Emulator v CI | [`reactivecircus/android-emulator-runner`](https://github.com/ReactiveCircus/android-emulator-runner) (KVM, x86_64, Pixel 5) |
| Pokritost infrastrukture | matrika emulatorjev **API 24 (Android 7.0), API 29 (Android 10), API 33 (Android 13)** |
| Hitri testi logike | JUnit (JVM) – `ValidationUtilsTest`, `BarcodeUtilsTest` |
| Poročila | JUnit poročilo kot GitHub Check + HTML poročila kot artefakti |

## Pipeline (`.github/workflows/android-ci.yml`)

1. **build** – validacija Gradle wrapperja, `assembleDebug`, `testDebugUnitTest`, `lintDebug`; APK in poročila se shranijo kot artefakti.
2. **ui-tests** – za vsak API nivo zažene emulator (vsakič na novo, brez posnetka) in `connectedDebugAndroidTest`. Če se emulator ob zagonu odklopi (občasno pri API 24), se korak samodejno ponovi enkrat; prava napaka v testu pade tudi v drugem poskusu.

Sproži se ob `push` / `pull_request` na `main` in ročno (*Run workflow*).

## Funkcionalni testni primeri

TC1–TC3 so v `EasyReaderFunctionalTest.java`, TC4–TC6 v `EasyReaderFeaturesTest.java`
(`app/src/androidTest/java/si/um/feri/easyreader/ui/`).

Vsak test začne s prazno Room bazo in praznimi SharedPreferences, zato so testi neodvisni.

### TC1 – Celoten uporabniški tok
Registracija → prijava → glavni meni → odjava.
- izpolni registracijo (ime s presledki, ki se morajo obrezati), preveri vrnitev na prijavo,
- preveri **zapis v bazi** (ime, email, geslo),
- prijava z vklopljenim »Zapomni si uporabnika« → glavni meni z vsemi gumbi in pozdravom »Pozdravljen, Janez Novak!«,
- preveri shranjeno uporabniško ime v nastavitvah,
- odjava → prijavni zaslon s samodejno izpolnjenim imenom in praznim geslom.

### TC2 – Validacija registracije
Zaporedno preverja vsa pravila in njihov vrstni red:
prazen obrazec → neveljaven email → uporabniško ime iz samih presledkov → šibko geslo → gesli se ne ujemata →
že zasedeno uporabniško ime (tudi s presledki okoli). Ves čas mora uporabnik ostati na
registraciji, baza pa nespremenjena (obstoječi račun ni prepisan). Popravljen obrazec nato
uspešno ustvari drugega uporabnika.

### TC3 – Napačne prijave in »Zapomni si uporabnika«
- obvezna polja (uporabniško ime, geslo),
- podatkovno voden niz 4 napačnih kombinacij (velike/male črke v geslu in imenu, neznan uporabnik, napačno geslo): vsaka mora prikazati napako, počistiti geslo, ostati na prijavi in ničesar ne shraniti,
- izklop »Zapomni si uporabnika«, prijava z obrezanim imenom (`"   marija   "`) → pozdrav »Pozdravljen, Marija Horvat!«,
- po odjavi je ime prazno in kljukica ostane izklopljena.

### TC4 – Ročni vnos črtne kode
- Info dialog prikaže verzijo aplikacije.
- podatkovno voden niz neveljavnih kod: prazna, s črko, napačna dolžina, napačna kontrolna števka – vsaka s svojim sporočilom, nič se ne shrani,
- koda z vezaji se sproti prepozna kot EAN-13; izbirnik količine (gumb − onemogočen pri 1),
- shranjevanje (preverjen zapis v bazi) in ponastavitev obrazca,
- ponovni vnos iste kode prišteje količino in ohrani opombo (ni podvojenega zapisa); EAN-8 koda,
- zavrnitev, ko bi skupna količina presegla 999.

### TC5 – Zgodovina vnosov
- uporabnik vidi samo svoje vnose (vnos drugega uporabnika ni prikazan), urejene od najnovejšega,
- povzetek »Vnosov: N · Skupaj kosov: M« se osvežuje ob iskanju,
- iskanje po opombi (neobčutljivo na velike/male črke) in po delu kode, prazno stanje »Ni zadetkov«,
- brisanje: preklic ne izbriše ničesar, potrditev izbriše iz seznama in baze; vnosi drugega uporabnika ostanejo; na koncu »Ni vnosov.«

### TC6 – Profil in menjava gesla
- prijava prek UI, profil je izpolnjen s trenutnimi podatki,
- validacija imena in emaila, shranjevanje v bazo,
- menjava gesla: napačno trenutno geslo, šibko geslo, enako kot staro, neujemanje, uspeh,
- glavni meni prikaže novo ime; po odjavi staro geslo ne deluje več, novo pa.

## Spremembe aplikacije zaradi testabilnosti in odpravljenih napak

- Registracija: dodano preverjanje veljavnosti emaila in **podvojenega uporabniškega imena** (prej se je lahko isti uporabnik registriral večkrat); ob neujemanju gesel se obdelava pravilno prekine.
- Napake se prikazujejo na `TextInputLayout` (Material), namesto plavajočih `setError` oken, ki lahko prekrijejo gumbe.
- Neuspešna prijava poleg toasta prikaže napako pod geslom in geslo počisti.
- Gumb *Nazaj* na registraciji in uspešna registracija zapreta aktivnost (prej se je na sklad dodajala nova `LoginActivity`).
- Splash screen se po preusmeritvi zapre; po prijavi se zapre `LoginActivity`.
- **Glavni meni se je ob odprtju sesul** (`InflateException`): atributi `?attr/icon_action_*` v `themes.xml` niso imeli dodeljenih ikon (in so bili deklarirani z napačnim `fromat`). Napako so odkrili UI testi TC1 in TC3; tema zdaj ikone dodeli.
- Glavni meni: dodan pozdrav uporabnika in gumb **Odjava**.
- `EasyReader` Application razred je registriran v manifestu.
- Obrazca za prijavo in registracijo sta v `ScrollView` (dostopnost na manjših zaslonih).
- Odstranjen `local.properties` z lokalno potjo do SDK in IDE datoteke (`.idea`).

## Lokalni zagon

```bash
./gradlew testDebugUnitTest            # JVM testi
./gradlew connectedDebugAndroidTest    # Espresso testi (priklopljena naprava ali emulator)
```
