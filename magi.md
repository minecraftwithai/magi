# Magi

Minecraft **1.20.1**, Forge. Usa a **jAPI**, que cuida de níveis, pontos, árvore, barra, reservas, pilha, formas e regras do mundo. Aqui fica só o que é do Magi: os nomes, os números, os itens, as criaturas e o que cada poder faz.

O jogador vira bruxo e sobe três maestrias. As três continuam existindo ao mesmo tempo. O que muda é o teto de cada uma e quantos poderes cabem preparados ao mesmo tempo.

## As três contas

| Maestria | Sobe quando | Custo para usar | Não gasta |
|---|---|---|---|
| Magia | Lança feitiço. A mesma magia, repetida sem parar, rende menos experiência. | **Mana** | Ingrediente e essência |
| Poções | Prepara, bebe ou arremessa poção sua. | **Itens** no caldeirão | Mana e essência |
| Transmutação | Completa impressões e usa formas comuns. A especialidade dá um pouco de experiência por noite, não por segundo parado. | **Essência** nas formas comuns | A especialidade não gasta essência. Ela é parte do bruxo. |

Posição escolhida no suco, trocável depois no altar:

- Principal: teto 20
- Secundária: teto 14
- Terciária: teto 7

O nível já ganho fica guardado. Se Magia estava em 18 e passa a ser terciária, ela age como 7 até voltar a uma posição mais alta.

### Pontos no Magi

- Cada nível dá **1 ponto**: 20, 14 ou 7 no teto.
- Aprender pede o nível, a página no livro e o **catalisador**, que some.
- Preparar gasta ponto e só acontece no altar.
- Recolher um poder: uma vez por dia de Minecraft, no altar.
- Trocar qual maestria é a principal pede uma lágrima de unicórnio.
- Magia tem **oito espaços** na varinha. Eles são um limite além dos pontos. Aprimoramento e magia de custo 0 não ocupam espaço.
- Poções e Transmutação têm árvore e pontos próprios, e não ocupam os oito espaços. A especialidade não ocupa espaço de forma.

Encolher existe na magia e na poção. Uma não risca a outra: quem prepara as duas gastou um ponto de cada maestria no mesmo desejo. É essa a escolha.

### Do nível 1 ao primeiro poder

O suco deixa as três maestrias no nível 1. O primeiro poder de cada uma vem um pouco depois, e o caminho até lá é este:

| Maestria | O que dá a primeira experiência |
|---|---|
| Magia | Consertar o altar da torre, montar a primeira varinha e ver um feitiço (uma página nova no livro) |
| Poções | Ferver receitas vanilla no caldeirão |
| Transmutação | Observar uma criatura nova de perto (uma página nova no livro). A mesa de coleta só entra no nível 3 |

### Na mão e na tela

A varinha na mão mostra as oito magias preparadas e a mana. Cima e baixo trocam a que está ativa. O botão direito com a varinha, ou a tecla R, usa. Não há roda.

O altar abre a árvore, com uma aba para cada maestria. As cores são amarelo (aberto), verde (preparado), branco (aprendido) e cinza (lacrado).

## Mana, essência e o que a especialidade não paga

**Mana.** Reserva = 30 + (nível de Magia × 10). No teto 20 são 230. No teto 7 são 100.

- Fora de combate: 1 por segundo
- Em combate: 1 a cada 4 segundos
- Fogueira sua, acesa: 2 por segundo
- Altar seu: 4 por segundo

Vale a maior das fontes, elas não somam. O cavalo-marinho no ombro e o cristal de seiva aumentam a que estiver valendo.

**Essência.** Cada espécie tem a própria carga. A mesa de coleta fixa a impressão. A poção não faz isso.

- Contato vivo (observar de perto, ser atingido, domesticar, dormir ao lado ou cumprir o rito curto): impressão completa, 3 cargas, forma e hábitos.
- Relíquia (um drop na mesa): impressão pela metade, 1 carga, aparência e um único traço.
- Entrar numa forma comum gasta 1 carga. Continuar nela gasta mais 1 a cada 10 minutos. Sem carga, o corpo volta ao bruxo.
- Carga volta com novo contato vivo, ou com outra relíquia na mesa.

**Especialidade.** Uma só. Libera quando Transmutação chega a 5, com o catalisador daquela linha. Forma, passivas e hábitos da especialidade **não gastam essência** e não ocupam espaço de forma. As outras formas continuam gastando. Trocar de especialidade pede lágrima de unicórnio e só pode acontecer de novo depois de 7 dias de Minecraft.

Formas comuns preparadas, além da especialidade: 2 no teto 7, 4 no teto 14, 6 no teto 20.

## O mesmo desejo, contas diferentes

| Desejo | Magia | Poção | Transmutação |
|---|---|---|---|
| Ficar pequeno | Feitiço curto, mana, ponto de Magia | Frasco longo, dá para outra pessoa, ponto de Poções | Elfo é pequeno o tempo todo e abre mão de parte da vida |
| Voar | Nuvem só segura a queda. Fumaça é voo curto, frágil, das trevas. | Asas por poucos minutos, com fôlego | Fada plana enquanto segura o voo e esquenta. Dragão plana rápido e sobe pouco. |
| Água | Bolha de ar e jato | Corpo de meio-peixe por um tempo | Peixe respira na água o tempo todo e anda pior na terra seca |
| Fogo | Bola de fogo; lava só como aprimoramento | Beber resistência feita com escama | Dragão de fogo não queima, e isso não gasta essência |
| Ficar grande | Não há feitiço disso | Poção do gigante | Golem é forte e lento, sem virar um prédio |

Vassoura, grifo e capa ficam de fora dessa tabela de propósito. São item e criatura, não um quarto jeito de gastar ponto de maestria.

## Virar bruxo

No caldeirão, com a **colher de madeira** (tigela + graveto; existe antes de ser bruxo):

- Dedo de bruxa (a bruxa do pântano, a do próprio Minecraft, também solta)
- Rabo de coelho-lunar
- Pena de corvo (cai no chão perto dos ninhos; não precisa matar)
- Pé de sapo-de-bruxa
- Osso (osso pálido da ilha no lugar do osso comum deixa a reserva de mana em +20 para sempre)
- Rosa (papoula serve; rosa-de-bruxa deixa o primeiro nível de Magia já em 2)
- Açúcar

O caldeirão fica cheio de água, com fogo embaixo. Os ingredientes entram em qualquer ordem; um errado ou repetido vira caldo morto. Três mexidas terminam, e um frasco vazio pega o suco: um por caldeirão.

Beber o suco torna o jogador bruxo e pede a ordem das três maestrias. Não há como ter teto 20 nas três. Deixar de ser bruxo pede o altar e uma lágrima de unicórnio; os livros continuam escritos, os níveis ficam adormecidos até beber de novo.

## Itens de ofício

### Varinha

O bruxo usa uma de cada vez. Montada na bancada: um **núcleo**, uma tábua e um fio. Para melhorar, funde-se com outra varinha na bigorna de mármore.

A tábua escolhe a madeira. Cada uma das 11 madeiras do jogo dá à varinha um cabo próprio e um jeito pequeno, que só vale para o bruxo e com ela na mão. A força continua sendo do núcleo.

| Madeira | Cabo | O jeito dela |
|---|---|---|
| Carvalho | Bolota | +10 de mana máxima |
| Abeto | Lobo | Seus lobos a até 16 blocos mordem com +1 de dano |
| Bétula | Curva | O feitiço atirado faz uma curva leve na direção do alvo |
| Selva | Papagaio | Um papagaio avisa, do lado do monstro, quando um chega a 12 blocos. Espera 10 segundos entre os avisos |
| Acácia | Espinhos | Quem bate de perto leva 1 de dano. Não vale para magia nem explosão |
| Carvalho-escuro | Corvo | À noite, os feitiços alcançam 10% mais longe |
| Mangue | Raízes | Você é empurrado 30% menos |
| Cerejeira | Flor | Os feitiços que duram, duram 10% mais |
| Bambu | Panda | A espera dos feitiços é 5% menor |
| Carmesim | Hoglin | Os feitiços empurram 25% mais |
| Distorcida | Tentáculo | Levantar itens alcança 2 blocos a mais |
| Das fadas | Asas e flor | Você não toma dano de queda |
| Antiga | Folha e cristal verde | O feitiço atirado joga longe o inimigo que acerta |
| Salgueiro-sangrento | Garra com uma gota de sangue | Ao ferir um inimigo com um feitiço, você recupera um quarto do dano, no mínimo meio coração |
| Sombria | Galho torto com uma luz azul presa | Quem é atingido por um feitiço brilha por 5 segundos, mesmo no escuro e atrás de paredes |
| Coqueiro | Tronco claro em anéis, punho de palha trançada | Funciona debaixo d'água: a água não apaga nem freia o fogo, e o empurrão dela vale 1,5 vez |
| Naufragada | Tábua cinza-azulada, punho de corda | O feitiço atirado e o empurrão puxam o inimigo até você, em vez de afastar |

Com uma varinha em cada mão, vale a da mão principal.

As seis últimas são as madeiras do mod: a das fadas, a antiga, a do salgueiro-sangrento, a sombria, a do coqueiro e a naufragada. Cada uma tem tronco, tábuas, escada, laje, cerca, portão, porta, alçapão, placa, botão, folhas e muda. As duas primeiras crescem no Bosque das Criaturas, a sombria na Floresta Mal-Assombrada, o salgueiro no cemitério ou da muda, e o coqueiro na areia do Recife das Marés. A naufragada não tem árvore, folhas nem muda: só se tira da nau do Triângulo. A muda do coqueiro é o próprio **coco**: maduro, colhe-se com a mão e cresce outro. Ele é comida, e no pilão vira dois cocos abertos, que enchem mais. Os nomes ainda podem mudar.

O núcleo muda a aura e a **sintonia**, de 1 a 50.

| Núcleo | Sintonia | Aura | De onde vem |
|---|---|---|---|
| Galho do bosque | 1–10 | Verde | Cai das folhas das árvores do bosque. Primeira varinha |
| Osso pálido | 11–20 | Branca | Esqueleto da ilha |
| Presa de basilisco | 21–30 | Violeta | Basilisco, uma por criatura |
| Núcleo de golem | 31–40 | Âmbar | Golem, ou o baú do castelo |
| Coração de dragão | 41–50 | Cor do elemento | Um coração, um dragão |

**A sintonia sobe com o uso.** A varinha nova começa no menor número do núcleo e vai até o maior. Só conta feitiço que fez efeito; lançar no vazio não conta. Cada ponto pede:

| Núcleo | Feitiços por ponto |
|---|---|
| Galho do bosque | 20 |
| Osso pálido | 30 |
| Presa de basilisco | 40 |
| Núcleo de golem | 50 |
| Coração de dragão | 60 |

No 50 a magia fica 25% mais forte e custa 15% mais mana, crescendo aos poucos desde o 1. Mais forte é mais dano, mais tempo nos feitiços que duram e mais impulso ao levantar. A sintonia não substitui o nível. Uma varinha 50 com Magia no teto 7 continua sem os feitiços de nível 8 ou mais.

O **fio** cuida de como a mana passa pela varinha. Ele aparece enrolado logo acima do cabo.

| Fio | 8 em volta | No meio | O que muda |
|---|---|---|---|
| Linha comum | – | – | Nada |
| Fio lunar | Linha comum | Rabo de coelho-lunar | À noite, a mana volta 20% mais rápido |
| Novelo de teia | Teia grossa | Bola de slime | Quem é atingido por um feitiço fica lento por 1 segundo |
| Mecha de unicórnio | Pelo de unicórnio | Barra de ouro | Os feitiços custam 10% menos mana |
| Seda real | Fio dourado | Carretel vazio | Um em cada 8 feitiços sai de graça, e a sintonia sobe 25% mais rápido |

Fora a linha comum, todo fio de varinha é feito na bancada: 8 fios soltos em volta de um item. O carretel vazio leva 2 tábuas, 1 graveto e 2 pepitas de ouro. Teia grossa, pelo de unicórnio e fio dourado são a linha do Minecraft em outras cores.

Para juntar 8 sem cansar: cada aranha gigante solta de 3 a 4 fios dourados, e cada unicórnio dá 2 pelos por dia de Minecraft quando é escovado.

**Fundir varinhas.** Na bigorna de mármore, duas varinhas viram uma só, sempre com o melhor de cada:

- **Madeira:** a da varinha no espaço "Fica". A do espaço "Some" é gasta. Para mudar o visual, basta trocar as duas de lugar.
- **Núcleo:** o de maior sintonia, com todo o progresso dele.
- **Fio:** o mais evoluído, na ordem da tabela, da linha comum à seda real.
- **Sobras:** o outro núcleo e o outro fio voltam para o bruxo. O núcleo que volta perde a sintonia que tinha.

É assim que se troca de madeira, de núcleo ou de fio: monta-se uma varinha simples com a peça nova e funde-se com a antiga. O coração de dragão também passa.

A tela mostra a varinha pronta, com a sintonia e o fio, antes de fundir. A fusão só acontece quando o resultado é retirado; fechar a tela antes devolve as duas.

**Bigorna de mármore.** Feita como a do Minecraft: três blocos de mármore em cima, uma barra de ouro no meio e três embaixo. Não cai, não se gasta e não pede experiência. Só funde varinhas.

### Cajado de cristal

Uma arma à parte, que não é varinha: por enquanto só atira o poder do seu elemento. São seis, um para cada veio, com o cristal lapidado preso numa garra de ferro. Todos usam o mesmo **cabo reforçado**, preto, feito de 2 ferros, tinta de polvo e azeviche.

Só um bruxo usa. Cada tiro gasta 8 de mana e espera 1 segundo. Aguenta 500 tiros.

| Cajado | Dano | Alcance | O que o tiro faz |
|---|---|---|---|
| Seiva | 3 | 20 blocos | Prende no lugar por 2 segundos |
| Brasa | 4 | 20 blocos | Queima por 4 segundos e põe fogo onde bate |
| Geada | 4 | 20 blocos | Deixa lento por 4 segundos |
| Tempestade | 5 | 28 blocos | É o mais rápido e o que vai mais longe |
| Maré | 3 | 22 blocos | Empurra e apaga fogo |
| Véu | 4 | 22 blocos | Definha por 4 segundos |

**Para mais tarde:** fundir o cajado com a varinha, e inventar mais magias de cada elemento para o jogador escolher.

### Armadura de cristal

Seis, uma de cada veio, no feitio da de diamante e com a defesa da de ferro. Cada peça ajuda 5%; o conjunto, 20%.

| Armadura | Em que ajuda |
|---|---|
| Seiva | Fora de combate, a mana volta mais rápido |
| Brasa | O Fogo e o cajado de brasa gastam menos mana |
| Geada | O gelo gasta menos mana |
| Tempestade | O raio chega mais longe |
| Maré | A Água e a Respiração gastam menos mana |
| Véu | As trevas gastam menos mana |

### Vassoura

Um núcleo, dois gravetos e trigo. O núcleo é o mesmo tipo de peça da varinha, em escala menor: galho do bosque, pena de grifo ou crista do dragão do raio. Gasta **fôlego de voo**, não mana e não essência. O fôlego volta no chão. Sintonia alta deixa a vassoura mais rápida e mais faminta. Não plana parada para sempre.

### Altar dos bruxos

A primeira torre já traz um altar rachado. Consertá-lo pede **três lascas de altar**, espalhadas pela própria torre, e é o que permite preparar poderes. Um segundo altar, em casa, só depois do nível 8 de Magia: pedra reforçada, núcleo de golem e livro de magias. Preparar, recolher ponto e lacrar trevas acontecem no altar. O Véu abre em outro, o **altar do Véu**, que só existe na floresta mal-assombrada.

### Mesa de coleta de essência

Pedra, frasco de elixir e osso. Uso a partir de Transmutação 3. Não ferve poção. Só fixa impressão.

Ela também **engarrafa uma carga** de uma espécie com impressão completa, num frasco vazio. Essa carga em item é o catalisador da Invocação e entra em Gerar ovos.

### Caldeirão, colher e pilão

- **Caldeirão:** o do Minecraft, com fogo embaixo (fogueira, fogo ou bloco de magma).
- **Colher de madeira:** tigela e graveto. Mexe o caldeirão e joga fora o caldo morto.
- **Pilão:** tigela, pedra e graveto. Vai na bancada com o que se quer moer, e não se gasta. Mói cristal bruto, pedra preciosa, lasca de núcleo, pepita de ouro, dente e chifre.

### Potes, frascos e ferramentas

| Item | Como faz | Para que serve |
|---|---|---|
| Frasco de concha | Frasco de vidro + concha | Serve no caldeirão como o frasco de vidro. O caldo morto quebra o vidro; a concha aguenta, limpa o caldeirão e fica inteira. Depois de beber, ela volta |
| Pote de captura | 5 vidros + tábua | Ingrediente da poção de captura; volta vazio ao soltar o mob |
| Rede | 5 fios + 2 gravetos | De arremessar. Prende por 5 segundos um bicho pequeno da água: peixe, lula, axolote, tartaruga, cavalo-marinho, caranguejo ou enguia. Preso, ele não anda nem ataca, e o peixe pode ser recolhido vivo. Não prende sereia, guardião nem chefe. A enguia explode se morrer presa |
| Clava do ogro | Clava quebrada + osso enorme | 10 de dano, lenta e pesada, empurra longe, 600 usos. Segurar por 1 segundo carrega o golpe: no chão, 8 de dano e joga para cima todos a até 4 blocos. Espera de 4 segundos |
| Adaga venenosa | Adaga de pedra + presa de aranha | 3 de dano, rápida, 250 usos. Envenena por 4 segundos |
| Escudo de presas | Escudo + 2 presas de javali | Quem bate de perto em quem defende leva 3 de volta. 450 usos |
| Lança de cobra | Presa de cobra + 2 gravetos | 6 de dano, 350 usos. Alcança 1 bloco a mais, bate mais devagar que a espada e envenena por 3 segundos |
| Luvas da aranha | 2 presas de aranha + couro + fio dourado | Na mão, escalam paredes. 6 de dano, igual à espada de ferro, 400 usos |
| Escudo do gigante | Couro gigante + escudo + 2 ossos | 2.000 usos, e machado não derruba a defesa. Quem defende anda 40% mais devagar |
| Flecha de grifo (8) | Pena de grifo + 8 flechas | Voa reto por 6 segundos, sem cair |
| Flecha fantasma (4) | Ectoplasma + 4 flechas | Atravessa escudo e uma parede de 1 bloco |
| Estilingue | Pele de rato + galho do bosque + linha | Arma fraca de começo de jogo. Atira pedrinhas: 3 de dano, 130 usos |
| Capuz do lobo | Pelo de lobisomem | Na cabeça, defesa de couro. De noite corre 15% mais; na lua cheia, bate com 3 a mais |
| Frasco de chifre | Pó de chifre + frasco de elixir | Limpa todos os efeitos e enche a vida, uma vez. O preço é o bosque |

### Livros

Páginas enchem sozinhas quando o jogador vê a coisa de verdade, com o livro na mochila. Não precisa ser bruxo. O que foi escrito é do jogador: não se perde com a morte, e outro exemplar do livro mostra o mesmo. O que falta aparece como sombra. Cada livro começa com um livro comum e um item:

| Livro | Item para fazer |
|---|---|
| Plantas | Qualquer flor do mod |
| Criaturas | Pena de corvo |
| Poções | Cogumelo-de-elixir |
| Magias | Página solta |

- **Plantas:** a flor vista no mundo, a até 8 blocos. Sem a página, a muda não pega. As mudas de árvore pegam sempre.
- **Criaturas:** o mob visto de perto, a até 16 blocos e sem parede no meio. A página diz se é hostil, neutro ou manso, e o que ele deixa ou dá. Qual drop é relíquia entra com a transmutação.
- **Poções:** a receita aprendida, ou o frasco na mochila. Sem estar preparada, o caldeirão devolve um caldo morto.
- **Magias:** o feitiço visto (feiticeiro, página de torre, dragão) ou aprendido no altar. Sem catalisador no altar, a página não vira magia usável.

### Livro de Receitas e páginas soltas

O **Livro de Receitas** ensina a preparar. São cinco volumes, achados em baús, cada um de uma cor. Ler um volume passa as receitas dele para o livro de poções.

| Volume | Cor | O que ensina | Onde |
|---|---|---|---|
| I | Verde | Suco, colher, primeira varinha e altar | Uma em cada quatro casas de vila com baú. Também se faz com um livro comum e um dedo de bruxa |
| II | Azul | Poções de nível 3 a 5 | Torre rachada, minas abandonadas |
| III | Vinho | Poções de nível 6 a 9 | Templos, navios afundados |
| IV | Roxo | Poções de nível 10 a 13 | Fortaleza do Nether, mansão |
| V | Preto e ouro | Poções de nível 14 em diante e a sinistra | Castelo, cidade antiga |

Um volume só entra nos baús quando as poções dele existirem. Antes disso, só no modo criativo, com a abertura escrita.

A **página solta** explica um feitiço: o que faz, o nível e o catalisador. Quem ensina é o altar. Ler não gasta a página. Cada feitiço tem a sua, e ela só entra nos baús quando ele existir. Hoje a torre tem as de Levantar itens, Repulsão, Fogo e Respiração, e dois segredos: o guardião e a rosa. A cor diz o tipo:

| Cor | Feitiços |
|---|---|
| Laranja | Fogo e explosão |
| Azul | Água e respiração |
| Azul-claro | Gelo |
| Amarela | Raio, vento e tempo |
| Verde | Criaturas e tamanho |
| Roxa | Força, espectro, proteção e teletransporte |
| Preta e vinho | Trevas: fumaça, sangue e morte |
| Creme e dourada | Nenhum: conta um segredo do mundo |

### Fogueira colorida

Corante numa fogueira acesa troca a cor, e o laranja devolve a comum. Também se faz na bancada, com a fogueira e o corante. Uma área de 8 blocos, um efeito. Duas da mesma cor não somam.

| Cor | Efeito |
|---|---|
| Branca | A mana volta duas vezes mais rápido |
| Azul | Assa a comida duas vezes mais rápido |
| Vermelha | Meio coração a cada 3 segundos |
| Preta | Fantasma não agarra quem está na luz |
| Verde | Planta do mod avança um estágio por noite |
| Amarela | Luz de tocha, sem efeito mágico |

### Correio, pó e capa

- **Correio:** junco-de-correio + pena de corvo. Marca um pouso. Sem um em casa (ou perto da coruja), ela não aceita ser domesticada. A coruja leva um stack, devagar, e pode ser derrubada no caminho. Não teleporta gente.
- **Pó de teletransporte:** pó limpo, pérola do ender e redstone. Rende dois marcos. É um marco no chão. A magia só salta entre pós **seus**. A distância puxa mais mana. O pó sozinho não transporta.
- **Capa de invisibilidade:** 4 couros raros + 1 ectoplasma espesso. Agachar some com o bruxo para mobs distantes. Atacar, levar dano ou ficar perto demais quebra o efeito.

### Armaduras que pagam a raridade

- **Couro raro:** tosa da vaca-do-sol, 2 por vez, só com a tesoura de ouro reforçado. Serve para a capa de invisibilidade. Mais tarde, serve também para os [anéis](#anéis).
- **Pele de cobra:** quatro peças, entre o ferro e o diamante. Com as quatro, o veneno dura a metade. A defesa do conjunto é 17 (capacete 2, peitoral 7, calça 6, botas 2; o ferro dá 15 e o diamante, 20), com resistência 1 por peça. O peitoral aguenta 352 golpes (ferro 240, diamante 528). A receita é a das armaduras do jogo, com pele de cobra. Vestida, tem escamas em relevo na cabeça, nas costas e nos ombros, só visuais. A pele vem na cor da cobra (verde, areia, preta e vermelha, azul e dourada), e a peça sai na cor das peles usadas; misturar cores dá a verde. A cor é só visual: os números são os mesmos, e qualquer cor serve nas outras receitas.
- **Presa de cobra:** espada, picareta, machado, pá e enxada, também entre o ferro e o diamante: 500 usos, velocidade 7 e 6,5 de dano na espada. A picareta quebra o mesmo que a de ferro, então não pega obsidiana. A receita tem a forma das ferramentas do jogo, com presa de cobra no lugar do minério e pele de cobra no lugar do graveto. A lâmina é sempre clara, e o cabo sai na cor da pele usada; misturar cores dá a verde. A cor é só visual. Elas não envenenam; isso é do basilisco. A exceção é a lança de cobra, com um veneno mais curto que o dele.
- **Pele de enguia:** quatro peças com os mesmos números da pele de cobra: defesa 17 (2, 7, 6, 2), resistência 1 por peça, peitoral de 352 golpes. O que muda é a água. Cada peça vestida dá 10% de velocidade ao nadar e 30 segundos de fôlego. Com as quatro, são 40% a mais e 2 minutos e 15 segundos, contra os 15 segundos de sempre. Em terra não faz nada. Vestida, a armadura tem escamas em relevo: espinhos e placas na cabeça e nas costas, barbatanas nos lados do capacete e placas nos ombros. São só visuais.
- **Dente de enguia:** espada, picareta, machado, pá e enxada, com os mesmos números das de presa de cobra. Não perdem velocidade debaixo d'água. A receita tem a forma das ferramentas do jogo, com dente de enguia no lugar do minério e pele de enguia no lugar do graveto. A lâmina é sempre clara, e o cabo sai na cor da pele usada. A pele vem na cor da enguia (azul, violeta, vermelha, abissal), e a armadura também sai nessa cor; misturar cores dá a azul. A cor é só visual.
- **Ouro reforçado:** 1 barra de ouro e 2 pós de brasa na bancada dão 1 barra de ouro reforçado. Nove barras fazem um bloco, e o bloco volta a ser nove barras. O bloco serve de base para o sinalizador, pede picareta de ferro e não queima na lava.
- **Tesoura de ouro reforçado:** 2 barras, na forma da tesoura do jogo. 500 usos (a comum tem 238), não queima na lava e se conserta com a mesma barra. Faz tudo o que a comum faz, e cada ovelha dá 1 lã a mais. Só ela tosa a vaca-do-sol.
- **Pele de salamandra:** quatro peças com os números do diamante: defesa 20 (capacete 3, peitoral 8, calça 6, botas 3), resistência 2 por peça, peitoral de 528 golpes. A receita tem a forma das armaduras do jogo, com pele de salamandra, e 1 barra de ouro reforçado no espaço vazio do meio. Cada peça vestida corta 20% do dano de fogo e lava. Com as quatro, o fogo e a lava não machucam: dá para nadar na lava como na água e enxergar dentro dela. Vestida, a armadura tem olhos e plumas de fogo no capacete, crista na cabeça e nas costas e ombreiras de ouro. São só visuais.
- **Ferramentas de salamandra:** espada, picareta, machado, pá e enxada, com os mesmos números das de presa de cobra. O que elas quebram já sai assado, se a fornalha assar aquilo: minério vira barra, tronco vira carvão vegetal. Agachado, a coisa sai do jeito normal. A espada põe fogo no mob, e a carne dele já cai assada. A receita tem a forma das ferramentas do jogo, com ouro reforçado no lugar do minério e pele de salamandra no lugar do graveto. A lâmina é sempre de ouro, e o cabo sai na cor da pele usada. A pele vem na cor da salamandra (brasa, alma, carmesim, distorcida), e a armadura também sai nessa cor; misturar cores dá a de brasa. A cor é só visual.
- **Pele de basilisco:** quatro peças com os números do diamante: defesa 20 (capacete 3, peitoral 8, calça 6, botas 3), resistência 2 por peça, peitoral de 528 golpes. O conjunto é imune a veneno. Cada peça se faz com 1 pele e a mesma peça de ferro, que guarda os encantamentos. Vestida, tem chifres e placas em relevo, só visuais. Pele é épica; um basilisco não veste um servidor inteiro.
- **Ferramentas de basilisco:** espada, picareta, machado, pá e enxada. Cada uma pede 1 presa de basilisco, a mesma ferramenta de ferro e 1 pele, e guarda os encantamentos do ferro. 1.200 usos, velocidade 8 e 7 de dano na espada. Pegam obsidiana. Quem apanha delas fica envenenado por 5 segundos.
- **Pele e escamas de dragão:** quatro escamas do mesmo elemento na bancada, em quadrado, viram uma pele de dragão. Cada peça pede duas peles do mesmo elemento, uma de cada lado da mesma peça de diamante, que guarda os encantamentos. O coração não entra na armadura; ele é varinha, especialidade ou aprimoramento.
  - Fogo: não queima
  - Gelo: não congela; quem bate de perto fica lento por 2 segundos
  - Raio: raio não acerta; quem bate toma um estalo de 2 de dano
  - Água: respiração e passo fundo enquanto o conjunto está completo
  - A defesa é a do diamante, com a resistência e a durabilidade da netherita: defesa 20 (capacete 3, peitoral 8, calça 6, botas 3), resistência 3 por peça, peitoral de 592 golpes (diamante 528, netherita 592). Vestida, tem em relevo o que cada dragão tem: chifres e placas de pedra no fogo, cristais no gelo, crista dourada no raio, pérola, chifres e barbatanas na água. São só visuais.
- **Ferramentas de dragão:** espada, picareta, machado, pá e enxada, uma família por elemento. A receita tem a forma das ferramentas do jogo, com escama de dragão no lugar do minério e pele de dragão no lugar do graveto, tudo do mesmo elemento. Os números ficam entre o diamante e a netherita: 1.800 usos, velocidade 8 e 7,5 de dano na espada (diamante 1.561, 8 e 7; netherita 2.031, 9 e 8). Pegam obsidiana, como as de diamante. Só a espada tem efeito: a de fogo queima por 4 segundos, a de gelo deixa lento por 2, a do raio dá 4 a mais a cada quinto golpe, e a d'água dá 2 a mais em quem está molhado. A lâmina é clara e discreta, só puxando para o tom do dragão, e o cabo sai na cor da pele.
- **Cristal de veio:** quatro peças, no feitio das de diamante, na cor do veio e com o símbolo dele no peito, defesa de ferro, para quem ainda não tem escama de dragão. O bônus é o mesmo desconto da escola do cristal, e não soma com a varinha.
- **Ferramentas de cristal:** espada, picareta, machado, pá e enxada de cada um dos seis veios, com os mesmos números das de presa de cobra: 500 usos, velocidade 7 e 6,5 de dano na espada. A picareta quebra o mesmo que a de ferro, então não pega obsidiana. A receita é a das ferramentas do jogo, com cristal lapidado e graveto comum. Por enquanto são itens comuns: entre um veio e outro, só muda a cor. O azeviche não vira ferramenta.
  - **Para mais tarde:** um item diferente e só dele para cada um dos seis veios.
- **Gema abissal:** 1 diamante no meio, 2 lascas de cristal abissal em cima e embaixo e 2 lascas de ametista dos lados. Com ela se fazem as ferramentas, no cabo reforçado (o preto, com azeviche), e a armadura, nas formas do jogo. A força é a do diamante: mesma velocidade, mesmo dano e defesa 20, com resistência 2 por peça. A durabilidade é a da netherita: 2.031 usos nas ferramentas e 592 golpes no peitoral.
  - **Armadura abissal:** metade azul, metade roxa. Com as quatro peças, tudo se quebra debaixo d'água no mesmo tempo que fora dela, também sem os pés no chão. Não soma com o encantamento que faz parecido.
  - **Visor abissal:** 2 lascas de cristal abissal e 3 vidros. Na bancada, ele se junta ao capacete abissal, que guarda os encantamentos e o desgaste. Abaixado, a água fica clara e a visão noturna não acaba. A tecla V levanta e abaixa.

A capa de invisibilidade é vestida no lugar do peitoral. Agachar some com o bruxo para mobs a mais de 3 blocos. Bater em alguém ou ser achado desfaz por 5 segundos. Na bancada: couro raro, ectoplasma espesso e couro raro na fileira de cima, e um couro raro em cada ponta da fileira de baixo.

### Anéis

**Ideia anotada, ainda sem desenho e fora do jogo.** Ocupa o lugar da armadura de couro raro. Os números podem mudar.

O jogador usa até **dois anéis** ao mesmo tempo, em espaços próprios do personagem. Esses espaços vêm do mod Curios, que na 1.20.1 faz o papel do antigo Baubles; quem joga o Magi passa a precisar dele. A base de todo anel é couro raro e ouro reforçado.

**Anel do Poder:** guarda uma armadura completa, para levar várias sem encher a mochila: a da lava, a da água, a da briga.

- No dedo, uma tecla troca a armadura do corpo pela guardada. Na mão, um clique faz o mesmo. Vazio, ele só guarda a que está vestida.
- A pedra fica na cor da armadura guardada, e o nome dela aparece na descrição.
- Encantamento, nome e desgaste ficam como estavam. Lá dentro a armadura não gasta.
- Espera de 5 segundos entre uma troca e outra.
- Ao morrer, cai com a armadura dentro. Não queima na lava.
- Peça com a maldição do ligamento não sai do corpo.
- Uma armadura por anel. Pede também uma lasca de pedra preciosa.

**Anéis dos bichos:** o poder vale enquanto o anel está no dedo. Cada um pede também o item do bicho.

| Anel | Item | Poder |
|---|---|---|
| Javali | Presa de javali | Aguenta empurrão |
| Grifo | Pena de grifo | Cai devagar; agachado, cai normal |
| Unicórnio | Pelo de unicórnio | Leva menos dano de magia |
| Coelho-lunar | Rabo de coelho-lunar | Pula mais alto à noite |
| Corvo | Pena de corvo | Puxa os itens caídos por perto |
| Gigante | Osso enorme | 3 corações a mais |
| Creeper | Pólvora | Explosões machucam metade |
| Enderman | Pérola do ender | Olhar para ele não o irrita, e a pérola não machuca quem a joga |
| Esqueleto | Osso | Uma em cada 3 flechas não é gasta |
| Slime | Bola de slime | Quica ao cair, e a queda machuca metade |
| Blaze | Vara de blaze | Quem bate de perto pega fogo por 3 segundos |
| Phantom | Membrana de phantom | Enxerga no escuro, e os phantoms não atacam. Se ficar forte demais, só à noite |
| Tartaruga | Escama de tartaruga | Agachado, leva 30% menos dano |
| Cabra | Chifre de cabra | Sobe um bloco inteiro sem pular |
| Abelha | Favo de mel | As plantas por perto crescem mais rápido |
| Bruxa | Dedo de bruxa | Poções boas duram 50% a mais |

Cobra, enguia e salamandra não têm anel: as armaduras delas já dão esses poderes.

### Armas dos chefes

Uma arma para cada chefe que não vira armadura. Nenhuma gasta mana: todas gastam durabilidade e têm um tempo de espera entre um uso e outro, para não competir com a varinha.

| Arma | De quem vem | Como faz | O que faz | Dano, usos e espera |
|---|---|---|---|---|
| Âncora da Fossa | Monstro da fossa | 3 dentes de monstro, bloco de ferro e corrente | De arremesso, presa numa corrente, até 20 blocos. Crava no mob e o puxa até o bruxo. Se o mob for um chefe, pesado demais, a corrente puxa o bruxo até ele. | 8; 800 usos; 3 segundos |
| Espada Vigia | Feiticeiro das trevas | 4 cinzas de feiticeiro, olho do ender e espada de diamante | Só de estar no inventário, gira em volta do bruxo e bate nos mobs agressivos a até 4 blocos. Nunca ataca animal, aldeão ou jogador. Só uma funciona por vez. | 7 na mão, 5 sozinha; 600 usos; quase 1 segundo entre golpes |
| Cajado da Salamandra-mãe | Salamandra-mãe | 3 peles-reais, ouro reforçado e 2 varas de blaze | Atira 4 chamas vermelhas por vez, até 10 blocos. Queimam quem acertam e põem fogo no chão ou na parede onde batem. | 4 por chama; 400 usos; 2 segundos |
| Cajado azul | Salamandra-mãe | O cajado vermelho e 4 cinzas de alma | O mesmo, com chamas azuis, até 16 blocos. O fogo que deixa no chão é o azul do jogo: não se espalha e apaga sozinho em uns 10 segundos. Na areia e na terra das almas, fica aceso. | 6 por chama; 600 usos; 2 segundos |
| Arraia de Cristal | Mãe das marés | 3 escamas-reais, cristais e fragmento de prismarinho | Bumerangue, até 16 blocos. Atravessa vários mobs, volta para a mão e bate de novo na volta. Na água vai a 32. | 7; 500 usos; 1 segundo |
| Cetro da Rainha | Aranha gigante | 2 fios dourados, fragmento de ametista, presa de aranha e graveto | Chama 3 filhotes de aranha, que lutam pelo bruxo por 30 segundos. | 100 usos; 45 segundos |
| Foice do Fantasma | Fantasma antigo | 2 ectoplasmas espessos, barra de ferro e 2 gravetos | Acerta todos na frente e devolve um quinto da vida que tirou. | 8; 700 usos |
| Manopla do Golem | Golem da torre | 2 pedras reforçadas, lasca de núcleo, 2 barras de ouro e couro | Arranca uma pedra do chão e a arremessa, como o golem faz. | 7 no soco, 10 na pedra; 300 usos; 3 segundos |

A clava do ogro é a oitava, na tabela de ferramentas.

## Minérios

Seis veios. Raros no nível do ouro, não espalhados como carvão. A poção da mineração brilha cada um na cor da escola, além do minério vanilla. Fortuna solta mais cristal bruto. Seda leva o bloco. No altar, o bruto vira cristal lapidado. O pó sai do pilão, e pó não volta a ser lapidado. Quebrar um cristal lapidado no altar dá **duas lascas de pedra preciosa**. Para lapidar, clique com o bruto no altar consertado; para quebrar, clique agachado com o lapidado. Nove brutos viram um bloco de luz, só decoração.

| Veio | Onde | Itens | Além do cajado, da armadura e das ferramentas |
|---|---|---|---|
| Seiva | Bosque, perto da superfície | Cristal, pó e lanterna de seiva | O pó substitui o elixir no primeiro nível extra da regeneração. |
| Brasa | Caldeira, e um pouco nos deltas de basalto | Cristal, pó e bloco que não queima | Catalisador fraco de Fogo. Na bomba, ocupa o lugar do musgo-de-brasa. A escama de dragão continua sendo a lava. |
| Geada | Cume da Geada | Cristal, pó e bloco que não derrete | Catalisador fraco de Gelo. Na queda lenta vanilla, segura a duração estendida junto com o nível. |
| Tempestade | Serra do Trovão | Cristal e pó | Catalisador fraco de Trovão. Na poção de velocidade, ocupa o lugar da erva-do-trovão. |
| Maré | Recife e fossa | Cristal, pó e frasco de maré | Catalisador fraco de Água. Na poção do peixe, ocupa o lugar da escama. O frasco, com água dentro, respira por 10 segundos e pode ser dado a quem não é bruxo. |
| Véu | Fundo da floresta assombrada; mais denso no Véu | Cristal e pó | Trevas fracas. Na poção sinistra, ocupa o lugar da seiva sangrenta. Não purifica nada. |

**Azeviche:** uma pedra preta de amuleto, que não é um veio. O minério tem o feitio do de esmeralda, na pedra e na ardósia, e a pedra dele faz o cabo reforçado dos cajados. É tão difícil de achar quanto o diamante, e fica fundo como ele, mas cada veio vem grande como o de carvão. Contados num mundo comum: 40 blocos por pedaço de 16 por 16, contra 16 de diamante.

O veio de seiva nasce no Bosque das Criaturas. Enquanto os outros biomas não existem, os demais ficam em deltas de basalto (brasa), montanhas geladas (geada), colinas ventosas (tempestade), oceanos (maré) e floresta escura (Véu). As plantas seguem a mesma ideia.

O veio não aposenta o mob. A pele da salamandra e a escama de dragão continuam com o ofício de antes. O pó de brasa é um item só, com duas fontes: o pilão e a salamandra. O cristal é o caminho de quem mina.

## Raridade

Comum, incomum, raro, épico, lendário.

Itens que caem de guardião ou só existem uma vez são épicos ou lendários.

Regra do catalisador: feitiço de início pede item incomum. Feitiço de meio pede raro. Feitiço de fim pede épico ou lendário. O item some ao aprender. Aprimoramento de um feitiço que você já preparou gasta outro catalisador e **não gasta ponto novo**.

**Catalisador fraco:** ensina a versão fraca, com metade da força e do alcance. Entregar depois o catalisador completo libera o resto, sem ponto novo. São fracos os pós dos veios e a erva-do-trovão. O pó de véu ensina assim a primeira magia das trevas, Enfeitiçar comida.

## Plantas

Comum e incomum podem ser replantadas depois que o livro de plantas registra a página. Rara só pega no bioma dela. Épica não entra na enxada: só nasce no mundo. Farinha de osso só apressa as comuns.

| Planta | Onde | Raridade | Para que serve |
|---|---|---|---|
| Rosa-de-bruxa (violeta, negra, vinho ou brasa) | Bosque, beira da aldeia das fadas | Incomum | Suco mais forte. Cada uma dá o corante da sua cor: roxo, preto, vermelho ou laranja. |
| Campânula | Lagoa dos sapos | Comum | Atrai sapo-de-bruxa. Ingrediente para empurrar a poção de salto vanilla além do nível II. |
| Fruto-do-bosque | Árvores do bosque | Comum | Comida. Domesticar coruja e corvo. |
| Cogumelo-de-elixir | Ao redor do slime de elixir | Comum | Base fraca de poção quando falta o slime. |
| Junco-de-correio | Praia do recife | Comum | Craft do correio. |
| Musgo-de-brasa | Encosta da Caldeira, sobre basalto, pedra-negra ou bloco de magma | Incomum | Aprender Fogo. Resistência ao calor. |
| Flor-de-geada | Cume da Geada | Incomum | Aprender Gelo. Não derrete no inventário. |
| Alga-lunar | Recife, boca da fossa | Incomum | Aprender Água e Respiração. Poção do peixe. Domesticar cavalo-marinho. |
| Urtiga-invertida | Margem do Triângulo | Incomum | Poção da inversão. |
| Dedaleira | Beira do cemitério e da floresta assombrada | Incomum | Empurra a poção de veneno vanilla além do nível II. |
| Cacto-de-sal | Ilha dos esqueletos | Incomum | O osso pálido cai úmido, e o sol o transforma em osso comum. O cacto o seca e ele não estraga mais. |
| Videira-de-névoa | Árvores da floresta assombrada | Incomum | Fumaça. O caminho barato do voo de fumaça. |
| Raiz-de-ogro | Ravina dos ogros | Incomum | Crescimento, gigante, força curta. |
| Lírio-do-véu | Floresta mal-assombrada; mais denso no Véu | Raro | Expulsão de fantasmas. Portal do Véu. |
| Orquídea-fada | Aldeia das fadas | Raro | Encolher. Colher sem a fada permitir vira a aldeia contra você. |
| Erva-do-trovão | Serra do Trovão e ilhota do Triângulo, só com chuva | Raro | Trovão na versão fraca. Impulso da poção de velocidade. |
| Trevo-de-quatro-folhas | Clareira do bosque, bem escondido | Raro | Sorte. |
| Salgueiro-sangrento | Dentro do cemitério; o item é a **seiva sangrenta**, que não tem relação com o veio de Seiva. Sai do tronco com a mão vazia, e ele se enche de novo em cerca de um dia | Raro | Comida enfeitiçada, azar, magia de sangue. A madeira dele dá a varinha que rouba vida. |
| Lótus-abissal | Água parada no fundo do Triângulo | Épico | Oferta ao dragão d'água. Especialidade peixe. Poções altas do mar. |
| Brasa-de-alma | Vale das almas, sobre terra de alma | Raro | A seiva sangrenta do Nether. Sobe fraqueza e poção sinistra. |
| Fungo-ácido | Floresta distorcida | Incomum | O mesmo papel da dedaleira, para quem está no Nether. |

## Biomas

Raros no mundo. Cada um é a casa de um dragão, de um povo ou dos dois. Quem não aparece aqui vive em bioma do Minecraft: a tabela de mobs diz onde.

| Bioma | Clima | Quem vive | O que o jogador vem buscar |
|---|---|---|---|
| Bosque das Criaturas | Floresta clara, todos os tipos de árvore, lagoas, flores | Fadas, elfos, unicórnio, coruja, corvo, coelho-lunar, pato, monstro do lago | Galho, rosa, orquídea, fruto, lágrima, primeira torre |
| Caldeira | Montanha com vulcão | Dragão de fogo, musgo-de-brasa | Escama e coração de fogo |
| Cume da Geada | Pico gelado | Dragão de gelo, flor-de-geada | Escama e coração de gelo |
| Serra do Trovão | Colina varrida de chuva | Dragão do raio, grifo, erva-do-trovão | Escama, crista, coração de raio, pena de grifo |
| Ilha dos Esqueletos | Costa seca, sol forte | Esqueletos que não queimam, cacto-de-sal | Osso pálido, forte da ilha |
| Floresta Mal-Assombrada | Noite permanente: dentro dela é sempre meia-noite, com névoa roxa, e fora o dia segue normal. Nasce dentro da floresta escura, com a **madeira sombria**, em árvores vivas e mortas | Fantasma, lobisomem, feiticeiro, corvo, dedaleira, videira, lírio | Trevas, portal do Véu |
| Recife das Marés | Mar raso de água turquesa, com ilhotas de areia e **coqueiros**. Nasce em metade dos mares quentes e mornos e das praias deles | Sereia, flamingo, cavalo-marinho, caranguejo, junco, alga-lunar | Troca com sereia, santuário |
| Triângulo das Bermudas | Mar escuro e fundo, de areia cinza, cascalho e pedra escura, com poucas algas. Nasce dentro dos oceanos profundos. Bússola e mapa giram, raio mesmo com céu limpo | Dragão d'água, mãe das marés, monstro da fossa, enguia, lótus, nau quebrada | Cristal abissal, pérola, coração d'água, urtiga |

## Estruturas

| Lugar | Onde | O que tem |
|---|---|---|
| Torre rachada | Beira de floresta e bosque | Toda de mármore, liso e em tijolos. Altar quebrado, três lascas de altar, página solta. No pedestal, a **pedra preciosa**: enquanto ela está ali, o golem dorme; devolvê-la o acalma. No pilão, ela vira quatro lascas de pedra preciosa |
| Aldeia das fadas | Bosque | Fadas, orquídea, troca miúda. Ficar hostil se alguém colhe flor ou mata fada. |
| Lagoa dos sapos | Pântano e bosque | Sapo-de-bruxa, campânula, slime de elixir de vez em quando |
| Cemitério | Floresta mal-assombrada | Salgueiro-sangrento com seiva, lápides, capela com o sino rachado na torre, fantasmas. Embaixo, uma cripta com um fantasma antigo |
| Toca da aranha | Floresta escura | Aranha gigante, chefe, fio dourado |
| Ravina dos ogros | Montanha e badlands | Ogros, raiz-de-ogro, clava |
| Casa do gigante | Planície rara | Gigante neutro, horta enorme, osso e couro só se a briga acontecer |
| Castelo | Floresta mal-assombrada | Cinco feiticeiros, biblioteca de dois andares, sala de poções, quarto na torre, celas e um altar quebrado. Páginas, relógio lunar, cinza. Baús com lasca de altar, um núcleo de golem e o **cano de feiticeiro**, um por castelo |
| Forte da ilha | Ilha dos esqueletos | Esqueletos, osso pálido, baú com mapa de nau |
| Ninho | No bioma de cada dragão | O dragão, a pedra da oferta, um ovo que não sai do ninho: nada o quebra, e bater nele irrita o dragão. O do dragão d'água já existe, no fundo da fossa; os outros três vêm com os biomas deles |
| Santuário submerso | Recife | Um templo redondo sob uma cúpula em concha, com três casinhas em volta, três sereias, dois baús e o **altar de coral**, que só queima dentro da água. Quebrar o coral ou o altar irrita as sereias, apaga a chama por um dia e espanta os flamingos. A lágrima de mar é paga por um favor: devolver o junco marcado, que está na nau do Triângulo |
| Nau do Triângulo | Triângulo | Um navio partido de madeira naufragada, no fundo. O cesto do mastro sai da água, e é por ele que se acha a nau. Canhões, redes, globo, mapas inúteis, quatro baús, e o junco marcado na cabine. Do porão, um poço desce para a fossa |
| Fossa | Ao lado da nau | Um rasgo no chão do mar, até perto do fundo do mundo. Paredes com cristal abissal, ossos gigantes, outro navio, e o monstro da fossa. Dela se entra no ninho e na gruta |
| Ilhota do Triângulo | Ao lado da nau | Pedra escura fora da água, com erva-do-trovão e urtiga-invertida |
| Ninho da salamandra-mãe | Deltas de basalto | A mãe, veio de brasa que é dela, lava |
| Gruta da mãe das marés | Fundo da fossa, ao lado do ninho do dragão d'água | Lótus, que são dela, a mãe, cristal de maré na parede |
| Lago fundo | Bosque | Monstro do lago, um barco afundado com um baú simples |
| Árvore antiga | Bosque | Casa dos elfos, de uma madeira avermelhada que só existe nela, com musgo no tronco. Derrubar uma acorda todos |
| Acampamento dos goblins | Colinas | Goblins, baú com comida roubada, moedas |
| Acampamento dos centauros | Planície | Centauros, banca de troca, mapas |
| Ninho do grifo | Pico da Serra do Trovão | O grifo, penas soltas no chão, um ovo que não sai |
| Ruína quente | Deserto e badlands | Basilisco, estátuas de quem ele olhou, cobras |
| Altar do Véu | Floresta mal-assombrada | Um arco quebrado, o **coração do Véu** adormecido, seis pilares de runas e moita de lírio. O portal ainda não abre |
| Castelo menor | Dentro do Véu | Feiticeiros, fragmento de vazio |
| Estufa do feiticeiro | Floresta carmesim, no Nether | Página solta, caldeirão seco |

## Mobs

Quatro jeitos de existir:

- **Hostil:** ataca ao ver.
- **Neutro:** vive a vida dele. Fica bravo se for ferido ou se quebrarem a casa, o ninho, a flor, o pedestal ou o coral.
- **Domesticável:** aceita um item e fica. Antes disso pode ser neutro.
- **Passivo:** foge ou ignora.

Matar fada, elfo, centauro, unicórnio ou sereia não é o caminho de craft. O lugar inteiro fica hostil, e o drop bom de verdade (lágrima, pó limpo, semente, escama de troca) deixa de existir ali. Chifre de unicórnio só sai da morte, é épico, e o bosque cobra o preço.

Mestiço **não nasce no mundo**. Nasce da poção do amor. Ele tem o corpo de um dos pais e as cores do outro, então qualquer par funciona sem um desenho novo para cada um.

### Hostis

| Mob | Onde | O que faz | Drop que importa |
|---|---|---|---|
| Fantasma | Floresta assombrada, cemitério, Véu | Agarra e suga vida. A fogueira preta e a expulsão resolvem. | Ectoplasma (incomum). Ectoplasma espesso (raro, fantasma antigo). |
| Goblin | Colinas, acampamento pequeno | Rouba comida de baú e planta. Foge com pouca vida. | Moeda (troca com centauro), mapa rasgado de torre ou ravina, adaga de pedra (vira adaga venenosa). |
| Ogro | Ravina | Briga de perto, devagar, muito vida. | Dente de ogro (incomum): sobe a força. Pólvora grossa (raro). Clava quebrada (incomum): vira clava do ogro. |
| Lobisomem | Floresta assombrada sempre; outros lugares só de noite, pior na lua cheia | Caça em grupo pequeno. De dia não está lá. | Pelo de lobisomem (incomum): visão noturna. Coração de lobisomem, só na lua cheia (raro). |
| Basilisco | Ruína quente, raro | O olhar deixa lento. Som (a magia sonora) quebra o olhar. | Pele e olho (épicos), presa (raro). Um de cada por criatura. |
| Aranha gigante | Toca, é o chefe | Teia grossa, filhotes hostis na toca. Não sai domesticada, não entra em pote. | Fio dourado (3 a 4), presa de aranha (raro): adaga venenosa. As teias da toca dão teia grossa (incomum). |
| Feiticeiro das trevas | Castelo, Véu | Aldeão das trevas com varinha. Lança fogo fraco, fumaça e comida enfeitiçada. É assim que o livro de magias vê feitiço pela primeira vez. | Dedo de bruxa (raro), página solta (raro), cinza de feiticeiro (incomum). Relógio lunar (épico, um por castelo). |
| Esqueleto da ilha | Ilha dos esqueletos | Não queima no sol. | Osso pálido úmido (incomum), às vezes arco já gasto. |
| Monstro do lago / da fossa | Lago fundo do bosque; a fossa, maior | Puxa barco. A magia sonora o atordoa. A versão da fossa é mini-chefe, não dragão. | Escama de lago (raro). Dente de monstro (incomum): âncora da Fossa. Tinta de monstro (incomum): com papel, copia uma página solta que você já tem, para dar a alguém. A cópia não faz livro nem serve de catalisador. |
| Enguia-de-tempestade | Triângulo, com chuva ou raio | Explode num estalo na água se morrer presa na rede. | Pele de enguia (comum, 1 a 3). Dente de enguia (comum, 1 a 2). Barbatana elétrica (raro). |
| Espectro de alma | Vale das almas | Agarra como o fantasma e queima no lugar de sugar. | Cinza de alma (incomum): ensina Fumaça no lugar da videira, e Voo de fumaça no lugar da cinza de feiticeiro. |

### Neutros

| Mob | Fica bravo quando | O que oferece se ninguém estragar | Drop de briga |
|---|---|---|---|
| Elfo (árvore antiga, no bosque) | Batam nele ou derrubem árvore antiga do bosque | Troca semente antiga (especialidade elfo) por fruto e página de planta | Flecha. O pó que sai da morte vem sujo e só serve para trevas. |
| Centauro (planície) | Batam nele ou roubem o acampamento | Troca moeda de goblin por mapa completo e livro de criaturas em branco | Ferradura (incomum): numa montaria, ela corre um pouco mais. Sem item de especialidade. |
| Fada | Batam nela ou colham orquídea sem licença | Deixa colher uma orquídea e dá pó limpo (blocos, domesticação, amor, teletransporte) | Pó sujo, só trevas. A aldeia inteira acorda. |
| Unicórnio | Batam nele | Aceita ser escovado: 2 pelos de unicórnio por dia, que sobe a cura instantânea. Curar uma fada ou um animal no bosque: lágrima (raro). A lágrima troca maestria, limpa trevas e troca especialidade. | Chifre épico (frasco de chifre), bosque hostil. |
| Gigante | Batam nele ou quebrem a casa | A horta gigante pode ser colhida uma vez, com a mão aberta, sem quebrar o canteiro. | Osso enorme (raro): clava do ogro, ou 16 farinhas de osso. Couro gigante (raro): poção do gigante. |
| Golem (torre) | Batam nele, quebrem o pedestal ou levem a pedra preciosa | Consertar o altar da torre: ele entrega o token (raro) e volta a dormir. | Token, pedra reforçada (incomum), duas lascas de núcleo (raro), núcleo (épico). O núcleo inteiro é a briga ou o castelo. |
| Cobra (pântano, deserto, ruína quente) | Pisarem perto ou baterem | Passa reto. | Presa de cobra e pele de cobra (incomuns). |
| Slime de elixir | Baterem com arma | Enxada + frasco vazio suga um elixir e ele segue vivo, menor. | Geleia de elixir (incomum) se morrer. O elixir no frasco é a base das poções. |
| Sereia | Baterem nela ou quebrarem o coral do santuário | O canto dá graça do golfinho a quem não feriu o recife. Um favor (recuperar um junco roubado na nau) paga a lágrima de mar. | Escama de sereia (comum). A lágrima some do santuário se houver briga. |
| Dragões | Entrarem no ninho, baterem, ou levarem o ovo | Oferta na pedra do ninho: uma escama solta, e ele continua neutro. | Escama épica, peça de armadura, e um coração lendário. O coração não volta. Sem coração, o dragão reaparece em 7 dias. Com o coração levado, aquele ninho fica vazio. |
| Salamandra | Baterem nela ou mexerem no ninho de magma, nos deltas de basalto | Passa reto no lago de lava. | Pele de salamandra (incomum): resistência ao fogo sem creme de magma. Pó de brasa (incomum), o mesmo do veio: aprende a versão fraca de Fogo sem o musgo da Caldeira e, com ouro, faz o ouro reforçado. |
| Salamandra-mãe | Baterem nela, minerarem o veio de brasa do ninho, ou matarem várias filhas ali | Uma salamandra comum passa. | Pele-real (épico): cajado da Salamandra-mãe. Ela volta em 7 dias. |
| Mãe das marés | Baterem nela ou colherem lótus-abissal sem oferta | Oferta de cristal de maré e algas: uma escama-real, e ela continua no fundo. | Escama-real (épico): Arraia de Cristal. Ela volta em 7 dias. |

### Domesticáveis

| Mob | Item | Para que serve |
|---|---|---|
| Coruja | Fruto-do-bosque, com um Poste do Correio em casa ou por perto | Leva um stack entre correios. Não luta. |
| Corvo | Fruto ou item brilhante | Dá uma pena de corvo por dia. Uma vez por dia traz um item largado no chão da região. Não substitui a coruja. |
| Rato (vilas e porões) | Semente | Familiar de ombro. Avisa hostil perto. Rato domesticado na aldeia faz os outros pararem de roer aquele baú. Drop selvagem: pele de rato (comum), quatro viram um couro. |
| Javali (florestas) | Raiz ou vegetal | Montaria de terra. Neutro perto dos filhotes antes da confiança. Presa de javali (incomum) se a briga acontecer: escudo de presas. |
| Grifo | Carne e respeito ao ninho (não levar o ovo) | Montaria que voa, com fôlego. Pode morrer. Pena de grifo (raro), solta no ninho de vez em quando, é a nuvem de vento e o núcleo barato da vassoura. |
| Cavalo-marinho luminoso | Alga-lunar | Balde, como peixe. No ombro, dentro d'água, a mana volta um pouco mais rápido. Na terra seca ele pede o balde de novo. |

A poção da domesticação não substitui esses itens. Neles, ela só encurta a confiança. Em hostil que não é chefe, ela faz um aliado por **uma noite**, e de manhã ele vai embora. Não fica exército.

### Passivos

| Mob | Comportamento | Drop |
|---|---|---|
| Sapo-de-bruxa | Vive na lagoa. Não é o sapo comum do Minecraft. | Pé de sapo (incomum), o do suco. |
| Coelho-lunar | Sai mais à noite no bosque. Muda de cor e de cauda com a lua do céu: preto-azulado na nova, azul-acinzentado na crescente, branco na cheia, creme na minguante. É sempre o mesmo coelho: quando a lua muda, ele muda também. As três fases entre a nova e a cheia são a crescente, e as três entre a cheia e a nova, a minguante. De noite, a cauda e os olhos brilham. Não é o coelho comum; o pé de coelho vanilla não entra no suco. | Rabo de coelho (incomum). |
| Vaca-do-sol | Campos de girassóis; mais rara na planície e na savana. É a vaca do jogo, com pelo comprido: dá leite e cruza com outra vaca-do-sol, mas o bezerro é comum. De dia, o sol da testa e as manchas brilham; de noite, apagam. A tosa é só de dia, a céu aberto, com a tesoura de ouro reforçado. O pelo volta depois de 4 dias de sol; dia de chuva não conta. | Tosa: 2 couros raros. Morta, só couro comum e carne. |
| Pato | Foge. Espalha campânula de uma lagoa para outra. | Pena comum, ovo. |
| Flamingo | Recife raso. Some se o recife ficar hostil. | Pena rosa (incomum), sorte e corante. |
| Caranguejo-das-marés | Praia. Se esconde na concha. | Concha (incomum): o frasco feito com ela não quebra quando a poção falha. |

### Em números

Como estão no jogo hoje. Um coração são 2 de vida. O dano é o do golpe comum: os golpes grandes tiram um pouco mais, e os rápidos, menos.

| Criatura | Vida | Dano | Onde nasce |
|---|---|---|---|
| Slime de elixir | 20 | 3 | Bosque das Criaturas, pântano |
| Coruja | 10 | | Bosque das Criaturas |
| Pato | 6 | | Bosque das Criaturas, pântano, rio |
| Fada | 12 | 3 | Bosque das Criaturas; 8 em cada vila |
| Elfo | 24 | 5 | Bosque das Criaturas; 7 em cada árvore antiga |
| Unicórnio | 40 | 7 | Bosque das Criaturas |
| Goblin | 16 | 3 | Colinas ventosas |
| Centauro | 50 | 8 | Planícies |
| Gigante | 200 | 18 | Planície de girassóis |
| Cobra | 14 | 4 | Pântano, deserto, selva |
| Rato | 8 | 1 | Planície, savana, taiga |
| Javali | 30 | 6 | Floresta, taiga, floresta escura |
| Grifo | 60 | 8 | Montanhas, prado |
| Fantasma | 20 | 3 | Floresta escura |
| Fantasma antigo | 60 | 6 | Floresta escura, raro |
| Lobisomem | 40 | 7 | Floresta escura, taiga |
| Aranha gigante | 200 | 10 | Espera a toca |
| Filhote da aranha | 8 | 2 | Espera a toca |
| Feiticeiro das trevas | 50 | 5 | Floresta escura |
| Esqueleto da ilha | 24 | 4 | Praia |
| Sereia | 30 | 5 | Oceano quente e morno |
| Flamingo | 12 | | Praia, manguezal |
| Cavalo-marinho | 10 | | Oceano quente e morno |
| Caranguejo | 16 | 3 | Praia |
| Enguia | 30 | 5 | Triângulo, oceano |
| Mãe das marés | 350 | 16 | Gruta da fossa, uma em cada |
| Salamandra | 24 | 5 | Deltas de basalto |
| Salamandra-mãe | 400 | 18 | Espera o ninho |
| Espectro de alma | 30 | 5 | Vale das almas |
| Dragões | 300 | 16 | O d'água, no ninho da fossa; os outros esperam os ninhos |
| Ogro | 120 | 14 | Colinas ventosas, ermos |
| Basilisco | 150 | 10 | Deserto, ermos |
| Monstro do lago | 160 | 12 | Lago fundo do bosque, um em cada |
| Monstro da fossa | 350 | 20 | Fossa, um em cada |

O dragão voa por uns 16 segundos e depois fica 25 no chão, ao alcance da espada.

### O que ainda espera outra parte do mod

| Criatura | O que falta |
|---|---|
| Coruja | O correio |
| Pato | Espalhar campânula |
| Elfo | A árvore antiga no bosque |
| Goblin | Roubar planta. De baú ele já rouba |
| Gigante | A horta que se colhe. Ele já rega a plantação de trigo e outras |
| Grifo e dragões | Ninho, ovo e a pedra da oferta. A oferta é entregue na mão, e as plantas ainda não entram nela |
| Sereia | O favor da nau e a lágrima de mar |
| Cavalo-marinho | O balde |
| Enguia | A rede |
| As duas mães | O ninho e a oferta |
| Fantasmas | A Expulsão |
| Basilisco e monstros da água | A magia sonora. Hoje um golpe forte quebra o olhar do basilisco |

## Dragões

Quatro, com o corpo no formato do dragão do End e cada um com os traços do seu elemento. Menores que ele, presos ao ninho, neutros até alguém invadir. Nenhum é chefe de dimensão. Nenhum entra em pote, ovo de invocação ou poção da domesticação.

| Dragão | Casa | Oferta para uma escama | Coração serve para |
|---|---|---|---|
| Fogo | Caldeira | Musgo-de-brasa + carne assada | Varinha 41–50 vermelha, especialidade dragão de fogo, aprimorar Fogo até criar lava |
| Gelo | Cume da Geada | Flor-de-geada + bacalhau | Varinha azul, especialidade de gelo, aprimorar Gelo |
| Raio | Serra do Trovão, durante chuva | Erva-do-trovão + cobre | Varinha amarela, especialidade de raio, vassoura de crista, aprimorar Trovão |
| Água | Fundo do Triângulo | Lótus-abissal + algas | Varinha azul-mar, especialidade de água, aprimorar Água até criar uma nascente |

Pele de dragão, para a armadura imune ao elemento, sai aos poucos das escamas. O coração sai uma vez.

Três peças são de um dragão só:

| Peça | Dragão | Sem briga | Na briga |
|---|---|---|---|
| Crista (épico) | Raio | Não há | Uma por dragão |
| Presa (épico) | Raio | Oferta feita durante uma tempestade com raios: ele larga uma presa velha, no lugar da escama | Uma por dragão |
| Pérola (épico) | Água | A segunda oferta aceita, em outro dia: a pérola, no lugar da escama | Uma por dragão |

## O mar

O recife é a parte habitada. O Triângulo é a parte que engole mapa.

- Bússola e mapa giram dentro do Triângulo. A coordenada de depuração do jogo não é escondida; quem se perde é o instrumento.
- Barco empurrado por correnteza em direção à nau.
- Raio com céu limpo, suficiente para a enguia e para a erva-do-trovão que cresce na ilhota do meio.
- Santuário das sereias no raso: canto bom, troca, lágrima de mar.
- Fossa: lótus épico, monstro grande, ninho do dragão d'água.
- **Cristal abissal:** cresce nas paredes da fossa e das grutas como a ametista: uma pedra-mãe que ninguém leva, três tamanhos de broto e o cristal grande, que dá 4 lascas. Azul-claro, e ilumina. Não é o cristal de maré, que é o do veio.
- **Oferta:** o dragão d'água e a mãe das marés aceitam na mão ou, no ninho, na pedra da oferta, que fica acesa até o outro dia. O lótus (ou o cristal de maré lapidado) vai na mão, e a alga pode estar na mochila.
- **Quem volta:** o dragão d'água, a mãe e o monstro da fossa reaparecem em casa 7 dias depois. O coração do dragão só cai quando um jogador o vence, e aí o ninho fica vazio.
- Flamingo como termômetro. Recife em paz tem flamingo. Recife em guerra não tem.
- Cavalo-marinho e caranguejo ocupam o raso sem serem mais um lobo de outro bioma.
- A especialidade peixe, a poção do peixe e a bolha de ar são os três jeitos de ficar. O mar premia quem bebe ou quem vira. A bolha sozinha não dá a velocidade da poção nem a vida permanente do peixe.

Favor da sereia, concreto: um junco-de-correio marcado está no baú da cabine da nau. Entregá-lo a uma sereia paga a lágrima de mar (especialidade peixe, ou, com o frasco de concha, o **frasco de fôlego longo**, que respira por 10 minutos e pode ser dado a quem não é bruxo).

O canhão, a rede de dormir e o globo da nau também se fazem na bancada. São só enfeites.

No fundo da fossa, a mãe das marés guarda o lótus. Da escama-real dela sai a Arraia de Cristal. O frasco de maré, feito do veio, é o fôlego curto para quem não tem a armadura de enguia.

## Nether

O Nether não ganha bioma novo. Ganha um segundo caminho para fogo e trevas, usando os biomas que o 1.20.1 já tem.

| Coisa | Onde | Uso |
|---|---|---|
| Brasa-de-alma | Vale das almas | Fraqueza acima do vanilla e poção sinistra |
| Fungo-ácido | Floresta distorcida | Veneno acima do nível II, no lugar da dedaleira |
| Espectro de alma | Vale das almas | Cinza para fumaça, sem voltar à floresta assombrada |
| Salamandra | Deltas de basalto | Resistência ao fogo e o catalisador de Fogo |
| Salamandra-mãe | Ninho nos deltas | O cajado de chamas |
| Estufa do feiticeiro | Floresta carmesim, estrutura pequena | Página solta e um caldeirão seco |

A rosa do wither que o jogo já tem entra na poção sinistra junto com a brasa-de-alma.

## Poções

Há dois conjuntos. As **especiais** são as 18 receitas da tabela, mais a sinistra. As **bases do Minecraft** não gastam ponto: o nível de Poções já é a licença para fervê-las além do teto vanilla. Os dois conjuntos juntos é que ficam à altura das 29 magias.

Base das especiais: **frasco de elixir**, tirado do slime com enxada, ou cogumelo-de-elixir para uma versão que dura metade. A colher mexe. Ingrediente fora de ordem vira caldo morto (náusea). O frasco de concha sobrevive ao erro.

Beber não pede mana. O custo já foi pago no caldeirão. Quem não é bruxo pode beber o que ganhou de presente, e nele o efeito começa na hora. Quem não tem a receita preparada não ferve.

| Poção | Nível | Pontos | Itens além do elixir | Efeito | Teto |
|---|---|---|---|---|---|
| Crescimento | 3 | 1 | Raiz-de-ogro, farinha de osso | Um gole madura plantação numa área pequena e faz filhote crescer um estágio. Se já estava madura, solta uma colheita e replanta. Uma vez por gole. | Não é farm infinita. |
| Mineração | 4 | 1 | Lasca de núcleo moída ou lasca de pedra preciosa | Minério vanilla e os seis veios brilham por perto, cada veio na cor da escola. A área cresce com o nível de Poções. | 2 minutos. |
| Peixe | 4 | 1 | Alga-lunar, pé de sapo, escama de lago ou de sereia | Meio-peixe, nado rápido. Em terra anda normal. | 8 minutos. |
| Velocidade | 5 | 1 | Açúcar, pena, erva-do-trovão | Disparo curto, bem acima da poção vanilla, e fome no fim. | 20 segundos. |
| Encolhimento | 5 | 1 | Orquídea-fada | Metade do tamanho. | 8 minutos. Cabe em buraco de 1 bloco. |
| Captura | 6 | 2 | Teia grossa, ectoplasma, pote de captura | Guarda um mob que não seja chefe, gigante, golem ou dragão. Soltar não gera drop. | Um pote, um mob. |
| Amor | 6 | 2 | Pó limpo, trigo, açúcar | Dois adultos de espécies diferentes, animais de verdade, geram um mestiço estéril. Não funciona em gente, elfo, fada, chefe, vilager. | Ao crescer, a tosa com a tesoura de ouro reforçado dá couro raro uma vez por lua. |
| Inversão | 7 | 2 | Urtiga-invertida | Inverte o movimento. | 20 segundos. Em outro jogador, só com PvP do servidor. |
| Domesticação | 8 | 2 | Pó limpo, trigo | Um hostil não-chefe luta ao seu lado por uma noite. | De manhã ele vai embora. |
| Asas | 8 | 2 | Pena de grifo, açúcar | Voa e sobe, com fôlego, no estilo de um par de asas emprestadas. | 90 segundos. Não é a vassoura. |
| Sorte | 9 | 2 | Trevo, pó de ouro (pepita moída), pena rosa | Sorte de pesca, saque e troca. | 3 minutos. |
| Azar | 9 | 2 | Seiva sangrenta | Azar. Pesca falha, troca piora. | 3 minutos. Não entra em jogador sem PvP. |
| Transmutação | 10 | 3 | A relíquia da espécie (a impressão pela metade em item) | Um traço só, por 3 minutos. Não ensina a forma. Não mexe na essência guardada do bruxo: a relíquia é o ingrediente e some. | Não copia a especialidade. |
| Encantamento | 11 | 3 | Lasca de núcleo, livro | Escolhe um encantamento até o nível da maestria dividido por 4 (no 20, teto vanilla). | Mending e outros tesouros só no 20, e só gastando um núcleo inteiro. |
| Gigante | 12 | 3 | Couro gigante, raiz-de-ogro | Dobro do tamanho, mais vida, mais fome, não passa em porta. | 3 minutos. |
| Mira | 13 | 3 | Olho de basilisco | Os próximos projéteis buscam um alvo que você já esteja olhando. | 5 projéteis. O olho é épico: a poção é rara. |
| Bomba | 14 | 3 | Pólvora grossa, areia, musgo-de-brasa | Arremesso longo. | No 14, a área de **1 TNT**. No 20, com uma escama de dragão a mais, a área de **3 TNTs**. Respeita a regra de grief do mundo. |
| Duplicação | 16 | 4 | Token de golem | O próximo item jogado no caldeirão dobra, uma vez. | Só item empilhável, sem durabilidade, sem encantamento, sem catalisador, sem coração, sem página. Uma vez por dia de Minecraft por caldeirão. |

Sangue, tirado pela magia e guardado em frasco, mais seiva sangrenta ou brasa-de-alma, ferve a **poção sinistra** (cegueira ou definhamento curto). Sem a magia de sangue não há frasco. Sem a receita preparada o frasco não vira poção. Uma maestria coleta, a outra cozinha.

### Bases do Minecraft

O mestre não reaprende regeneração. Ele ferve a receita vanilla e o caldeirão aceita o que o jogo separa: pó de glowstone **e** redstone na mesma poção. O glowstone sobe o nível. O redstone segura a duração estendida. Cada nível **acima** do teto vanilla pede também um frasco de elixir.

O extra permitido depende do nível de Poções. Abaixo de 5, o caldeirão é o do Minecraft.

| Nível de Poções | Níveis extras | Regeneração, velocidade, salto | Força | Cura instantânea | Veneno e dano instantâneo | Fraqueza |
|---|---|---|---|---|---|---|
| 5–9 | +1 | III | III | III | III | II |
| 10–14 | +2 | IV | IV | IV | IV | III |
| 15–19 | +3 | V | IV | IV | IV | III |
| 20 | +3 | V | V | IV | IV | III |

Regeneração é o exemplo: no jogo ela para no II; no teto 20 ela chega no V. Força V só no 20. Cura instantânea para no IV (não vira um frasco que enche a vida inteira de uma vez). Veneno e dano instantâneo param no IV. Lentidão fica no teto que o jogo já tem.

Resistência ao fogo, visão noturna, invisibilidade, respiração e queda lenta não ganham nível. Ganham a duração estendida junto com o resto do efeito, e entram na pilha como qualquer gole.

A poção do mestre tartaruga pode ser separada no caldeirão, com elixir: ou resistência, ou lentidão. A resistência sobe até III no nível 14 e até IV no 20. A lentidão separada não passa do que o vanilla já faz.

Ingrediente do mod empurra a família, e não cria uma segunda poção com o mesmo nome:

- Campânula: salto
- Dedaleira ou fungo-ácido: veneno
- Dente de ogro moído: o primeiro nível extra da força, no lugar do elixir
- Pelo de unicórnio: o primeiro nível extra da cura instantânea, no lugar do elixir
- Pelo de lobisomem: visão noturna sem cenoura dourada
- Pele de salamandra: resistência ao fogo sem creme de magma
- Brasa-de-alma: fraqueza
- Pó de seiva: o primeiro nível extra da regeneração, no lugar do elixir
- Pó de brasa: bomba, no lugar do musgo
- Pó de geada: queda lenta com duração estendida e nível ao mesmo tempo
- Pó de tempestade: velocidade, no lugar da erva-do-trovão
- Pó de maré: poção do peixe, no lugar da escama
- Pó de véu: poção sinistra, no lugar da seiva sangrenta

### A pilha

No nível 5 de Poções o mestre ganha uma passiva. Beber deixa de aplicar o efeito: o gole entra na **pilha**, e ele escolhe a hora de soltar. O último que entrou é o primeiro que sai. Soltar é um poder só, com um atalho próprio, fora dos oito espaços da varinha.

| Nível de Poções | Goles guardados |
|---|---|
| 5–6 | 1 |
| 7–13 | 2 |
| 14–19 | 3 |
| 20 | 5 |

**Entra na pilha** o gole de status: regeneração, força, velocidade, salto, cura, as bases sem nível, encolher, gigante, peixe, asas, sorte, azar, mineração, mira, a poção da transmutação e a inversão bebida em si mesmo.

**Acontece na hora** o que age no mundo: bomba, captura, amor, crescimento, duplicação, encantamento e domesticação. Também o que veio de fora: arremesso, flecha, poção de inimigo e beacon.

Leite limpa o que está ativo e o que está guardado.

Exemplo: bebeu regeneração V, força II, asas, encolher e velocidade V, nesta ordem. O primeiro aperto solta velocidade; o segundo, encolher; o terceiro, asas. Regeneração sai por último.

## Magias

Ferramentas de espectro sobem com o nível de Magia e não gastam ponto de novo: madeira no 7, pedra no 9, ferro no 12, diamante no 16, netherite no 20. Quem tem Magia no teto 14 para no ferro. A ferramenta é temporária e nasce sem encantamento.

| Magia | Nv | Pts | Mana | Catalisador | Uso | Teto |
|---|---|---|---|---|---|---|
| Levantar itens | 2 | 1 | 10 | Pena de corvo | Puxa e empurra item e mob pequeno. | Não abre baú e não arranca bloco protegido. |
| Repulsão | 3 | 1 | 10 | Geleia de elixir | Empurra. | Dano baixo. |
| Fumaça | 3 | 1 | 15 | Videira-de-névoa | Nuvem que tapa a visão. | Área curta. |
| Fogo | 4 | 1 | 15 | Musgo-de-brasa | Incendeia e atira bola de fogo. | Lava só no aprimoramento. |
| Água | 4 | 1 | 15 | Alga-lunar | Apaga fogo, molha plantação, atira jato. | Nascente só no aprimoramento. |
| Respiração | 5 | 1 | 20 | Alga-lunar | Bolha de ar. | Acaba; não é a vida de peixe. |
| Encolher | 6 | 2 | 25 | Orquídea-fada | Metade do tamanho. | 30 segundos. A poção dura bem mais. |
| Dano | 6 | 2 | 20 | Lasca de pedra preciosa | Raio colorido. A cor pura é cosmética. | O elemento (fogo, gelo, raio, água) pede a escama daquele dragão e passa a ser aprimoramento, sem ponto novo. |
| Pontes | 6 | 2 | 20 | Teia grossa; fio dourado deixa a ponte longa | Chão quase invisível. | Some depois de um tempo. |
| Nuvem de vento | 7 | 2 | 10 | Pena de grifo | Segura a queda, como uma nuvem debaixo dos pés. | Não sobe. Não é voo. |
| Enfeitiçar comida | 7 | 2 | 15 | Seiva sangrenta | A comida passa a dar fome, veneno ou náusea. | Não muda coração de dragão nem catalisador. |
| Expulsão de fantasmas | 8 | 2 | 25 | Lírio-do-véu | Fantasma se desfaz na forma de um animal de luz. | Só fantasma e resto de morto miúdo. |
| Gelo | 8 | 2 | 20 | Flor-de-geada | Projétil e uma lâmina de gelo na água. | Não congela o oceano. |
| Sonora | 8 | 2 | 20 | Sino rachado | Lentidão e ensurdecimento. Atordoa o monstro do lago e quebra o olhar do basilisco. | Área média. |
| Ferramentas de espectro | 9 | 2 | 30 | Lasca de altar (torre ou castelo) | Cria a ferramenta. O tier segue o nível. | Netherite só no 20, e dura menos. |
| Proteção | 10 | 2 | 30 | Escama de lago | Três cargas que anulam feitiço. | Não segura espada, flecha nem TNT vanilla. Recarga longa. |
| Encantar | 10 | 3 | 40 | Página solta + pó de ouro | Encanta peça ou comida. Comida ganha um efeito fraco, de poucas mordidas. | O teto do encantamento segue o nível, sempre abaixo de um tesouro de bigorna. |
| Sangue | 11 | 3 | 25 | Seiva sangrenta + frasco vazio | Tira um frasco de uma criatura e pode atirar o sangue. | Não seca jogador. Chefe não enche frasco. |
| Blocos de espectro | 11 | 3 | 30 | Pigmento de fada (pó limpo + corante) | Blocos coloridos que o mundo normal não crafta. | Temporários até o aprimoramento. |
| Morte | 12 | 3 | 40 | Ectoplasma espesso | 10 de dano. Mob fraco, já no fim da vida, cai. | Não mata jogador, chefe, vilager, fada, elfo, centauro, sereia. |
| Trovão | 12 | 3 | 45 | Barbatana elétrica | Raio pequeno, ao ar livre. | A versão grande é aprimoramento. |
| Explosão | 13 | 3 | 45 | Pólvora grossa | No máximo a cova de um creeper. | Cooldown longo. Obedece o grief do mundo. |
| Teletransporte | 14 | 3 | 40 + distância | Pó de teletransporte, um marco em cada ponta | Salto entre pós seus. | Não atravessa o Véu. Cooldown. |
| Invocação | 15 | 3 | 50 | Uma carga engarrafada na mesa de coleta | Traz por pouco tempo um mob cuja impressão você tem. | Não traz chefe. O invocado não dropa. |
| Possuir | 16 | 4 | 60 | Olho de basilisco | Entra num mob e anda com ele. O bruxo fica para trás, vulnerável. | Não entra em jogador nem em chefe. |
| Pistola mágica | 16 | 4 | 15 por tiro | Cano de feiticeiro (baú do castelo) | Revólver de espectro. Atinge fantasma. | Cada tiro gasta um ectoplasma. |
| Voo de fumaça | 17 | 4 | 10 por segundo | Cinza de feiticeiro + ectoplasma | Vira fumaça e atravessa um corredor curto. | Água e luz forte desfazem. Não ataca nesse estado. |
| Gerar ovos | 18 | 4 | 80 | Pelo ou pele da espécie + uma carga engarrafada dela | Consome um mob já no fim da vida e devolve um ovo. | Chefe não vira ovo. Aquela espécie entra em espera de vários dias. |
| Mudança de tempo | 18 | 4 | 80 | Relógio lunar | No altar, empurra o ciclo uma vez. | Uma vez por noite de Minecraft. Não escolhe o tick. |
| Aprimorar Fogo | 14 | 0 | 50 | Escama de dragão de fogo | Cria 1 bloco de lava. | Cooldown longo. Grief do mundo. |
| Aprimorar Água | 14 | 0 | 50 | Pérola do dragão d'água | Cria 1 nascente. | O mesmo cooldown. |
| Aprimorar Trovão | 16 | 0 | 60 | Presa ou coração do dragão do raio | Raio de verdade em tempestade. | Só ao ar livre. |
| Aprimorar Gelo | 16 | 0 | 40 | Escama de dragão de gelo | Congela uma poça, não um bioma. | — |
| Blocos permanentes | 19 | 0 | 10 por bloco | Quatro pigmentos de fada | O bloco de espectro fica. | 64 blocos permanentes por bruxo. |
| Munição de mana | 20 | 0 | continua 15 por tiro | Núcleo de golem | A pistola deixa de pedir ectoplasma. | A mana continua. Não existe tiro de graça. |
| Morte maior | 20 | 0 | 70 | Coração de lobisomem ou dois ectoplasmas espessos | Mob comum abaixo de metade da vida pode cair. | A lista de quem não morre continua valendo. |

### Trevas

Enfeitiçar comida, sangue, morte, possuir, ovos e voo de fumaça são trevas. Aprender a primeira sela uma marca no altar. Fada e unicórnio se afastam, e a lágrima deixa de ser oferecida até uma limpeza: a mesma lágrima, se você já tinha uma, ou um favor novo depois de reparar o estrago. Dá para viver nas trevas. O bosque é que fecha a porta.

## Transmutação

Três usos, além da especialidade:

- **Virar a criatura.** A forma completa, no lugar do corpo. Gasta essência.
- **Traço no corpo de bruxo.** Continua humanoide e perde metade do hábito humano, no mesmo espírito de quem vira sereia e já não anda direito em terra. Gasta essência. É mais fraco que a forma completa.
- **Rosto de outro jogador.** Os dois precisam estar no altar e os dois confirmam. Gasta essência. Sem o aceite, a mesa não grava. Não copia o inventário nem a maestria do outro.

A relíquia sozinha não libera nenhum dos três por completo. Libera aparência e um traço, bastante para a poção da transmutação, pouco para virar o mob de verdade.

### Especialidades

Uma. Não gasta essência. Não ocupa espaço das outras formas. O catalisador é pago uma vez, na escolha.

| Especialidade | Catalisador | O que fica | O que cobra |
|---|---|---|---|
| Morto-vivo | Osso pálido + ectoplasma espesso | Não sente fome. De noite a vida sobe até a metade. Um golpe ainda mata. | O sol queima devagar. Cura de fada e poção de vida rendem menos. |
| Dragão | O coração daquele elemento | Não sofre o elemento do coração. Plana rápido e consegue subir por um fôlego curto, depois só desce. | A armadura comum pesa o voo. O outro elemento continua ferindo (gelo fere o de fogo, e o contrário). |
| Lobisomem | Coração de lobisomem | Mais forte de noite, ainda mais na lua cheia. A forma de lobo é a especialidade, livre de essência. | De dia é mais lento e mais fraco do que um bruxo sem marca. |
| Peixe | Lótus-abissal ou lágrima de mar | Respira na água, nada rápido, vê melhor no escuro do mar. | Na terra seca fica lento e com fome maior. |
| Elfo | Semente antiga, trocada com o elfo | Ferramentas na mão trabalham mais rápido. O corpo é pequeno o tempo todo. | Menos vida. Não é os 30 segundos do feitiço: é o tamanho da pessoa. |
| Fantasma | Ectoplasma espesso | Atravessar é poder ativável: aperta e o corpo passa até 1 bloco; aperta de novo e para. Enquanto atravessa, a flecha passa. | Sol e expulsão ferem. Espada acerta sempre. Ao terminar, uma espera curta impede atravessar o tempo inteiro. Não gasta essência. |
| Fada | Pó limpo, dado na aldeia | Segurar o voo faz subir, e um calor (como a barra de uma armadura de voo) obriga a pousar. Animais pacíficos não fogem. Purifica seiva sangrenta e pó sujo, devagar. | O calor alto derruba. Não paira para sempre. |
| Cobra | Pele de cobra + presa de cobra | Imune a veneno. O ataque envenena. Cobras neutras não revidam. | Frieza: fogo e a Caldeira ferem um pouco mais. |
| Golem | Token | Mais força. Levanta um muro curto de pedra ou arremessa um pedregulho, com espera entre um e outro. | Lento. Não nada. |
| Vazio | Fragmento de vazio, só no Véu | Inverte a gravidade numa sala pequena por poucos segundos. | Você também é puxado se estiver dentro. A espera é longa. Não pega o mapa inteiro. |

As outras espécies (javali, grifo, aranha, ogro, goblin) podem ser formas comuns, com essência, sem virar especialidade. Chefe de toca, dragão do End e o monstro da fossa não geram impressão completa.

## Dimensão: o Véu

Uma só. Não é um segundo mundo para morar. É a noite da floresta mal-assombrada, condensada.

Abre no altar do Véu, na floresta mal-assombrada, de noite, com lírio-do-véu e ectoplasma espesso. O altar de dentro devolve para o mesmo lugar. Lá dentro o céu não amanhece. Fantasmas são mais densos, os lírios crescem em moita, e um castelo menor guarda feiticeiros e o **fragmento de vazio**. Sem esse fragmento a especialidade Vazio não existe. O restante do mod funciona sem ninguém ter ido ao Véu.

## Quem fica fora de alcance

As regras de jogador contra jogador, estrago no mundo e terreno protegido são da jAPI. O Magi preenche as listas:

| Lista | Quem está nela |
|---|---|
| Chefes | Aranha gigante, os quatro dragões, monstro da fossa, salamandra-mãe, mãe das marés, dragão do End, wither, warden |
| Não morre por magia | Jogador, chefe, aldeão, fada, elfo, centauro, sereia |
| Não entra em pote | Chefe, gigante, golem |
| Não vira ovo, não é invocado, não é possuído | Chefe, jogador |
| Sem impressão completa | Chefe |

- Efeito ruim em outro jogador: inversão, azar, sangue.
- Estrago no mundo: explosão, bomba, lava e nascente.
- Rosto de jogador pede os dois no altar.
- A bomba de 3 TNTs só existe com Poções de verdade no nível 20.

## Itens: de onde vêm e para que servem

Todo item do mod está aqui. Item sem origem ou sem uso não entra no jogo.

### De criaturas

| Item | De onde vem | Para que serve |
|---|---|---|
| Dedo de bruxa | Bruxa do pântano, feiticeiro das trevas | Suco, anel |
| Rabo de coelho-lunar | Coelho-lunar | Suco, anel |
| Pé de sapo-de-bruxa | Sapo-de-bruxa | Suco, poção do peixe |
| Pena de corvo | Perto dos ninhos; corvo domesticado, uma por dia | Suco, correio, Levantar itens, livro de criaturas, anel |
| Pena rosa | Flamingo | Poção da sorte, corante |
| Pena de grifo | Ninho do grifo | Nuvem de vento, poção das asas, vassoura, flecha de grifo, anel |
| Osso pálido | Esqueleto da ilha | Suco mais forte, varinha, mesa de coleta, especialidade morto-vivo |
| Osso enorme | Gigante | Clava do ogro, farinha de osso, anel |
| Couro gigante | Gigante | Poção do gigante, escudo do gigante |
| Couro raro | Tosa da vaca-do-sol ou do mestiço | Capa de invisibilidade, anéis |
| Pele de rato | Rato selvagem | Couro comum, estilingue |
| Presa de javali | Javali | Escudo de presas, anel |
| Presa de aranha | Aranha gigante | Adaga venenosa, luvas da aranha |
| Presa de cobra e pele de cobra | Cobra | Especialidade cobra; lâmina das ferramentas e lança (presa); armadura e cabo das ferramentas (pele) |
| Presa de basilisco | Basilisco | Varinha |
| Pele de basilisco | Basilisco | Armadura e ferramenta venenosas |
| Olho de basilisco | Basilisco | Poção da mira, Possuir |
| Fio dourado | Aranha gigante | Ponte longa, seda real da varinha, luvas da aranha |
| Teia grossa | Toca da aranha | Pontes, poção da captura, novelo de teia da varinha |
| Dente de ogro | Ogro | Força além do teto vanilla |
| Pólvora grossa | Ogro | Poção bomba, Explosão |
| Clava quebrada | Ogro | Clava do ogro |
| Adaga de pedra | Goblin | Adaga venenosa |
| Moeda e mapa rasgado | Goblin | Troca com o centauro; o mapa leva a uma torre ou ravina |
| Ferradura | Centauro | Montaria mais rápida |
| Pelo de lobisomem | Lobisomem | Visão noturna, capuz do lobo |
| Coração de lobisomem | Lobisomem, na lua cheia | Especialidade lobisomem, Morte maior |
| Ectoplasma | Fantasma | Poção da captura, Voo de fumaça, munição da pistola, flecha fantasma |
| Ectoplasma espesso | Fantasma antigo, no cemitério e no Véu | Morte, Morte maior, portal do Véu, especialidades morto-vivo e fantasma, capa de invisibilidade |
| Cinza de feiticeiro | Feiticeiro das trevas, castelo | Voo de fumaça |
| Cinza de alma | Espectro de alma | Fumaça, Voo de fumaça |
| Escama de lago | Monstro do lago e da fossa | Proteção, poção do peixe |
| Dente de monstro | Monstro do lago e da fossa | Âncora da Fossa |
| Tinta de monstro | Monstro do lago e da fossa | Copiar página |
| Barbatana elétrica | Enguia-de-tempestade | Trovão |
| Pele de enguia | Enguia-de-tempestade | Armadura e cabo das ferramentas de enguia |
| Dente de enguia | Enguia-de-tempestade | Lâmina das ferramentas de enguia |
| Escama de sereia | Sereia, por troca ou briga | Poção do peixe |
| Concha | Caranguejo-das-marés | Frasco de concha |
| Pó limpo de fada | Fada em paz | Poções do amor e da domesticação, pigmento, pó de teletransporte, especialidade fada |
| Pó sujo | Fada ou elfo mortos | Trevas: entra no lugar da seiva sangrenta em Enfeitiçar comida. Purificado, vira pó limpo |
| Pelo de unicórnio | Unicórnio escovado | Cura instantânea além do teto, mecha de unicórnio da varinha, anel |
| Lágrima de unicórnio | Curar uma fada ou um animal no bosque | Trocar maestria ou especialidade, limpar trevas, deixar de ser bruxo |
| Chifre de unicórnio | Unicórnio morto | Frasco de chifre |
| Semente antiga | Troca com o elfo | Especialidade elfo |
| Geleia de elixir | Slime de elixir morto | Repulsão |
| Frasco de elixir | Slime de elixir, com enxada e frasco | Base das poções, mesa de coleta |
| Token de golem | Golem | Poção da duplicação, especialidade golem |
| Pedra reforçada | Golem | Segundo altar |
| Lasca de núcleo | Golem; um núcleo quebrado no altar dá quatro | Poções da mineração e do encantamento |
| Núcleo de golem | Golem, castelo | Varinha, segundo altar, Munição de mana, encantamento de tesouro |
| Pele de salamandra | Salamandra | Resistência ao fogo; armadura e cabo das ferramentas de salamandra |
| Ouro reforçado | Ouro e pó de brasa | Armadura e lâmina das ferramentas de salamandra, tesoura, bloco |
| Pele-real | Salamandra-mãe | Cajado da Salamandra-mãe |
| Escama-real | Mãe das marés | Arraia de Cristal |

### De dragões

| Item | De onde vem | Para que serve |
|---|---|---|
| Escama de dragão | Oferta ou briga | Pele de dragão, lâmina das ferramentas de dragão, aprimoramentos, elemento da magia Dano, bomba maior |
| Pele de dragão | Quatro escamas na bancada | Armadura e cabo das ferramentas de dragão |
| Coração de dragão | Briga, uma vez | Varinha, especialidade, aprimoramentos |
| Crista | Dragão do raio | Vassoura |
| Presa de dragão | Dragão do raio | Aprimorar Trovão |
| Pérola | Dragão d'água | Aprimorar Água |

### De lugares

| Item | De onde vem | Para que serve |
|---|---|---|
| Galho do bosque | Folhas das árvores do bosque | Primeira varinha, vassoura |
| Lasca de altar | Torre rachada, castelo | Consertar o altar, Ferramentas de espectro |
| Pedra preciosa | Pedestal da torre rachada; levá-la acorda o golem | No pilão, quatro lascas |
| Lasca de pedra preciosa | Pilão, ou cristal lapidado quebrado no altar | Dano, poção da mineração |
| Página solta | Torre, castelo, estufa, feiticeiro | Livro de magias, Encantar |
| Sino rachado | Cemitério | Magia Sonora |
| Cano de feiticeiro | Baú do castelo | Pistola mágica |
| Relógio lunar | Castelo, um por castelo | Mudança de tempo |
| Lágrima de mar | Favor da sereia | Especialidade peixe, frasco de respiração longa |
| Fragmento de vazio | Castelo menor, no Véu | Especialidade Vazio |
| Azeviche | O minério dele | Cabo reforçado dos cajados de cristal |
| Cristal bruto, lapidado e pó | Os seis veios | Cajado, armadura, ferramentas, catalisador fraco, poções |

As plantas estão na tabela de Plantas, com lugar e uso.

### Feitos pelo bruxo

| Item | Como faz | Para que serve |
|---|---|---|
| Carga engarrafada | Mesa de coleta | Invocação, Gerar ovos |
| Relíquia | Qualquer drop marcado no livro de criaturas | Meia impressão, poção da transmutação |
| Pigmento de fada | Pó limpo + corante | Blocos de espectro, blocos permanentes |
| Pó de ouro | Pepita de ouro no pilão | Poção da sorte, Encantar |
| Pó de chifre | Chifre no pilão | Frasco de chifre |
| Frasco de sangue | Magia de sangue | Poção sinistra |
| Frasco de maré | Cristal de maré + frasco | Respirar por 10 segundos |
| Pó de teletransporte | Pó limpo + pérola do ender + redstone | Marcos da magia Teletransporte |

## Ordem para dar vida sem construir tudo de uma vez

1. Bosque, com corvo, coelho-lunar e sapo-de-bruxa. Suco, colher, torre rachada com o golem dormindo, conserto do altar, primeira varinha, mana, pontos, três tetos.
2. Plantas comuns e incomuns, slime de elixir, coruja, fogueira, os quatro livros, pilão. Veio de seiva no bosque, primeiro cajado de cristal.
3. Um punhado de magias até o nível 8 e um punhado de poções até o nível 6.
4. Recife, sereia, mar raso, poção do peixe. Pilha de poções assim que Poções chega a 5.
5. Golem acordado, token, mesa de essência, duas formas comuns, uma especialidade simples (elfo ou cobra). Salamandra e brasa-de-alma no Nether, como caminho paralelo do fogo.
6. Os quatro dragões, primeiro como neutros que aceitam oferta.
7. Castelo, trevas, basilisco, bomba alta, pistola.
8. O Véu e o Vazio.

O coração de dragão, a duplicação, o ovo, a possessão e a área de 3 TNTs ficam no fim porque cada um deles muda o servidor. O bosque, o recife e a torre já fazem o mundo parecer habitado antes disso.
