# Oficina ERP - Full Stack

Aplicação web para gestão de uma oficina mecânica, com interface administrativa em Angular e API REST em Spring Boot.

## Tecnologias

- **Frontend:** Angular 21, TypeScript 5.9, RxJS, Tailwind CSS 3 e SCSS
- **Backend:** Java 25, Spring Boot 4.2, Spring MVC, Spring Data JPA e Bean Validation
- **Banco de dados:** MySQL 8 em produção/container e H2 em testes
- **Cache:** Redis 7
- **Containerização:** Docker Compose e Nginx
- **Documentos:** geração e impressão pelo navegador com PDFMake

## Funcionalidades

- Cadastro e consulta de clientes
- Cadastro e consulta de veículos vinculados aos clientes
- Ordens de serviço
- Cadastro de oficina
- Cadastro de funcionários
- Cadastro de produtos e peças
- Cadastro de serviços e mão de obra
- Avaliação técnica e orçamentos
- Impressão de documentos e histórico local no navegador

## Arquitetura

```text
Navegador
   |
   | Angular em Nginx
   | /api/v1
   v
Spring Boot :8080
   |       |
   v       v
MySQL    Redis
:3306    :6379
```

Clientes, veículos e ordens de serviço são persistidos no MySQL. Funcionários, oficina, produtos, serviços e documentos podem usar `localStorage` no navegador até serem migrados para endpoints próprios no backend.

## Executando com Docker

### Pré-requisitos

- Docker Desktop
- Docker Compose

Na raiz do projeto:

```powershell
docker compose up --build -d
```

Aplicação disponível em:

- Frontend: http://localhost:4200
- API: http://localhost:8080
- MySQL: `127.0.0.1:3306`
- Redis: `127.0.0.1:6379`

Para acompanhar os serviços:

```powershell
docker compose ps
docker compose logs -f
```

Para encerrar:

```powershell
docker compose down
```

O volume `mysql_data` preserva os dados do MySQL ao reiniciar os containers. Para apagar também o volume:

```powershell
docker compose down -v
```

## Executando sem Docker

### Banco e Redis

Inicie MySQL e Redis localmente ou use apenas os containers de infraestrutura:

```powershell
docker compose up -d mysql redis
```

Credenciais padrão configuradas no projeto:

```text
Banco: oficina_erp_db
Usuário: root
Senha: oficina_root_password
```

### Backend

Com Java 25:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

A API estará disponível em http://localhost:8080.

### Frontend

Com Node.js 22 e npm:

```powershell
cd frontend
npm install
npm start
```

O frontend estará disponível em http://localhost:4200.

## Endpoints da API

Todos os endpoints REST estão sob `/api/v1`.

| Recurso | Caminho | Operações |
|---|---|---|
| Clientes | `/api/v1/clientes` | `GET`, `POST`, `PUT`, `DELETE` |
| Veículos | `/api/v1/veiculos` | `GET`, `POST`, `PUT`, `DELETE` |
| Ordens de serviço | `/api/v1/ordens-servico` | `GET`, `POST`, `PUT`, `DELETE` |

Filtros disponíveis:

- Clientes: `GET /api/v1/clientes?nome=João`
- Veículos: `GET /api/v1/veiculos?placa=ABC1234`
- Veículos por cliente: `GET /api/v1/veiculos?clienteId=1`
- Ordens por status: `GET /api/v1/ordens-servico?status=ABERTA`

## Testes e build

Backend:

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd package
```

Frontend:

```powershell
cd frontend
npm test
npm run build
```

## Estrutura do projeto

```text
oficina-erp-fullstack/
├── backend/
│   ├── src/main/java/com/oficinaparente/erpapi/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── repository/
│   │   └── service/
│   └── src/main/resources/application.properties
├── frontend/
│   └── src/app/
│       ├── pages/
│       ├── app.routes.ts
│       └── web-adapter.ts
├── docker-compose.yml
└── README.md
```

## Observações

- O backend cria ou atualiza o schema automaticamente com `spring.jpa.hibernate.ddl-auto=update`.
- Os dados de demonstração são apagados a cada 30 minutos pelo `DemoDatabaseResetService`, incluindo registros de clientes, veículos e ordens de serviço e o cache Redis.
- Os testes do backend usam H2 em memória e cache simples.
- Algumas telas ainda dependem de dados locais do navegador e não representam persistência compartilhada entre máquinas.
