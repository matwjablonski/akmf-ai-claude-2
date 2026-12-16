# Archiwizacja projektu

Jako osoba prowadząca projekt chcę go zarchiwizować po zakończeniu prac,
żeby zespół nadal mógł przeglądać jego zadania i nie zmieniał ich przez pomyłkę.

## Kryteria akceptacji

- W interfejsie mogę zarchiwizować projekt. Na liście projektów widzę, które
  są już zarchiwizowane. Stan archiwizacji przetrwa restart aplikacji.
- Nadal mogę wybrać zarchiwizowany projekt w filtrze i przeglądać jego zadania.
  Filtr statusu nadal działa w ramach wybranego projektu.
- Formularz pozwala przypisać nowe zadanie do aktywnego projektu albo pozostawić
  je bez projektu. Zadania zarchiwizowanego projektu są w UI tylko do odczytu.
- API odrzuca z kodem HTTP 409 próby dodania zadania do zarchiwizowanego
  projektu, edycji jego zadania, zmiany statusu i usunięcia. Po odrzuceniu
  żądania dane pozostają bez zmian.
- Nadal mogę tworzyć, edytować i usuwać zadania w aktywnych projektach oraz
  zadania bez projektu. Zadania w projektach istniejących przed wdrożeniem
  zachowują się jak zadania w aktywnych projektach, dopóki projekt nie zostanie
  zarchiwizowany.

Przed implementacją ustal, w których operacjach trzeba sprawdzić stan
projektu. Gotową zmianę pokaż w przeglądarce i potwierdź bezpośrednimi
żądaniami do API. Uzupełnij OpenAPI oraz testy o nowe zachowanie.
