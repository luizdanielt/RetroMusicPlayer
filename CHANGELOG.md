# Histórico de versões do Lado B

## 0.10.0 — 30/12/2026

Pacote que eu aprovei depois da auditoria: correções visuais,
responsividade e limpeza do que sobrou do app original.

- **Correções**: "BIBLIOTECA" não quebra mais no bloco poster da home
  (o texto empilhou: "Tua / biblioteca, / tuas regras."); o bloco
  "Virar o disco" do destaque não corta mais na rolagem.
- **Responsividade**: o app se adapta ao tamanho da tela de qualquer
  celular, bonito e organizado — masthead, poster, índice, destaque e
  título do player com tipografia fluida que enche a largura sem
  partir palavra, e tamanhos próprios para telas grandes e paisagem.
- **Limpeza**: saíram as configurações visuais herdadas que brigavam
  com o estilo oficial (tema, Material You, cor de destaque e
  variantes, fonte personalizada, snowfall, botão circular, desfoque
  ajustável, grade da home, banner/sugestões ligáveis) e o código
  morto dos 17 estilos antigos de player. Quem tinha alguma dessas
  preferências gravadas cai direto no visual oficial. Áudio,
  equalizador, fade, headset, letras e sincronização com o PC ficam
  como estavam.

## 0.9.0 — 30/12/2026

Home e player refeitos a partir das duas imagens que eu aprovei — a 0.8
não tinha chegado lá, e o cartão do player ficou feio no meu print
(bloco preto no rodapé, vazio enorme, progresso estranho).

- **Home igual à imagem aprovada**: masthead LADOB colado enchendo a
  largura (B âmbar), kicker com filete, linha "Discos · fitas · arquivo
  local" com filete e quadradinho âmbar. Abaixo, duas colunas: bloco
  poster âmbar "Tua biblioteca, tuas regras." à esquerda e o índice
  01–04 à direita, número âmbar, nome condensado, seta e filetes —
  sem os ícones genéricos de antes. Número do artista e código LB-
  do álbum direto na foto, sem caixinha escura atrás; álbum mostra
  título, artista e contagem. "Ver todos →" no lugar da setinha solta.
- **Player igual à imagem aprovada**: fundo na cor dominante da capa,
  escurecida em gradiente; topo "LADO B. / Tocando agora"; capa
  quadrada grande com sombra dura âmbar deslocada; título gigante em
  Barlow Condensed caixa alta sobreposto à parte inferior da capa;
  artista em etiqueta âmbar com texto preto; álbum/ano pequeno à
  direita; progresso fino papel/âmbar com ponto âmbar e tempos;
  controles equilibrados (aleatório, anterior, pause redondo âmbar
  grande, próxima, repetir), fileira secundária (favorito, letra,
  fila, timer) e, embaixo, "Letra sincronizada" com a linha atual da
  letra quando houver letra sincronizada (.lrc, tag ou cache LRCLIB);
  sem letra, convite discreto. Toque na capa ou na linha abre a letra
  completa direto. Fora o bloco preto de cartão do rodapé.
- Letras sincronizadas, sincronização com o PC (Wi-Fi e cabo, só
  novos, com porcentagem, nunca apaga) e o estilo único oficial sem
  seletor continuam como estavam.

## 0.8.0 — 30/12/2026

- **Letra direta**: tocar na capa com o player expandido abre a letra
  sincronizada direto, sem a caixinha "não encontrada" antes da busca.
  "Nenhuma letra encontrada" só aparece depois de buscar e não achar.
- **Sincronização com o PC**: tela "Sincronizar com o PC" nas
  configurações. Pelo Wi-Fi de casa, o programa Biblioteca Musical no PC
  serve a biblioteca na rede local com código de pareamento; o app baixa
  só o que é novo ou mudou, com porcentagem, e nunca apaga nada do
  celular. Pelo cabo, o programa do PC copia só os novos para a pasta
  Musicas do aparelho/cartão, também com porcentagem e sem apagar nada.
- **Artistas e álbuns como catálogo**: número âmbar no canto da foto do
  artista, código LB- na capa do álbum, nomes em Barlow Condensed caixa
  alta, contagem de faixas/álbuns, filetes finos, capas quadradas de
  canto reto — na home e nas abas Artistas/Álbuns. Fora o visual
  genérico de card arredondado.
- **Estilo cartão oficial**: a tela Tocando Agora fica travada na versão
  cartão, com acabamento Lado B. O seletor de estilos saiu das
  configurações — mexer ali não mudava nada mesmo, desde o Retro
  original. Quem tinha outro estilo salvo cai no cartão.

## 0.7.0 — 30/12/2026

Correção da regressão que eu vi no print da 0.6:

- Títulos das seções da home de volta: na 0.6 eles sumiram porque o
  título estava com largura 0dp e peso 0 — largura zero, só sobrava a
  setinha. Agora a etiqueta âmbar abraça o texto de novo.
- Fora os buracos pretos entre as seções: a lista de cada seção agora
  fecha a altura da seção, sem espaço fantasma.
- Masthead e etiquetas com a Barlow Condensed forçada no código, além
  do layout, pra fonte condensada aparecer de verdade no aparelho.

## 0.6.0 — 29/12/2026

Ajustes a partir dos prints da 0.4 no meu celular, mais as letras:

- Masthead LADO B maior e de fato em Barlow Condensed SemiBold, B âmbar.
- Saiu a saudação com avatar acima do masthead — quebrava o poster.
- "Em destaque" virou capa grande quadrada + bloco âmbar "Virar o disco",
  sem colagem de capas miúdas.
- Títulos de todas as seções da home como etiqueta âmbar com texto preto.
- Fotos de artista quadradas, na home e na aba Artistas. Círculo gigante
  destoava do resto.
- Lista de músicas com miniatura quadrada de canto reto e tipografia
  coerente; botão flutuante de aleatório quadrado âmbar.
- **Letras sincronizadas automáticas via LRCLIB**: busca ao abrir a
  letra, karaokê acompanhando a reprodução, cache local para offline,
  letra simples como reserva. `.lrc` local e tag embutida têm prioridade.

## 0.4.0 — 29/12/2026

Home refeita a partir da folha de inspirações que eu aprovei:
tipografia poster, índice numerado de catálogo, bloco âmbar, sulcos da
logo sob o masthead. Fora a metáfora de revista que eu rejeitei, fora o
nome da cidade no topo (virou "Som local · sem algoritmo") e capas
sempre quadradas, como capa de disco.

## 0.3.0 — 29/12/2026

Limpeza de identidade: Lado B em onboarding, toolbars, Sobre,
compartilhamento, pastas `LadoB/` e strings de todos os idiomas.
"Retro Music" só na atribuição e na licença. Acento âmbar como padrão,
sem Material You nascendo ligado.

## 0.2.0 — 29/12/2026

Primeira home editorial e tela Sobre com meu crédito
("Feito por Daniel Tenório em Batalha, Alagoas") e atribuição honesta
ao Retro Music Player abaixo. Saiu o "feito com amor na Índia" e os
links sociais do projeto original.

## 0.1.0 — 29/12/2026

Primeira versão compilada: logo oficial, paleta preto/papel/âmbar,
tema escuro, cor da capa na tela Tocando e pacote próprio
`br.daniel.ladob`, instalando ao lado do Retro original.
