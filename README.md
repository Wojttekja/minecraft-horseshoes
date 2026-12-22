# Horseshoes (Podkowy) - plugin na Papera

Wersja działająca tylko po stronie serwera, na Paper 26.4.1. Gracze wchodzą zwykłym klientem, bez modów. Serwer sam proponuje im małą paczkę zasobów.
Wersja na Fabrica jest na branchu `main`.

Podkowy to buty z podmienionym składnikiem `equippable`, który pozwala nosić je tylko koniom, osłom, mułom oraz koniom szkieletom i zombie.
Dzięki temu gra sama obsługuje na nich wszystkie enchanty od butów, w tym Frost Walker.

## Instalacja

Wrzuć `horseshoes-paper-1.1.0.jar` do folderu `plugins` i zrestartuj serwer.
Język nazw nowych podków (`pl` albo `en`) ustawisz w `plugins/Horseshoes/config.yml`.

## Crafting

Miedź, żelazo, złoto lub diament (5 sztuk):

```
X . X
X . X
. X .
```

Netherytowe: diamentowe podkowy + ulepszenie netherytowe + sztabka netherytu na stole kowalskim.

## Używanie

- Zakładanie: prawy przycisk na oswojonym dorosłym koniu, slot w oknie konia albo dozownik.
- Zdejmowanie: okno konia albo nożyce.
- Mending naprawia podkowy konia, na którym gracz siedzi, z doświadczenia, które zostało po naprawie rzeczy gracza.
- `/horseshoes <copper|iron|golden|diamond|netherite> [gracz]` daje podkowy (uprawnienie `horseshoes.give`, domyślnie op).

## Okno konia i paczka zasobów

Zwykły klient ma okno konia zaszyte na stałe, dlatego plugin otwiera zamiast niego własne, ze slotem na podkowy.
Sloty wskazują bezpośrednio na ekwipunek zwierzęcia, nic nie jest kopiowane.

Paczka dodaje ikony podków i wygląd okna. Kto ją odrzuci, widzi buty i zwykłą skrzynię, a wszystko działa tak samo.
Można ją wyłączyć w `plugins/Horseshoes/config.yml` (`resource-pack.enabled`).

Różnice względem moda na Fabrica: podkowy nie są widoczne na kopytach, a okno nie ma obracającego się podglądu konia.

## Budowanie

Wymaga JDK 25: `gradlew build`, wynik jest w `build/libs/`.

Gracze pobierają paczkę z `dist/` na branchu `paper` w tym repo, więc ten plik musi być wypchnięty na GitHuba.
Po każdej zmianie w `resourcepack/` podnieś `pack_version` w `gradle.properties` i zostaw starą paczkę w `dist/`,
bo starsze wersje pluginu dalej jej używają.

Okno korzysta z wewnętrznego kodu serwera. Jeśli nowa wersja Papera go zmieni, plugin wróci do zwykłego okna konia i napisze o tym w logu.
