# Recife das Marés

Os desenhos do coqueiro, do santuário submerso e dos itens do recife. Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As peças em 3D têm também o `.bbmodel`, que abre no Blockbench.

| Pasta | O que tem |
|---|---|
| `madeira/` | A madeira de coqueiro: tronco, tábuas, folhas, broto, porta e alçapão. O tronco fino e a folha comprida da árvore, o coco, o coco aberto e a varinha |
| `santuario/` | Pedra, tijolos, tijolos de ondas e tijolos gastos, o coral vivo e morto, e o altar de coral, apagado e aceso |
| `itens/` | Lágrima de mar, frasco de concha, rede de pesca, balde com cavalo-marinho, e a malha da rede em volta de quem ela prende |
| `folhas/` | As imagens |

O santuário está em texto em `art/sunken_sanctuary.structure.json`.

## Levar para o jogo

Como as peças do [bosque](../bosque/README.md#levar-para-o-jogo): `art/blocks_to_game.py` escreve os blocos e os itens, e `art/signs_and_boats.py` pinta as placas e os barcos. O coco verde é o maduro com outras cores, feitas pelo primeiro.

O santuário fica no fundo do mar. Depois de exportar com a ferramenta de estruturas, o arquivo em `worldgen/structure` passa a ser do tipo `magi:sunken`:

| Campo | O que diz |
|---|---|
| `tall` | A altura dele. O topo nunca sai da água |
| `least_depth` | A profundidade que o mar precisa ter ali |
| `reach` | Até que distância do meio o lugar todo precisa ser recife e ter essa profundidade |

## As imagens

![Coqueiro e varinha](folhas/1_coqueiro_e_varinha.png)
![Blocos do santuário](folhas/2_blocos_do_santuario.png)
![Itens](folhas/3_itens.png)
