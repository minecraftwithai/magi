# Magi

Mod de Minecraft **1.20.1** (Forge) em que o jogador vira bruxo e sobe três maestrias: Magia, Poções e Transmutação.

![A primeira versão no jogo](art/primeira_versao.png)

- [magi.md](magi.md): tudo o que o mod tem e como funciona.
- [ordem-da-arte.md](ordem-da-arte.md): o que desenhar, e em que ordem.
- [jAPI](https://github.com/minecraftwithai/jAPI): a biblioteca que cuida de níveis, pontos, árvore e barra.

A arte é feita com o [texture-gen](https://github.com/minecraftwithai/texture-gen) e o [anima3d](https://github.com/minecraftwithai/anima3d).

| Pasta | O que guarda |
|---|---|
| `src/main/resources/assets/magi/` | Os arquivos que o jogo usa |
| `src/main/resources/data/magi/japi/` | Os números: níveis, mana, feitiços, custos e esperas. Dá para mudar sem mexer no código |
| `src/main/java/` | O que cada coisa faz |
| `src/testmod/` | Os testes |
| `art/` | O desenho de cada peça em texto (`.spec.json`), para mudar e gerar de novo, e os modelos do Blockbench. Em `art/guardado/`, versões prontas que ainda não entraram no mod |

## O que já funciona

- As 11 varinhas, cada uma com o jeito da sua madeira.
- As quatro rosas-de-bruxa: no chão, no vaso e como corante.
- O altar: rachado, pede três lascas; consertado, abre a árvore.
- O caminho do bruxo, com as três maestrias, a mana e a barra. Só a Magia tem poderes por enquanto.
- Quatro feitiços: Levantar itens, Repulsão, Fogo e Respiração.
- Os coelhos-lunares, com a cor e a cauda da lua do céu. À noite, a cauda e os olhos brilham.

![Os coelhos nas quatro luas, de dia e de noite](art/coelhos_no_jogo.png)

Algumas peças ainda não existem, e um item do Minecraft fica no lugar delas:

| Peça do Magi | Por enquanto |
|---|---|
| Virar bruxo com o suco | `/japi enter @s magi:wizard` |
| Montar a varinha no altar | Bancada, na diagonal: tábua, fio e núcleo |
| Núcleo da varinha | Graveto |
| Lasca de altar | Fragmento de ametista |
| Pena de corvo | Pena |
| Geleia de elixir | Bola de slime |
| Musgo-de-brasa | Pó de blaze |
| Alga-lunar | Alga |
| Torre com o altar | Altar no modo criativo |
| Bosque das Criaturas | O coelho-lunar nasce na floresta florida e nas florestas de bétula |
| Rabo de coelho-lunar | O coelho ainda não deixa nada |

## Compilar e testar

Precisa do **Java 17** (em `JAVA_HOME`) e da jAPI numa pasta ao lado desta. Uma vez, e a cada mudança na jAPI, dentro da pasta dela:

```bash
./gradlew build publish
```

Depois, aqui:

| Comando | O que faz |
|---|---|
| `./gradlew build` | Compila e põe o mod em `build/libs/` |
| `./gradlew runClient` | Abre o jogo com a jAPI e o Magi |
| `./gradlew runGameTestServer` | Testa as regras dentro de um servidor |
| `./gradlew runClientSelfTest` | Abre o jogo, joga sozinho, tira fotos e fecha. O log termina com `SELF TEST PASSED`. Com `-Planguage=pt_br`, em português |

Para jogar fora daqui, ponha os dois mods na pasta `mods`: o Magi e a jAPI.
