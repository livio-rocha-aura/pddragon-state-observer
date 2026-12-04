# Design Partner & Dragons — State e Observer

RPG de terminal em Java para o trabalho VA02. O jogador cria um herói e enfrenta Goblin, Orc e Dragão em três andares. Este projeto é uma adaptação didática inspirada no [pdDragon de profangelodias](https://github.com/profangelodias/pdDragon); utiliza regras simplificadas próprias e não representa uma cópia completa do jogo original.

## Executar

Requer JDK 17 ou superior. No terminal, a partir da raiz:

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/Main.java
java -cp out Main
```

Escolha a classe e, a cada turno, ataque fisicamente, use magia ou recupere vida. Entre os andares há descanso. Uma entrada inválida pode ser corrigida sem perder o turno; encerrar a entrada termina a partida.

## Padrões GoF sorteados

- **State:** `CharacterState` define o comportamento de início do turno; `Healthy`, `Poisoned` e `Stunned` implementam comportamentos e transições distintos. `Hero` mantém o estado atual. O veneno causa 5 de dano por turno e pode matar; o atordoamento impede uma ação e acaba em seguida. Um novo efeito substitui o anterior; o descanso remove efeitos.
- **Observer:** `EventBus` publica eventos para objetos `GameObserver`. `Achievements` observa vitórias e libera cada conquista uma única vez. O jogo publica eventos sem depender das regras internas das conquistas.

## Testes

```sh
javac -encoding UTF-8 -d out src/Main.java test/GameTest.java
java -cp out GameTest
```

Os testes verificam transições, morte por veneno, conquistas e uma partida completa com aleatoriedade controlada.

## Roteiro de apresentação

1. Apresente o objetivo: vencer três andares de uma masmorra com ações reais executadas no terminal.
2. Crie um herói e jogue até vitória ou derrota; mostre os efeitos de estado e as conquistas quando ocorrerem.
3. Mostre `CharacterState` e suas implementações e explique a mudança de comportamento em cada turno.
4. Mostre `EventBus`, `GameObserver` e `Achievements`, e os pontos de publicação no jogo.
5. Execute os testes e explique que a aleatoriedade controlada permite repetir a partida de teste.

Confirme com o professor se o RPG satisfaz a expressão “ação real” do enunciado.
