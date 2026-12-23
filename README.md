# iOS Launcher — protótipo Android 0.1

Launcher Android para testes no Galaxy S25 Ultra e Google Pixel 5.

## Recursos
- Lista e abre aplicativos instalados.
- Busca por nome.
- Grade de aplicativos, dock translúcido e visual inspirado no iOS.
- Painel visual demonstrativo.

O painel de controle é apenas visual nesta versão: os botões não alteram Wi-Fi, Bluetooth, lanterna, brilho ou volume do sistema. O app não emula iOS nem executa arquivos IPA.

## APK automático
Cada push na branch main executa a compilação no GitHub Actions. O APK de depuração fica disponível em Actions → Build Android APK → Artifacts, com o nome `ios-launcher-debug-apk`.

## Instalação
Baixe o APK no telefone, abra-o e autorize a instalação quando o Android solicitar. Depois selecione iOS Launcher como aplicativo de início padrão. Para voltar, escolha One UI Home ou Pixel Launcher nas configurações de aplicativos padrão.

## Requisitos de compilação
JDK 17, Gradle 8.11.1 e Android SDK Platform 35.

## Privacidade
O protótipo não usa internet, não coleta dados e não possui anúncios. A permissão QUERY_ALL_PACKAGES é usada para exibir os aplicativos instalados.
