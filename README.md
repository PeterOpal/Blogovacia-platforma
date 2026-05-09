# Blogovacia platforma

Webová aplikácia pre blogovanie zameraná na technologické články. Platforma umožňuje používateľom čítať, vytvárať a hodnotiť články, sledovať obľúbených autorov a spravovať obsah prostredníctvom troch rôznych rolí.

---

## Použité technológie

| Kategória | Technológia | Verzia / Detail |
|---|---|---|
| **Jazyk** | Java | 23 |
| **Framework** | Spring Boot | 3.4.0 |
| **Šablónovací engine** | Thymeleaf | + Thymeleaf Extras Spring Security 6 |
| **Bezpečnosť** | Spring Security | BCrypt šifrovanie hesiel |
| **Prístup k dátam** | Spring Data JPA | Hibernate (ORM) |
| **Validácia** | Spring Boot Starter Validation | Bean Validation (Jakarta) |
| **Databáza** | MySQL | 8.x |
| **Build nástroj** | Apache Maven | Maven Wrapper (`mvnw`) |
| **Frontend** | HTML, CSS, JavaScript | Thymeleaf šablóny + vlastný CSS/JS |
| **Rich Text Editor** | RichTextEditor | Integrácia pre tvorbu článkov |
| **Vývojové nástroje** | Spring Boot DevTools | Hot reload pri vývoji |

---

## Štruktúra projektu

```
Blogovacia-platforma/
├── pom.xml                          # Maven konfigurácia a závislosti
├── mvnw / mvnw.cmd                  # Maven Wrapper
├── DB_schema.png                    # Schéma databázy
└── src/
    └── main/
        ├── java/sk/ukf/blogovaciaplatforma/
        │   ├── BlogovaciaplatformaApplication.java   # Vstupný bod aplikácie
        │   ├── config/
        │   │   ├── SecurityConfig.java               # Konfigurácia Spring Security
        │   │   └── CustomUserDetails.java            # Vlastná implementácia UserDetails
        │   ├── controller/
        │   │   ├── BlogController.java               # Hlavný controller (články, kategórie, vyhľadávanie)
        │   │   ├── AuthController.java               # Autentifikácia (login, registrácia)
        │   │   ├── DashboardController.java          # Dashboard pre autorov a admina
        │   │   └── ApiController.java                # REST API endpointy (lajky, komentáre, sledovanie)
        │   ├── entity/                               # JPA entity (User, Post, Comment, Like, Tag, Category, Follower, PostTag)
        │   ├── dao/                                  # Spring Data JPA repozitáre
        │   ├── service/                              # Servisná vrstva (rozhrania + implementácie)
        │   ├── form/                                 # Formulárové objekty (PostForm, ChangePassword)
        │   └── validation/                           # Vlastná validácia (PasswordValidation)
        └── resources/
            ├── application.properties                # Konfigurácia aplikácie
            ├── templates/                            # Thymeleaf HTML šablóny
            │   ├── index.html                        # Hlavná stránka
            │   ├── auth/                             # Login a registrácia
            │   ├── pages/                            # Článok, profil autora, o platforme
            │   ├── dashboard/                        # Panely pre readera, autora a admina
            │   ├── fragments/                        # Opakovateľné časti (header, footer)
            │   └── error/                            # Chybové stránky
            └── static/                               # Statické súbory (CSS, JS, obrázky, editor)
```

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

## Inštalácia a spustenie

### Predpoklady

- **Java 23** (alebo novšia)
- **MySQL 8.x** (bežiaci na `localhost:3306`)
- **Maven** (alebo použite priložený Maven Wrapper)

### Kroky

1. **Klonovanie repozitára**
   ```bash
   git clone https://github.com/PeterOpal/Blogovacia-platforma.git
   cd Blogovacia-platforma
   ```

2. **Vytvorenie databázy**
   ```sql
   CREATE DATABASE blog;
   ```

3. **Konfigurácia pripojenia k databáze**

   Upravte súbor `src/main/resources/application.properties` podľa vášho prostredia:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/blog
   spring.datasource.username=root
   spring.datasource.password=
   ```

4. **Spustenie aplikácie**
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Otvorenie v prehliadači**

   Aplikácia bude dostupná na: [http://localhost:8080](http://localhost:8080)

---

## Konfigurácia

| Vlastnosť | Hodnota | Popis |
|---|---|---|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/blog` | URL pripojenia k MySQL databáze |
| `spring.datasource.username` | `root` | Používateľské meno pre databázu |
| `spring.datasource.password` | *(prázdne)* | Heslo pre databázu |
| `spring.servlet.multipart.max-file-size` | `3MB` | Maximálna veľkosť nahrávaného súboru |
| `spring.servlet.multipart.max-request-size` | `3MB` | Maximálna veľkosť požiadavky |

---

## Hlavné URL endpointy

| URL | Prístup | Popis |
|---|---|---|
| `/` | Verejný | Hlavná stránka s článkami |
| `/login` | Verejný | Prihlásenie |
| `/registracia` | Verejný | Registrácia nového používateľa |
| `/kategoria/{id}` | Verejný | Články podľa kategórie |
| `/vyhladavanie` | Verejný | Vyhľadávanie článkov |
| `/clanok/{id}` | Prihlásený | Detail článku |
| `/o-platforme` | Verejný | O platforme |
| `/profil/moje-clanky` | Author | Správa článkov autora |
| `/profil/administracia` | Admin | Administračný panel |
| `/profil/nastavenia` | Prihlásený | Nastavenia profilu |

---

## Autor

Projekt vytvorený v rámci predmetu na **UKF** (Univerzita Konštantína Filozofa v Nitre).
