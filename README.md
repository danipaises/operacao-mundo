# Operação Mundo 2.0 — Android

Reconstrução da interface, lógica de missões e fluxo de digitalização. Aplicativo Android instalável por APK, sem servidor, sem internet durante o uso. Interface local embarcada em WebView; câmera, galeria, armazenamento, senha e notificações usam APIs Android. Android 8+ (API 26). ID separado `br.com.dpsw.operacaomundo.v2`, portanto instala ao lado da primeira versão e começa com dados novos. Não desinstale a versão anterior se tiver progresso nela: não há migração automática.

## Compilar pelo GitHub

O fluxo `.github/workflows/apk.yml` usa Ubuntu 24.04, Java 17, setup-android v4 com pacotes explícitos e Gradle 8.9. Envie os arquivos para o repositório em uma branch separada (`rebuild-v2`) ou um novo repositório. Na aba Actions, abra a execução dessa branch; se concluída com sucesso, baixe o artefato OperacaoMundo-APK, extraia e instale app-debug.apk. A compilação nativa **não foi executada neste ambiente**, que não dispõe do SDK Android e Gradle.

## Regras e telas

- Início: progresso de 251 posições, pontos por região, número de fotos e progresso regional. Seis regiões: África, Ásia, Europa, Oceania, América do Sul, América do Norte/Central/Caribe.
- Missões: sorteio de região e dificuldade; individual ou grupo de até três desafios. Um desafio tecnológico por dificuldade, no máximo, somente quando existem três cotidianos; a chance de tecnologia em missões individuais é 25% quando disponível; grupos priorizam tarefas domésticas. A configuração inicial não contém escola. Higiene, refeições e descanso não dependem do jogo. Os pais podem ajustar atividades adequadas, sem punições.
- Pontos: somente após aprovação parental; pontos vinculados à região sorteada, custo inicial 10 por bandeira, ajustável. Ao resgatar, o app sorteia uma posição cadastrada e ainda não raspada da região; confirma a raspagem separadamente. Sem saldo negativo ou perda por inatividade.
- Pais: senha inicial de 6+ caracteres; hash PBKDF2 SHA-256 com salt; aprovação, devolução, edição/exclusão/criação de tarefas, nível, categoria, pontos, custo de resgate, alteração de senha, lembrete e rótulo de temporada escolar. Sem recuperação remota. A proteção é local e não é um sistema de segurança contra quem controla o aparelho ou modifica o APK.
- Mapa: 6 fileiras e 42 colunas, 251 posições válidas provisoriamente e a última vazia. Busca inglês/português, associação manual de nomes, confirmação de raspagem. O catálogo auxiliar de 254 entradas não representa uma transcrição exata do mapa: a foto original tem rótulos pequenos demais. O mapeamento real está por cadastrar. Antártida está na Oceania apenas como convenção para manter seis regiões; pode exigir alteração quando o mapa for confirmado.
- Scanner: câmera ou galeria; sugestão experimental de cantos do contorno escuro e da faixa inferior, ajuste manual dos quatro cantos; transformação projetiva e análise de cor de 251 células, comparação com a primeira foto; revisão antes de confirmar. Detecta posição, não texto nem identidade visual da bandeira. Luz, cobertura dourada, bandeiras de cor parecida e erros de alinhamento podem produzir falsos resultados. Não faz fotos sozinho. Não requer IA externa ou serviço de nuvem.
- Histórico: imagens corrigidas e grade com data, quantidade e posições confirmadas; histórico de missões e pontos. Fotos e dados armazenados no aparelho. Lembrete opcional às 19h, sujeito a permissão e políticas de bateria do Android. Não há exportação/backup ou sincronização nesta versão.

## Validação

`node --check app/src/main/assets/app.js` passou. `tests/smoke.py` passou usando Chromium com ponte Android simulada (configuração de senha, sorteio de grupo, aprovação, saldo, grade de 252 espaços, identificação de posição, transformação de perspectiva e detector em uma imagem sintética, histórico). Não equivale a testar o APK. É necessário validar a câmera, armazenamento nativo, notificações, permissões, a precisão do scanner em fotos reais e a compilação Java/Gradle em aparelho ou CI.
