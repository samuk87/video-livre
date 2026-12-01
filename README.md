# Vídeo Livre — Android

Aplicativo Android simples para baixar arquivos de mídia por URL direta, quando a fonte autoriza o download. Links do YouTube são encaminhados ao aplicativo oficial do YouTube.

## Limitação importante
Este app **não extrai nem baixa vídeos do YouTube**. Ele também não converte um link de página em arquivo de mídia: o campo deve receber uma URL direta de arquivo (por exemplo, `.mp4` ou `.mp3`) hospedado por uma fonte que permita o download. A extensão/qualidade depende do arquivo fornecido pelo servidor.

## Gerar o APK
1. Crie um repositório no GitHub e envie todo o conteúdo desta pasta.
2. Abra a aba **Actions** do repositório.
3. Execute **Build Android APK** (ou aguarde o build após enviar para `main`).
4. Abra a execução concluída e baixe o artefato `video-livre-debug-apk`.
5. Extraia o ZIP e instale `app-debug.apk` no Android. Talvez seja necessário autorizar a instalação pelo navegador/gerenciador de arquivos.

Para compilar localmente, abra a pasta no Android Studio e execute `assembleDebug`.

## Requisitos
- Android 6.0 ou superior (API 23+).
- Android 14 é compatível.
