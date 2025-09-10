
## Tecnologias utilizadas
Desenvolver um sistema em Spring Boot utilizando os módulos:
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Batch
- PostgreSQL

## Requisitos funcionais esperados
- Criação e autenticação de usuários via token JWT
- Execução de relatórios financeiros em massa
- Consulta do status do serviço
- Consulta do relatório (download .CSV ou banco, de acordo com o solicitado na requisição de criação do job)

## Checklist de implementação
1. [ ] Criação do projeto Spring e inicialização do repositório
2. [ ] Criação dos models (entities) conforme especificado
3. [ ] Criação das controllers necessárias ainda não levando em conta autenticação via JWT -  "ProcessingController" e "SheetController"
4. [ ] Configuração da conexão e população do banco de dados com seed fornecioda
5. [ ] Criação dos services: ProcessingService e SheetService.
6. [ ] Criação dos fluxos de processamento via .CSV e persistência em banco - Strategy?
7. [ ] Implementar autenticação via JWT (endpoints de cadastro e logins público)
8. [ ] Definir regras de segurança para as rotas que devem ser privadas
9. [ ] Smoke test das funcionalidades solicitadas
10. [ ] Dockerização da solução 



