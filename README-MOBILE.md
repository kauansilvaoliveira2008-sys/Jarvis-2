# Jarvis 2 — build pelo celular (sem PC)

Este pacote foi preparado para o GitHub Actions compilar o APK na nuvem.

## 1. Enviar o projeto
1. No celular, abra https://github.com e entre na sua conta.
2. Crie um repositório novo chamado `Jarvis-2` (pode ser privado).
3. Extraia este ZIP no celular usando o app **Files do Google** ou **ZArchiver**.
4. No repositório, use **Add file > Upload files** e envie o CONTEÚDO da pasta do projeto, mantendo as pastas `.github`, `app`, `gradle` e os arquivos `.kts` na raiz. Não envie a pasta externa `j2work` como uma pasta dentro do repositório.
5. Faça o commit na branch `main`.

## 2. Gerar o APK
1. No repositório, abra a aba **Actions**.
2. Se aparecer um aviso para habilitar workflows, toque em **I understand my workflows, go ahead and enable them**.
3. Abra **Build Jarvis 2 APK** e toque em **Run workflow** > **Run workflow**.
4. Aguarde ficar verde (sucesso). Abra a execução concluída.
5. Em **Artifacts**, toque em `Jarvis-2-debug-apk` para baixar o APK.
6. Extraia o ZIP do artefato e toque em `app-debug.apk` para instalar. Se o Android pedir, permita instalar apps dessa fonte.

## Limitação importante: conexão com a IA
O APK pode ser compilado sem `google-services.json`, mas a conversa com Gemini via Firebase não ficará operacional até configurar um projeto Firebase e adicionar `app/google-services.json`, habilitar Firebase AI Logic/Vertex AI e configurar App Check conforme a documentação oficial. O pacote não contém chave de API nem credenciais. Não coloque chaves secretas diretamente no código Android.
