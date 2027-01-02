# Ordem da arte

O que desenhar, e em que ordem. Segue a "Ordem para dar vida" do [magi.md](magi.md), com uma leva de estilo antes.

## Como trabalhamos

1. Uma leva por vez. Leva grande vira mais de uma PR, com 8 a 15 peças cada.
2. Dentro da leva: primeiro o que o jogador mais olha (criatura, bloco principal), depois os itens. As cores dos itens saem da criatura ou do lugar de onde vêm.
3. Cada peça aprovada vai para `src/main/resources/assets/magi/`, e o desenho em texto dela para `art/`.
4. A PR mostra a prévia de cada peça. Merge quer dizer aprovado.

**O que não entra aqui:** construções (torre, castelo) esperam a ferramenta de estruturas. Animação dos mobs é feita no anima3d depois do desenho aprovado. As das criaturas estão prontas e no jogo, listadas em [MOVIMENTOS.md](art/criaturas/MOVIMENTOS.md).

`[x]` já tem desenho pronto e aprovado. O que ainda não está no jogo fica em [`art/guardado/`](art/guardado/README.md); os minérios, madeiras, plantas e ofício, em [`art/bosque/`](art/bosque/README.md); as criaturas, em [`art/criaturas/`](art/criaturas/README.md); as armaduras, ferramentas e armas, em [`art/equipamentos/`](art/equipamentos/README.md).

## As telas do mod

Todas usam a mesma família de peças: painel, aba, botão, espaço de item, nó, barra e moldura de ícone. As peças nascem na leva 0 e as telas são montadas com elas, cada uma na leva em que passa a ser usada.

| Tela | Onde aparece | Leva |
|---|---|---|
| Árvore, com uma aba por maestria e o texto do nó | Altar | 0 (estilo) e 2 (completa) |
| Barra da varinha: oito espaços, mana, custo e espera | Sobre o jogo | 2 |
| Ordem das três maestrias | Ao beber o suco, e no altar para trocar | 2 |
| Montar a varinha e lapidar cristal * | Altar | 2 |
| Livros: plantas, criaturas, poções e magias | Na mão | 3 |
| Pilha de goles guardados | Sobre o jogo | 4 |
| Envio do correio * | Correio | 5 |
| Mesa de coleta, com as cargas de cada espécie | Mesa de coleta | 6 |
| Escolha de forma, com a essência que resta * | Sobre o jogo | 6 |
| Aceite do rosto de outro jogador | Altar | 6 |
| Escolha do encantamento * | Ao usar a poção | 6 |
| Barras de fôlego e de calor | Sobre o jogo | 6 |
| Destino do teletransporte * | Ao lançar a magia | 8 |

`*` o `magi.md` descreve a ação, mas não diz que há uma tela. É proposta.

O caldeirão não tem tela: tudo acontece no mundo. As trocas com elfo, centauro e sereia podem usar a tela de troca do próprio Minecraft.

## Leva 0: o estilo

Uma peça de cada tipo. Daqui saem as cores e o jeito do mod inteiro, então é a leva para mudar de ideia à vontade.

- [x] Varinha reta, 3D na mão, com um cabo para cada uma das 11 madeiras (`oak_wand`, `spruce_wand`…). Em primeira pessoa, ela se apoia no centro da palma, com a mão do jogador à mostra. A primeira versão, de galho com duas pontas, está em `art/guardado/`
- [x] Altar dos bruxos, rachado e consertado (`witch_altar`)
- [x] Rosa-de-bruxa, 3D no chão, em quatro cores (`violet_witch_rose`, `black_witch_rose`, `wine_witch_rose`, `ember_witch_rose`), e no vaso
- [x] Coelho-lunar, com uma cor e uma cauda 3D para cada lua: nova, crescente, cheia e minguante (`moon_rabbit_new`, `_waxing`, `_full`, `_waning`)
- [x] Peças da tela da árvore: painel, aba, botão, barra e nó nos quatro estados (`skill_tree`)
- [x] Brilho verde da varinha (`grove_aura`), com folhas (`grove_leaf`) e pontinhos dourados (`grove_sparkle`, que usa a partícula do próprio jogo)

## Leva 1: virar bruxo

Do primeiro item até beber o suco.

- [x] **Mobs:** corvo (`raven`), sapo-de-bruxa (`witch_toad`: a pele e os cogumelos; a forma é a do sapo do Minecraft), e os ovos de invocação dos três
- [x] **Ingredientes:** dedo de bruxa (`witch_finger`), rabo de coelho-lunar (`moon_rabbit_tail`), pena de corvo (`raven_feather`), pé de sapo-de-bruxa (`witch_toad_foot`)
- [x] **Itens:** colher de madeira (`wooden_spoon`), suco (`witch_brew`: só o líquido; o pote é o do Minecraft), galho do bosque (`grove_branch`), lasca de altar (`altar_shard`)
- [x] **Efeito:** o momento em que vira bruxo (`witch_circle`, `witch_spark`, `witch_star`)
- [x] **O que os feitiços pedem:** geleia de elixir (`elixir_jelly`), musgo-de-brasa (`ember_moss`) e alga-lunar (`moon_kelp`), os dois últimos em 3D no chão

## Leva 2: a torre e as telas

- [x] **Mob:** golem, dormindo e acordado (`tower_golem`), com as animações (`tower_golem.anim.json`)
- [x] **Blocos da torre:** pedestal com e sem a pedra (`tower_pedestal`), mármore (`marble`), tijolos de mármore (`marble_bricks`), rachados e musgosos
- [x] **Bloco:** pedra reforçada (`reinforced_stone`)
- [x] **Item:** pedra preciosa (`precious_stone`)
- [x] **Itens do golem:** token de golem (`golem_token`), lasca de núcleo (`core_shard`), núcleo de golem (`golem_core`)
- [x] **Item:** lasca de pedra preciosa (`precious_shard`)
- [x] **O caldeirão:** os líquidos (`brew_mix`, `brew_ready`, `brew_ruined`), as bolhas, o vapor e a fumaça (`brew_bubble`, `brew_gold_bubble`, `brew_steam`, `brew_smoke`)
- [x] **Livros e páginas:** Livro de Receitas, volumes I a V (`recipe_book_1` a `recipe_book_5`), página solta em oito cores (`page_*`), e as telas de leitura (`magi_book`, `magi_page`). A primeira página solta está em `art/guardado/`
- [x] **Fios:** fio lunar (`moon_thread`), novelo de teia (`web_ball`), mecha de unicórnio (`unicorn_lock`), seda real (`royal_silk`), cada um enrolado na varinha; os fios soltos (`thick_web`, `unicorn_hair`, `golden_thread`) e o carretel vazio (`empty_spool`)
- [x] **Núcleos:** osso pálido (`pale_bone`), presa de basilisco (`basilisk_fang`), coração de dragão (`dragon_heart`)
- [x] **Fusão:** bigorna de mármore (`marble_anvil`) e a tela dela (`magi_fusion`)
- **Telas:** barra da varinha com oito espaços e mana, árvore com três abas, escolha da ordem das maestrias, montar a varinha e lapidar
- **Ícones:** Levantar itens, Repulsão, Fumaça, e os símbolos das três maestrias

## Leva 3: o bosque vivo

- [x] **Mobs:** slime de elixir, coruja, pato
- [x] **Plantas:** campânula (`bluebell`), fruto-do-bosque (`forest_fruit`, com três fases), cogumelo-de-elixir (`elixir_mushroom`), orquídea-fada (`fairy_orchid`), trevos (`clover_patch`) e o trevo-de-quatro-folhas (`four_leaf_clover`)
- [x] **Veio de seiva:** minério, cristal bruto, cristal lapidado, pó, bloco de luz e lanterna de seiva
- [x] **Cajados de cristal:** um para cada veio (`crystal_staff_*`), todos com o mesmo cabo reforçado (`reinforced_handle`). São uma arma à parte da varinha
- [x] **Azeviche:** minério e pedra (`jet_ore`, `jet`), para o cabo reforçado
- [x] **Itens:** frasco de elixir, pilão, pó de ouro, livro de plantas, livro de criaturas, livro de poções, livro de magias
- [x] **Blocos:** fogueira colorida nas seis cores
- [x] **Duas madeiras novas, só do bosque.** Cada uma tem tronco, tronco descascado, tábuas, folhas, muda, alçapão e porta. Os nomes ainda podem mudar
  - **Das fadas** (`fairy_*`): madeira arroxeada, da cor do cabelo de orquídea delas, com folhas verdes comuns
  - **Da árvore antiga, a casa dos elfos** (`ancient_*`): madeira avermelhada e folhas num verde que combina. Tem também o tronco com musgo (`mossy_ancient_log`)
- [x] **Três varinhas novas** (`fairy_wand`, `ancient_wand` e `blood_willow_wand`, do salgueiro-sangrento): com elas, as 11 varinhas viram 14. O jeito de cada uma está no [magi.md](magi.md#varinha)
- [x] **Telas:** as páginas dos livros (`field_books`), já no jogo

## Leva 4: os primeiros poderes

- [x] **Mobs:** fada, elfo, unicórnio
- **Ícones e efeitos:** Fogo, Água, Respiração, Encolher, Dano, Pontes, Nuvem de vento, Enfeitiçar comida, Expulsão de fantasmas, Gelo, Sonora
- **Poções:** Crescimento, Mineração, Peixe, Velocidade, Encolhimento, Captura, Amor, e a tela da pilha
- [x] **Plantas:** videira-de-névoa, flor-de-geada, lírio-do-véu, raiz-de-ogro
- [x] **Salgueiro-sangrento** (`blood_willow_*`): a árvore, a cortina, a seiva sangrenta, e a madeira completa, com tábuas, porta e alçapão
- [x] **Itens:** pó limpo, pó sujo, pelo de unicórnio, lágrima de unicórnio, chifre de unicórnio, semente antiga, teia grossa, pena de grifo
- [x] **Itens:** pó de chifre, frasco de chifre, pigmento de fada, pote de captura vazio e cheio
- **Itens, por desenhar:** sino rachado

## Leva 5: o mar

- [x] **Mobs:** sereia, flamingo, cavalo-marinho luminoso, caranguejo-das-marés, enguia-de-tempestade
- [x] Monstro do lago
- [x] **Plantas:** junco-de-correio, urtiga-invertida, lótus-abissal
- [x] **Veio de maré:** minério, cristal bruto, cristal lapidado, pó, bloco de luz, frasco de maré
- [x] **Itens:** concha, escama de sereia, pena rosa, barbatana elétrica, pele de enguia, dente de enguia
- [x] **Itens do recife:** frasco de concha, lágrima de mar, rede, balde do cavalo-marinho
- [x] **Armadura e ferramentas de enguia**
- [x] Escama de lago, dente de monstro, tinta de monstro
- [x] **Bloco:** correio, vazio e com carta (`owl_post`)
- [x] **Blocos do santuário:** pedra, tijolos, coral vivo e morto, altar de coral
- [x] **Madeira de coqueiro:** a árvore, o coco, os blocos, as placas, o barco e a varinha
- **Telas:** envio do correio

## Leva 6: transmutação e criaturas

- [x] **Mobs:** goblin, centauro, gigante, cobra, rato, javali, grifo, lobisomem, aranha gigante, salamandra, espectro de alma
- [x] Ogro
- [x] **Itens dos mobs:** moeda, mapa rasgado, adaga de pedra, ferradura, osso enorme, couro gigante, pele de rato, presa de javali, presa de aranha, seda real, presa de cobra, pele de cobra, pelo de lobisomem, coração de lobisomem, pele de salamandra, ouro reforçado, cinza de alma
- [x] Adaga venenosa, escudo de presas
- [x] **Vaca-do-sol**, com o pelo que sai na tosa, e o couro raro
- [x] Tesoura e bloco de ouro reforçado
- [x] **Armadura e ferramentas de salamandra**
- [x] Dente de ogro, pólvora grossa, clava quebrada, clava do ogro
- [x] **Armadura e ferramentas de cobra**
- [x] **Itens de combate:** lança de cobra, luvas da aranha, escudo do gigante, flecha de grifo, flecha fantasma, estilingue, capuz do lobo
- [x] **Plantas do Nether:** brasa-de-alma, fungo-ácido
- [x] Capa de invisibilidade
- **Blocos e itens de ofício:** mesa de coleta, carga engarrafada
- [ ] **Anéis:** o Anel do Poder, com a pedra na cor da armadura guardada, e os 16 dos bichos. A lista está no [magi.md](magi.md#anéis)
- **Poções:** Inversão, Domesticação, Asas, Sorte, Azar, Transmutação, Encantamento, Gigante
- **Telas:** mesa de coleta, escolha de forma, aceite do rosto, escolha do encantamento, barras de fôlego e de calor
- **Formas do jogador:** elfo, cobra, golem, lobisomem, fada, peixe

## Leva 7: dragões e grandes guardiãs

- [x] **Mobs:** dragão de fogo, dragão de gelo, dragão do raio, dragão d'água, salamandra-mãe, mãe das marés
- [x] **Itens, um de cada elemento:** escama de dragão, pele de dragão, coração de dragão
- [x] **Itens únicos:** crista, presa de dragão, pérola, pele-real, escama-real
- [x] **Veios de brasa, geada e tempestade:** minério, cristal bruto, cristal lapidado, pó e bloco de luz de cada; bloco que não queima, bloco que não derrete
- [x] **Armaduras:** quatro de dragão
- [x] **Armaduras de cristal de veio:** seis, no feitio da de diamante, com um símbolo discreto no peito
- [x] **Ferramentas de cristal de veio:** espada, picareta, machado, pá e enxada dos seis (`crystal_*_sword` e as outras), no feitio das do jogo, com cabo de madeira
- [ ] **Um item só de cada veio:** para mais tarde, ainda a inventar
- [x] **Ferramentas, uma família de cada elemento:** espada, picareta, machado, pá e enxada de dragão
- [x] **Planta:** erva-do-trovão
- **Blocos, por desenhar:** pedra da oferta, ovos do ninho
- **Itens:** varinha de coração de dragão, vassoura
- **Formas do jogador:** dragão

## Leva 8: trevas e o Véu

- [x] **Mobs:** fantasma, fantasma antigo, feiticeiro das trevas, esqueleto da ilha
- [x] Basilisco, monstro da fossa
- [x] **Itens:** ectoplasma, ectoplasma espesso, cinza de feiticeiro, presa de basilisco
- **Itens, por desenhar:** osso pálido (úmido e seco), pistola mágica, frasco de sangue, pó de teletransporte e a marca dele no chão, fragmento de vazio
- [x] Olho de basilisco, pele de basilisco
- **Varinhas:** osso pálido, presa de basilisco, núcleo de golem
- [x] **Armadura e ferramentas de basilisco**
- [x] **Armas dos chefes:** âncora da fossa, espada vigia, cajado da salamandra-mãe (vermelho e azul), arraia de cristal, cetro da rainha, foice do fantasma e manopla do golem
- [x] **Plantas:** cacto-de-sal, dedaleira
- [x] **Veio do Véu:** minério, cristal bruto, cristal lapidado, pó, bloco de luz
- [x] **Altar do Véu:** coração do Véu, adormecido e acordado, e pilar de runas
- **Blocos:** o portal do Véu, blocos de espectro
- [x] **Madeira sombria**, só da Floresta Mal-Assombrada: preta como carvão, com rachaduras cinza-azuladas, tábuas grafite e folhas azul-acinzentadas. O conjunto completo, as três árvores mortas e a varinha, com uma luz azul presa no cabo
- [x] **Cemitério e castelo:** quatro lápides, sino rachado, relógio lunar e cano de feiticeiro
- **Ferramentas de espectro:** madeira, pedra, ferro, diamante e netherite
- **Poções:** Mira, Bomba, Duplicação, sinistra
- **Ícones e efeitos:** Proteção, Encantar, Sangue, Morte, Trovão, Explosão, Teletransporte, Invocação, Possuir, Voo de fumaça, Gerar ovos, Mudança de tempo, e os aprimoramentos (Aprimorar Fogo, Aprimorar Água, Aprimorar Trovão, Aprimorar Gelo, Blocos permanentes, Munição de mana, Morte maior)
- **Telas:** destino do teletransporte
- **Formas do jogador:** morto-vivo, fantasma, vazio
