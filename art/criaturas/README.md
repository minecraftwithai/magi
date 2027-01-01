# As criaturas

O desenho de cada criatura que está no jogo, e dos itens que ela solta. Cada peça tem um `.spec.json`, o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen). As criaturas têm também o `.bbmodel`, que abre no Blockbench, e o `.anim.json`, com todos os movimentos dela, feito com o [anima3d](https://github.com/minecraftwithai/anima3d). A lista completa está em [MOVIMENTOS.md](MOVIMENTOS.md).

| Pasta | Quem está nela |
|---|---|
| `1_bosque/` | Slime de elixir, coruja, pato, fada, elfo, unicórnio |
| `2_campo_e_montanha/` | Goblin, centauro, gigante, cobra, rato, javali, grifo, vaca-do-sol |
| `3_assombrados/` | Fantasma, fantasma antigo, lobisomem, aranha gigante e o filhote, feiticeiro das trevas, esqueleto da ilha |
| `4_mar/` | Sereia, flamingo, cavalo-marinho, caranguejo, enguia, mãe das marés |
| `5_nether/` | Salamandra, salamandra-mãe, espectro de alma |
| `6_dragoes/` | Dragões de fogo, gelo, raio e água |
| `chefes_e_feras/` | Ogro, basilisco, monstro do lago, monstro da fossa (`trench_leviathan`) |
| `folhas/` | Uma imagem de cada grupo |

## Levar uma mudança para o jogo

O jogo não lê estes arquivos. O [to_game.py](../to_game.py) junta desenho e movimentos e escreve os que ele lê, em `assets/magi/creatures/` e `assets/magi/textures/entity/`. Rode de novo depois de mudar um desenho ou um movimento:

```bash
python art/to_game.py art/criaturas <pasta das imagens do texture-gen>
```

Se uma cor ficar sem o desenho de uma das poses, ele para e avisa.

A vaca-do-sol (`sun_cow`) fica de fora: ela se move como a vaca do jogo, sem `.anim.json`, e as suas formas estão em `SunCowModel.java`. O pelo comprido é uma parte à parte, que some na tosa.

## Como ler os nomes

- **Cor:** `marsh_cobra_sand`, `salamander_soul`. Muda só a aparência.
- **Pose ou humor:** `_flying`, `_sleeping`, `_attack`, `_angry`. É a mesma criatura parada em outra posição, e alguns movimentos usam esse corpo.

## Tamanho no jogo

O desenho sai no tamanho certo, 16 pixels por bloco, menos nestes, que o código aumenta:

| Criatura | Aumento |
|---|---|
| Gigante, mãe das marés, salamandra-mãe | 1,5 vez |
| Aranha gigante, fantasma antigo | 1,25 vez |

## As imagens

![Bosque](folhas/1_bosque.png)
![Bosque, outras cores](folhas/1_variacoes_de_cor.png)
![Campo e montanha](folhas/2_campo_e_montanha.png)
![Campo e montanha, outras cores](folhas/2_variacoes_de_cor.png)
![Assombrados](folhas/3_assombrados.png)
![Assombrados, outras cores](folhas/3_variacoes_de_cor.png)
![Mar](folhas/4_mar.png)
![Mar, outras cores](folhas/4_variacoes_de_cor.png)
![Nether](folhas/5_nether.png)
![Nether, outras cores](folhas/5_variacoes_de_cor.png)
![Dragões de fogo e de gelo](folhas/6_dragoes_1.png)
![Dragões do raio e da água](folhas/6_dragoes_2.png)
![Itens dos dragões](folhas/6_itens.png)
