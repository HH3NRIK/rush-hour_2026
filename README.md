# Rush Hour – kétszemélyes CLI csúszóblokk-játék

Java 21, Maven. Két játékmód van: **két játékos** (felváltva lépnek ugyanazon a gépen) vagy **gép ellen**. Az első játékos az **A** autót vezeti (kijárat: jobb oldal), a második játékos vagy a gép a **B** autót (kijárat: bal oldal).
Az nyer, aki elsőként kivezeti a saját céljárművét a pályáról.

## Build és futtatás

```bash
mvn clean install
java -jar target/rush-hour-1.0.0-jar-with-dependencies.jar [layout-fájl]
```

* A kezdőállást a `layout.txt` adja (vagy a paraméterként megadott fájl). Hiányzó/érvénytelen fájl esetén
  a kódba égetett 6x12-es pálya töltődik be.
* A high score adatbázis alapértelmezetten egy beágyazott H2 fájl (`./data/rushhour`), felülírható:
  `java -Drushhour.db=jdbc:h2:file:./masik -jar ...`
* Naplók: `logs/rushhour.log` (a konzol így tiszta marad).

## Lépések megadása

`<jármű> <irány> <lépésszám>`, irány: `U` fel, `D` le, `L` balra, `R` jobbra. Pl. `A R 3`, `c d 1`, `AR3`.
Egyéb parancsok: `save`, `help`, `quit`.
Bármelyik járművet mozgathatod a tengelye mentén, tetszőleges számú üres mezőt. A saját céljárművedet a
kijáraton át kivezetheted (ehhez egyenes, üres út kell a pálya széléig, és a kilépéshez a szélen túlra kell
csúsztatnod). Az ellenfél céljárművét nem tudod kivinni a pályáról.

## Layout-fájl formátum

```
# megjegyzés
EXIT A RIGHT
EXIT B LEFT
......E.....
AAC.D.E.G...
```
`.` = üres mező, betű = jármű (2 vagy 3 mező, egyenes vonalban). `A` és `B` kötelező, mindkettőhöz kell `EXIT` sor.

## Architektúra

| csomag | tartalom |
|---|---|
| `hu.rushhour.domain` | VO-k (`Position`, `Vehicle`, `Move`, `Player`, `Direction`) és az immutable `Board` (minden szabály itt) |
| `hu.rushhour.service` | `GameSession` (menet), `RandomMoveStrategy` (gépi ellenfél), `LayoutParser`/`LayoutLoader` |
| `hu.rushhour.persistence` | JDBC high score (`JdbcHighScoreRepository`), XML mentés/betöltés (`XmlGameStore`) |
| `hu.rushhour.ui` | `ConsoleView`, `CommandParser`, `GameController` |
| `hu.rushhour.Game` / `Main` | összekötés és indítás; a `main`-ben nincs logika |

## Minőségbiztosítás

* JUnit 5 + Mockito; a JaCoCo `verify` fázisban 80% sorlefedettséget követel a `domain` és `service` csomagokra.
* A Checkstyle (`config/checkstyle.xml`) a `validate` fázisban fut és jelzi a hibákat; kikényszerítéshez a
  `pom.xml`-ben a `failOnViolation` értékét állítsd `true`-ra.
