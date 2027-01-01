# Armaduras, ferramentas e armas

As versões finais do que se veste e do que se segura. Tudo aqui está no jogo.

Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As peças em 3D têm também o `.bbmodel`, que abre no Blockbench.

| Pasta | O que tem |
|---|---|
| `cobra/` | Armadura de pele e ferramentas de presa, em 4 cores |
| `enguia/` | Armadura de pele e ferramentas de dente, em 4 cores |
| `salamandra/` | Armadura e ferramentas, em 4 cores, e a barra, a tesoura e o bloco de ouro reforçado |
| `basilisco/` | Armadura e ferramentas que envenenam |
| `dragoes/` | Armadura, ferramentas e a pele dos 4 dragões |
| `combate/` | Clava do ogro, adaga, lança, luvas, escudos, flechas, estilingue, capuz e capa |
| `chefes/` | Âncora, corrente, Espada Vigia, cajados, arraia, cetro, foice e manopla |
| `folhas/` | As imagens |

## Como ler os nomes

- **Cor:** `snake_skin_sand_helmet`, `eel_skin_red_sword`. Muda só a aparência.
- **Armadura vestida:** `_layer_1` e `_layer_2` são a pele da armadura. `_scales`, `_plumes` e `_relief` são as peças em relevo.
- **Em 3D:** `_model` é o que aparece na mão, e `_worn` é o que aparece no corpo. A clava na mão é a parte `club` do modelo do [ogro](../criaturas/chefes_e_feras).

O script [gear_to_game.py](../gear_to_game.py) leva tudo isto para dentro do mod.

## As imagens

![Kit de cobra](folhas/kit_de_cobra.png)
![Kit de enguia](folhas/kit_de_enguia.png)
![Kit de salamandra](folhas/kit_de_salamandra.png)
![Kit de basilisco](folhas/kit_de_basilisco.png)
![Kits de dragão](folhas/kit_de_dragao.png)
![Itens de combate](folhas/itens_de_combate.png)
![Armas dos chefes](folhas/armas_dos_chefes.png)
