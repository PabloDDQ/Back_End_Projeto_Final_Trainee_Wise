# OdontoSys — Sistema de Gestão de Consultas Odontológicas

Backend REST API em Java 17 + Spring Boot 3.4.2 + MySQL.

---

## ⚙️ Pré-requisitos

- Java 17+
- Maven 3.8+
- MySQL 8+

---

## 🗄️ Configuração do Banco de Dados

1. Crie o banco no MySQL:

```sql
CREATE DATABASE odontodb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. O `spring.jpa.hibernate.ddl-auto=update` cria as tabelas automaticamente na primeira execução.

---

## 🔐 Variáveis de Ambiente

O projeto usa variáveis de ambiente para credenciais. Configure antes de rodar:

**Linux / macOS:**
```bash
export DB_USERNAME=root
export DB_PASSWORD=sua_senha
```

**Windows (PowerShell):**
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="sua_senha"
```

Ou crie um arquivo `application-local.properties` em `src/main/resources/` (já ignorado pelo `.gitignore`):
```properties
spring.datasource.username=root
spring.datasource.password=sua_senha
```
E ative o perfil: `--spring.profiles.active=local`

---

## ▶️ Rodando o projeto

```bash
# Clonar / entrar na pasta
cd odontosys

# Compilar e rodar
mvn spring-boot:run

# Ou gerar o JAR e executar
mvn clean package -DskipTests
java -jar target/odontosys-0.0.1-SNAPSHOT.jar
```

A API sobe em: **http://localhost:8080**

---

## 📦 Estrutura de Pacotes

```
src/main/java/com/odontosys/
├── OdontosysApplication.java
├── config/
│   ├── CorsConfig.java
│   └── PasswordEncoderConfig.java
├── controller/         # Endpoints REST
├── service/            # Regras de negócio
├── repository/         # Spring Data JPA
├── model/              # Entidades JPA
├── dto/
│   ├── request/        # Entrada (com validações)
│   └── response/       # Saída (sem senha)
├── enums/
│   ├── Perfil.java         (ADMIN | DENTISTA)
│   └── StatusConsulta.java (AGENDADA | CANCELADA | FINALIZADA)
└── exception/
    ├── BusinessException.java
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java
```

---

## 🔑 Autenticação

O sistema usa um **token simples Base64** (não JWT) para identificação.  
Formato interno: `base64(id:email:perfil)`

O token é retornado no login e deve ser enviado no header:
```
Authorization: Bearer <token>
```

> **Nota:** As rotas estão abertas por padrão para facilitar testes. Em produção, implemente um filtro de autenticação real.

---

## 📋 Endpoints — Thunder Client

### BASE URL: `http://localhost:8080`

---

### 🔐 AUTH — `/api/auth`

#### POST /api/auth/registrar
```json
{
  "nome": "Admin Sistema",
  "cpf": "111.111.111-11",
  "email": "admin@odonto.com",
  "senha": "admin123",
  "perfil": "ADMIN"
}
```

#### POST /api/auth/login
```json
{
  "email": "admin@odonto.com",
  "senha": "admin123"
}
```
**Resposta:**
```json
{
  "token": "MTopYWRtaW5Ab2RvbnRvLmNvbTpBRE1JTg==",
  "tipo": "Bearer",
  "usuarioId": 1,
  "nome": "Admin Sistema",
  "email": "admin@odonto.com",
  "perfil": "ADMIN"
}
```

---

### 👤 USUÁRIOS — `/api/usuarios`

#### GET /api/usuarios
Retorna todos os usuários.

#### GET /api/usuarios/1
Retorna usuário por ID.

#### POST /api/usuarios
```json
{
  "nome": "Dr. Carlos Dentista",
  "cpf": "222.222.222-22",
  "email": "carlos@odonto.com",
  "senha": "senha123",
  "perfil": "DENTISTA"
}
```

#### PUT /api/usuarios/1
```json
{
  "nome": "Admin Atualizado",
  "cpf": "111.111.111-11",
  "email": "admin@odonto.com",
  "senha": "novaSenha123",
  "perfil": "ADMIN"
}
```

#### DELETE /api/usuarios/1
Sem body. Retorna `204 No Content`.

---

### 🦷 ESPECIALIDADES — `/api/especialidades`

#### GET /api/especialidades

#### POST /api/especialidades
```json
{ "nome": "Ortodontia" }
```

#### POST /api/especialidades
```json
{ "nome": "Endodontia" }
```

#### PUT /api/especialidades/1
```json
{ "nome": "Ortodontia Avançada" }
```

#### DELETE /api/especialidades/1
Sem body. Retorna `204 No Content`.

---

### 👨‍⚕️ DENTISTAS — `/api/dentistas`

#### GET /api/dentistas

#### GET /api/dentistas/1

#### POST /api/dentistas
```json
{
  "nome": "Dr. Carlos Silva",
  "cpf": "333.333.333-33",
  "email": "carlos.silva@odonto.com",
  "cro": "CRO-SP 12345",
  "especialidadeIds": [1, 2]
}
```

#### PUT /api/dentistas/1
```json
{
  "nome": "Dr. Carlos Silva Jr.",
  "cpf": "333.333.333-33",
  "email": "carlos.silva@odonto.com",
  "cro": "CRO-SP 12345",
  "especialidadeIds": [1]
}
```

#### DELETE /api/dentistas/1

---

### 🧑 PACIENTES — `/api/pacientes`

#### GET /api/pacientes

#### GET /api/pacientes/1

#### POST /api/pacientes
```json
{
  "nome": "João da Silva",
  "cpf": "444.444.444-44",
  "email": "joao@email.com",
  "telefone": "(11) 99999-1234"
}
```

#### PUT /api/pacientes/1
```json
{
  "nome": "João da Silva Atualizado",
  "cpf": "444.444.444-44",
  "email": "joao.novo@email.com",
  "telefone": "(11) 98888-5678"
}
```

#### DELETE /api/pacientes/1

---

### 📅 CONSULTAS — `/api/consultas`

#### GET /api/consultas
Retorna todas as consultas (ADMIN).

#### GET /api/consultas?dentistaId=1
Filtra consultas de um dentista específico.

#### GET /api/consultas/1

#### POST /api/consultas
```json
{
  "descricao": "Consulta de rotina e limpeza",
  "dataInicio": "2026-08-15T09:00:00",
  "dataFim": "2026-08-15T10:00:00",
  "pacienteId": 1,
  "dentistaId": 1,
  "usuarioId": 1
}
```

#### PUT /api/consultas/1
```json
{
  "descricao": "Consulta de rotina, limpeza e avaliação",
  "dataInicio": "2026-08-15T09:00:00",
  "dataFim": "2026-08-15T10:30:00",
  "pacienteId": 1,
  "dentistaId": 1,
  "usuarioId": 1
}
```

#### PATCH /api/consultas/1/cancelar
```json
{
  "motivoCancelamento": "Paciente não pode comparecer na data agendada"
}
```

#### DELETE /api/consultas/1

---

## ✅ Regras de Negócio Implementadas

| # | Regra |
|---|-------|
| 1 | Não permite agendamento em datas passadas |
| 2 | Não permite conflito de horário para o mesmo dentista |
| 3 | `dataFim` deve ser posterior a `dataInicio` |
| 4 | Cancelamento exige `motivoCancelamento` obrigatório |
| 5 | Dentista pode ter múltiplas especialidades (ManyToMany) |
| 6 | Senhas armazenadas com BCrypt |
| 7 | Dentista inativo não recebe novos agendamentos |
| 8 | Não permite CPF ou email duplicado em nenhuma entidade |
| 9 | Consulta cancelada ou finalizada não pode ser atualizada |

---

## ⚠️ Respostas de Erro

Todos os erros seguem o formato:
```json
{
  "timestamp": "2026-08-15T09:00:00",
  "status": 400,
  "erro": "Mensagem de erro aqui"
}
```

Erros de validação retornam os campos inválidos:
```json
{
  "timestamp": "2026-08-15T09:00:00",
  "status": 400,
  "erro": "Erro de validação",
  "campos": {
    "email": "Email inválido",
    "nome": "Nome é obrigatório"
  }
}
```

| HTTP | Situação |
|------|----------|
| 200 | Sucesso |
| 201 | Criado com sucesso |
| 204 | Deletado com sucesso |
| 400 | Erro de validação / regra de negócio |
| 404 | Recurso não encontrado |
| 500 | Erro interno do servidor |

---

## 🧪 Fluxo de Teste Sugerido (Thunder Client)

1. `POST /api/auth/registrar` → criar usuário ADMIN
2. `POST /api/auth/login` → obter token
3. `POST /api/especialidades` → criar especialidades (ex: Ortodontia, Endodontia)
4. `POST /api/dentistas` → criar dentista com `especialidadeIds`
5. `POST /api/pacientes` → criar paciente
6. `POST /api/consultas` → agendar consulta
7. `GET /api/consultas` → listar todas
8. `GET /api/consultas?dentistaId=1` → listar por dentista
9. `PATCH /api/consultas/1/cancelar` → cancelar com motivo
10. `GET /api/consultas/1` → verificar status CANCELADA
