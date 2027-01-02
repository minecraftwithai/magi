# Os livros que se escrevem sozinhos

Os desenhos que já estão no jogo. Cada `.spec.json` é o desenho em texto do [texture-gen](https://github.com/minecraftwithai/texture-gen): com ele a ferramenta gera a imagem de novo.

| Peça | O que é |
|---|---|
| `book_of_plants`, `book_of_creatures`, `book_of_potions`, `book_of_spells` | Os quatro livros, na mão e no inventário |
| `field_books.png` | A folha com as quatro capas, as molduras, os selos, as estrelas, as setas e o círculo de runas |

Onde fica cada peça da folha está em `gui_sheets/field_books.json`, e o lugar de cada coisa na página, em `gui_screens/field_*.json`, nos arquivos do mod. A criatura da página é a do próprio jogo: a tela a mede e a encaixa na moldura.

![O desenho das páginas](8_paginas_dos_livros.png)

![As páginas no jogo](../livros_no_jogo.png)
