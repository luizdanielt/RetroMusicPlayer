# Lado B — padrão visual

Player pessoal do Daniel Tenório, a partir do Retro Music Player (GPLv3).
Player editorial e underground do Daniel, bonito, sem cara de IA.
Não é uma revista: nada de edição, número, data de capa ou metáfora de publicação.
A cor da interface nasce da capa do álbum que está tocando.

## Paleta (única)

| Papel | Cor | Uso |
|---|---|---|
| Preto profundo | `#0E0E0F` | fundo, tinta |
| Papel | `#F2F0EB` | texto principal sobre preto |
| Papel apagado | `#B9B4A8` | texto secundário sobre preto |
| Âmbar | `#F4A623` | acento de marca: filetes, kickers, Play da logo |
| Cor da capa | extraída da arte | tela Tocando e destaques do álbum atual |

Nada de roxo por padrão. Nada de gradiente neon. A cor viva é da capa, não da marca.

### Contraste (conferido, WCAG)

- Papel `#F2F0EB` sobre preto `#0E0E0F`: **16,9:1** (AAA em qualquer tamanho)
- Âmbar `#F4A623` sobre preto: **9,5:1** (AAA, inclusive no kicker de 13sp)
- Papel apagado `#B9B4A8` sobre preto: **9,3:1** (AAA)
- Preto sobre âmbar: **9,5:1** (texto em botão âmbar)

## Tipografia editorial

- **Barlow Condensed SemiBold** (OFL): masthead, títulos de seção, kickers, botões da home.
  Caixa alta, `letterSpacing` 0,08–0,22 conforme o papel.
- **Barlow Condensed Medium**: subtítulo do cabeçalho e textos editoriais de apoio.
- **Manrope**: corpo de texto e listas.
- Escala: masthead 118sp · título da Sobre 56sp · seção 23sp · kicker 13sp · corpo 14–16sp.

## Forma e espaçamento

- Canto quase reto: raio de **4dp** em cards, banner e botões da home.
  Card arredondado padrão (16–40dp) é cara de app genérico; impresso é reto.
- Filete âmbar de 3dp sob o masthead; divisória fina de 1dp entre blocos editoriais.
- Margem lateral de 16dp; respiro vertical em múltiplos de 4dp.
- Botões de ação da home: contorno âmbar de 1dp, texto condensado em caixa alta.

## Telas

- **Início:** cabeçalho “LADO B” com kicker “Som local · sem algoritmo”, filete âmbar e
  subtítulo “Tua biblioteca, tuas regras.”; seções “Em destaque”, “Recém-chegados à
  coleção”, “Os mais tocados da casa”, “Virar o disco”.
- **Tocando:** cartaz do álbum (tema Gradient), cor da tela vindo da capa.
- **Sobre:** cabeçalho editorial, “Feito por Daniel Tenório em Batalha, Alagoas”,
  manifesto curto e atribuição honesta ao Retro Music Player (GPLv3) abaixo.

## Regras

- Nome é **Lado B** em todo lugar visível: launcher, notificações, widgets, atalhos.
  “Retro Music” só aparece na atribuição/licença.
- Sem conta, sem anúncio, sem algoritmo. A biblioteca é do Daniel, no cartão dele.
- Logo: “b” de sulcos concêntricos + Play âmbar, sem texto.

## v0.3 — limpeza de identidade (revisão Impeccable/Hallmark)

- Nome visível é **Lado B** em onboarding, toolbars, Sobre, compartilhamento,
  pastas de backup/letra (`LadoB/`) e strings de todos os idiomas. “Retro Music”
  só resta na atribuição ao projeto original e na licença GPLv3.
- Toolbar da home sem título: o cabeçalho já identifica o app; repetir é ruído.
- Sobre sem card de equipe nem seção de apoio do projeto original: cabeçalho do
  Daniel, atribuição compacta, código-fonte do fork e licenças.
- **Acento de marca é o âmbar `#F4A623` por padrão.** Material You (cor do papel
  de parede) não nasce ligado; só entra se o Daniel ligar nas configurações.
  Quem já tinha a v0.2 e nunca mexeu nisso recebe o âmbar ao atualizar; quem
  ligou de propósito mantém a escolha.
- Tipografia editorial referenciada pela família `@font/barlow_condensed`
  (Medium 500 / SemiBold 600), nunca pelo arquivo TTF solto.

## v0.4 — conceito sem revista (correção do Daniel, 29/12/2026)

- Daniel rejeitou a metáfora de revista: fora subtítulo de revista, "edição do
  dia", data por extenso, número de edição, aba "Capa" (agora "Início") e seção
  "Na capa" (agora "Em destaque"). O conceito é player editorial/underground
  pessoal dele — tipografia, filetes e cor da capa ficam; a encenação sai.

## v0.4 — folha de inspirações aprovada pelo Daniel (29/12/2026)

Ele aprovou o moodboard inteiro ("gostei de tudo") e autorizou misturar as
direções e usar código aberto compatível com crédito. Como entrou na home:

- **A · Tipografia poster:** "LADO B" a 92sp condensado, B em âmbar, mandando
  na tela; kicker "Batalha · Alagoas" e "Desde 2026" nos cantos.
- **B · Catálogo P&B:** atalhos viraram índice numerado seco de loja de disco
  (01 Histórico, 02 Adições recentes, 03 Mais tocadas, 04 Aleatório), linhas
  planas sobre o preto separadas por filete fino, sem card.
- **D/E · Poster laranja e preto / suíço:** bloco âmbar único com o subtítulo
  em preto; títulos de seção como etiqueta âmbar com texto preto condensado.
- **F · Brutalismo refinado:** cantos retos, moldura dura, contraste alto.
- **H · Disco/aparelho:** sulcos sob o masthead (3 linhas, como as da logo).
- **C/G · Zine/colagem:** capas grandes das seções com título-etiqueta por
  cima do bloco, sem card genérico.

Regras que continuam: não é revista (sem edição/data/número/capa), nada de
roxo, nada de clone de Spotify, acento âmbar padrão, cor da capa no Tocando.

- Ajuste do Daniel no mockup: kicker da home não é a cidade ("fica meio
  desconexo"). Virou "Som local · sem algoritmo" — conectado ao app, curto,
  underground. O crédito "Feito por Daniel Tenório em Batalha, Alagoas"
  continua na tela Sobre, porque ali é crédito, não kicker.
- Capa sempre quadrada 1:1, como capa de disco (pedido do Daniel no mockup:
  "as imagens não estão quadradas que nem um disco, né?"). Nada de retângulo
  largo cortando a arte na home nem nas listas de álbuns.

## v0.6 — ajustes dos prints + letras sincronizadas (29/12/2026)

- Masthead a 118sp em Barlow Condensed SemiBold direto
  (`@font/barlow_condensed_semibold`), B âmbar, sulcos embaixo. Sem
  saudação/avatar acima: o poster começa no kicker.
- "Em destaque": capa grande quadrada 1:1 + bloco âmbar "Virar o disco"
  com texto preto. Nada de colagem de capas miúdas.
- Título de seção é sempre etiqueta âmbar com texto preto condensado,
  em todas as seções da home, não só na primeira.
- Foto de artista é quadrada (canto de 4dp), na home e na aba Artistas.
  O `RetroShapeableImageView` forçava círculo; saiu dos itens de artista.
- Lista de músicas: miniatura quadrada de canto reto, título Manrope
  SemiBold, artista Manrope. Botão flutuante de aleatório quadrado
  âmbar, sem canto arredondado genérico.
- Letras sincronizadas automáticas via LRCLIB (lrclib.net): busca ao
  abrir a tela de letras, karaokê na LrcView existente, cache em
  `filesDir/ladob-lyrics/` (.lrc/.txt) para offline, letra simples como
  reserva e comportamento antigo por último. Online só título, artista,
  álbum e duração. Fonte registrada aqui e no README; nenhum código de
  terceiros novo, só a API pública.

## v0.7 — correção dos títulos de seção (30/12/2026)

Causa raiz da regressão da 0.6: em `section_recycler_view.xml` o título
estava `layout_width=0dp` + `layout_weight=0` numa LinearLayout, ou seja,
largura zero — só a seta aparecia. Regra: etiqueta de seção é
`wrap_content` abraçando o texto, com `Space` de peso 1 empurrando a seta
pra direita; a RecyclerView da seção fecha com
`layout_constraintBottom_toBottomOf=parent` pra não deixar buraco preto.
Barlow Condensed também é aplicada via `ResourcesCompat.getFont` no
masthead e nos títulos, não só no XML.

## v0.8 — letra direta, sincronização, catálogo, cartão (30/12/2026)

- Letra direta: toque na capa (player expandido) abre a tela de letras
  sincronizadas sem diálogo intermediário. "Nenhuma letra encontrada" só
  após a busca LRCLIB falhar e não haver letra local/embutida.
- Sincronização PC→celular pelos dois jeitos, regras do Daniel: só
  novos/alterados, progresso com porcentagem, nunca apagar do celular,
  sem conta. Wi-Fi: servidor HTTP na LAN no programa Biblioteca Musical
  (porta 8765, header `X-LadoB-Code` com código de 6 dígitos,
  `GET /api/list` com path/size/mtime/sha256, `GET /api/file?path=`);
  app grava via SAF na pasta escolhida (ex.: Music/LadoB), pula quem já
  existe com mesmo tamanho, confere sha256 do download. Cabo: o programa
  do PC detecta aparelho/cartão montado (incl. MTP) e copia só novos
  para `Musicas/`, via arquivo `.parcial` + rename. HTTP puro só na rede
  de casa, servidor ligado só durante a sincronização.
- Artistas/álbuns = catálogo numerado (Opção A aprovada em imagem):
  número âmbar no canto da foto do artista, código `LB-` no canto da
  capa do álbum, nome/título Barlow Condensed caixa alta, contagem
  pequena, filete fino, capa quadrada canto reto, sem card/sombra.
  Home + abas Artistas/Álbuns (grades). Modo lista ficou como estava.
- Estilo cartão oficial e travado: `NowPlayingScreen.Card` +
  `AlbumCoverStyle.Full` forçados na leitura da preferência; seletores
  de estilo removidos das configurações. Cartão preto canto reto com
  filete âmbar, capa quadrada, título papel e artista âmbar em Barlow
  caixa alta, cor da capa nos controles. Outros estilos viram código
  morto atrás da trava.

## v0.9 — home imagem A + player imagem B (30/12/2026)

Duas imagens aprovadas pelo Daniel viraram a referência literal:

- **Home (imagem A):** kicker âmbar com filete; LADOB poster colado a
  146sp enchendo a largura, B âmbar; linha "Discos · fitas · arquivo
  local" com filete e quadrado âmbar; duas colunas — poster âmbar
  "Tua biblioteca, tuas regras. / Sem playlist pronta. Só o que é teu."
  e índice 01–04 (número âmbar, nome Barlow caixa alta, seta, filete);
  seções com etiqueta âmbar e "Ver todos →"; artista com número âmbar
  direto no canto da foto quadrada; álbum com código LB- direto na
  capa, título condensado, artista e contagem com filete.
- **Player (imagem B):** fundo = cor dominante da capa (Palette)
  escurecida em gradiente até o preto; masthead central "LADO B." +
  "Tocando agora"; capa quadrada grande com sombra dura âmbar
  deslocada; título Barlow Condensed caixa alta gigante sobreposto à
  base da capa; artista em etiqueta âmbar/texto preto; álbum–ano
  pequeno à direita; progresso fino papel/âmbar com ponto âmbar;
  controles aleatório/anterior/pause redondo âmbar/próxima/repetir;
  secundária favorito/letra/fila/timer (cast fica no menu, onde o app
  suporta); "Letra sincronizada" com a linha atual quando houver
  letra sincronizada, toque abre a letra completa.
- Limites honestos: sem blur real da capa (gradiente da cor dominante),
  foto do artista não vira preto-e-branco sozinha, e título de 3 linhas
  em tela curta pode apertar os controles.

## v0.10 — responsividade + limpeza (30/12/2026)

- **Tipografia fluida:** masthead (um TextView só, LADO papel + B âmbar
  via span), poster, índice, destaque e título do player usam
  `autoSizeTextType=uniform` com piso/teto em dimens `ladob_*`;
  qualificadores `values-sw600dp`, `values-land` e
  `values-sw600dp-land` só onde a estrutura muda. Simulação com a
  fonte Barlow real: masthead 128/144/168/238sp em 320/360/412/600dp,
  poster sem partir palavra em nenhuma largura, fonte do sistema
  1,3× encolhe sem quebrar.
- **Correções:** poster empilhado em 3 linhas; destaque com constraint
  de baixo (a altura da capa/bloco agora conta na rolagem).
- **Estilo oficial sem volta:** configurações visuais herdadas
  removidas da UI e forçadas na leitura (preto total, âmbar
  `#F4A623`, sem Material You, fonte oficial, grade da home fixa);
  17 estilos antigos de player e diálogos órfãos deletados — resta o
  player oficial único. Áudio/equalizador/fade/headset intactos.
