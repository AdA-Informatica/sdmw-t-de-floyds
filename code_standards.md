# De Floyds - Code Standards

Het doel van dit document is het vaststellen algemene regels tijdens het schrijven van code.

## Inhoudsopgave

1. [Taal](#1-taal)
2. [Naamgeving](#2-naamgeving)
   1. [Klassen en interfaces](#21-klassen-en-interfaces-pascalcase)
   2. [Functies en variabelen](#22-functies-en-variabelen-camelcase)
   3. [Constanten](#23-constanten-screaming_snake_case)
   4. [Packages](#24-packages-lowercase)
3. [Afkortingen](#3-afkortingen)
4. [Single Responsibility](#4-single-responsibility)
5. [Tabs en Indents](#5-tabs-indents-en-witregels)
6. [Maximale regellengte](#6-maximale-regellengte)
7. [Lazy & Static gebruik](#7-lazy--static-gebruik)
8. [Git-richtlijnen](#8-git-richtlijnen)
   1. [Branches](#81-branches)
   2. [Commit-messages](#82-commit-messages--pull-requests)
9. [Kotlin package structuur](#9-kotlin-package-structuur)

## 1. Taal

Alle code, commentaar, commit-berichten, documentatie en variabelnamen worden geschreven in het Engels.

```kotlin
// Correct:
val userAccounts = listOf<Account>()

// Incorrect:
val gebruikerAccountLijst = listOf<Account>()
```

Engels is de standaardtaal in softwareontwikkeling. Verder sluiten Engelstalige namen goed aan bij de Kotlin en Android conventies.

## 2. Naamgeving

### 2.1 Klassen en interfaces (PascalCase)

Klasse, interface en enum namen beginnen met een hoofdletter en elk volgend woord ook.

```kotlin
class AccountManager
interface AccountDaoInterface
enum class AccountRole
```

### 2.2 Functies en variabelen (camelCase)

Functie en variabelennamen beginnen met een kleine letter en dan elk volgend woord begint met een hoofdletter.

```kotlin
fun createAccount(): Account { }
val currentUsername: String = "john.doe"
var isLoggedIn: Boolean = false 
```

### 2.3 Constanten (SCREAMING_SNAKE_CASE)

Constanten worden volledig in hoofdletters geschreven, met underscores tussen elk woord.

```kotlin
class Example {
    const val API_URL = "https://api.example.com"
    const val MAX_RETRY_COUNT = 3
}
```

### 2.4 Packages (lowercase)

Package-namen worden volledig in kleine letters geschreven, zonder underscores.

```kotlin
package com.jensboris.sdmw.userprofile
package com.jensboris.sdmw.api
```

## 3. Afkortingen

Afkortingen moeten **zo veel mogelijk** worden vermeden. Een naam moet de betekenis volledig uitdrukken, zonder dat de lezer hoeft te raden wat een afkorting betekent.

```kotlin
// Correct:
val accountManager: AccountManager = AccountManager()
fun sendNotificationToUser(userId: Int) { }
val httpRequestBuilder = HttpRequestBuilder()

// Fout:
val am: AccountManager = AccountManager()
fun sendNotif(uId: Int) { }
val reqBuilder = HttpRequestBuilder()
```

Kleine technische afkortingen, zoals `Uri`, `Url`, `Http` of `Id` mogen wel worden gebruikt.

Verder is er ook een uitzondering voor id's voor TextView's, ImageView's etc. (`tv_heading`, `iv_main_logo`)

## 4. Single Responsibility

Elke klasse, functie en module heeft **1** duidelijke verantwoordelijkheid. Zodra een klasse of functie meerdere taken uitvoert, wordt deze opgesplitst.

Een functie doet **1** ding. Niet meerdere taken combineren in een functie.

```kotlin
// Correct:
fun validateEmailAdress(email: String): Boolean { }
fun saveAccountToDatabase(account: Account) { }

// Incorrect:
fun validateAndSaveAccount(account: Account) { }
```

In dit voorbeeld zie je ook het woord `And` in de functienaam staan. Dit is een signaal om je functie op te splitsen.

Probeer dus altijd single responsibility te gebruiken.

## 5. Tabs, indents en witregels

Gebruik altijd 4 spaties. Geen tabs.

Dit kan je instellen in de instellingen van Android Studio via **Settings > Editor > Code Style > Kotlin > Tabs en Indents**

-- --

Witregels verbeteren de leesbaarheid door logische blokken te scheiden.

**Regels**
- Één witregel tussen functies binnen een klasse.
- Één witregel tussen logisch afzonderlijke blokken binnen een functie.
- Twee witregels tussen top-level declaraties (klassen, objecten, extensiefuncties).
- Geen witregel direct na een openingsaccolade { of direct voor een sluitaccolade }.
- Geen opeenvolgende witregels (nooit twee of meer lege regels na elkaar).

## 6. Maximale regellengte
De maximale regellengte is 100 tekens, net zoals PEP 8 (Python)

Regels die deze grens overschrijden, moeten worden afgebroken na een logisch breekpunt (komma, operator of een parameter).

```kotlin
// Correct: (Afgebroken bij de parameters)
fun createAccount(
    firstName,
    insertion,
    lastName,
    dateOfBirth,
    email,
    password
) { }

// Incorrect: (Te lange regel)
fun createAccount(firstName, insertion, lastName, dateOfBirth, email, password) { }
```

## 7. Lazy & Static gebruik

Gebruik `by lazy` voor objecten die zwaar zijn om te initialiseren en die mogelijk niet altijd nodig zijn. Dit verschuift de initialisatie naar het moment van eerste gebruik.

Dit is vooral handig voor database operaties/instanties.
```kotlin
val databaseInstance: AppDatabase by lazy {
    Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "app_database"
    ).build()
}
```

## 8. GIT-richtlijnen

### 8.1 Branches

| **Branch**                    | **Info**                                                                                                                                            |
|-------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| `main`                        | De plek waar alle stabiele productie-klare code op staat. Wordt eens in de zo veel tijd bijgewerkt, wanneer er een grote nieuwe versie klaar staat. |
| `develop`                     | Alle feature-branches worden hier in samengevoegd. De meest recente versie van het project staat hier. Onstabiel en dus niet productieklaar.        |
| `feature/<korte-beschrijving>` | Nieuwe fuctionaliteit. Wordt aangemaakt vanuit `/develop` en moet ook weer samengevoegd worden met `/develop` zodra de developer klaar is.          |
| `bugfix/<korte-beschrijving>` | Foutoplossingen. Wordt aangemaakt vanuit `/develop`.                                                                                                |

**Voorbeelden van branchnamen**
```
feature/user-login-screen
feature/user-complete-event-screen
bugfix/typo-profile-screen
```

### 8.2 Commit-messages & Pull requests

De AI gebruiken van GitHub.

## 9. Kotlin package structuur

Packages worden georganiseerd op type, zodat alle klassen die bijvoorbeeld bij UI horen bij elkaar blijven. Zo blijven we georganiseert. 
