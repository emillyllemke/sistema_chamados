# Sistema de Chamados e Atendimento Técnico

## 1. Sobre o projeto

O Sistema de Chamados e Atendimento Técnico é um projeto acadêmico desenvolvido para a disciplina de Design e Arquitetura de Software.

O sistema tem como objetivo facilitar o gerenciamento de solicitações de suporte técnico, permitindo o cadastro e acompanhamento de chamados, além do gerenciamento de clientes, técnicos e categorias.

## 2. Funcionalidades

- Cadastro, consulta, atualização e exclusão de clientes.
- Cadastro, consulta, atualização e exclusão de técnicos.
- Gerenciamento de categorias de atendimento.
- Abertura e gerenciamento de chamados.
- Atribuição de técnicos aos chamados.
- Atualização do status dos chamados.
- Registro de comentários nos chamados.
- Histórico de alterações de status.
- Consulta dos detalhes e acompanhamento dos chamados.

## 3. Tecnologias utilizadas

- **Java:** linguagem de programação.
- **Spring Boot:** framework para desenvolvimento da aplicação.
- **Spring MVC:** gerenciamento das requisições e rotas.
- **Spring Data JPA / Hibernate:** persistência e mapeamento objeto-relacional.
- **Thymeleaf:** integração entre backend e páginas HTML.
- **HTML5, CSS3 e JavaScript:** desenvolvimento da interface.
- **H2 Database:** banco de dados relacional.
- **Maven:** gerenciamento de dependências e construção do projeto.

## 4. Arquitetura do projeto

O projeto utiliza uma arquitetura em camadas, com separação de responsabilidades:

- **controller:** endpoints da API REST.
- **web:** controllers responsáveis pela navegação e integração com as páginas Thymeleaf.
- **service:** regras de negócio e processamento das operações.
- **repository:** acesso e manipulação dos dados.
- **entity:** entidades persistidas no banco de dados.
- **dto:** objetos utilizados na comunicação da API.
- **web/form:** objetos utilizados nos formulários da aplicação.

## 5. Pré-requisitos

Para executar o projeto, é necessário ter instalado:

- Java JDK 21 ou superior.
- Maven (ou utilizar o Maven Wrapper disponibilizado no projeto).

## 6. Como executar o projeto

1. Clone o repositório:

   ```bash
   git clone https://github.com/emillyllemke/sistema_chamados
   ```

2. Acesse a pasta do projeto:

   ```bash
   cd sistema_chamados
   ```

3. Execute a aplicação utilizando o Maven Wrapper.

   **Windows:**
   ```bash
   mvnw.cmd spring-boot:run
   ```

   **Linux/macOS:**
   ```bash
   ./mvnw spring-boot:run
   ```

4. Aguarde a inicialização do Spring Boot.

## 7. Acesso ao sistema

Após iniciar a aplicação, acesse:

- **Sistema:** http://localhost:8080
- **Console H2:** http://localhost:8080/h2-console

### Configuração do banco H2

- JDBC URL: `jdbc:h2:mem:chamadosdb`
- Usuário: `sa`
- Senha: deixar em branco.

**Observação:** o banco H2 está configurado em memória. Portanto, os dados são reiniciados quando a aplicação é encerrada.

## 8. API REST

A aplicação disponibiliza endpoints REST para gerenciamento dos principais recursos:

- `/clientes`
- `/tecnicos`
- `/categorias`
- `/chamados`

As operações disponíveis incluem consultas, cadastros, atualizações e exclusões, conforme os endpoints implementados.

**Projeto acadêmico — Design e Arquitetura de Software.**