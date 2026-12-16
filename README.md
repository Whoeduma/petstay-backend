# PetStay | Backend

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.10-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%2B-4169E1?logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)

API REST para hospedagem de cães e gatos: cadastro de pets, reservas com cálculo automático do valor e cancelamento com multa.

Front-end integrado: [Whoeduma/petstay-frontend](https://github.com/Whoeduma/petstay-frontend)

## Funcionalidades

- Cadastro, consulta, edição e exclusão de pets.
- Cadastro, consulta, edição e cancelamento de reservas, com filtro por status.
- Cálculo do valor da estadia com desconto e banho opcional.
- Validação de datas, vacina, limite de diárias e sobreposição de reservas.
- Erros padronizados em JSON.

## Tecnologias

Java 21, Spring Boot 4.0.10, Spring Data JPA (Hibernate), Bean Validation, PostgreSQL e Maven.

## Regras de negócio

| Categoria | Diária |
|---|---|
| Cão porte P | R$ 60,00 |
| Cão porte M | R$ 80,00 |
| Cão porte G | R$ 100,00 |
| Gato | R$ 50,00 |

- Diárias = noites entre a entrada e a saída, no máximo 30.
- 10% de desconto a partir de 7 diárias; banho opcional de R$ 40,00 somado depois do desconto.
- A saída deve ser posterior à entrada, e a entrada não pode ser anterior à data de cadastro.
- A vacina do pet deve estar válida até a saída.
- Um pet não pode ter reservas agendadas com períodos sobrepostos.
- Só reservas agendadas podem ser editadas ou canceladas.
- Cancelamento com menos de 48h para a entrada (às 12h) gera multa de 1 diária.
- Pet com reserva agendada não pode ser excluído.

## Configuração e execução

**Pré-requisitos:** JDK 21 e PostgreSQL 15 ou superior.

1. Crie o usuário e o banco:

```sql
CREATE USER petstay_user WITH PASSWORD 'sua_senha';
CREATE DATABASE petstay OWNER petstay_user;
```

2. Conectado ao banco `petstay` com o usuário `petstay_user`, execute `database/script.sql`.

3. Defina a senha do banco na variável de ambiente `DB_PASSWORD`:

```powershell
$env:DB_PASSWORD = "sua_senha"
```

No Linux ou macOS: `export DB_PASSWORD=sua_senha`. No IntelliJ: Run > Edit Configurations > Environment variables.

4. Inicie a API, que ficará em `http://localhost:8080`:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS: `./mvnw spring-boot:run`.

## Integração com o front-end

Com a API em execução:

```powershell
git clone https://github.com/Whoeduma/petstay-frontend.git
cd petstay-frontend
npm ci
npx ng serve
```

Acesse `http://localhost:4200`. A origem liberada pelo CORS está em `cors.allowed.origin`, no `application.properties`.

## Endpoints

Datas no formato `dd/MM/aaaa`.

| Método | URL | Ação | Status |
|---|---|---|---|
| GET | `/api/pets` | Listar pets | 200 |
| GET | `/api/pets/{id}` | Consultar pet | 200 |
| POST | `/api/pets` | Cadastrar pet | 201 |
| PUT | `/api/pets/{id}` | Editar pet | 200 |
| DELETE | `/api/pets/{id}` | Excluir pet | 204 |
| GET | `/api/reservas` | Listar reservas (filtro opcional `?status=AGENDADA` ou `CANCELADA`) | 200 |
| GET | `/api/reservas/{id}` | Consultar reserva | 200 |
| POST | `/api/reservas` | Cadastrar reserva | 201 |
| PUT | `/api/reservas/{id}` | Editar reserva | 200 |
| PATCH | `/api/reservas/{id}/cancelar` | Cancelar reserva | 200 |

## Exemplos

**Pet** — `POST /api/pets`

```json
{
  "nome": "Thor",
  "especie": "CAO",
  "porte": "M",
  "dataNascimento": "10/05/2022",
  "validadeVacina": "31/12/2027",
  "nomeTutor": "Ana Silva",
  "telefoneTutor": "(61) 99999-0000"
}
```

Espécie `CAO` com porte `P`, `M` ou `G`, ou `GATO` com porte `null`.

**Reserva** — `POST /api/reservas`

```json
{
  "idPet": 1,
  "dataEntrada": "01/03/2027",
  "dataSaida": "08/03/2027",
  "incluiBanho": true
}
```

**Erro** — status 400 (regra de negócio ou dado inválido), 404 (não encontrado) ou 500 (erro inesperado):

```json
{
  "errorCode": null,
  "statusCode": 400,
  "userMessage": "A data de saída deve ser posterior à data de entrada.",
  "developerMessage": null,
  "exceptionMessage": null,
  "details": []
}
```

## Collection do Postman

Importe `PetStay Backend.postman_collection.json`, na raiz do projeto. Cada requisição descreve o resultado esperado.

Os ids estão fixos nas URLs e nos bodies. Para que correspondam, execute a Collection uma única vez, na ordem (P01 a R24), em um banco recém-criado pelo script. Antes da R22, troque a data de entrada pela data do dia e a de saída por dois dias depois, para testar o cancelamento com multa na R23.

## Testes

Todos os testes foram realizados manualmente: 43 cenários da API no Postman e 14 cenários da integração com o front-end, todos aprovados.

## Autoria

Eduarda Moreira — [github.com/Whoeduma](https://github.com/Whoeduma)
