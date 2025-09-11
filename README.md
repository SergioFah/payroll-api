
# Passos para executar o projeto

1. **Clonar o repositório**:
   ```bash
   git clone https://github.com/SergioFah/payroll-api.git
   ```
   - Usar branch master
   

2. **Executar o Docker Compose**:
   Dentro do diretório do projeto, execute:
   ```bash
   docker-compose up
   ```

3. **Verificar portas utilizadas**:
    - Portas: **8080** (aplicação) e **5432** (banco de dados).
    - Certifique-se de que não há outras aplicações utilizando essas portas.

4. **Realizar testes**:
   Use **Insomnia**, **Postman** ou **cURL** para testar a aplicação.

## Fluxo de Autenticação e Uso

### 1. Criar usuário
- **Método**: POST
- **URL**: `http://localhost:8080/auth/usuarios`
- **Body**:
  ```json
  {
    "login": "sergio",
    "password": "123456",
    "role": "ADMIN"
  }
  ```
- Copie o **token** retornado.

### 2. Realizar login
- **Método**: POST
- **URL**: `http://localhost:8080/auth/login`
- **Body**:
  ```json
  {
    "login": "sergio",
    "password": "123456"
  }
  ```
- Copie o **token** retornado.

### 3. Usar o token nas requisições
Adicione o token no header `Authorization: Bearer <TOKEN>` para as requisições abaixo.

### 4. Iniciar um Job (CSV ou TABLE)
- **Método**: GET
- **URL**: `http://localhost:8080/api/processamentos/relatorios?competenciaMes=3&competenciaAno=2025&formato=CSV|TABLE`

### 5. Verificar status de um Job
- **Método**: GET
- **URL**: `http://localhost:8080/api/processamentos/{ID}/status`
- Substitua `{ID}` pelo ID do job retornado.

### 6. Conferir resultado completo (modo TABLE)
- **Método**: GET
- **URL**: `http://localhost:8080/api/processamentos/relatorios/{ID}`
- Substitua `{ID}` pelo ID do job retornado.

## Observações
- Todos os arquivos `.csv` gerados serão salvos na pasta `/output/` dentro do projeto.

# Tecnologias utilizadas
- Spring Web
- Spring Security (JWT + BCrypt)
- Spring Data JPA
- Spring Batch
- PostgreSQL
- Docker

# Requisitos funcionais esperados
- Criação e autenticação de usuários via token JWT
- Execução de relatórios financeiros em massa (via Spring Batch)
- Consulta do status do serviço (job)
- Consulta do relatório (gera .CSV ou registro em banco de dados)

# Checklist de implementação
1. [x] Criação do projeto Spring e inicialização do repositório (Payroll-API)
2. [x] Criação das entities conforme especificado no .sql
3. [x] Criação dos repositories necessários
4. [x] Configuração da conexão e população do banco de dados com arquivo seed fornecido
5. [x] Ajustes no arquivo seed para compatibilizar com o projeto (init.sql)
6. [x] Entendimento do funcionamento dos Jobs utilizando Spring Batch
    1. [x] Criação do step csvStep (para lidar com o fluxo .csv)
    2. [x] Criação do step dbStep (para lidar com o fluxo table)
    3. [x] Reader -> para ler os employeeRubric e ordená-los por usuário (para facilitar o processo de consolidação)
    4. [x] Processor -> para filtrar somente o ano e mês escolhido
    5. [x] Writer -> Popular um Map com as informações consolidadas.
    6. [x] DbStepListener -> Fluxo persistir em banco o valor do map após o step de write rodar.
    7. [x] CsvStepListener -> Fluxo salvar arquivo .csv do map após o step de write rodar.
7. [x] Criação da controller JobController e seus endpoints
8. [x] Implementar autenticação via JWT com BCrypt (endpoints de cadastro e logins público)
9. [x] Definir regras de segurança para as rotas que devem ser privadas
10. [x] Dockerização da solução
11. [x] Smoke test das funcionalidades solicitadas

# Pontos de melhoria não realizados a tempo
1. Mais casos tratados de retorno nos endpoints (principalmente de cadastro)
2. Nome do arquivo .csv está sendo gerado aleatoriamente para evitar reescrita
3. Implementação do Swagger-UI pra facilitar os testes
4. Expandir o .sql de seed, no momento so existem registros até o mês 8 de 2025
5. Implementação do Strategy para definir se o PayrollJobService segue o fluxo CSV ou TABLE buscando facilitar manutenibilidade 


