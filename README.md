# Monster Trading Cards Game (MTCG)

REST server in plain Java (own HTTP server on top of `ServerSocket`, no Spring) with a PostgreSQL database
and a small JavaScript frontend.

## Running it

You need Java 17+, Maven and a PostgreSQL on `localhost:5434` (user `postgres`, password `userdb`).
If you don't have one, `docker compose up -d` starts it.

```bash
mvn compile exec:java         # starts the server on port 10001
```

Then open http://localhost:10001 in the browser. On the first start the server creates the
database `mtcg_game` and its tables by itself.

Other settings can be passed as env variables: `DB_HOST`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.

To start over with an empty database: `DROP DATABASE mtcg_game;` (it gets created again on the next start)

Tests (battle logic, no database needed): `mvn test`

## How to play

1. Add two players (every player starts with 20 coins)
2. Shop: create some packages and buy them (5 coins for 5 cards)
3. Collection: pick 4 cards and save them as deck
4. Battle: choose an opponent and fight
5. Trading: offer cards that are not in your deck, other players can trade for them

There is no login on purpose. The frontend just sends `Authorization: Bearer <username>-mtcgToken`
for the selected player.

## Project structure

```
httpserver/        the HTTP server itself (request parsing, router, response)
mtcg/controller/   one controller per route, parses the request and builds the JSON response
mtcg/service/      game logic + validation, every method runs in its own transaction
mtcg/persistence/  UnitOfWork (transaction), DatabaseManager and the repositories with the SQL
mtcg/battle/       battle logic, doesn't know anything about the database
mtcg/model/        Card, User, TradingDeal, ...
resources/public/  frontend (index.html, app.js, style.css)
resources/schema.sql
```

A request goes `RequestHandler -> Router -> Controller -> Service -> Repository`.
Services throw an `ApiException` with a status code when something isn't allowed,
the `RequestHandler` turns it into a JSON error response.

## API

| Method | Path                    | Description                                          |
|--------|-------------------------|------------------------------------------------------|
| GET    | /users                  | all players                                          |
| POST   | /users                  | create player `{"username": "alice"}`                |
| GET    | /users/{username}       | one player                                           |
| GET    | /packages               | how many packages are in the shop                    |
| POST   | /packages               | create package (random, or send an array of 5 cards) |
| POST   | /transactions/packages  | buy a package                                        |
| GET    | /cards                  | your cards                                           |
| GET    | /deck                   | your deck                                            |
| PUT    | /deck                   | set deck `["id1", "id2", "id3", "id4"]`              |
| GET    | /stats                  | your stats                                           |
| GET    | /scoreboard             | all players sorted by elo                            |
| POST   | /battles                | fight `{"opponent": "bob"}`                          |
| GET    | /battles                | your last 10 battles                                 |
| GET    | /tradings               | all trading deals                                    |
| POST   | /tradings               | create deal `{"cardToTrade", "type", "minimumDamage"}` |
| POST   | /tradings/{id}          | trade, body is your card id as json string           |
| DELETE | /tradings/{id}          | delete your deal                                     |

## Battle rules

- each round both players play a random card from their deck, the higher damage wins and the
  loser's card goes to the winner's deck (only during the battle, ownership doesn't change)
- max 100 rounds, then it's a draw
- element effectiveness only counts if a spell is involved: water > fire > normal > water (x2 / x0.5)
- specialties:
  - goblins are too afraid to attack dragons
  - wizards control orks
  - knights drown against water spells
  - the kraken is immune to spells
  - fire elves evade dragon attacks
- winner +3 elo, loser -5 elo
