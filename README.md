# FlowOps API

API para organizar empresas, equipes, projetos e tarefas, com controle de acesso e um fluxo de auditoria antes da aprovação das entregas.

[Aplicação em produção](https://167.234.254.225/login) · [Frontend](https://github.com/FlowOperations/flowops-frontend)

## Funcionalidades

- Login com CPF e senha, autenticação JWT e senhas protegidas com BCrypt.
- Administração de usuários e cadastro de empresas com gestor inicial.
- Solicitação e aprovação de vínculos com empresas.
- Projetos com membros, responsáveis, prazos e acompanhamento de progresso.
- Tarefas com prioridade, atribuição de responsável e transições de estado validadas.
- Auditoria com aprovação ou devolução para correção, com histórico e motivo.
- Documentação OpenAPI/Swagger e notificações por e-mail configuráveis.

### Papéis e fluxo de trabalho

A interface de cadastro administrativo oferece três tipos: **Coordenador**, **Gestor de projetos** e **Colaborador**. O perfil `ADMIN_FLOWOPS` é reservado à administração do sistema. O tipo de acesso é representado por enum; as permissões também consideram vínculos ativos com a empresa e participação no projeto.

| Papel | Responsabilidade |
| --- | --- |
| Administrador FlowOps | Administração global de usuários e empresas. |
| Gestor de projetos | Gestão dos projetos e equipes das empresas às quais possui vínculo aprovado. |
| Coordenador | Gestão e auditoria dos projetos em que participa, conforme seu vínculo com a empresa. |
| Colaborador | Execução das tarefas atribuídas nos projetos dos quais participa. |

O fluxo das tarefas segue estas etapas:

```text
Pendente → Em andamento → Em auditoria → Aprovada
                               ↓
                            Correção → novo envio para auditoria
```

O responsável pela tarefa não pode auditá-la. A API verifica as permissões em cada operação, além das restrições apresentadas na interface.

## Tecnologias e requisitos

| Componente | Versão/configuração do projeto |
| --- | --- |
| Java | JDK 21 |
| Spring Boot | 3.5.6 |
| Persistência | Spring Data JPA, Hibernate e PostgreSQL |
| Segurança | Spring Security, OAuth2 Resource Server e JWT HS256 |
| Documentação | springdoc-openapi 2.8.17 |
| Build | Maven Wrapper 3.9.16 |
| Testes | JUnit, Mockito, Spring Security Test e H2 |

O PostgreSQL deve estar em execução para iniciar a aplicação normalmente. A implantação atual usa PostgreSQL 16. Os testes usam H2 e não dependem do banco de produção.

## Executar localmente

Clone o repositório e abra um terminal na raiz do backend:

```bash
git clone https://github.com/FlowOperations/flowops-backend.git
cd flowops-backend
```

1. Configure `JAVA_HOME` para o JDK 21.
2. Crie um banco PostgreSQL chamado `flowops`, por exemplo com `createdb -h localhost -U postgres flowops`.
3. Gere a configuração JWT local e informe as credenciais do seu banco.

No PowerShell:

```powershell
powershell -File .\configurar-local.ps1
$env:FLOWOPS_DB_URL = 'jdbc:postgresql://localhost:5432/flowops'
$env:FLOWOPS_DB_USERNAME = 'postgres'
$env:FLOWOPS_DB_PASSWORD = 'SUA_SENHA_LOCAL'
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

O script gera uma chave aleatória em `application-local.properties`, arquivo ignorado pelo Git, e preserva a configuração caso ela já exista. Não compartilhe esse arquivo. A aplicação exige uma chave JWT com pelo menos 32 bytes.

Em Linux/macOS, configure as mesmas variáveis do banco e gere a chave no ambiente antes de iniciar:

```bash
export FLOWOPS_JWT_SECRET="$(openssl rand -hex 32)"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Na IDE, execute `FlowopsBackendApplication` com o diretório de trabalho na raiz do backend. Ative o perfil `dev` quando quiser navegar pelo Swagger.

| Serviço local | Endereço |
| --- | --- |
| API | `http://localhost:8080/api` |
| Swagger UI, com perfil `dev` | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON, com perfil `dev` | `http://localhost:8080/v3/api-docs` |
| Interface Angular, iniciada separadamente | `http://localhost:4200` |

### Primeiro acesso administrativo

Para criar o administrador inicial em uma instalação nova, defina `FLOWOPS_BOOTSTRAP_ADMIN_ENABLED=true` e configure `FLOWOPS_BOOTSTRAP_ADMIN_CPF`, `FLOWOPS_BOOTSTRAP_ADMIN_EMAIL` e `FLOWOPS_BOOTSTRAP_ADMIN_SENHA` antes de iniciar a API. Após confirmar a criação, desative o bootstrap e remova a senha da configuração de inicialização.

Credenciais de produção são mantidas fora do repositório. O cadastro público não concede o perfil de administrador.

## Configuração por ambiente

| Variável | Uso |
| --- | --- |
| `FLOWOPS_DB_URL` | URL JDBC do PostgreSQL. |
| `FLOWOPS_DB_USERNAME` / `FLOWOPS_DB_PASSWORD` | Credenciais do banco. |
| `FLOWOPS_JWT_SECRET` | Segredo obrigatório de assinatura dos tokens; mínimo de 32 bytes. |
| `FLOWOPS_JWT_EXPIRATION` | Validade do token em segundos; padrão: `28800` (8 horas). |
| `FLOWOPS_CORS_ORIGINS` | Origens permitidas, separadas por vírgula; padrão local: `http://localhost:4200`. |
| `FLOWOPS_DDL_AUTO` | Política do esquema: `update` no padrão local; `validate` como padrão do perfil `micro`. |
| `FLOWOPS_API_DOCS_ENABLED` | Habilita OpenAPI e Swagger fora do perfil `micro`; padrão: `false`. |
| `FLOWOPS_API_DOCS_PUBLIC` | Permite acesso público à documentação habilitada; padrão: `false`. |
| `FLOWOPS_MAIL_ENABLED` | Ativa notificações por e-mail; padrão: `false`. |
| `FLOWOPS_MAIL_HOST` / `FLOWOPS_MAIL_PORT` | Servidor SMTP. |
| `FLOWOPS_MAIL_USERNAME` / `FLOWOPS_MAIL_PASSWORD` | Credenciais SMTP, quando necessárias. |
| `FLOWOPS_MAIL_AUTH` / `FLOWOPS_MAIL_STARTTLS` | Autenticação e STARTTLS do SMTP. |
| `FLOWOPS_MAIL_FROM` | Remetente das notificações. |
| `SPRING_PROFILES_ACTIVE` | Perfil Spring, como `dev` ou `micro`. |

Use segredos próprios em cada ambiente. A configuração local de desenvolvimento não deve ser copiada para a VM.

## Documentação e grupos da API

O perfil `dev` permite navegar pela documentação sem autenticação. As operações de negócio continuam protegidas. Para testá-las, faça `POST /api/auth/login`, copie o campo `token` e informe apenas seu valor no botão **Authorize** do Swagger.

| Grupo | Caminho base | Operações principais |
| --- | --- | --- |
| Autenticação | `/api/auth` | Cadastro público e login. |
| Usuários | `/api/usuarios` | Perfil atual, consulta e cadastro administrativo. |
| Empresas | `/api/empresas` | Cadastro, consulta, edição e exclusão. |
| Vínculos | `/api/vinculos` | Solicitações, análise e colaboradores por empresa. |
| Projetos | `/api/projetos` | Gestão, status e membros. |
| Tarefas | `/api/tarefas` | Gestão, atribuição e envio para auditoria. |
| Auditorias | `/api/auditorias` | Fila de revisão, histórico, aprovação e correção. |

Fora de `dev`, a documentação fica desativada por padrão. Se for habilitada sem acesso público, exige um token de administrador. O perfil `micro` mantém OpenAPI e Swagger desativados.

## Estrutura

```text
src/main/java/br/com/flowopsbackend/
├── config/       Configuração Spring, segurança e OpenAPI
├── controller/   Endpoints HTTP
├── dto/          Contratos de entrada e saída
├── exception/    Erros de negócio e respostas de validação
├── mapper/       Conversão entre entidades e respostas
├── model/        Entidades e enums
├── repository/   Acesso a dados
├── security/     JWT, usuário autenticado e controle de acesso
└── service/      Regras de negócio
src/main/resources/   Configuração padrão e perfis dev/micro
src/test/             Testes unitários e de integração
deploy/oracle-micro/  Serviços e configurações da implantação
```

## Testes e build

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Em Linux/macOS, use `./mvnw`. O pacote executável é gerado em `target/flowops-backend-0.0.1-SNAPSHOT.jar`. A suíte cobre autenticação, autorização, validação, fluxo das tarefas e documentação da API.

## Produção na Oracle Cloud

Implantação atual: Ubuntu 24.04 x86_64, VM Micro com 1 GB de RAM e 2 GB de swap, Java 21, PostgreSQL 16 e Nginx. O build é feito fora da VM; não há servidor Node nem Docker nessa implantação.

```text
Navegador → Nginx (HTTPS :443)
                 ├── Angular estático em /var/www/flowops
                 └── /api → Spring Boot (127.0.0.1:8080)
                                      └── PostgreSQL (127.0.0.1:5432)
```

- O serviço `flowops` usa o perfil `micro`, heap máximo de 256 MB e limite total de memória de 640 MB. O consumo total da JVM inclui memória fora do heap.
- Configuração e segredos ficam em `/etc/flowops/flowops.env`; o JAR fica em `/opt/flowops/flowops.jar`.
- O esquema existente é validado na inicialização; o bootstrap administrativo fica desativado após o primeiro acesso.
- A entrada web usa TCP 80/443 na rede Oracle e no firewall da VM. Banco e API escutam apenas no loopback.
- HTTPS usa certificado Let's Encrypt para o IP, com verificação de renovação quatro vezes ao dia e recarga automática do Nginx.
- HTTP redireciona para HTTPS, preservando o caminho do desafio ACME. SMTP está desativado na implantação atual.

Os arquivos em [`deploy/oracle-micro/`](deploy/oracle-micro/) incluem modelos de configuração, publicação HTTPS e validação. Consulte [`DEPLOY.txt`](deploy/oracle-micro/DEPLOY.txt) antes de atualizar a instalação. Os scripts de HTTPS pressupõem uma VM já preparada e precisam ter o IP revisado para outro servidor; não provisionam a infraestrutura completa.

Comandos úteis na VM:

```bash
sudo systemctl status flowops nginx postgresql
sudo journalctl -u flowops -n 100 --no-pager
sudo nginx -t
sudo systemctl list-timers flowops-certbot-renew.timer
```

## Problemas comuns

| Sintoma | Verificação |
| --- | --- |
| API não inicia por causa da chave JWT | Gere a configuração local ou defina `FLOWOPS_JWT_SECRET` com pelo menos 32 bytes; confira o diretório de trabalho da IDE. |
| Conexão com banco recusada | Confira o PostgreSQL, o banco `flowops` e as variáveis `FLOWOPS_DB_*`. |
| Swagger indisponível | Ative o perfil `dev` localmente; ele permanece desativado em produção. |
| `401` em uma operação protegida | Faça login e envie `Authorization: Bearer <token>`. |
| `403` mesmo autenticado | Confira o papel, o vínculo aprovado e a participação no projeto; o responsável não pode auditar a própria tarefa. |
