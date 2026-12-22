# Horseshoes (Podkowy) - plugin na Papera

Wersja działająca tylko po stronie serwera, na Paper 26.4.1. Gracze wchodzą zwykłym klientem, bez modów i paczek zasobów.
Wersja na Fabrica jest na branchu `main`.

Podkowy to buty z podmienionym składnikiem `equippable`, który pozwala nosić je tylko koniom, osłom, mułom oraz koniom szkieletom i zombie.
Dzięki temu gra sama obsługuje na nich wszystkie enchanty od butów, w tym Frost Walker.

## Instalacja

Wrzuć `horseshoes-paper-1.0.0.jar` do folderu `plugins` i zrestartuj serwer.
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

- Zakładanie: prawy przycisk na oswojonym dorosłym koniu albo dozownik.
- Zdejmowanie: nożyce.
- Mending naprawia podkowy konia, na którym gracz siedzi, z doświadczenia, które zostało po naprawie rzeczy gracza.
- `/horseshoes <copper|iron|golden|diamond|netherite> [gracz]` daje podkowy (uprawnienie `horseshoes.give`, domyślnie op).

## Różnice względem moda na Fabrica

Zwykły klient nie zna nowych przedmiotów, dlatego:

- podkowy mają ikonę butów z danego materiału,
- nie ma na nie slotu w ekwipunku konia,
- nie widać ich na kopytach.

## Budowanie

Wymaga JDK 25: `gradlew build`, wynik jest w `build/libs/`.
