# Blogovacia platforma

Webová aplikácia pre blogovanie zameraná na technologické články. Platforma umožňuje používateľom čítať, vytvárať a hodnotiť články, sledovať obľúbených autorov a spravovať obsah prostredníctvom troch rôznych rolí.

---

## Použité technológie

| Kategória | Technológia 
|---|---
| **Jazyk** | Java 
| **Framework** | Spring Boot 
| **Bezpečnosť** | Spring Security 
| **Prístup k dátam** | Spring Data JPA 
| **Validácia** | Spring Boot Starter Validation 
| **Databáza** | MySQL
| **Build nástroj** | Apache Maven 
---


## Schéma databázy

![DB schéma](DB_schema.png)

### Prehľad tabuliek

| Tabuľka | Popis |
|---|---|
| `users` | Používatelia systému (meno, priezvisko, email, heslo, rola, profilový obrázok, bio, sociálny odkaz, GitHub profil, stav banu) |
| `posts` | Články (názov, obsah, krátky popis, náhľadový obrázok, počet zobrazení, dátum vytvorenia, čas čítania, stav publikácie, technická úroveň, GitHub repozitár) |
| `categories` | Kategórie článkov (názov, popis) |
| `tags` | Tagy / značky článkov (názov) |
| `posts_has_tags` | Prepojovacia tabuľka medzi článkami a tagmi (M:N vzťah) |
| `comments` | Komentáre k článkom (text, dátum, stav banu, väzba na používateľa a článok) |
| `likes` | Hodnotenia článkov – like/dislike (typ hodnotenia, dátum, väzba na používateľa a článok) |
| `followers` | Sledovanie autorov (kto sleduje koho, dátum začiatku sledovania) |

---

## Roly v systéme

Aplikácia rozlišuje tri používateľské roly: **Reader**, **Author** a **Admin**.

### Reader (Čitateľ)

| Funkcia | Popis |
|---|---|
| Čítanie článkov | Prezeranie publikovaných článkov s možnosťou filtrovania podľa kategórie a vyhľadávania cez searchbar (so stránkovaním) |
| Hodnotenie | Like / dislike článkov s možnosťou zmeny hodnotenia |
| Komentovanie | Pridávanie komentárov k článkom |
| Sledovanie autorov | Kliknutím na meno autora v článku → prechod na profil autora → možnosť sledovania |
| Profil | Prehľad sledovaných autorov a vlastnej aktivity (komentáre) v sekcii „Môj profil" |

### Author (Autor)

| Funkcia | Popis |
|---|---|
| Tvorba článkov | Vytváranie a editácia článkov pomocou rich text editora (s výberom kategórie, tagov, náhľadového obrázku, technickej úrovne a GitHub odkazu) |
| Správa článkov | Ukladanie konceptov (neaktívne články) a ich neskoršia publikácia |
| Štatistiky | Sledovanie úspešnosti článkov – počet zobrazení, likeov, hodnotení a sledovateľov |
| Moderovanie | Blokovanie nevhodných komentárov pod článkami |
| Obmedzenia | Autor nemôže hodnotiť (like/dislike) články, aby sa predišlo konfliktu záujmov |

> Autorom sa používateľ stáva po schválení administrátorom (žiadosť prebieha mimo systém, napr. e-mailom).

### Admin (Administrátor)

| Funkcia | Popis |
|---|---|
| Správa kategórií | Vytváranie a správa kategórií článkov |
| Správa tagov | Vytváranie a správa tagov |
| Správa rolí | Zmena rolí používateľov (napr. reader → author) |
| Moderovanie | Blokovanie nevhodných komentárov |
| Obmedzenia | Admin nemôže hodnotiť články (rovnako ako autor) |

### Spoločné funkcie (všetky roly)

| Funkcia | Popis |
|---|---|
| Nastavenie profilu | Úprava osobných údajov (meno, priezvisko, bio, sociálny odkaz, GitHub profil) |
| Profilová fotografia | Nahratie a zmena profilového obrázku (max. 3 MB) |
| Zmena hesla | Zmena prístupového hesla |

---

## Predpoklady

- **Java 23** (alebo novšia)
- **MySQL 8.x** (bežiaci na `localhost:3306`)
- **Maven** (alebo použite priložený Maven Wrapper)

---