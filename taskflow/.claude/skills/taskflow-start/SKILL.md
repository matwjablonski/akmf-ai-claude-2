---
name: taskflow-start
description: Krótki start pracy w repo TaskFlow — pokazuje zmiany z git status --short i przypomina komendy testów projektu. Uruchamiaj ręcznie przez /taskflow-start przed rozpoczęciem zadania.
disable-model-invocation: true
allowed-tools: Bash(git status --short)
---

# Start pracy w TaskFlow

## Stan repozytorium

Wynik `git status --short` w chwili uruchomienia skilla:

```
!`git status --short`
```

## Co zrobić

1. Podsumuj stan repo w 1–3 zdaniach:
   - Jeśli blok powyżej jest pusty, napisz, że drzewo robocze jest czyste.
   - W przeciwnym razie wymień zmienione pliki z ich statusem (`M` zmieniony,
     `A` dodany, `D` usunięty, `??` nieśledzony). Nie otwieraj ich treści
     i nie uruchamiaj dodatkowych komend tylko po to, żeby je opisać.
2. Przypomnij komendy testów ustalone w README.md:
   - Testy backendu (JUnit + MockMvc, H2 w pamięci): `mvn test`
   - Testy UI (Playwright): `npm run test:ui` — wymagają aplikacji działającej
     na porcie 8080 (np. `docker compose up --build -d`) albo adresu
     w `TASKFLOW_BASE_URL`. Testy zapisują dane w tej działającej instancji.
     Przy pierwszym uruchomieniu: `npm ci` i `npx playwright install chromium`.
   - Budowanie obrazu (`docker compose up --build`) uruchamia testy Maven
     w ramach `mvn -B package`.
3. Nie uruchamiaj testów ani innych komend w ramach tego skilla. Zapytaj, nad
   czym użytkownik chce pracować.

## Granice

- Jedyne polecenie dynamiczne to `git status --short`: tylko odczyt stanu repo.
- Nie czytaj plików `.env`, danych z `data/`, logów ani sekretów.
