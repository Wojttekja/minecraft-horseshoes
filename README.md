# Horseshoes (Podkowy)

Mod do Minecrafta 26.4.1 (Fabric + Fabric API). Dodaje podkowy dla koni, osłów, mułów oraz koni szkieletów i zombie.
W grze wieloosobowej mod musi być i na serwerze, i u każdego gracza.

## Crafting

Miedź, żelazo, złoto lub diament (5 sztuk):

```
X . X
X . X
. X .
```

Netherytowe: diamentowe podkowy + ulepszenie netherytowe + sztabka netherytu na stole kowalskim.

## Używanie

- Zakładanie: prawy przycisk na oswojonym dorosłym koniu, slot pod zbroją w ekwipunku konia albo dozownik.
- Zdejmowanie: ekwipunek konia albo nożyce.
- Podkowy mają pancerz, wytrzymałość i naprawę takie jak buty z tego samego materiału.

## Enchanty

Podkowy przyjmują dokładnie te enchanty, które przyjmują buty, i działają one na konia
(np. Frost Walker zamraża wodę pod kopytami, a Soul Speed przyspiesza na piasku dusz).
Mending naprawia podkowy konia, na którym gracz siedzi, z doświadczenia, które zostało po naprawie rzeczy gracza.

## Budowanie

Wymaga JDK 25.

- `gradlew build` buduje moda do `build/libs/` i uruchamia testy serwerowe
- `gradlew runClientGameTest` uruchamia grę, przejeżdża koniem przez jezioro i robi zrzuty ekranu
