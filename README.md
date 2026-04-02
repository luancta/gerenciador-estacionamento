# Gerenciador de Estacionamento

API Spring Boot (Kotlin) para processar eventos de estacionamento (`ENTRY`, `PARKED`, `EXIT`) e consultar faturamento por setor.

## Arquitetura Hexagonal (resumo)

O projeto segue arquitetura hexagonal (ports and adapters):

- O **dominio** concentra regras de negocio (`domain`).
- Os **casos de uso** orquestram fluxos (`application/usecase`).
- As **portas** definem contratos de entrada e saida (`application/port/in` e `application/port/out`).
- Os **adaptadores** implementam integracoes web, persistencia e simulador (`web`, `infrastructure`, `integration`).

Com isso, regra de negocio fica desacoplada de framework, banco e transporte HTTP.

## Estrutura do projeto

```text
src/main/kotlin/com/luancta/gerenciador/estacionamento/
  web/                  # controllers, dto, mapeamentos de entrada/saida
  application/
    usecase/            # orquestracao dos casos de uso
    port/in/            # contratos de entrada
    port/out/           # contratos de saida
    model/              # modelos da camada de aplicacao
  domain/               # entidades, servicos de regra, excecoes, repositories
  infrastructure/       # adaptadores de persistencia
  integration/garage/   # cliente do simulador de garagem
  bootstrap/            # carga inicial de setores e vagas no startup

src/main/resources/
  application.properties
  db/migration/         # scripts Flyway
```

## Principais regras de negocio

As regras abaixo estao implementadas nos casos de uso e no servico de precificacao:

- **30 minutos iniciais gratis**: permanencias de ate 30 minutos nao geram cobranca.
- **Cobranca por hora com arredondamento para cima**: depois da franquia inicial, cobra por hora cheia.
- **Horas operacionais do setor**: o calculo considera apenas o periodo dentro de `open_hour` e `close_hour`.
- **Regra de pernoite**: para cada fechamento atravessado pela estadia, e aplicada taxa fixa de `R$ 80,00`.
- **Extrapolacao de tempo maximo (`duration_limit_minutes`)**: o `EXIT` continua permitido, mas aplica:
  - multa fixa de `R$ 80,00`; e
  - valor adicional referente ao total de horas de permanencia da estadia (com arredondamento para cima).
- **Tarifa dinamica no `PARKED` por ocupacao do setor**:
  - `< 25%`: desconto de 10%
  - `<= 50%`: preco base
  - `<= 75%`: acrescimo de 10%
  - `< 100%`: acrescimo de 25%
  - `100%`: setor indisponivel (`SectorClosedException`)
- **Validacao de horario para entrada**:
  - no `ENTRY`, quando `sector`/`sectorId` e informado;
  - no `PARKED`, como retrovalidacao quando a estadia ainda nao conhecia o setor.

## Como iniciar a aplicacao

### Pre requisitos

- Java 21
- Docker

### Frameworks e dependencias principais

Runtime:

- Kotlin + Spring Boot
- `spring-boot-starter-web` (API REST)
- `spring-boot-starter-data-jpa` (persistencia/JPA)
- `spring-boot-starter-validation` (validacao de entrada)
- Flyway (`flyway-core` + `flyway-mysql`) para migracoes
- MySQL Connector/J (`com.mysql:mysql-connector-j`)
- Springdoc OpenAPI (`springdoc-openapi-starter-webmvc-ui`) para Swagger

Testes:

- `spring-boot-starter-test` + JUnit 5
- Cucumber (`cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`) para BDD
- H2 (`com.h2database:h2`) para testes em memoria

### Opcao 1 - Rodar tudo com Docker Compose

```powershell
Set-Location "E:\Dev\estapar\gerenciador-estacionamento"
docker compose up --build
```

### Opcao 2 - Rodar app local e dependencias em Docker

1. Suba apenas banco e simulador:

```powershell
Set-Location "E:\Dev\estapar\gerenciador-estacionamento"
docker compose up -d mysql garage-sim
```

2. Suba a aplicacao via Gradle:

```powershell
Set-Location "E:\Dev\estapar\gerenciador-estacionamento"
.\gradlew.bat bootRun
```

A API sobe na porta `3003`.

## Swagger e OpenAPI

Com a aplicacao rodando:

- Swagger UI: `http://localhost:3003/swagger-ui.html`
- OpenAPI JSON: `http://localhost:3003/v3/api-docs`
- OpenAPI YAML: `http://localhost:3003/v3/api-docs.yaml`

Para detalhes de endpoints e exemplos, veja `SWAGGER.md`.

## BDD e cenarios de testes automatizados

O projeto usa **BDD com Cucumber** para validar fluxos ponta a ponta da API.

Cobertura principal:

- `webhook.feature`: cenarios de `ENTRY`, `PARKED`, `EXIT`, validacoes e respostas esperadas.
- `revenue.feature`: cenarios de consulta de faturamento por data e setor.

Arquivos importantes:

- Features: `src/test/resources/features/`
- Steps: `src/test/kotlin/com/luancta/gerenciador/estacionamento/bdd/ParkingBddStepDefinitions.kt`
- Suite Cucumber: `src/test/kotlin/com/luancta/gerenciador/estacionamento/bdd/CucumberTestSuite.kt`

Executar apenas BDD:

```powershell
Set-Location "E:\Dev\estapar\gerenciador-estacionamento"
.\gradlew.bat cucumberTest --no-daemon
```

Executar suite completa (unitarios + integracao + BDD):

```powershell
Set-Location "E:\Dev\estapar\gerenciador-estacionamento"
.\gradlew.bat test --no-daemon
```

## Testes

```powershell
Set-Location "E:\Dev\estapar\gerenciador-estacionamento"
.\gradlew.bat test --no-daemon
```
