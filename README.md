# EasyReader – avtomatizirano funkcionalno testiranje (Android CI)

[![Android CI](https://github.com/Tonskii/AndroidPipeline/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Tonskii/AndroidPipeline/actions/workflows/android-ci.yml)

Android aplikacija **EasyReader** (registracija, prijava, glavni meni) z avtomatiziranim
funkcionalnim testiranjem v GitHub Actions.

## Orodja

| Namen | Orodje |
|---|---|
| Funkcionalni UI testi | **Espresso** (AndroidX Test, JUnit4) |
| Emulator v CI | [`reactivecircus/android-emulator-runner`](https://github.com/ReactiveCircus/android-emulator-runner) (KVM, x86_64, Pixel 5) |
| Pokritost infrastrukture | matrika emulatorjev **API 24 (Android 7.0), API 29 (Android 10), API 33 (Android 13)** |
| Hitri testi logike | JUnit (JVM) – `ValidationUtilsTest` |
| Poročila | JUnit poročilo kot GitHub Check + HTML poročila kot artefakti |

## Pipeline (`.github/workflows/android-ci.yml`)

1. **build** – validacija Gradle wrapperja, `assembleDebug`, `testDebugUnitTest`, `lintDebug`; APK in poročila se shranijo kot artefakti.
2. **ui-tests** – za vsak API nivo zažene emulator (z AVD cache) in `connectedDebugAndroidTest`.

Sproži se ob `push` / `pull_request` na `main` in ročno (*Run workflow*).

## Funkcionalni testni primeri (`app/src/androidTest/.../ui/EasyReaderFunctionalTest.java`)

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
prazen obrazec → neveljaven email → uporabniško ime iz samih presledkov → gesli se ne ujemata →
že zasedeno uporabniško ime (tudi s presledki okoli). Ves čas mora uporabnik ostati na
registraciji, baza pa nespremenjena (obstoječi račun ni prepisan). Popravljen obrazec nato
uspešno ustvari drugega uporabnika.

### TC3 – Napačne prijave in »Zapomni si uporabnika«
- obvezna polja (uporabniško ime, geslo),
- podatkovno voden niz 4 napačnih kombinacij (velike/male črke v geslu in imenu, neznan uporabnik, napačno geslo): vsaka mora prikazati napako, počistiti geslo, ostati na prijavi in ničesar ne shraniti,
- izklop »Zapomni si uporabnika«, prijava z obrezanim imenom (`"   marija   "`) → pozdrav »Pozdravljen, Marija Horvat!«,
- po odjavi je ime prazno in kljukica ostane izklopljena.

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
