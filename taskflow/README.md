# TaskFlow

Niewielka aplikacja do zarządzania zadaniami zespołu. Projekt służy do ćwiczeń
z Claude Code. Dokumentacja opisuje uruchomienie i publiczny kontrakt API;
strukturę kodu poznasz podczas pracy z repozytorium.

## Wymagania

- Docker z Compose do uruchomienia projektu
- JDK 21 i Maven 3.6.3+ do lokalnego uruchomienia i testów Java
- Node.js 22, 24 lub 26 oraz npm do testów UI

## Uruchomienie

```sh
docker compose up --build -d
docker compose ps
```

Interfejs: <http://localhost:8080>. Budowanie obrazu uruchamia testy Maven.
Po zmianie kodu ponów `docker compose up --build -d`. Aby zatrzymać aplikację,
użyj `docker compose down`.

Baza H2 zapisuje dane w wolumenie Compose `taskflow-data`, więc dane pozostają
dostępne po restarcie kontenera. Aby wrócić do przykładowych zadań, wykonaj
`docker compose down -v`, a następnie uruchom aplikację ponownie. Ta operacja
usuwa dane zapisane w tym wolumenie. Git tag `workshop-start` nie resetuje bazy.
Nie potrzeba konta ani zewnętrznych usług.

Jeśli używasz dodatkowej kopii projektu, nadaj jej własną nazwę Compose,
na przykład `docker compose -p taskflow-java-kopia up --build -d`.
Późniejsze polecenia `ps` i `down` dla tej kopii uruchamiaj z tym samym `-p`.
Przed uruchomieniem drugiej kopii zatrzymaj pierwszą, bo obie używają portu 8080.

Lokalnie, bez Dockera, uruchom `mvn test` i `mvn spring-boot:run`. W tym trybie
H2 zapisuje dane w ignorowanym przez Git katalogu `data/`.

## Projekty

Na świeżej bazie są dwa przykładowe projekty, „Migracja” i „Wdrożenie”.
Wybierz projekt przy tworzeniu zadania. Możesz też zapisać zadanie bez
projektu. Na liście możesz jednocześnie filtrować po projekcie i po statusie.
Edycja tytułu lub opisu zachowuje przypisanie do projektu. Dane z wcześniejszej
wersji zachowują się jako zadania bez projektu.

[Archiwizacja projektu](./workshop/archive-project.md) to user story do
samodzielnej implementacji.

## API

| Operacja | Metoda i ścieżka |
| --- | --- |
| Lista projektów | `GET /api/projects` |
| Lista zadań z opcjonalnymi filtrami `status` i `projectId` | `GET /api/tasks` |
| Utworzenie | `POST /api/tasks` |
| Edycja | `PUT /api/tasks/{id}` |
| Zmiana statusu | `PATCH /api/tasks/{id}/status` |
| Usunięcie | `DELETE /api/tasks/{id}` |

Statusy: `TODO`, `IN_PROGRESS`, `DONE`. Przykładowe żądanie:

```sh
curl -X POST http://localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Przygotować demo","description":"Wersja na piątek"}'
```

Projekt nie zawiera jeszcze priorytetów ani terminów wykonania. Własne zmiany
zapisuj w Git, by łatwo porównywać wyniki kolejnych ćwiczeń.

### OpenAPI w Bruno i Postmanie

Gotowa [specyfikacja OpenAPI](./openapi.yml) opisuje operacje dostępne w API i zawiera przykładowe dane dla żądań z treścią. Zaimportuj plik
`openapi.yml` jako OpenAPI w Bruno lub Postmanie, aby utworzyć kolekcję żądań.
Uruchom aplikację przed ich wysłaniem.
GET /api/tasks zwraca całą listę. Parametr `status` przyjmuje `TODO`,
`IN_PROGRESS` lub `DONE`. Parametr `projectId` przyjmuje identyfikator
z `GET /api/projects`. Aby przypisać nowe zadanie do projektu, podaj
`projectId` w treści POST. Żądania PUT, PATCH i DELETE używają
parametru `id` z przykładową wartością `1` — przed ich wysłaniem sprawdź przez
GET, czy takie zadanie istnieje, albo podmień ID na właściwe. DELETE usuwa
wskazane zadanie.

Materiały pomocnicze do ćwiczeń znajdują się w `workshop/`: log incydentu oraz
przykładowy diff do przeglądu. Nie trzeba ich stosować jako poprawek do projektu.

## Testy UI

Uruchom aplikację w osobnym terminalu. Następnie:

```sh
npm ci
npx playwright install chromium
npm run test:ui
```

Test UI korzysta z lokalnej aplikacji na porcie 8080. Inny adres można podać
przez `TASKFLOW_BASE_URL`. Testy Playwright i eksploracja przez Playwright MCP
to oddzielne sposoby pracy z przeglądarką.
