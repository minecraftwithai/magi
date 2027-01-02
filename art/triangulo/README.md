# Triângulo das Bermudas

Os desenhos do cristal abissal, das ferramentas e da armadura dele, da madeira naufragada, do ninho do dragão d'água e dos enfeites da nau. Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As peças em 3D têm também o `.bbmodel`, que abre no Blockbench.

| Pasta | O que tem |
|---|---|
| `cristal/` | O cristal abissal, com os brotos e a pedra-mãe, a lasca e a gema |
| `armadura/` | As ferramentas, a armadura e o visor, abaixado e levantado |
| `madeira/` | A madeira naufragada: tronco, tábuas, porta e alçapão, e a varinha |
| `ninho/` | A pedra da oferta, apagada e acesa, e os ovos dos quatro dragões |
| `nau/` | O canhão, a rede de dormir e o globo |
| `itens/` | Mapa inútil, junco-de-correio marcado e frasco de fôlego longo |
| `folhas/` | As imagens |

As construções estão em texto na pasta `art/`: `lost_ship`, `water_dragon_nest`, `trench_bones` e `trench_wreck`, todas `.structure.json`.

## Levar para o jogo

Como as peças do [bosque](../bosque/README.md#levar-para-o-jogo): `art/blocks_to_game.py` escreve os blocos e os itens, `art/gear_to_game.py` o visor vestido, e `art/signs_and_boats.py` pinta as placas e os barcos.

A nau, a fossa, as grutas e a ilhota são uma construção só, do tipo `magi:trench`. A fossa e as grutas não vêm de um arquivo: a forma delas está em `world/trench/TrenchShape.java`, e os blocos em `TrenchBlocks.java`. As construções em texto entram nela em lugares fixos, e tudo gira junto.

## As imagens

![Cristal e ferramentas](folhas/1_cristal_e_ferramentas.png)
![Armadura e visor](folhas/2_armadura_e_visor.png)
![Madeira e varinha](folhas/3_madeira_e_varinha.png)
![Pedra da oferta e ovos](folhas/4_pedra_da_oferta_e_ovos.png)
![Enfeites e itens](folhas/5_enfeites_e_itens.png)
