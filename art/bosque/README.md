# Minérios, madeiras, plantas e ofício

Os desenhos que já estão no jogo. Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As peças em 3D têm também o `.bbmodel`, que abre no Blockbench. Algumas só têm a imagem: a armadura de cristal vestida (`_layer_1` e `_layer_2`) e as fogueiras.

| Pasta | O que tem |
|---|---|
| `veios/` | Os seis veios: minério, cristal bruto e lapidado, pó e bloco de luz. Os tijolos que não queimam e não derretem, a lanterna de seiva, o frasco de maré, o azeviche, o cabo reforçado e os seis cajados |
| `armaduras_de_cristal/` | As seis armaduras, uma de cada veio |
| `ferramentas_de_cristal/` | Espada, picareta, machado, pá e enxada de cada veio |
| `madeiras/` | As madeiras das fadas, da árvore antiga e do salgueiro-sangrento, com as três varinhas |
| `plantas/` | As plantas do bosque, do mar, do Nether e dos lugares assombrados |
| `oficio/` | Pilão, pote de captura, frascos, pós, lasca de pedra preciosa, correio e as seis fogueiras |
| `folhas/` | As imagens |

## Como ler os nomes

- **Veio:** `sap` é seiva, `ember` é brasa, `frost` é geada, `storm` é tempestade, `tide` é maré e `veil` é Véu.
- **Madeira:** `fairy` é a das fadas e `ancient` é a da árvore antiga.
- **Na mão e no inventário:** `_in_hand` é a peça em 3D que aparece na mão. `_icon` é o ícone de uma planta ou de um bloco.

## Levar para o jogo

Depois de gerar as imagens com o texture-gen, `python art/blocks_to_game.py <pasta das imagens>` escreve as texturas, os modelos e os estados dos blocos.

As placas e os barcos não têm desenho próprio: `python art/signs_and_boats.py <jar do Minecraft> <pasta das imagens>` pinta os do mangue com os tons de cada madeira.

- Os minérios são só o desenho do cristal, com o fundo transparente. A pedra, a ardósia ou o basalto de trás é a do próprio Minecraft.
- `_fire` e `_log_lit` das fogueiras são tiras animadas, no mesmo tempo da fogueira do jogo.

## As imagens

![Minérios, cristais e pós](folhas/1_minerios.png)
![Blocos de luz e lanterna](folhas/2_luz_e_lanterna.png)
![Cajados](folhas/3_cajados.png)
![Armaduras de cristal](folhas/4_armaduras_de_cristal.png)
![Madeiras e varinhas](folhas/5_madeiras.png)
![Plantas](folhas/6_plantas.png)
![Ofício](folhas/7_oficio.png)
![Ferramentas de cristal](folhas/8_ferramentas_de_cristal.png)
