# Sales Report

Serviço Spring Boot para estruturar relatórios de vendas em MongoDB. O projeto usa migrations do Flamingock para inserir e reverter dados iniciais de relatórios.

## Stack

- Java 25
- Spring Boot 4.1.4
- Maven
- MongoDB 8.0.40
- Spring Data MongoDB
- Flamingock 1.4.5
- Lombok

## Pré-requisitos

- JDK 25 configurado no `JAVA_HOME` ou na IDE (qualquer fornecedor compatível);
- Docker e Docker Compose para executar o MongoDB local;
- Maven Wrapper (`./mvnw`), incluído no projeto.

## Configuração local

O projeto não versiona credenciais reais. A configuração local fica em `src/main/resources/application-local.properties` — arquivo ignorado pelo Git, pelo build da imagem e pelo empacotamento Maven (nunca committar nem incluir no JAR). O repositório já fornece um arquivo local com credenciais de desenvolvimento; altere-as se necessário:

```properties
# Variável usada pelo Compose e pela aplicação local
SPRING_DATA_MONGODB_URI=mongodb://sales-report:sales-report-local@localhost:27017/sales_report?authSource=admin

# Propriedade carregada pelo Spring quando o perfil "local" está ativo
spring.data.mongodb.uri=${SPRING_DATA_MONGODB_URI}

# Lidas pelo Compose via env_file: configuram o root user do container
MONGO_INITDB_ROOT_USERNAME=sales-report
MONGO_INITDB_ROOT_PASSWORD=sales-report-local
MONGO_INITDB_DATABASE=sales_report
```

O `application.properties` versionado usa apenas `spring.data.mongodb.uri=${SPRING_DATA_MONGODB_URI:}`, sem credenciais. Substitua as senhas acima por valores locais seguros antes de usar.

1. Se necessário, ajuste `src/main/resources/application-local.properties` com suas credenciais locais.

2. Suba o MongoDB (o Compose falha se o arquivo não existir):

```bash
docker compose up -d mongodb
```

O Compose lê `src/main/resources/application-local.properties` como `env_file` e publica a porta apenas em `127.0.0.1`.

3. Confira o container:

```bash
docker compose ps
```

Se o volume já tiver sido criado com outras credenciais, o Compose não altera o usuário existente. Para recriar um banco local descartável:

```bash
docker compose down -v
docker compose up -d mongodb
```

> `docker compose down -v` remove os dados persistidos do MongoDB.

## Executando

O projeto compila com `maven.compiler.release=25`. Garanta que o `JAVA_HOME` aponte para um JDK 25 antes de executar o wrapper:

```bash
export JAVA_HOME=/caminho/para/jdk-25
./mvnw -version
```

Com Maven, ativando o perfil `local` (usa `src/main/resources/application-local.properties`):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

No IntelliJ IDEA, execute `SalesReportApplication` com o Active profile `local` (já configurado na run configuration versionada).

Para rodar o JAR empacotado sem Maven, use o arquivo `local.vmoptions`: ele ativa o perfil `local`, carrega `src/main/resources/application-local.properties` como configuração adicional (o arquivo fica fora do JAR) e limita o heap em 512 MB. Execute a partir da raiz do projeto:

```bash
./mvnw clean package
java @local.vmoptions -jar target/sales-report-0.0.1-SNAPSHOT.jar
```

O mesmo conteúdo também pode ser colado no campo **VM options** de qualquer run configuration.

Sem o perfil `local`, o perfil `default` é ativado automaticamente e exige `SPRING_DATA_MONGODB_URI` por variável de ambiente. Esse é o modo usado em ambientes compartilhados; não há URI nem credenciais padrão no perfil normal.

A aplicação usa a porta `8080` por padrão.

## Migrations

As migrations ficam em `src/main/java/com/example/sales/report/migration` e são descobertas pela anotação `@EnableFlamingock` em `SalesReportApplication`.

- `_0001__MigrationAddReportQ3retailB2B` lê `src/main/resources/migration/report/add-report-q3-retail-b2b-20261101.json` e insere o relatório `REPORT_Q3_RETAIL_B2B` se ele ainda não existir. Documentos criados pela migration recebem o marcador `createdByMigrationId`.
- `_0002__CreateSalesReportNameUniqueIndex` garante o índice único `reports_name_unique` sobre `reports.name`. O rollback não remove o índice porque ele pode já existir antes da migration e é uma invariância de integridade.

O rollback do relatório remove apenas documentos com `createdByMigrationId` igual ao ID da migration; relatórios preexistentes nunca são apagados. A inserção é idempotente e o índice único protege contra corridas entre instâncias.

O JSON de entrada contém apenas parâmetros aceitos por `SalesReportParams`:

```json
{
  "name": "REPORT_Q3_RETAIL_B2B",
  "status": "OPEN",
  "granularity": "WEEK",
  "period": {
    "year": 2026,
    "quarter": 3,
    "startDate": "2026-07-01",
    "endDate": "2026-09-30"
  },
  "criteria": {
    "sellingProgram": "RETAIL",
    "customerRelationship": "B2B"
  },
  "branches": []
}
```

## Testes

Execute todos os testes:

```bash
./mvnw test
```

Execute somente os testes unitários determinísticos:

```bash
./mvnw -Dtest=UtilTests,ProcessMigrationServiceImplTests,MigrationAddReportQ3retailB2BTests,CreateSalesReportNameUniqueIndexTests test
```

Os testes unitários cobrem parsing JSON com falha explícita, validações, persistência de relatórios, idempotência, rollback seguro e criação do índice único. O smoke test de contexto usa `flamingock.management-mode=UNMANAGED` e uma URI de teste sem credenciais para não executar migrations contra um MongoDB durante a suíte.

## Build e Docker

Gerar o JAR:

```bash
./mvnw clean package
```

Construir a imagem:

```bash
docker build -t sales-report .
```

O Dockerfile usa imagens oficiais `azul-zulu` 25 em variantes `headless`, executa os testes no build e mantém o processo como usuário não-root. O `HEALTHCHECK` verifica a liveness do processo, pois o serviço não expõe HTTP ou Actuator.

Executar a imagem, usando um MongoDB acessível pelo container, requer fornecer `SPRING_DATA_MONGODB_URI` com uma configuração adequada para o ambiente.

## Estrutura principal

```text
src/main/java/com/example/sales/report
├── config/       configurações do MongoDB, Jackson e Flamingock
├── dto/          parâmetros de entrada dos relatórios
├── exception/    exceções de domínio
├── migration/    migrations e serviços de processamento
├── model/        documentos e modelos de domínio
└── repository/   repositórios Spring Data MongoDB

src/main/resources
└── migration/    JSONs usados pelas migrations

src/test/java     testes unitários e smoke test do contexto
application-local.properties  configuração local ignorada pelo Git (não committar)
compose.yaml      MongoDB local restrito a localhost
Dockerfile        build e execução da imagem
```

## Limitações atuais

O projeto ainda não expõe controllers ou endpoints HTTP. O fluxo implementado atualmente é o processamento do relatório inicial pela migration do Flamingock e os serviços/repositórios associados.

Não commite credenciais de ambientes compartilhados ou arquivos locais de configuração.
