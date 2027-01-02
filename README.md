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
| `art/` | O desenho de cada peça em texto (`.spec.json`; `.structure.json` nas construções), para mudar e gerar de novo, e os modelos do Blockbench. Em `art/criaturas/`, as criaturas e os movimentos delas. Em `art/equipamentos/`, as armaduras, ferramentas e armas. Em [`art/bosque/`](art/bosque/README.md), os minérios, cristais, cajados, madeiras, plantas e peças de ofício. Em [`art/guardado/`](art/guardado/README.md), desenhos prontos que ainda não entraram no mod. Em [`art/assombrada/`](art/assombrada/README.md), os da Floresta Mal-Assombrada. Em [`art/recife/`](art/recife/README.md), os do Recife das Marés. Em [`art/triangulo/`](art/triangulo/README.md), os do Triângulo das Bermudas |

## O que já funciona

- As 15 varinhas, cada uma com o jeito da sua madeira. Por dentro, cada uma guarda um núcleo e um fio. Cada feitiço que dá certo sobe a sintonia, até o limite do núcleo: a magia fica mais forte e um pouco mais cara. O fio aparece enrolado na varinha e dá um efeito só dele.
- A bigorna de mármore: funde duas varinhas em uma, com o melhor núcleo e o melhor fio das duas. A tela mostra o resultado antes, e o que sobra volta para você.
- O Livro de Receitas, volume I: ensina o suco, a varinha, o altar e a fusão. Está em baús de vila, e também se faz. Os volumes II a V estão só no modo criativo, com a abertura escrita.
- Os **quatro livros que se escrevem sozinhos**: plantas (22 páginas), criaturas (42), poções (4) e magias (4). Cada um é um livro comum com uma flor do mod, uma pena de corvo, um cogumelo-de-elixir ou uma página solta. Com o livro na mochila, basta olhar de perto: a página mostra a criatura, se ela é mansa, e o que deixa ou dá. O que ainda não foi visto é só uma sombra. O que está escrito é do jogador, e não se perde com a morte nem com o livro.
- As plantas do mod só pegam para quem já tem a página delas no Livro de Plantas.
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
- A vaca-do-sol, dos campos de girassóis: brilha de dia, ao contrário do coelho. Debaixo do sol, a tesoura de ouro reforçado tira dela dois couros raros, e o pelo volta depois de quatro dias de sol. Com quatro couros e um ectoplasma espesso se faz a capa de invisibilidade.
- As 36 criaturas do bosque, do campo, dos lugares assombrados, do mar, do Nether, os quatro dragões e as feras. Cada uma tem seus movimentos, seu jeito de viver ou de lutar, o que solta e um ovo no modo criativo. Os números e o que cada uma ainda espera estão no [magi.md](magi.md#em-números).
- Montarias: o javali, no chão, e o grifo, que voa com fôlego. De ombro: o rato, que avisa de perigo, e o cavalo-marinho, que devolve mana mais rápido dentro d'água.
- Trocas, uma vez por dia: pó da fada, semente do elfo, pelo do unicórnio e escama do dragão. O centauro vende o mapa da torre por cinco moedas de goblin.
- As armaduras e ferramentas de cobra, enguia, salamandra, basilisco e dos quatro dragões. Cada conjunto tem o seu efeito: quem veste o de salamandra nada na lava e enxerga dentro dela, e as ferramentas dela já dão tudo assado.
- Os itens de combate (clava, adaga, lança, luvas, escudos, estilingue, flechas, capuz e capa) e as sete armas dos chefes. As receitas e os números estão no [magi.md](magi.md#armas-dos-chefes).
- Os seis veios de cristal e o azeviche. O altar consertado lapida o cristal, ou o quebra em lascas. Dele saem os seis cajados, que atiram o poder do seu elemento, as seis armaduras e as espadas e ferramentas de cada cristal.
- O **Bosque das Criaturas**, um bioma que nasce sozinho: floresta clara com todos os tipos de árvore, lagoas, flores, vaga-lumes à noite, as plantas e as criaturas dele. O lago fundo tem um monstro, que guarda um barco afundado com um baú.
- A **árvore antiga**, casa de sete elfos, com escada por dentro e três casas no alto. Cortar o tronco dela acorda todos.
- A **vila das fadas**, com casas de cogumelo e de toco em volta de um lago com orquídeas. Colher uma flor ali deixa as oito fadas bravas.
- A **Floresta Mal-Assombrada**, um bioma que nasce dentro da floresta escura: lá dentro é sempre meia-noite, com névoa, e os fantasmas, lobisomens e feiticeiros nascem a qualquer hora. Tem três lugares, que se acham com `/locate structure`:
  - `magi:cemetery`: o cemitério, com o salgueiro-sangrento, a capela do sino rachado e uma cripta com um fantasma antigo.
  - `magi:sorcerer_castle`: o castelo dos feiticeiros, com biblioteca, sala de poções, celas e um altar quebrado. Cada castelo tem um núcleo de golem, um cano de feiticeiro e um relógio lunar.
  - `magi:veil_altar`: o altar do Véu, com o coração ainda adormecido. O portal não abre por enquanto.
- A **madeira sombria**, com todos os blocos, placa, barco e galhos tortos. Quem é atingido por um feitiço da varinha dela brilha por 5 segundos, mesmo no escuro.
- O sino rachado, que toca, as lápides, e o relógio lunar, que mostra a lua do céu. O sino, o relógio e o cano ainda esperam os feitiços deles.
- O **Recife das Marés**, um bioma de mar raso e água turquesa, com ilhotas de areia, muitos corais, flamingos, sereias, caranguejos e cavalos-marinhos. No fundo dele fica o **santuário submerso** (`/locate structure magi:sunken_sanctuary`): uma cúpula em concha, três sereias, dois baús e o altar de coral, que só queima dentro da água. Quebrar o coral do santuário irrita as sereias, apaga a chama por um dia e espanta os flamingos.
- O **coqueiro**, torto para um lado diferente cada vez. O coco maduro se colhe com a mão, é comida e se planta; no pilão, vira dois cocos abertos. Da madeira saem todos os blocos, placa, barco e uma varinha cujo fogo atravessa a água.
- A rede de pesca, que prende por 5 segundos um bicho pequeno da água. Um peixe preso se recolhe vivo com um balde vazio. O cavalo-marinho luminoso cabe num balde com água, com a cor e o dono dele.
- O frasco de concha, que aguenta o caldo morto e volta para a mão depois de beber. O caldo morto quebra o frasco de vidro.
- O **Triângulo das Bermudas**, um mar escuro e fundo, onde a bússola e o mapa giram, caem raios com céu limpo e a correnteza leva os barcos até a **nau perdida** (`/locate structure magi:lost_ship`). Ao lado dela, uma fossa desce até o ninho do dragão d'água, com a pedra da oferta e o ovo, e até a gruta da mãe das marés. O junco marcado da cabine, entregue a uma sereia, vale a lágrima de mar.
- O **cristal abissal**, que cresce como a ametista. Com diamante e ametista, vira a gema das ferramentas e da armadura abissais: força de diamante e durabilidade de netherita. Com as quatro peças, tudo se quebra debaixo d'água como fora dela. O **visor** se junta ao capacete: água clara e visão noturna sem fim, e a tecla V o levanta.
- A **madeira naufragada**, tirada da nau, com todos os blocos, placa e barco. A varinha dela puxa o inimigo. O canhão, a rede e o globo são enfeites. O frasco de fôlego longo respira por 10 minutos.
- A coruja só aceita ser domesticada por quem tem um Poste do Correio em casa, ou perto dela.
- Três madeiras novas, com todos os blocos, placas, barcos e a árvore de cada uma, que nasce da muda: a das fadas, a antiga e a do salgueiro-sangrento, que dá seiva. As varinhas delas tiram o dano de queda, jogam o inimigo longe e roubam vida.
- As plantas, cada uma no seu lugar do mundo. Algumas só crescem à noite, e a erva-do-trovão só se colhe na chuva.
- As fogueiras de seis cores, cada uma com a sua ajuda, o pilão e os frascos. O slime dá um frasco de elixir por dia, com um frasco vazio numa mão e uma enxada na outra.

![Os minérios, as madeiras, as plantas, as fogueiras, as armaduras e os cajados](art/bosque_no_jogo.png)

![A árvore antiga, a vila das fadas, o bosque, o lago fundo, as placas e os barcos](art/bosque_no_mundo.png)

![A Floresta Mal-Assombrada, o cemitério, o castelo e o altar do Véu](art/assombrada_no_jogo.png)

![O Recife das Marés, os coqueiros e o santuário submerso](art/recife_no_jogo.png)

![O Triângulo das Bermudas, a nau perdida, a fossa, o ninho e a gruta](art/triangulo_no_jogo.png)

![As varinhas com cada fio, a fusão, o Livro de Receitas e uma página solta](art/varinhas_e_livros.png)

![As páginas dos livros de plantas, criaturas, poções e magias](art/livros_no_jogo.png)

![A torre rachada, por fora e por dentro](art/torre_no_jogo.png)

![O suco no caldeirão: misturando, pronto e o caldo morto](art/suco_no_caldeirao.png)

![O golem: dormindo, acordando, batendo, arremessando, dando o token e caindo](art/golem_no_jogo.png)

![O suco, as criaturas e as plantas](art/leva_1_no_jogo.png)

![Os coelhos nas quatro luas, de dia e de noite](art/coelhos_no_jogo.png)

![As criaturas](art/criaturas_no_jogo.png)

![A vaca-do-sol: de dia, tosquiada e de noite](art/vaca_do_sol_no_jogo.png)

![As armaduras](art/armaduras_no_jogo.png)

![As armas](art/armas_no_jogo.png)

Algumas peças ainda não existem, e um item do Minecraft fica no lugar delas:

| Peça do Magi | Por enquanto |
|---|---|
| Osso pálido, para um suco com mais mana | O osso comum |
| Escolher a ordem das três maestrias | Sempre Magia, Poções e Transmutação |
| Montar a varinha no altar | Bancada, na diagonal: tábua, fio e núcleo |
| Castelo, o outro lugar da lasca de altar | Só a torre tem. O fragmento de ametista também conserta o altar |
| O que se faz com o token, a lasca de núcleo e a pedra reforçada | Ainda sem uso |
| A página no livro, para aprender um feitiço no altar | Ainda não é pedida: bastam o nível e o catalisador |
| Relíquias marcadas no livro de criaturas | Vêm com a transmutação |
| A coruja que leva o correio, e a criatura no pote de captura | O Poste do Correio só serve para domesticar a coruja, e o pote é só decoração |
| Poções com as plantas, os pós e a seiva sangrenta | Ainda não há receita |
| Ninhos, toca e fossa | Ainda não há: dragões, as duas mães, a aranha e o monstro da fossa só aparecem por ovo ou comando |
| Erva-do-trovão, flor-de-geada e lótus-abissal, nas ofertas aos dragões | Uma coisa só: barra de cobre, bacalhau e alga |
| Lagoa dos sapos | As lagoas do bosque, o pântano e o manguezal |
| Encosta da Caldeira | Deltas de basalto, no Nether: musgo-de-brasa e veio de brasa |
| A lágrima de mar, o pagamento da sereia por um favor | Só no modo criativo: o favor vem com a nau do Triângulo das Bermudas |
| Voz do corvo | A do papagaio, mais grave |

## Achar o bosque

O Bosque das Criaturas nasce sozinho, entre a floresta e a floresta de bétulas. Num mundo que já existe, só aparece em terras ainda não visitadas. Com os comandos ligados:

| Comando | O que acha |
|---|---|
| `/locate biome magi:creatures_grove` | O bosque |
| `/locate structure magi:ancient_tree` | A árvore antiga, casa dos elfos |
| `/locate structure magi:fairy_village` | A vila das fadas |
| `/locate structure magi:cracked_tower` | A torre rachada |
| `/locate biome magi:tide_reef` | O Recife das Marés |
| `/locate structure magi:sunken_sanctuary` | O santuário submerso |
| `/locate biome magi:bermuda_triangle` | O Triângulo das Bermudas |
| `/locate structure magi:lost_ship` | A nau perdida, a fossa, o ninho e a gruta |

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
| `./gradlew runClientSelfTest` | Abre o jogo, joga sozinho, tira fotos e fecha. O log termina com `SELF TEST PASSED`. Com `-Planguage=pt_br`, em português. Com `-Ppart=spells`, `-Ppart=life`, `-Ppart=brew`, `-Ppart=golem` ou `-Ppart=wand`, só uma parte, e elas podem rodar juntas. As criaturas estão em `grove`, `field`, `haunted`, `sea` e `fire`; as armaduras, em `gear`, e as armas, em `arms`; a vaca-do-sol, em `sun`; os minérios, madeiras e plantas, em `nature`; os quatro livros, em `books`. Com `-Ppart=tower`, sempre à parte, procura torres num mundo comum, com `-Ppart=wilds`, os minérios e as plantas, e com `-Ppart=land`, o bosque, a árvore antiga, a vila das fadas e o lago fundo. Com `-Ppart=abyss`, as peças do Triângulo, e com `-Ppart=triangle`, à parte, o lugar |

Para jogar fora daqui, ponha os dois mods na pasta `mods`: o Magi e a jAPI.
