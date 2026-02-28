# PokeTrader

A web application for collecting and trading Pokemon, built with Java and Spark.
Each user receives a random Pokemon on their first login of the day, can level up their Pokemon (up to 5 times per day), rename them, and initiate trades with other trainers.
Species data (names, sprites) is fetched live from [PokeAPI](https://pokeapi.co/).

## Screenshots

|           Home Page           |            Pokemon Details             |             Exchange             |
| :---------------------------: | :------------------------------------: | :------------------------------: |
| ![Home Page](images/home.png) | ![Pokemon Details](images/pokemon.png) | ![Exchange](images/exchange.png) |
|     Main navigation page      |     Pokemon ID, name, level, owner     |    Trade proposal and status     |

---

## What this implements

- **Authentication** : JWT-based, BCrypt password hashing. Secret resolved from `JWT_SECRET` env var or `~/.pokemon_jwt_secret` (auto-generated on first run).
- **Daily mechanics** : on first login of the day: one random Pokemon attributed, upgrade counter reset to 5.
- **Pokemon management** : level-up (owner only, costs 1 upgrade, max level 100), rename, delete.
- **Trades** : propose, accept, decline, or cancel. Accepting a trade swaps ownership of both Pokemon.
- **Server-side rendering** : FreeMarker templates, no client-side JavaScript.
- **Database** : embedded H2, schema auto-created on startup.

## Project structure

```
.
├── build.gradle
├── gradle/wrapper/
│   └── gradle-wrapper.properties     # Gradle 8.7
├── src/
│   └── com/uca/
│       ├── StartServer.java          # entry point, all Spark routes
│       ├── core/                     # business logic
│       ├── dao/                      # data access (H2 SQL + PokeAPI HTTP)
│       ├── entity/                   # plain data objects
│       ├── exceptions/
│       ├── gui/                      # FreeMarker rendering
│       └── security/                 # JWT auth (AuthService)
└── src/main/resources/
    ├── static/                       # CSS, SVG icons
    └── views/                        # FreeMarker templates (.ftl)
```

## Running

Requires Java 17+ and an internet connection (PokeAPI calls at runtime).

```sh
./gradlew run
```

The server starts on port `8081`. On first run, an `admin` account is created with a random password printed to stdout.

To set a stable JWT secret (recommended):

```sh
export JWT_SECRET=your_long_random_secret
./gradlew run
```

Without it, a secret is auto-generated and persisted in `~/.pokemon_jwt_secret`.

## Cleaning

```sh
./gradlew clean
```

## Routes

| Method | Path                               | Visibility | Description                                      |
| ------ | ---------------------------------- | ---------- | ------------------------------------------------ |
| GET    | `/`                                | Public     | Home page                                        |
| GET    | `/login`                           | Public     | Login form                                       |
| POST   | `/login`                           | Public     | Authenticate user                                |
| GET    | `/logout`                          | Public     | Log out user                                     |
| GET    | `/signin`                          | Public     | Sign-up form                                     |
| POST   | `/signin`                          | Public     | Register and authenticate user                   |
| GET    | `/signout`                         | Private    | Delete account (removed from database)           |
| GET    | `/users`                           | Public     | List all users                                   |
| GET    | `/users/:id-user`                  | Public     | List Pokemons owned by a user                    |
| GET    | `/pokemons`                        | Public     | List all Pokemons on the site                    |
| GET    | `/pokemons/:id-pkmn`               | Public     | Detailed info for a Pokemon                      |
| POST   | `/pokemons/:id-pkmn/levelup`       | Private    | Level up a Pokemon (owner only, costs 1 upgrade) |
| POST   | `/pokemons/:id-pkmn/rename`        | Private    | Rename a Pokemon (owner only)                    |
| POST   | `/pokemons/:id-pkmn/delete`        | Private    | Delete a Pokemon (owner only)                    |
| GET    | `/exchanges`                       | Public     | List all exchanges                               |
| GET    | `/exchanges/exp/:id-user`          | Public     | Exchanges where user is the sender               |
| GET    | `/exchanges/dest/:id-user`         | Public     | Exchanges where user is the recipient            |
| GET    | `/exchanges/:id-exchange`          | Public     | Exchange details                                 |
| POST   | `/exchanges/start`                 | Private    | Start an exchange                                |
| POST   | `/exchanges/:id-exchange/cancel`   | Private    | Cancel an exchange (sender only)                 |
| POST   | `/exchanges/:id-exchange/agree`    | Private    | Accept an exchange (recipient only)              |
| POST   | `/exchanges/:id-exchange/disagree` | Private    | Decline an exchange (recipient only)             |

## Authors

- Valentin Portail
- Jérémie Villepreux
