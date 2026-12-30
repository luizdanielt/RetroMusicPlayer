# Lado B

Meu player de música pessoal para Android. Fiz a partir do
[Retro Music Player](https://github.com/RetroMusicPlayer/RetroMusicPlayer),
que já era um player local muito bom, e fui deixando ele com a minha cara:
editorial, underground e bonito, com a cor da tela nascendo da capa do
álbum que está tocando.

Sem conta, sem anúncio, sem algoritmo. Minha biblioteca fica no meu
cartão, do meu jeito: tua biblioteca, tuas regras.

**Baixar:** [Lado-B.apk](https://github.com/luizdanielt/RetroMusicPlayer/releases/download/lado-b-v0.1/Lado-B.apk)
(o link é sempre o mesmo; a versão nova substitui a anterior na release)

## Como ele é

- Preto profundo `#0E0E0F`, papel `#F2F0EB` e um único acento âmbar
  `#F4A623`. Nada de roxo por padrão, nada de clone de streaming.
- Tela inicial tipo poster: LADOB gigante em Barlow Condensed enchendo a
  largura, bloco âmbar "Tua biblioteca, tuas regras." ao lado do índice
  numerado de catálogo (01 Histórico, 02 Adições recentes, 03 Mais
  tocadas, 04 Aleatório), etiquetas âmbar de seção, artistas numerados e
  álbuns com código LB- na capa — sempre quadrada, como capa de disco.
- Tela Tocando na cor da capa: capa quadrada com sombra dura âmbar,
  título gigante sobreposto, artista em etiqueta âmbar, progresso fino
  com ponto âmbar e a linha atual da letra sincronizada embaixo.
- Logo própria: o "b" de sulcos concêntricos com o Play âmbar no vão.
- Tela Tocando com a cor vindo da capa do álbum.
- O padrão visual está registrado em [DESIGN.md](DESIGN.md) e o histórico
  de versões em [CHANGELOG.md](CHANGELOG.md).

## O que ele faz

- Toca a biblioteca local (MP3 e companhia), com álbuns, artistas,
  playlists, fila, aleatório e tudo que o Retro já fazia bem.
- **Letras sincronizadas automáticas**: ao abrir a letra de uma música,
  o app busca a versão sincronizada no [LRCLIB](https://lrclib.net)
  (gratuito, sem conta e sem chave), mostra em karaokê acompanhando a
  reprodução e guarda em cache no aparelho para funcionar offline.
  Só vão para a rede o título, o artista, o álbum e a duração da faixa.
  Arquivo `.lrc` local e letra embutida na tag continuam tendo prioridade.
- **Sincronização com o PC, pelos dois jeitos**: pelo Wi-Fi de casa
  (o programa Biblioteca Musical no PC mostra um endereço e um código;
  no app, Configurações → Sincronizar com o PC, escolhe a pasta de
  destino uma vez e toca em sincronizar) e pelo cabo USB (o programa do
  PC detecta o celular/cartão montado e copia para a pasta Musicas).
  Nos dois: só músicas novas ou alteradas, progresso com porcentagem e
  nada é apagado do celular, nunca. Sem conta, só na rede local.
- Artistas e álbuns como catálogo de loja de disco: número no canto da
  foto, código LB- na capa, nomes condensados em caixa alta.
- A tela Tocando Agora tem um estilo só, oficial e sem seletor: fundo
  na cor da capa, título condensado gigante, etiqueta âmbar e a linha
  da letra sincronizada — é a cara do Lado B e pronto.
- O visual se adapta ao tamanho da tela do celular onde estiver
  instalado, sem perder a organização.
- Instala ao lado do Retro original, sem brigar com ele
  (pacote `br.daniel.ladob`).

## Como compilar

O build roda no GitHub Actions a cada push na branch `dev`
(workflow `.github/workflows/lado-b.yml`): Java 21, baixa as fontes
Barlow Condensed do Google Fonts e compila o flavor `fdroid` em debug,
publicando o APK na release. Localmente é o Gradle de sempre:

```sh
./gradlew :app:assembleFdroidDebug
```

## Licença e créditos

GPLv3, igual ao projeto original — ver [LICENSE.md](LICENSE.md).

O Lado B é um fork do Retro Music Player, de Hemanth Savarla e
contribuidores. O trabalho pesado de player é deles; eu mudei a cara,
o nome, os padrões e fui adicionando o que faltava pra mim. Os avisos
de copyright originais continuam no código, como a licença pede.

A fonte Barlow Condensed é do Jeremy Tribby, sob a SIL Open Font
License 1.1. As letras sincronizadas vêm do LRCLIB, um banco aberto
mantido pela comunidade.

Feito por Daniel Tenório em Batalha, Alagoas.
