# SDMW - Sport en Defensie Maken Weerbaar

<p align="center">
  ![SDMW logo](app/src/main/res/drawable/sdmw_logo.png)
</p>

SDMW is een Android-app voor jongeren, monitoren en gemeenten. De app ondersteunt accountbeheer, evenementenbeheer en inschrijvingen op events binnen het programma **Sport en Defensie Maken Weerbaar**.

## Inhoud

- [Functionaliteiten](#functionaliteiten)
- [Tech stack](#tech-stack)
- [Vereisten](#vereisten)
- [Installatie](#installatie)
- [Database opzetten](#database-opzetten)
- [Databaseverbinding configureren](#databaseverbinding-configureren)
- [App draaien](#app-draaien)
- [Uitrol naar productie](#uitrol-naar-productie)
- [Projectstructuur](#projectstructuur)
- [Roadmap](#roadmap)
- [Communicatie en evaluatie](#communicatie-en-evaluatie)
- [Bijdragen](#bijdragen)
- [Licentie](#licentie)

## Functionaliteiten

- Account aanmaken en inloggen
- Rollen in het systeem:
  - `USER` (Jongere)
  - `MONITOR` (Leidinggevende)
  - `COMMUNE` (Gemeente)
- Overzicht van evenementen met:
  - zoeken op titel/gemeente
  - filteren op type en datum
- Event detailpagina met programma-onderdelen
- Inschrijven en uitschrijven op evenementen
- Voor gemeenten:
  - evenementen aanmaken, bewerken en verwijderen
  - programma-onderdelen beheren (toevoegen/verwijderen)
- Profielpagina met badges en ingeschreven events

## Tech stack

- Kotlin
- Android (Views + Fragments)
- Gradle (Kotlin DSL)
- MySQL
- JDBC (`mysql:mysql-connector-java`)
- Coroutines
- Volley
- Gson

## Vereisten

- Android Studio (bij voorkeur recente versie met ondersteuning voor moderne Android Gradle Plugin)
- JDK 11 (volgens de huidige Gradle-configuratie)
- Android SDK (minimaal API 29)
- Toegang tot een MySQL-database

## Installatie

### 1. Repository clonen

```bash
git clone https://github.com/AdA-Informatica/sdmw-t-de-floyds.git
cd sdmw-t-de-floyds
```

### 2. Project openen

Open de map in Android Studio en laat Gradle syncen.

## Database opzetten

Gebruik het SQL-script in de root van het project:

- `database_ddl_setup_script.sql`

Dit script maakt de benodigde tabellen en foreign keys aan voor o.a. accounts, events, inschrijvingen, badges en aanwezigheid.

## Databaseverbinding configureren

De app gebruikt op dit moment een directe JDBC-connectie via:

- `app/src/main/java/com/jensboris/sdmw/service/DatabaseConnectionProvider.kt`

Pas daar de volgende velden aan naar jouw omgeving:

- `DATABASE_URL`
- `DATABASE_USER`
- `DATABASE_PASSWORD`

Voorbeeld:

```kotlin
private const val DATABASE_URL = "jdbc:mysql://localhost:3306/sdmw_de_floyds_bp3"
private const val DATABASE_USER = "root"
private const val DATABASE_PASSWORD = "jouw_wachtwoord"
```

> Let op: voor productie is het veiliger om credentials niet hardcoded in de app op te nemen.

## App draaien

### Via Android Studio (aanbevolen)

1. Start een emulator of verbind een fysiek Android-toestel.
2. Klik op **Run** in Android Studio.

### Via terminal

```bash
./gradlew :app:assembleDebug
```

Daarna kun je de debug APK vinden onder:

- `app/build/outputs/apk/debug/`

## Uitrol naar productie

De app is in de huidige vorm vooral geschikt voor een gecontroleerde test- of onderwijsomgeving. Voor een echte productie-uitrol is het verstandig om de stappen hieronder te volgen.

### 1. Voorbereiden van een release build

- Controleer of alle functionaliteit werkt op een testtoestel of emulator.
- Verhoog indien nodig `versionCode` en `versionName` in `app/build.gradle.kts`.
- Maak een getekende release-build in Android Studio of via Gradle.

### 2. Database en configuratie scheiden per omgeving

- Gebruik aparte databaseomgevingen voor development, test en productie.
- Zet databasegegevens niet hardcoded in de broncode voor productie.
- Bewaar gevoelige instellingen buiten de app, bijvoorbeeld via build-varianten, lokale configuratie of een backendlaag.

### 3. Validatie vóór livegang

- Voer een volledige regressietest uit op login, registratie, eventbeheer en inschrijvingen.
- Test op een toestel met dezelfde Android-versie of lager dan de beoogde gebruikersgroep.
- Controleer of de database-migratie en tabellen correct zijn toegepast.

### 4. Uitrol en nazorg

- Publiceer de release als APK of AAB via het gewenste distributiekanaal.
- Maak vóór de livegang een database-back-up.
- Houd crashlogs, foutmeldingen en performance in de eerste dagen actief in de gaten.
- Documenteer een rollback-stappenplan voor het geval de release problemen veroorzaakt.

## Projectstructuur

```text
app/src/main/java/com/jensboris/sdmw/
  adapter/      # UI adapters
  dao/          # Database access objects
  entity/       # Domeinmodellen en enums
  fragment/     # Home, Events, Profile
  service/      # Sessiebeheer en DB connectie
  ui/           # Activities (login, register, events, etc.)
```

Belangrijke bestanden:

- `database_ddl_setup_script.sql`
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `gradle/libs.versions.toml`

## Roadmap

- [x] Registreren en inloggen
- [x] Eventoverzicht met zoeken/filteren
- [x] Eventinschrijvingen
- [x] Eventbeheer voor gemeenten
- [x] Beheer van event-onderdelen
- [ ] Verbeterde foutafhandeling rond databaseconnectiviteit
- [ ] Unit/instrumentation tests uitbreiden
- [ ] API-laag toevoegen i.p.v. directe DB-connectie vanaf de app

### Indicatieve fasering

**Fase 1 — Basis stabilisatie en beveiliging (1 week)**
- databaseconfiguratie opschonen
- foutafhandeling verbeteren
- release-instellingen controleren

**Fase 2 — Testen en kwaliteitsborging (1 week)**
- regressietesten op login, registratie en eventflows
- testcases uitbreiden
- performance- en gebruikerstesten uitvoeren

**Fase 3 — Productievoorbereiding (1 week)**
- release build maken
- back-up/restore procedure valideren
- livegangdocument en rollbackplan afronden

**Fase 4 — Doorontwikkeling (doorlopend)**
- API-laag
- extra rapportage en dashboards
- verdere rol- en rechtenuitbreiding

## Communicatie en evaluatie

### Stakeholders

De belangrijkste stakeholders voor dit project zijn:

- **Gebruikers**: jongeren, monitoren en gemeentegebruikers die met de app werken.
- **Opdrachtgever/docent**: beoordeelt voortgang, kwaliteit en eindresultaat.
- **Ontwikkelaar(s)**: beheren implementatie, testen en onderhoud.

### Communicatie-aanpak

- Plan korte voortgangsupdates na elke afgeronde fase.
- Demonstreer nieuwe functionaliteit in een reviewmoment of tussentijdse demo.
- Verzamel feedback op gebruiksvriendelijkheid, stabiliteit en ontbrekende functies.
- Leg besluiten en openstaande punten vast zodat verwachtingen duidelijk blijven.

### Evaluatie van het project

Naast technische acceptatiecriteria wordt het project ook geëvalueerd op:

- gebruiksgemak van de schermen en navigatie
- volledigheid van de belangrijkste gebruikersflows
- begrijpelijkheid van de documentatie en installatie-instructies
- kwaliteit van stakeholderfeedback en opvolging daarvan
- mate waarin productievoorbereiding en herstelprocedures concreet zijn uitgewerkt

## Bijdragen

Bijdragen zijn welkom.

1. Fork de repository
2. Maak een feature branch

```bash
git checkout -b feature/mijn-wijziging
```

3. Commit je wijzigingen

```bash
git commit -m "Voeg <feature> toe"
```

4. Push je branch

```bash
git push origin feature/mijn-wijziging
```

5. Open een pull request

## Licentie

Dit project is ontwikkeld als onderdeel van een schoolopdracht.


