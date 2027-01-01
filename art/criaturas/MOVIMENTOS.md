# Os movimentos das criaturas

O nome na primeira coluna é o do arquivo, `<nome>.anim.json`, na pasta do grupo. Um arquivo com `_angry`, `_breathing`, `_attack` ou parecido usa o corpo daquela pose: durante esses movimentos o código troca o desenho da criatura.

O elfo atira com `grove_elf_archer`, o mesmo desenho com cotovelo, corda que dobra e a flecha. O `shoot` começa na última pose do `aim`, então os dois tocam em seguida.

- **Repete:** o movimento volta ao começo sem parar.
- **Uma vez:** toca e volta para o parado.
- **Fica no fim:** toca e segura a última pose, como a morte.

## Bosque

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `elixir_slime` | `idle` | Slime de elixir, parado | 2,4 s | repete |
| `elixir_slime` | `hop` | Slime de elixir, pulando | 1,4 s | repete |
| `elixir_slime` | `attack` | Slime de elixir, ataque: bote | 1,3 s | uma vez |
| `elixir_slime` | `drained` | Slime de elixir, elixir sugado: encolhe | 2,2 s | fica no fim |
| `elixir_slime` | `hurt` | Slime de elixir, leva dano | 0,5 s | uma vez |
| `elixir_slime` | `death` | Slime de elixir, morte: derrete | 1,6 s | fica no fim |
| `star_owl` | `idle` | Coruja, parada: vira a cabeça | 5,0 s | repete |
| `star_owl` | `walk` | Coruja, andando | 0,7 s | repete |
| `star_owl` | `fly` | Coruja, voando | 1,0 s | repete |
| `star_owl` | `glide` | Coruja, planando | 3,0 s | repete |
| `star_owl` | `carry_letter` | Coruja, levando a carta | 1,2 s | repete |
| `star_owl` | `deliver` | Coruja, entrega a carta | 2,0 s | uma vez |
| `star_owl` | `sleep` | Coruja, dormindo | 4,0 s | repete |
| `star_owl` | `hurt` | Coruja, leva dano | 0,5 s | uma vez |
| `star_owl` | `death` | Coruja, morte | 1,5 s | fica no fim |
| `bluebell_duck` | `idle` | Pato, parado | 4,0 s | repete |
| `bluebell_duck` | `walk` | Pato, andando | 0,7 s | repete |
| `bluebell_duck` | `swim` | Pato, nadando | 1,4 s | repete |
| `bluebell_duck` | `flee` | Pato, fugindo | 0,4 s | repete |
| `bluebell_duck` | `eat` | Pato, comendo | 1,6 s | repete |
| `bluebell_duck` | `spread_seeds` | Pato, espalha campânulas | 1,8 s | uma vez |
| `bluebell_duck` | `hurt` | Pato, leva dano | 0,5 s | uma vez |
| `bluebell_duck` | `death` | Pato, morte | 1,4 s | fica no fim |
| `orchid_fairy` | `idle` | Fada, pairando | 3,0 s | repete |
| `orchid_fairy` | `fly` | Fada, voando | 1,0 s | repete |
| `orchid_fairy` | `give_dust` | Fada, dá o pó | 2,2 s | uma vez |
| `orchid_fairy` | `sit` | Fada, sentada na flor | 3,0 s | repete |
| `orchid_fairy_angry` | `angry` | Fada, brava | 1,2 s | repete |
| `orchid_fairy_angry` | `attack` | Fada, ataque | 0,9 s | uma vez |
| `orchid_fairy` | `hurt` | Fada, leva dano | 0,5 s | uma vez |
| `orchid_fairy` | `death` | Fada, morte | 1,6 s | fica no fim |
| `grove_elf` | `idle` | Elfo, parado | 4,0 s | repete |
| `grove_elf` | `walk` | Elfo, andando | 1,0 s | repete |
| `grove_elf` | `run` | Elfo, correndo | 0,6 s | repete |
| `grove_elf_archer` | `aim` | Elfo, vira de lado e puxa a corda | 2,0 s | fica no fim |
| `grove_elf_archer` | `shoot` | Elfo, solta a flecha (ela sai aos 0,2 s) | 1,5 s | uma vez |
| `grove_elf` | `trade` | Elfo, troca: oferece a semente | 2,4 s | uma vez |
| `grove_elf` | `hurt` | Elfo, leva dano | 0,5 s | uma vez |
| `grove_elf` | `death` | Elfo, morte | 1,6 s | fica no fim |
| `pearl_unicorn` | `idle` | Unicórnio, parado | 5,0 s | repete |
| `pearl_unicorn` | `walk` | Unicórnio, andando | 1,2 s | repete |
| `pearl_unicorn` | `gallop` | Unicórnio, galopando | 0,6 s | repete |
| `pearl_unicorn` | `graze` | Unicórnio, comendo | 4,0 s | repete |
| `pearl_unicorn` | `brushed` | Unicórnio, sendo escovado | 3,0 s | repete |
| `pearl_unicorn` | `heal` | Unicórnio, cura com o chifre | 2,6 s | uma vez |
| `pearl_unicorn` | `attack_rear` | Unicórnio, empina e bate | 1,5 s | uma vez |
| `pearl_unicorn` | `attack_horn` | Unicórnio, chifrada | 1,0 s | uma vez |
| `pearl_unicorn` | `hurt` | Unicórnio, leva dano | 0,5 s | uma vez |
| `pearl_unicorn` | `death` | Unicórnio, morte | 1,8 s | fica no fim |

## Campo e montanha

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `field_goblin` | `idle` | Goblin, parado: espia | 4,0 s | repete |
| `field_goblin` | `walk` | Goblin, andando | 0,8 s | repete |
| `field_goblin` | `sneak` | Goblin, na ponta dos pés | 1,4 s | repete |
| `field_goblin` | `steal` | Goblin, rouba do baú | 1,8 s | uma vez |
| `field_goblin` | `flee` | Goblin, fugindo com o saco | 0,44 s | repete |
| `field_goblin` | `attack` | Goblin, ataque: facada | 0,8 s | uma vez |
| `field_goblin` | `hurt` | Goblin, leva dano | 0,5 s | uma vez |
| `field_goblin` | `death` | Goblin, morte | 1,5 s | fica no fim |
| `plains_centaur` | `idle` | Centauro, parado: de guarda | 5,0 s | repete |
| `plains_centaur` | `walk` | Centauro, andando | 1,2 s | repete |
| `plains_centaur` | `gallop` | Centauro, galopando | 0,6 s | repete |
| `plains_centaur` | `thrust` | Centauro, ataque: estocada | 1,1 s | uma vez |
| `plains_centaur` | `attack_rear` | Centauro, empina e pisa | 1,6 s | uma vez |
| `plains_centaur` | `trade` | Centauro, troca: oferece o mapa | 2,6 s | uma vez |
| `plains_centaur` | `hurt` | Centauro, leva dano | 0,5 s | uma vez |
| `plains_centaur` | `death` | Centauro, morte | 2,0 s | fica no fim |
| `farmer_giant` | `idle` | Gigante, parado | 6,0 s | repete |
| `farmer_giant` | `walk` | Gigante, andando: passo pesado | 1,8 s | repete |
| `farmer_giant_can` | `water` | Gigante, regando a horta | 3,6 s | repete |
| `farmer_giant` | `harvest` | Gigante, colhe da horta | 3,2 s | uma vez |
| `farmer_giant` | `attack_slam` | Gigante, ataque: soco no chão | 1,9 s | uma vez |
| `farmer_giant` | `attack_stomp` | Gigante, ataque: pisão | 1,7 s | uma vez |
| `farmer_giant` | `hurt` | Gigante, leva dano | 0,6 s | uma vez |
| `farmer_giant` | `death` | Gigante, morte | 2,8 s | fica no fim |
| `marsh_cobra` | `idle` | Cobra, parada | 4,0 s | repete |
| `marsh_cobra` | `slither` | Cobra, rastejando | 1,2 s | repete |
| `marsh_cobra` | `slither_fast` | Cobra, fugindo | 0,7 s | repete |
| `marsh_cobra` | `swim` | Cobra, nadando | 1,4 s | repete |
| `marsh_cobra` | `warn` | Cobra, enrolada: aviso | 2,4 s | repete |
| `marsh_cobra` | `attack` | Cobra, ataque: bote | 0,9 s | uma vez |
| `marsh_cobra` | `hurt` | Cobra, leva dano | 0,5 s | uma vez |
| `marsh_cobra` | `death` | Cobra, morte | 1,8 s | fica no fim |
| `witch_rat` | `idle` | Rato, parado: fareja | 3,0 s | repete |
| `witch_rat` | `walk` | Rato, andando | 0,45 s | repete |
| `witch_rat` | `run` | Rato, correndo | 0,34 s | repete |
| `witch_rat` | `eat` | Rato, comendo a semente | 1,2 s | repete |
| `witch_rat` | `shoulder` | Rato, no ombro | 3,2 s | repete |
| `witch_rat` | `warn` | Rato, avisa: perigo perto | 1,4 s | repete |
| `witch_rat` | `attack` | Rato, ataque: mordida | 0,5 s | uma vez |
| `witch_rat` | `hurt` | Rato, leva dano | 0,5 s | uma vez |
| `witch_rat` | `death` | Rato, morte | 1,2 s | fica no fim |
| `moss_boar` | `idle` | Javali, parado | 4,0 s | repete |
| `moss_boar` | `walk` | Javali, andando | 1,0 s | repete |
| `moss_boar` | `run` | Javali, correndo | 0,52 s | repete |
| `moss_boar` | `dig` | Javali, fuça a terra | 2,2 s | repete |
| `moss_boar` | `charge` | Javali, ataque: raspa o chão e investe | 2,0 s | uma vez |
| `moss_boar_saddled` | `ridden` | Javali, montado: trote | 0,7 s | repete |
| `moss_boar_piglet` | `piglet_trot` | Javali, filhote: trotando | 0,42 s | repete |
| `moss_boar` | `hurt` | Javali, leva dano | 0,5 s | uma vez |
| `moss_boar` | `death` | Javali, morte | 1,7 s | fica no fim |
| `storm_griffin` | `idle` | Grifo, parado | 5,0 s | repete |
| `storm_griffin` | `walk` | Grifo, andando | 1,1 s | repete |
| `storm_griffin` | `run` | Grifo, correndo | 0,6 s | repete |
| `storm_griffin` | `takeoff` | Grifo, levanta voo | 1,4 s | uma vez |
| `storm_griffin` | `fly` | Grifo, voando | 1,0 s | repete |
| `storm_griffin` | `glide` | Grifo, planando | 3,2 s | repete |
| `storm_griffin_saddled` | `ridden_fly` | Grifo, montado: voando | 1,1 s | repete |
| `storm_griffin` | `attack` | Grifo, ataque: bicada e garras | 1,0 s | uma vez |
| `storm_griffin` | `guard_nest` | Grifo, defende o ninho: grita | 2,0 s | uma vez |
| `storm_griffin` | `sleep` | Grifo, dormindo no ninho | 4,0 s | repete |
| `storm_griffin` | `hurt` | Grifo, leva dano | 0,5 s | uma vez |
| `storm_griffin` | `death` | Grifo, morte | 1,9 s | fica no fim |

## Assombrados

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `lost_ghost` | `idle` | Fantasma, pairando | 3,4 s | repete |
| `lost_ghost` | `move` | Fantasma, deslizando | 1,6 s | repete |
| `lost_ghost` | `grab` | Fantasma, ataque: agarra | 1,5 s | uma vez |
| `lost_ghost` | `drain` | Fantasma, sugando a vida | 1,2 s | repete |
| `lost_ghost` | `hurt` | Fantasma, leva dano | 0,5 s | uma vez |
| `lost_ghost` | `death` | Fantasma, expulso: se desfaz | 1,8 s | fica no fim |
| `ancient_ghost` | `idle` | Fantasma antigo, pairando | 4,25 s | repete |
| `ancient_ghost` | `move` | Fantasma antigo, deslizando | 2,0 s | repete |
| `ancient_ghost` | `grab` | Fantasma antigo, ataque: agarra | 1,88 s | uma vez |
| `ancient_ghost` | `drain` | Fantasma antigo, sugando a vida | 1,5 s | repete |
| `ancient_ghost` | `wail` | Fantasma antigo, lamento: chama os outros | 2,6 s | uma vez |
| `ancient_ghost` | `hurt` | Fantasma antigo, leva dano | 0,5 s | uma vez |
| `ancient_ghost` | `death` | Fantasma antigo, expulso: se desfaz | 2,25 s | fica no fim |
| `night_werewolf` | `idle` | Lobisomem, parado: fareja | 4,0 s | repete |
| `night_werewolf` | `walk` | Lobisomem, andando curvado | 1,1 s | repete |
| `night_werewolf` | `run` | Lobisomem, caçando: corre em quatro patas | 0,56 s | repete |
| `night_werewolf` | `howl` | Lobisomem, uivo: chama o bando | 3,4 s | uma vez |
| `night_werewolf` | `attack_claws` | Lobisomem, ataque: duas garradas | 1,2 s | uma vez |
| `night_werewolf` | `pounce` | Lobisomem, ataque: salto e mordida | 1,3 s | uma vez |
| `night_werewolf` | `hurt` | Lobisomem, leva dano | 0,5 s | uma vez |
| `night_werewolf` | `death` | Lobisomem, morte | 2,0 s | fica no fim |
| `crown_spider` | `idle` | Aranha gigante, parada | 3,6 s | repete |
| `crown_spider` | `walk` | Aranha gigante, andando | 1,0 s | repete |
| `crown_spider` | `run` | Aranha gigante, perseguindo | 0,5 s | repete |
| `crown_spider` | `threat` | Aranha gigante, ameaça: ergue as patas | 2,4 s | uma vez |
| `crown_spider` | `attack_bite` | Aranha gigante, ataque: mordida | 1,2 s | uma vez |
| `crown_spider` | `web` | Aranha gigante, lança a teia | 1,8 s | uma vez |
| `crown_spider` | `call_brood` | Aranha gigante, chama os filhotes | 2,0 s | uma vez |
| `crown_spider` | `hurt` | Aranha gigante, leva dano | 0,5 s | uma vez |
| `crown_spider` | `death` | Aranha gigante, morte: encolhe as patas | 2,2 s | fica no fim |
| `crown_spiderling` | `spiderling_walk` | Aranha gigante, filhote: correndo | 0,44 s | repete |
| `crown_spiderling` | `spiderling_leap` | Aranha gigante, filhote: bote | 1,0 s | uma vez |
| `crown_spiderling` | `spiderling_death` | Aranha gigante, filhote: morte | 1,0 s | fica no fim |
| `dark_sorcerer` | `idle` | Feiticeiro das trevas, parado: gira a varinha | 4,0 s | repete |
| `dark_sorcerer` | `walk` | Feiticeiro das trevas, andando | 1,1 s | repete |
| `dark_sorcerer` | `cast_fire` | Feiticeiro das trevas, lança fogo | 1,3 s | uma vez |
| `dark_sorcerer` | `cast_smoke` | Feiticeiro das trevas, some na fumaça | 2,0 s | uma vez |
| `dark_sorcerer` | `curse_food` | Feiticeiro das trevas, enfeitiça a comida | 2,4 s | uma vez |
| `dark_sorcerer` | `hurt` | Feiticeiro das trevas, leva dano | 0,5 s | uma vez |
| `dark_sorcerer` | `death` | Feiticeiro das trevas, morte | 1,8 s | fica no fim |
| `island_skeleton` | `idle` | Esqueleto da ilha, parado | 4,0 s | repete |
| `island_skeleton` | `walk` | Esqueleto da ilha, andando | 1,0 s | repete |
| `island_skeleton` | `aim` | Esqueleto da ilha, mira com o arco | 1,0 s | fica no fim |
| `island_skeleton` | `shoot` | Esqueleto da ilha, atira a flecha | 1,3 s | uma vez |
| `island_skeleton` | `strafe` | Esqueleto da ilha, anda de lado mirando | 0,9 s | repete |
| `island_skeleton` | `hurt` | Esqueleto da ilha, leva dano | 0,5 s | uma vez |
| `island_skeleton` | `death` | Esqueleto da ilha, morte: desmonta | 1,8 s | fica no fim |

## Mar

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `reef_mermaid` | `idle` | Sereia do recife, flutuando | 3,6 s | repete |
| `reef_mermaid` | `swim` | Sereia do recife, nadando | 1,0 s | repete |
| `reef_mermaid` | `sing` | Sereia do recife, cantando | 4,0 s | repete |
| `reef_mermaid` | `favor` | Sereia do recife, entrega o presente | 2,4 s | uma vez |
| `reef_mermaid_angry` | `angry_idle` | Sereia do recife, brava: junta a água | 1,8 s | repete |
| `reef_mermaid_angry` | `attack_water` | Sereia do recife, ataque: lança a água | 1,4 s | uma vez |
| `reef_mermaid` | `hurt` | Sereia do recife, leva dano | 0,5 s | uma vez |
| `reef_mermaid` | `death` | Sereia do recife, morte: afunda | 2,8 s | fica no fim |
| `coral_flamingo` | `idle` | Flamingo de coral, parado | 4,0 s | repete |
| `coral_flamingo` | `walk` | Flamingo de coral, andando na água rasa | 1,3 s | repete |
| `coral_flamingo` | `feed` | Flamingo de coral, filtra a água com o bico | 4,0 s | repete |
| `coral_flamingo` | `sleep` | Flamingo de coral, dorme numa perna só | 4,4 s | repete |
| `coral_flamingo` | `dance` | Flamingo de coral, dança do bando | 2,0 s | repete |
| `coral_flamingo_flying` | `fly` | Flamingo de coral, voando | 0,8 s | repete |
| `coral_flamingo_flying` | `glide` | Flamingo de coral, planando | 3,0 s | repete |
| `coral_flamingo` | `hurt` | Flamingo de coral, leva dano | 0,5 s | uma vez |
| `coral_flamingo` | `death` | Flamingo de coral, morte | 1,8 s | fica no fim |
| `glow_seahorse` | `idle` | Cavalo-marinho brilhante, flutuando | 2,4 s | repete |
| `glow_seahorse` | `swim` | Cavalo-marinho brilhante, nadando | 1,2 s | repete |
| `glow_seahorse` | `shoulder` | Cavalo-marinho brilhante, agarrado no ombro | 3,2 s | repete |
| `glow_seahorse` | `happy` | Cavalo-marinho brilhante, contente: dá uma volta | 1,4 s | uma vez |
| `glow_seahorse` | `hurt` | Cavalo-marinho brilhante, leva dano | 0,5 s | uma vez |
| `glow_seahorse` | `death` | Cavalo-marinho brilhante, morte | 2,0 s | fica no fim |
| `tide_crab` | `idle` | Caranguejo da maré, parado | 3,4 s | repete |
| `tide_crab` | `walk` | Caranguejo da maré, andando | 0,9 s | repete |
| `tide_crab` | `scuttle` | Caranguejo da maré, foge de lado | 0,44 s | repete |
| `tide_crab` | `threat` | Caranguejo da maré, ameaça: ergue a pinça | 2,2 s | uma vez |
| `tide_crab` | `attack_pinch` | Caranguejo da maré, ataque: beliscão | 1,1 s | uma vez |
| `tide_crab` | `hide` | Caranguejo da maré, se esconde na concha | 0,9 s | fica no fim |
| `tide_crab` | `emerge` | Caranguejo da maré, sai da concha | 1,8 s | uma vez |
| `tide_crab` | `hurt` | Caranguejo da maré, leva dano | 0,5 s | uma vez |
| `tide_crab` | `death` | Caranguejo da maré, morte: vira de costas | 1,6 s | fica no fim |
| `storm_eel` | `idle` | Enguia da tempestade, pairando na água | 3,6 s | repete |
| `storm_eel` | `swim` | Enguia da tempestade, nadando | 1,1 s | repete |
| `storm_eel` | `attack_bite` | Enguia da tempestade, ataque: mordida | 1,0 s | uma vez |
| `storm_eel_charged` | `charged` | Enguia da tempestade, carregada de raio | 0,8 s | repete |
| `storm_eel_charged` | `discharge` | Enguia da tempestade, descarga de raio | 1,6 s | uma vez |
| `storm_eel` | `hurt` | Enguia da tempestade, leva dano | 0,5 s | uma vez |
| `storm_eel_charged` | `death` | Enguia da tempestade, morte: explode em raios | 2,2 s | fica no fim |
| `mother_of_tides` | `idle` | Mãe das marés, pairando | 4,0 s | repete |
| `mother_of_tides` | `swim` | Mãe das marés, nadando | 2,2 s | repete |
| `mother_of_tides` | `rest` | Mãe das marés, descansando no fundo | 4,4 s | repete |
| `mother_of_tides` | `attack_grab` | Mãe das marés, ataque: agarra com os tentáculos | 1,8 s | uma vez |
| `mother_of_tides` | `attack_wave` | Mãe das marés, ataque: onda com as asas | 2,2 s | uma vez |
| `mother_of_tides` | `attack_tail` | Mãe das marés, ataque: chicote da cauda | 1,6 s | uma vez |
| `mother_of_tides` | `roar` | Mãe das marés, rugido | 2,4 s | uma vez |
| `mother_of_tides` | `hurt` | Mãe das marés, leva dano | 0,5 s | uma vez |
| `mother_of_tides` | `death` | Mãe das marés, morte: tomba no fundo | 3,6 s | fica no fim |

## Nether

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `salamander` | `idle` | Salamandra, parada | 3,6 s | repete |
| `salamander` | `walk` | Salamandra, andando | 0,9 s | repete |
| `salamander` | `run` | Salamandra, fugindo | 0,44 s | repete |
| `salamander` | `swim` | Salamandra, nadando na lava | 0,9 s | repete |
| `salamander` | `happy` | Salamandra, contente | 1,6 s | repete |
| `salamander_angry` | `angry` | Salamandra, brava | 1,6 s | repete |
| `salamander_angry` | `attack_bite` | Salamandra, ataque: mordida | 0,8 s | uma vez |
| `salamander_angry` | `attack_fire` | Salamandra, ataque: cospe fogo | 1,6 s | uma vez |
| `salamander` | `hurt` | Salamandra, leva dano | 0,5 s | uma vez |
| `salamander` | `death` | Salamandra, morte: vira de barriga | 1,7 s | fica no fim |
| `salamander_mother` | `idle` | Mãe das salamandras, parada | 4,4 s | repete |
| `salamander_mother` | `walk` | Mãe das salamandras, andando pesada | 1,7 s | repete |
| `salamander_mother_attack` | `charge` | Mãe das salamandras, investida | 0,8 s | repete |
| `salamander_mother` | `rest` | Mãe das salamandras, descansa sobre os ovos | 5,0 s | repete |
| `salamander_mother` | `wake` | Mãe das salamandras, levanta do ninho | 2,0 s | uma vez |
| `salamander_mother_attack` | `attack_bite` | Mãe das salamandras, ataque: mordida | 1,2 s | uma vez |
| `salamander_mother_attack` | `attack_stomp` | Mãe das salamandras, ataque: ergue e esmaga | 1,7 s | uma vez |
| `salamander_mother_attack` | `attack_magma` | Mãe das salamandras, ataque: jorra magma | 2,0 s | uma vez |
| `salamander_mother_attack` | `attack_tail` | Mãe das salamandras, ataque: cauda | 1,5 s | uma vez |
| `salamander_mother_attack` | `roar` | Mãe das salamandras, rugido: defende o ninho | 2,4 s | uma vez |
| `salamander_mother_attack` | `hurt` | Mãe das salamandras, leva dano | 0,5 s | uma vez |
| `salamander_mother` | `death` | Mãe das salamandras, morte: desaba | 3,0 s | fica no fim |
| `magma_egg` | `egg_idle` | Mãe das salamandras, ovo: pulsa | 2,4 s | repete |
| `magma_egg` | `egg_hatch` | Mãe das salamandras, ovo: vai chocar | 2,0 s | uma vez |
| `soul_wraith` | `idle` | Espectro da alma, pairando | 2,8 s | repete |
| `soul_wraith` | `move` | Espectro da alma, avançando | 1,2 s | repete |
| `soul_wraith` | `grab` | Espectro da alma, ataque: agarra | 1,4 s | uma vez |
| `soul_wraith` | `burn` | Espectro da alma, segura e queima | 1,0 s | repete |
| `soul_wraith` | `scream` | Espectro da alma, grito: acende a alma | 1,8 s | uma vez |
| `soul_wraith` | `hurt` | Espectro da alma, leva dano | 0,5 s | uma vez |
| `soul_wraith` | `death` | Espectro da alma, morte: a alma se apaga | 2,2 s | fica no fim |

## Dragões

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `fire_dragon` | `idle` | Dragão de fogo, parado no ninho | 5,0 s | repete |
| `fire_dragon` | `walk` | Dragão de fogo, andando | 1,9 s | repete |
| `fire_dragon` | `sleep` | Dragão de fogo, dormindo | 5,6 s | repete |
| `fire_dragon` | `wake` | Dragão de fogo, acordando | 2,6 s | uma vez |
| `fire_dragon` | `offering` | Dragão de fogo, aceita a oferenda | 4,2 s | uma vez |
| `fire_dragon` | `fly` | Dragão de fogo, voando | 1,5 s | repete |
| `fire_dragon` | `glide` | Dragão de fogo, planando em curva | 4,0 s | repete |
| `fire_dragon` | `takeoff` | Dragão de fogo, decola | 2,0 s | fica no fim |
| `fire_dragon` | `land` | Dragão de fogo, pousa | 2,2 s | uma vez |
| `fire_dragon_breathing` | `breath` | Dragão de fogo, sopro de fogo | 3,2 s | uma vez |
| `fire_dragon_breathing` | `breath_air` | Dragão de fogo, sopro de fogo no ar | 1,6 s | repete |
| `fire_dragon_breathing` | `attack_bite` | Dragão de fogo, ataque: mordida | 1,3 s | uma vez |
| `fire_dragon_breathing` | `attack_claw` | Dragão de fogo, ataque: patada | 1,5 s | uma vez |
| `fire_dragon_breathing` | `attack_tail` | Dragão de fogo, ataque: chicote da cauda | 1,7 s | uma vez |
| `fire_dragon_breathing` | `roar` | Dragão de fogo, rugido | 3,0 s | uma vez |
| `fire_dragon_breathing` | `hurt` | Dragão de fogo, leva dano | 0,6 s | uma vez |
| `fire_dragon_breathing` | `death` | Dragão de fogo, morte: desaba | 4,2 s | fica no fim |
| `ice_dragon` | `idle` | Dragão de gelo, parado no ninho | 5,6 s | repete |
| `ice_dragon` | `walk` | Dragão de gelo, andando | 2,13 s | repete |
| `ice_dragon` | `sleep` | Dragão de gelo, dormindo | 6,27 s | repete |
| `ice_dragon` | `wake` | Dragão de gelo, acordando | 2,91 s | uma vez |
| `ice_dragon` | `offering` | Dragão de gelo, aceita a oferenda | 4,7 s | uma vez |
| `ice_dragon` | `fly` | Dragão de gelo, voando | 1,68 s | repete |
| `ice_dragon` | `glide` | Dragão de gelo, planando em curva | 4,48 s | repete |
| `ice_dragon` | `takeoff` | Dragão de gelo, decola | 2,24 s | fica no fim |
| `ice_dragon` | `land` | Dragão de gelo, pousa | 2,46 s | uma vez |
| `ice_dragon_breathing` | `breath` | Dragão de gelo, sopro de gelo | 3,58 s | uma vez |
| `ice_dragon_breathing` | `breath_air` | Dragão de gelo, sopro de gelo no ar | 1,79 s | repete |
| `ice_dragon_breathing` | `attack_bite` | Dragão de gelo, ataque: mordida | 1,46 s | uma vez |
| `ice_dragon_breathing` | `attack_claw` | Dragão de gelo, ataque: patada | 1,68 s | uma vez |
| `ice_dragon_breathing` | `attack_tail` | Dragão de gelo, ataque: chicote da cauda | 1,9 s | uma vez |
| `ice_dragon_breathing` | `roar` | Dragão de gelo, rugido | 3,36 s | uma vez |
| `ice_dragon_breathing` | `hurt` | Dragão de gelo, leva dano | 0,6 s | uma vez |
| `ice_dragon_breathing` | `death` | Dragão de gelo, morte: desaba | 4,7 s | fica no fim |
| `lightning_dragon` | `idle` | Dragão de raio, parado no ninho | 4,25 s | repete |
| `lightning_dragon` | `walk` | Dragão de raio, andando | 1,61 s | repete |
| `lightning_dragon` | `sleep` | Dragão de raio, dormindo | 4,76 s | repete |
| `lightning_dragon` | `wake` | Dragão de raio, acordando | 2,21 s | uma vez |
| `lightning_dragon` | `offering` | Dragão de raio, aceita a oferenda | 3,57 s | uma vez |
| `lightning_dragon` | `fly` | Dragão de raio, voando | 1,27 s | repete |
| `lightning_dragon` | `glide` | Dragão de raio, planando em curva | 3,4 s | repete |
| `lightning_dragon` | `takeoff` | Dragão de raio, decola | 1,7 s | fica no fim |
| `lightning_dragon` | `land` | Dragão de raio, pousa | 1,87 s | uma vez |
| `lightning_dragon_breathing` | `breath` | Dragão de raio, sopro de raio | 2,72 s | uma vez |
| `lightning_dragon_breathing` | `breath_air` | Dragão de raio, sopro de raio no ar | 1,36 s | repete |
| `lightning_dragon_breathing` | `attack_bite` | Dragão de raio, ataque: mordida | 1,1 s | uma vez |
| `lightning_dragon_breathing` | `attack_slam` | Dragão de raio, ataque: esmaga com as asas | 1,45 s | uma vez |
| `lightning_dragon_breathing` | `attack_tail` | Dragão de raio, ataque: chicote da cauda | 1,45 s | uma vez |
| `lightning_dragon_breathing` | `roar` | Dragão de raio, rugido | 2,55 s | uma vez |
| `lightning_dragon_breathing` | `hurt` | Dragão de raio, leva dano | 0,6 s | uma vez |
| `lightning_dragon_breathing` | `death` | Dragão de raio, morte: desaba | 3,57 s | fica no fim |
| `water_dragon` | `idle` | Dragão de água, parado no ninho | 5,0 s | repete |
| `water_dragon` | `walk` | Dragão de água, andando | 1,9 s | repete |
| `water_dragon` | `sleep` | Dragão de água, dormindo | 5,6 s | repete |
| `water_dragon` | `wake` | Dragão de água, acordando | 2,6 s | uma vez |
| `water_dragon` | `offering` | Dragão de água, aceita a oferenda | 4,2 s | uma vez |
| `water_dragon` | `swim` | Dragão de água, nadando em S | 2,0 s | repete |
| `water_dragon` | `dive` | Dragão de água, mergulho e volta | 2,4 s | uma vez |
| `water_dragon_breathing` | `breath` | Dragão de água, sopro de água | 3,2 s | uma vez |
| `water_dragon_breathing` | `attack_bite` | Dragão de água, ataque: mordida | 1,3 s | uma vez |
| `water_dragon_breathing` | `attack_claw` | Dragão de água, ataque: patada | 1,5 s | uma vez |
| `water_dragon_breathing` | `attack_tail` | Dragão de água, ataque: chicote da cauda | 1,7 s | uma vez |
| `water_dragon_breathing` | `roar` | Dragão de água, rugido | 3,0 s | uma vez |
| `water_dragon_breathing` | `hurt` | Dragão de água, leva dano | 0,6 s | uma vez |
| `water_dragon_breathing` | `death` | Dragão de água, morte: desaba | 4,2 s | fica no fim |

## Chefes e feras

| Corpo | Movimento | O que é | Duração | Como toca |
|---|---|---|---|---|
| `ogre` | `idle` | Ogro, parado | 4,0 s | repete |
| `ogre` | `walk` | Ogro, andando | 1,5 s | repete |
| `ogre` | `run` | Ogro, correndo | 0,84 s | repete |
| `ogre` | `attack_slam` | Ogro, ataque: pancada de cima | 1,9 s | uma vez |
| `ogre` | `attack_sweep` | Ogro, ataque: varrida com a clava | 1,6 s | uma vez |
| `ogre` | `attack_stomp` | Ogro, ataque: pisão | 1,4 s | uma vez |
| `ogre` | `roar` | Ogro, rugido | 2,6 s | uma vez |
| `ogre` | `hurt` | Ogro, leva dano | 0,55 s | uma vez |
| `ogre` | `death` | Ogro, morte | 2,6 s | fica no fim |
| `basilisk` | `idle` | Basilisco, parado | 4,0 s | repete |
| `basilisk` | `slither` | Basilisco, rastejando | 1,6 s | repete |
| `basilisk` | `attack_bite` | Basilisco, ataque: mordida | 1,3 s | uma vez |
| `basilisk` | `gaze` | Basilisco, olhar que petrifica | 3,0 s | uma vez |
| `basilisk` | `gaze_break` | Basilisco, o olhar é quebrado | 3,0 s | uma vez |
| `basilisk` | `hurt` | Basilisco, leva dano | 0,55 s | uma vez |
| `basilisk` | `death` | Basilisco, morte | 2,8 s | fica no fim |
| `basilisk` | `uncoil` | Basilisco, desenrola | 1,2 s | fica no fim |
| `basilisk` | `coil` | Basilisco, enrola | 1,2 s | uma vez |
| `lake_monster` | `idle` | Monstro do lago, parado | 4,0 s | repete |
| `lake_monster` | `swim` | Monstro do lago, nadando | 1,6 s | repete |
| `lake_monster` | `attack_bite` | Monstro do lago, ataque: mordida | 1,3 s | uma vez |
| `lake_monster` | `pull_boat` | Monstro do lago, puxa o barco | 1,4 s | repete |
| `lake_monster` | `attack_wave` | Monstro do lago, ataque: onda | 1,7 s | uma vez |
| `lake_monster` | `roar` | Monstro do lago, rugido | 2,4 s | uma vez |
| `lake_monster` | `stunned` | Monstro do lago, atordoado | 2,4 s | repete |
| `lake_monster` | `hurt` | Monstro do lago, leva dano | 0,55 s | uma vez |
| `lake_monster` | `death` | Monstro do lago, morte | 3,2 s | fica no fim |
| `trench_leviathan` | `idle` | Monstro da fossa, parado | 4,8 s | repete |
| `trench_leviathan` | `swim` | Monstro da fossa, nadando | 2,4 s | repete |
| `trench_leviathan` | `attack_bite` | Monstro da fossa, ataque: mordida | 2,0 s | uma vez |
| `trench_leviathan` | `attack_lure` | Monstro da fossa, ataque: isca de luz | 3,8 s | uma vez |
| `trench_leviathan` | `pull_boat` | Monstro da fossa, puxa o barco | 2,0 s | repete |
| `trench_leviathan` | `attack_wave` | Monstro da fossa, ataque: onda | 2,6 s | uma vez |
| `trench_leviathan` | `attack_tail` | Monstro da fossa, ataque: cauda | 1,9 s | uma vez |
| `trench_leviathan` | `roar` | Monstro da fossa, rugido | 3,6 s | uma vez |
| `trench_leviathan` | `stunned` | Monstro da fossa, atordoado | 3,0 s | repete |
| `trench_leviathan` | `hurt` | Monstro da fossa, leva dano | 0,7 s | uma vez |
| `trench_leviathan` | `death` | Monstro da fossa, morte | 5,6 s | fica no fim |
