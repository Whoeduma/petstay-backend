# PetStay Back-end

API REST de reservas de hospedagem para cães e gatos.

**Tecnologias:** Java 21, Spring Boot 4.0.10, Spring Data JPA, Bean Validation, PostgreSQL e Maven (wrapper incluído).

## Pré-requisitos

- JDK 21.
- PostgreSQL 15 ou superior (o script usa `UNIQUE NULLS NOT DISTINCT`).
- Postman.
- Para usar com o front-end: Node.js e o projeto Angular do PetStay (Angular 17).

## 1. Configurar o banco de dados

Conectado ao PostgreSQL com um usuário administrador (DBeaver, pgAdmin ou `psql`), crie o usuário e o banco. Escolha uma senha para o usuário:

```sql
CREATE USER petstay_user WITH PASSWORD 'sua_senha';
CREATE DATABASE petstay OWNER petstay_user;
```

Se o usuário `petstay_user` já existir, crie apenas o banco.

A aplicação espera o banco em `localhost:5432`, com o nome `petstay` e o usuário `petstay_user` (veja `src/main/resources/application.properties`).

## 2. Executar o script SQL

Conecte-se ao banco `petstay` com o usuário `petstay_user` e execute o arquivo `database/script.sql` inteiro.

O script cria:

- as sequences `SEQ_TBL_CATEGORIA_PET`, `SEQ_TBL_PET` e `SEQ_TBL_RESERVA`;
- as tabelas `TBL_CATEGORIA_PET`, `TBL_PET` e `TBL_RESERVA`, com chaves, constraints, índice e comentários;
- as quatro categorias com o valor da diária: cão P (R$ 60,00), cão M (R$ 80,00), cão G (R$ 100,00) e gato (R$ 50,00).

Pelo `psql`:

```
psql -h localhost -U petstay_user -d petstay -f database/script.sql
```

A aplicação não cria tabelas (`spring.jpa.hibernate.ddl-auto=validate`). Ela só confere se a estrutura do banco corresponde às entidades.

## 3. Configurar a variável DB_PASSWORD

A senha do banco não fica no código. O `application.properties` lê a variável de ambiente `DB_PASSWORD`.

PowerShell, apenas para o terminal aberto:

```powershell
$env:DB_PASSWORD = "sua_senha"
```

Windows, de forma permanente (abra um novo terminal depois):

```powershell
setx DB_PASSWORD "sua_senha"
```

Linux ou macOS:

```bash
export DB_PASSWORD=sua_senha
```

No IntelliJ: Run > Edit Configurations > Environment variables > `DB_PASSWORD=sua_senha`.

## 4. Iniciar a aplicação

Na raiz do projeto, no mesmo terminal em que a variável foi definida:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux ou macOS: `./mvnw spring-boot:run`.

Pelo IntelliJ, execute a classe `PetstayApplication`.

A API fica disponível em `http://localhost:8080`.

## 5. Usar a Collection do Postman

1. No Postman, clique em **Import** e selecione `PetStay Backend.postman_collection.json`, na raiz do projeto.
2. A Collection tem duas pastas: **Pets** (P01 a P13) e **Reservas** (R01 a R24). As URLs são completas e não há variáveis para configurar.
3. A descrição de cada requisição informa o status e o resultado esperados.

### Ordem das requisições e ids

A Collection não usa variáveis. Os ids estão escritos direto nas URLs e nos bodies (por exemplo `/api/pets/1` e `"idPet": 1`). Por isso ela depende de três condições:

- **Banco recém-configurado:** as tabelas devem estar vazias e as sequences começando em 1, logo depois da execução do `database/script.sql`.
- **Ordem:** execute de P01 até R24, sem pular nenhuma, pela ordem das pastas (ou pelo **Run collection** do Postman).
- **Uma única vez:** cada cadastro bem-sucedido consome um número da sequence. Repetir um POST cria outro registro com outro id, e as requisições seguintes passam a apontar para registros errados.

Nessas condições, os ids gerados são sempre os mesmos:

| Ids | Criados por |
|---|---|
| Pets 1 (Thor), 2 (Max), 3 (Luna), 4 (Bob) | P01, P02, P03, P04 |
| Reservas 1, 2, 3, 4 | R01, R02, R03, R04 |
| Reserva 5 | R09 |
| Reserva 6 | R22 |

As requisições que terminam em erro (400 ou 404) não consomem números da sequence, porque a API valida os dados antes de gravar.

Em um banco que já tem dados, os ids serão outros. Nesse caso, ajuste os ids nas URLs e nos bodies, ou use um banco separado (veja abaixo).

**Antes da R22**, troque `dataEntrada` pela data do dia e `dataSaida` por dois dias depois. Ela cria a reserva usada no cancelamento com multa (R23), que depende de faltarem menos de 48h para a entrada às 12h.

As reservas da Collection usam datas de 2027, e a vacina dos pets vale até 31/12/2027.

### Usar um banco separado para os testes

Para não alterar um banco com dados, crie outro banco (por exemplo `petstay_teste`), execute nele o `database/script.sql` e inicie a aplicação apontando para ele com a variável de ambiente `SPRING_DATASOURCE_URL`, que substitui o `spring.datasource.url` do `application.properties`:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/petstay_teste"
```

Para voltar ao banco `petstay`, remova a variável (`Remove-Item Env:SPRING_DATASOURCE_URL`) ou abra um novo terminal.

## 6. Executar com o front-end Angular

O front-end do PetStay (Angular 17, PrimeNG e ngx-toastr) consome esta API pelo `HttpClient`.

Repositório do front-end integrado: https://github.com/Whoeduma/petstay-frontend

**CORS:** a API libera as requisições vindas do front pela classe `filter/CorsFiltro`. A origem permitida fica no `application.properties`:

```properties
cors.allowed.origin=http://localhost:4200
```

Se o front rodar em outro endereço ou porta, altere essa linha e reinicie a API.

**Passo a passo:**

1. Inicie a API (seção 4). Ela deve estar em `http://localhost:8080`.
2. Clone o repositório do front-end, entre na pasta e instale as dependências (somente na primeira vez) e inicie o front:

```powershell
npm ci
npx ng serve
```

3. Abra `http://localhost:4200` no navegador.

O front chama `http://localhost:8080/api/pets` e `http://localhost:8080/api/reservas`. As regras de negócio e os cálculos (diárias, desconto, banho, multa, sobreposição e vacina) ficam somente na API. As mensagens de erro da API (`userMessage` e `details`) aparecem no Toastr. Se a API estiver parada, o front mostra "Não foi possível conectar com a API.".

## Endpoints

Datas no formato `dd/MM/aaaa`, nos bodies e nas respostas. Datas inexistentes (por exemplo `31/02/2022`) são recusadas.

| Método | URL | Ação | Sucesso |
|---|---|---|---|
| GET | `/api/pets` | Listar pets | 200 |
| GET | `/api/pets/{id}` | Consultar pet | 200 |
| POST | `/api/pets` | Cadastrar pet | 201 |
| PUT | `/api/pets/{id}` | Editar pet | 200 |
| DELETE | `/api/pets/{id}` | Excluir pet | 204 |
| GET | `/api/reservas` | Listar reservas (`?status=AGENDADA` ou `?status=CANCELADA` opcional) | 200 |
| GET | `/api/reservas/{id}` | Consultar reserva | 200 |
| POST | `/api/reservas` | Cadastrar reserva | 201 |
| PUT | `/api/reservas/{id}` | Editar reserva | 200 |
| PATCH | `/api/reservas/{id}/cancelar` | Cancelar reserva | 200 |

### Exemplo de body de pet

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

`especie`: `CAO` (com `porte` `P`, `M` ou `G`) ou `GATO` (com `porte` `null`).

### Exemplo de body de reserva

```json
{
  "idPet": 1,
  "dataEntrada": "01/03/2027",
  "dataSaida": "08/03/2027",
  "incluiBanho": true
}
```

## Erros

Todos os erros seguem o mesmo formato:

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

- **400:** regra de negócio, campo inválido ou não preenchido, JSON ou data em formato inválido, valor inválido na URL.
- **404:** pet ou reserva não encontrado.
- **500:** erro inesperado.
