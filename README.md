# Magi

Mod de Minecraft **1.20.1** (Forge) em que o jogador vira bruxo e sobe três maestrias: Magia, Poções e Transmutação.

![A primeira versão no jogo](art/primeira_versao.png)

- [magi.md](magi.md): tudo o que o mod tem e como funciona.
- [ordem-da-arte.md](ordem-da-arte.md): o que desenhar, e em que ordem.
- [jAPI](https://github.com/minecraftwithai/jAPI): a biblioteca que cuida de níveis, pontos, árvore e barra.

A arte é feita com o [texture-gen](https://github.com/minecraftwithai/texture-gen) e o [anima3d](https://github.com/minecraftwithai/anima3d). As construções, com o [structures](https://github.com/minecraftwithai/structures).

| Pasta | O que guarda |
|---|---|
| `src/main/resources/assets/magi/` | Os arquivos que o jogo usa |
| `src/main/resources/data/magi/japi/` | Os números: níveis, mana, feitiços, custos e esperas. Dá para mudar sem mexer no código |
| `src/main/java/` | O que cada coisa faz |
| `src/testmod/` | Os testes |
| `art/` | O desenho de cada peça em texto (`.spec.json`; `.structure.json` nas construções), para mudar e gerar de novo, e os modelos do Blockbench. Em `art/guardado/`, desenhos prontos que ainda não entraram no mod |

## O que já funciona

- As 11 varinhas, cada uma com o jeito da sua madeira. Por dentro, cada uma guarda um núcleo e um fio. Cada feitiço que dá certo sobe a sintonia, até o limite do núcleo: a magia fica mais forte e um pouco mais cara. O fio aparece enrolado na varinha e dá um efeito só dele.
- A bigorna de mármore: funde duas varinhas em uma, com o melhor núcleo e o melhor fio das duas. A tela mostra o resultado antes, e o que sobra volta para você.
- O Livro de Receitas, volume I: ensina o suco, a varinha, o altar e a fusão. Está em baús de vila, e também se faz. Os volumes II a V estão só no modo criativo, com a abertura escrita.
- As páginas soltas, com a cor do feitiço de que falam. A torre tem as dos quatro feitiços que existem e dois segredos. As outras 25 estão só no modo criativo.
- As quatro rosas-de-bruxa: no chão, no vaso e como corante.
- O altar: rachado, pede três lascas; consertado, abre a árvore.
- A torre rachada, que nasce nas florestas: o altar quebrado, três baús com as três lascas que o consertam, páginas soltas e o pedestal com a pedra preciosa. Para achar uma: `/locate structure magi:cracked_tower`.
- O golem da torre: dorme enquanto a pedra preciosa está no pedestal. Bater nele, levar a pedra ou quebrar o pedestal o acorda: de perto ele bate no chão com os dois braços, de longe arremessa um pedregulho, que não quebra blocos. Devolver a pedra o acalma. Quem conserta o altar da torre ganha o token, uma vez, e ele volta a dormir.
- O mármore: liso e em tijolos, rachados e musgosos, com escada, laje e muro. Quatro calcitas fazem quatro mármores.
- O preparo do suco, no caldeirão do Minecraft, cheio de água e com fogo embaixo (fogueira, fogo ou bloco de magma). Um clique joga cada ingrediente, em qualquer ordem: dedo de bruxa, rabo de coelho-lunar, pena de corvo, pé de sapo-de-bruxa, osso, papoula ou rosa-de-bruxa, e açúcar. Depois, três mexidas com a colher de madeira, e um frasco vazio pega o suco. Ingrediente errado ou repetido vira caldo morto, que a colher joga fora. Com a mão vazia, dá para ver o que já entrou.
- Com rosa-de-bruxa, quem bebe o suco começa com Magia 2.
- O suco de bruxa: quem bebe vira bruxo, com um círculo de runas no chão, faíscas em volta e estrelas.
- O caminho do bruxo, com as três maestrias, a mana e a barra. Só a Magia tem poderes por enquanto.
- Quatro feitiços: Levantar itens, Repulsão, Fogo e Respiração.
- Os coelhos-lunares, com a cor e a cauda da lua do céu. À noite, a cauda e os olhos brilham.
- O corvo: solta uma pena de tempos em tempos. Um fruto ou algo que brilha pode ganhar a confiança dele; aí ele dá uma pena por dia e, uma vez por dia, traz um item largado no chão.
- O sapo-de-bruxa: o sapo do Minecraft, maior, com pele própria e cogumelos que brilham.
- O musgo-de-brasa e a alga-lunar, que nascem sozinhos no mundo e brilham um pouco.
- Os ingredientes: dedo da bruxa do pântano, rabo do coelho-lunar e pé do sapo (um em cada quatro, mais com Pilhagem), e o galho do bosque, que cai das folhas.
- Já prontos, à espera das criaturas que os soltam (por enquanto, só no modo criativo): teia grossa, pelo de unicórnio, fio dourado, osso pálido, presa de basilisco e coração de dragão. Os efeitos deles na varinha já funcionam.

![As varinhas com cada fio, a fusão, o Livro de Receitas e uma página solta](art/varinhas_e_livros.png)

![A torre rachada, por fora e por dentro](art/torre_no_jogo.png)

![O suco no caldeirão: misturando, pronto e o caldo morto](art/suco_no_caldeirao.png)

![O golem: dormindo, acordando, batendo, arremessando, dando o token e caindo](art/golem_no_jogo.png)

![O suco, as criaturas e as plantas](art/leva_1_no_jogo.png)

![Os coelhos nas quatro luas, de dia e de noite](art/coelhos_no_jogo.png)

Algumas peças ainda não existem, e um item do Minecraft fica no lugar delas:

| Peça do Magi | Por enquanto |
|---|---|
| Osso pálido, para um suco com mais mana | O osso comum |
| Escolher a ordem das três maestrias | Sempre Magia, Poções e Transmutação |
| Montar a varinha no altar | Bancada, na diagonal: tábua, fio e núcleo |
| Castelo, o outro lugar da lasca de altar | Só a torre tem. O fragmento de ametista também conserta o altar |
| De onde vem a geleia de elixir | Só no criativo. A bola de slime também serve |
| O que se faz com o token, a lasca de núcleo e a pedra reforçada | Ainda sem uso |
| Pilão, que mói a pedra preciosa | A pedra ainda não tem uso |
| Bosque das Criaturas | Floresta florida e florestas de bétula: coelho-lunar, corvo e galho |
| Lagoa dos sapos | Pântano e manguezal |
| Encosta da Caldeira | Deltas de basalto, no Nether: musgo-de-brasa |
| Recife | Oceanos quente e morno: alga-lunar |
| Fruto-do-bosque, para o corvo | Bagas, maçã, pepitas de ouro e de ferro, ametista |
| Voz do corvo | A do papagaio, mais grave |

## Já desenhado, ainda fora do jogo

Todas as criaturas do [magi.md](magi.md) têm desenho, menos o mestiço, que usa o corpo de um dos pais. Com elas estão os itens que soltam, os itens de combate e as armaduras e ferramentas de cobra, enguia, salamandra e dragão. As criaturas já têm também todos os [movimentos](art/guardado/MOVIMENTOS.md). Falta o código. As imagens de todas estão em [art/guardado](art/guardado/README.md).

![Os dragões de fogo e de gelo](art/guardado/folhas/6_dragoes_1.png)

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
| `./gradlew runClientSelfTest` | Abre o jogo, joga sozinho, tira fotos e fecha. O log termina com `SELF TEST PASSED`. Com `-Planguage=pt_br`, em português. Com `-Ppart=spells`, `-Ppart=life`, `-Ppart=brew` ou `-Ppart=golem`, só uma parte, e elas podem rodar juntas. Com `-Ppart=tower`, sempre à parte, procura torres num mundo comum |

Para jogar fora daqui, ponha os dois mods na pasta `mods`: o Magi e a jAPI.
