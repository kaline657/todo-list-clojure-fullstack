
# Todo List Full Stack em Clojure

## Identificação

**Disciplina:** Tópicos em Engenharia da Computação II  
**Professor:** Sérgio Costa  
**Instituição:** Universidade Federal do Maranhão (UFMA)

**Projeto:** Todo List Full Stack

## Descrição

Aplicação web para gerenciamento de tarefas,
desenvolvida com Clojure e ClojureScript.

O sistema possui uma API REST, frontend reativo
e persistência de dados em SQLite.

## Tecnologias

- Clojure
- ClojureScript
- Ring e Jetty
- Reitit
- Reagent e React
- Shadow-CLJS
- SQLite e next.jdbc
- Git e GitHub

## Funcionalidades

- Cadastrar tarefas
- Listar tarefas
- Marcar tarefas como concluídas
- Reabrir tarefas
- Excluir tarefas
- Persistir informações no SQLite

## Requisitos

- Java JDK 21
- Clojure CLI
- Node.js e npm

## Instalação

Clone o repositório:

```powershell
git clone https://github.com/kaline657/todo-list-clojure-fullstack.git
```

Entre na pasta:

```powershell
cd todo-list-clojure-fullstack
```

Instale as dependências JavaScript:

```powershell
npm install
```

## Executar o backend

No primeiro terminal:

```powershell
clojure -M:run
```

Servidor: http://localhost:3000

## Executar o frontend

Em outro terminal:

```powershell
npx shadow-cljs watch app
```

Acesse:

http://localhost:8000

## Banco de dados

O SQLite cria automaticamente o arquivo prod.db
na primeira execução do backend.

O arquivo não é versionado no GitHub.

## Rotas da API REST

| Método | Rota | Operação |
|---|---|---|
| GET | /api/todos | Listar tarefas |
| POST | /api/todos | Criar tarefa |
| POST | /api/todos/:id/toggle | Alternar conclusão |
| DELETE | /api/todos/:id | Excluir tarefa |

## Organização do projeto

- `src/todo/backend/db.clj`: banco de dados
- `src/todo/backend/handler.clj`: handlers HTTP
- `src/todo/backend/core.clj`: servidor e rotas
- `src/todo/frontend/core.cljs`: frontend
- `resources/public/index.html`: HTML e CSS
- `deps.edn`: dependências Clojure
- `shadow-cljs.edn`: configuração ClojureScript

## Testes

O projeto foi desenvolvido por etapas, seguindo
o tutorial de Clojure e ClojureScript do LambdaGEO.

Os testes manuais devem verificar cadastro,
listagem, conclusão, exclusão e persistência
após reiniciar o servidor.

## Repositório

https://github.com/kaline657/todo-list-clojure-fullstack

## Referência

Tutorial LambdaGEO:
https://lambdageo.github.io/lambdageo-tutorials/clojure/
