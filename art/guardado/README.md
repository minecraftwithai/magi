# Desenhos guardados

Peças prontas e aprovadas que ainda não entraram no jogo. Quando uma entra no mod, o desenho dela sai daqui e vai para `art/`.

Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As peças em 3D têm também o `.bbmodel`, que abre no Blockbench. Algumas só têm a imagem: a armadura de cristal vestida (`_layer_1` e `_layer_2`), as fogueiras e as páginas dos livros.

| Pasta | O que tem |
|---|---|
| `veios/` | Os seis veios: minério, cristal bruto e lapidado, pó e bloco de luz. Os tijolos que não queimam e não derretem, a lanterna de seiva, o frasco de maré, o azeviche, o cabo reforçado e os seis cajados |
| `armaduras_de_cristal/` | As seis armaduras, uma de cada veio |
| `madeiras/` | A madeira das fadas e a da árvore antiga, com as duas varinhas |
| `plantas/` | As plantas do bosque, do mar, do Nether e dos lugares assombrados, e o salgueiro-sangrento |
| `oficio/` | Livros e as páginas deles, pilão, pote de captura, frascos, pós, correio e as seis fogueiras |
| `torre/` | `precious_shard`: lasca de pedra preciosa. Espera o pilão |
| `chefes/` | `salamander_flame*`: a chama dos cajados em desenho. No jogo, elas são partículas de fogo |
| `folhas/` | As imagens |

`grove_wand_*` e `loose_page` são versões antigas da varinha e da página.

O que já está no jogo: [criaturas](../criaturas/README.md) e [armaduras, ferramentas e armas](../equipamentos/README.md).

## Como ler os nomes

- **Veio:** `sap` é seiva, `ember` é brasa, `frost` é geada, `storm` é tempestade, `tide` é maré e `veil` é Véu.
- **Madeira:** `fairy` é a das fadas e `ancient` é a da árvore antiga.
- **Na mão e no inventário:** `_in_hand` é a peça em 3D que aparece na mão. `_icon` é o ícone de uma planta ou de um bloco.

## Ao levar para o jogo

- Os minérios são só o desenho do cristal, com o fundo transparente. A pedra, a ardósia ou o basalto de trás é a do próprio Minecraft.
- `ember_dust` é o pó de brasa novo, no mesmo feitio dos outros pós. Ele substitui o que está no mod.
- `_fire` e `_log_lit` das fogueiras são tiras animadas, no mesmo tempo da fogueira do jogo.

## As imagens

![Minérios, cristais e pós](folhas/1_minerios.png)
![Blocos de luz e lanterna](folhas/2_luz_e_lanterna.png)
![Cajados](folhas/3_cajados.png)
![Armaduras de cristal](folhas/4_armaduras_de_cristal.png)
![Madeiras e varinhas](folhas/5_madeiras.png)
![Plantas](folhas/6_plantas.png)
![Ofício](folhas/7_oficio.png)
![Páginas dos livros](folhas/8_paginas_dos_livros.png)
