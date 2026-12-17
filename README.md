# Operação Mundo — Android

Protótipo nativo Android, em Java. Android 8.0 ou superior. Dados e fotos locais, sem conta, servidor ou assinatura. **O APK não foi compilado no ambiente em que este código foi produzido: não há Android SDK/Gradle instalado e os servidores de dependências não estavam acessíveis.** O código precisa ser compilado e testado em um aparelho antes de uso regular.

## Compilar APK no GitHub (sem instalar Android Studio)

1. Extraia este ZIP. Crie um repositório privado no GitHub e envie o **conteúdo** da pasta OperacaoMundo (incluindo `.github`). Não publique dados pessoais nem fotos de uso.
2. Abra a aba **Actions** do repositório e selecione **Compilar APK Android**. O fluxo roda a cada push; também pode ser iniciado em **Run workflow**.
3. Após a execução bem-sucedida, abra a execução e baixe o artefato **OperacaoMundo-APK**. Extraia e instale `app-debug.apk` no Android. Autorize a instalação daquela origem somente se confiar no arquivo.
4. Builds de depuração em máquinas diferentes podem usar chaves diferentes. Para atualizações sem apagar os dados, mantenha uma chave de assinatura própria e estável (fora do repositório).

## Compilar localmente

Instale Android Studio ou JDK 17, Gradle 8.9 e Android SDK plataforma 35/build-tools 35.0.0. Abra esta pasta como projeto Gradle no Android Studio e faça Build > Build APK(s). Alternativamente, configure ANDROID_HOME e execute `gradle :app:assembleDebug`. Saída: `app/build/outputs/apk/debug/app-debug.apk`.

## Funcionamento

- Configure a senha mestra dos pais na primeira abertura. Ela é armazenada como hash PBKDF2 com salt, não como texto. Perder a senha pode exigir apagar os dados do app. Não há recuperação por servidor.
- Missões individuais e grupos, dificuldade aleatória e seis regiões de sorteio. Em cada dificuldade há três tarefas cotidianas e uma tecnológica; sorteios individuais escolhem tecnologia em 25% das vezes quando disponível. Grupos incluem três tarefas cotidianas e opcionalmente uma tecnológica. Pais podem editar tarefas, aprovar a missão e ajustar custo por conquista. O padrão é 10 pontos por bandeira. A aprovação mais recente define a região do resgate; os pontos são globais.
- Grade física: 6 linhas × 42 colunas; a última posição é vazia provisoriamente. Toque em uma posição para pesquisar o nome em inglês/português e associá-lo à bandeira. O catálogo de 254 candidatos reúne 249 códigos ISO 3166-1, Kosovo e quatro partes do Reino Unido; **não é a transcrição das 251 posições do mapa real**. A foto disponível não permitiu identificar todos os rótulos. Não inventamos a ordem. América do Norte, Central e Caribe ficam juntas; Antártida foi colocada em Oceania para manter seis grupos (convenção do jogo, não classificação geográfica formal). O catálogo permite resgatar apenas posições identificadas; a associação de nomes é livre, correção manual do estado raspado pede senha dos pais.
- Fotos: tire uma foto ou importe da galeria. Marque quatro cantos do mapa, depois quatro cantos da grade, em sentido horário a partir do superior esquerdo. O app corrige a perspectiva, salva a versão datada, a imagem da grade e as posições confirmadas. Na primeira foto usa uma heurística de cor laranja; nas seguintes compara também com a primeira. Sugestões podem falhar devido a luz, reflexos, bandeiras laranja e desalinhamento. Confira visualmente e confirme; marcações existentes não são removidas pela análise. O painel histórico permite abrir versões anteriores.
- O lembrete diário é opcional, aproximadamente às 19h, e depende de permissões do Android e do sistema. Não fotografa sozinho nem executa análise sem imagem nova. O processamento ocorre no aparelho após cada digitalização.
- Este protótipo não inclui detecção automática dos quatro cantos, reconhecimento textual dos nomes, sincronização, recuperação de senha ou exportação de histórico. Não desinstale ou apague dados sem backup manual: fotos e progresso são locais.

## Validação necessária

Primeiro teste em um aparelho Android: configurar senha, alterar tarefa, sortear, aprovar, resgatar após identificar uma bandeira, fotografar com câmera, importar foto, alinhar os cantos, conferir as sugestões, salvar duas versões e reabrir o histórico. Teste permissões de notificação e o lembrete. A taxa de acerto do detector ainda não foi medida em fotos do mapa real.
