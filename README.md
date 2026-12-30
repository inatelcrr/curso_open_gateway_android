# Aplicação para Andrid, desenvolvido durante o curso de capacitação em Open Gateway

🇺🇸 [Read in English](README.en.md)

Esse projeto é criado durante o curso de capacitação em Open Gateway, que pode ser conhecido nos links a seguir. O projeto em si é um aplicativo Android que utiliza as API do **Open Gateway** (CAMARA). Ele autentica o usuário pelo número de telefone com AWS Cognito e o fluxo de authorization code do Open Gateway, valida dados de identidade com KYC Match e executa um fluxo simulado de carona compartilhada. Para que ele funcione, é necessário o projeto de [backend](https://github.com/inatelcrr/curso_open_gateway_backend), que deve ser hospedado na AWS.

· Desenvolvido pelo xGMobile - Centro de Competência EMBRAPII Inatel em Redes 5G e 6G.

📖 Deseja conhecer mais sobre Open Gateway? Conheça nossos **cursos de capacitação online**:
- [Capacitação em Open Gateway - Android](https://online.inatel.br/curso/capacitacao-em-open-gateway-android/)
- [Capacitação em Open Gateway - iOS](https://online.inatel.br/curso/capacitacao-em-open-gateway-ios/)

Conheça também o projeto para iOS, que se encontra no seguinte repositório:
- [Aplicativo iOS](https://github.com/inatelcrr/curso_open_gateway_ios)

· Tags: Open Gateway, Kotlin, Jetpack Compose, Hilt, Room + SQLCipher, Retrofit/OkHttp, AWS Cognito

## Requisitos

| Item | Versão |
|---|---|
| Android Studio | Versão recente com suporte ao AGP 9.2 |
| JDK | 17 |
| Android SDK | Plataforma 36 (`minSdk` 26) |
| Dispositivo | Celular Android 8.0+ físico, com chip de uma operadora compatível e dados móveis ativos |
| Backend | Acesso ao backend do curso (app client do Cognito e endpoints do API Gateway) |

Emuladores e Wi-Fi não funcionam nos fluxos do Open Gateway, pois eles exigem a rede celular.

## Instalação

1. Clone o repositório e abra no Android Studio.

   ```bash
   git clone <url-do-repositorio>
   cd curso_open_gateway_android
   ```

2. Defina os valores do backend em `app/src/main/java/br/inatel/ogwcursoandroid/utils/AppConfiguration.kt`. Use os valores fornecidos para o seu ambiente e não os versione em repositório público.

   ```kotlin
   object AppConfiguration {
       val awsRegion = "<regiao-aws>"
       val cognitoClientId = "<cognito-app-client-id>"
       val mobileBaseUrl = "https://<host-da-api-mobile>/<stage>/"
       val authorizationCodeBaseUrl = "https://<host-da-api-authorization-code>/<stage>/"
   }
   ```

3. Confirme que o `local.properties` na raiz do projeto aponta para o seu Android SDK. O Android Studio cria o arquivo automaticamente:

   ```properties
   sdk.dir=/caminho/para/Android/sdk
   ```

4. Ative a depuração USB no celular e conecte-o. Desligue o Wi-Fi e mantenha os dados móveis ligados.

5. Compile e instale:

   ```bash
   ./gradlew installDebug        # build debug no dispositivo conectado
   ./gradlew assembleRelease     # build release
   ./gradlew test                # testes unitários
   ```

   Ou selecione a configuração `app` no Android Studio e clique em Run.

## Estrutura do projeto

```
app/src/main/java/br/inatel/ogwcursoandroid/
├── AppInit.kt        Classe Application (Hilt)
├── MainActivity.kt
├── services/         Managers (autenticação, KYC, carona, usuário, preferências) e camada de rede
├── ui/               Telas Compose e ViewModels (home, login, perfil, carona)
└── utils/            AppConfiguration (configurações do backend)
```

## Notas de segurança

- Não versione endpoints reais, client IDs, keystores nem o `local.properties`.
- Os tokens são armazenados criptografados com uma chave mantida no Android Keystore.
