# Floresta Mal-Assombrada

Os desenhos da floresta, do cemitério, do castelo e do altar do Véu. Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As peças em 3D têm também o `.bbmodel`, que abre no Blockbench.

| Pasta | O que tem |
|---|---|
| `madeira/` | A madeira sombria: tronco, tábuas, folhas, muda, porta e alçapão, e a varinha dela |
| `cemiterio/` | As quatro lápides e o sino rachado |
| `altar/` | O coração do Véu, adormecido e acordado, e o pilar de runas. O acordado ainda não está no jogo: é do portal |
| `itens/` | O relógio lunar nas oito fases da lua e o cano de feiticeiro |
| `folhas/` | As imagens |

As construções estão em texto em `art/cemetery.structure.json`, `art/sorcerer_castle.structure.json` e `art/veil_altar.structure.json`.

## Levar para o jogo

Como as peças do [bosque](../bosque/README.md#levar-para-o-jogo): `art/blocks_to_game.py` escreve os blocos e os itens, e `art/signs_and_boats.py` pinta as placas e os barcos.

O cemitério e o castelo têm andar embaixo da terra. Depois de exportar os dois com a ferramenta de estruturas, o elemento do `template_pool` passa a ser `magi:cellar`, com o campo `ground` dizendo quantas camadas ficam embaixo da grama.

## As imagens

![Madeira, árvores e varinha](folhas/1_madeira_e_varinha.png)
![Cemitério e itens](folhas/2_cemiterio_e_itens.png)
![Altar do Véu](folhas/3_altar_do_veu.png)
