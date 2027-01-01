# Desenhos guardados

Peças prontas que ainda não entraram no jogo. Falta o código. Quando uma entra no mod, o desenho dela sai daqui e vai para `art/`.

Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo. As criaturas e as peças em 3D têm também o `.bbmodel`, que abre no Blockbench.

Cada criatura tem ainda o `.anim.json`, com todos os movimentos dela, feito com o [anima3d](https://github.com/minecraftwithai/anima3d). A lista completa está em [MOVIMENTOS.md](MOVIMENTOS.md).

| Pasta | O que tem |
|---|---|
| `1_bosque/` | Slime de elixir, coruja, pato, fada, elfo, unicórnio |
| `2_campo_e_montanha/` | Goblin, centauro, gigante, cobra, rato, javali, grifo, armaduras e ferramentas de cobra |
| `3_assombrados/` | Fantasma, fantasma antigo, lobisomem, aranha gigante e o filhote, feiticeiro das trevas, esqueleto da ilha |
| `4_mar/` | Sereia, flamingo, cavalo-marinho, caranguejo, enguia, mãe das marés, armaduras e ferramentas de enguia |
| `5_nether/` | Salamandra, salamandra-mãe, espectro de alma, armaduras e ferramentas de salamandra |
| `6_dragoes/` | Dragões de fogo, gelo, raio e água, armaduras e ferramentas de dragão |
| `chefes_e_feras/` | Ogro, basilisco, monstro do lago, monstro da fossa (`trench_leviathan`) |
| `itens_de_combate/` | Lança de cobra, luvas da aranha, escudo do gigante, flechas, estilingue, capuz do lobo, capa de invisibilidade |
| `torre/` | Lasca de pedra preciosa |
| `folhas/` | Uma imagem de cada grupo, para ver tudo junto |

Os itens que cada criatura solta estão na pasta dela. Os arquivos `grove_wand_*` e `loose_page`, soltos nesta pasta, são versões antigas da varinha e da página.

## Como ler os nomes

- **Cor:** `marsh_cobra_sand`, `salamander_soul`. Muda só a aparência.
- **Pose ou humor:** `_flying`, `_sleeping`, `_attack`, `_angry`. É a mesma criatura parada em outra posição, e alguns movimentos usam esse corpo.
- **Armadura vestida:** `_layer_1` e `_layer_2` são a pele da armadura. `_scales`, `_plumes` e `_relief` são as peças em relevo.

## Tamanho no jogo

O desenho sai no tamanho certo, 16 pixels por bloco, menos nestes, que o código precisa aumentar:

| Criatura | Aumento |
|---|---|
| Gigante, mãe das marés, salamandra-mãe | 1,5 vez |
| Aranha gigante, fantasma antigo | 1,25 vez |

## Cuidado ao passar para o código

Muitas caixas têm medida quebrada, como 3,6 pixels, mas a pintura delas tem sempre pixels inteiros (3). O `addBox` do jogo lê a pintura pela medida quebrada e pegaria pixels vazios. A caixa precisa ser criada com a medida inteira e esticada até o tamanho certo.

## As imagens

![Bosque](folhas/1_bosque.png)
![Bosque, outras cores](folhas/1_variacoes_de_cor.png)
![Campo e montanha](folhas/2_campo_e_montanha.png)
![Campo e montanha, outras cores](folhas/2_variacoes_de_cor.png)
![Kit de cobra](folhas/kit_de_cobra.png)
![Assombrados](folhas/3_assombrados.png)
![Assombrados, outras cores](folhas/3_variacoes_de_cor.png)
![Itens de combate](folhas/itens_de_combate.png)
![Mar](folhas/4_mar.png)
![Mar, outras cores](folhas/4_variacoes_de_cor.png)
![Kit de enguia](folhas/kit_de_enguia.png)
![Nether](folhas/5_nether.png)
![Nether, outras cores](folhas/5_variacoes_de_cor.png)
![Kit de salamandra](folhas/kit_de_salamandra.png)
![Dragões de fogo e de gelo](folhas/6_dragoes_1.png)
![Dragões do raio e da água](folhas/6_dragoes_2.png)
![Itens dos dragões](folhas/6_itens.png)
![Kits de dragão](folhas/kit_de_dragao.png)
