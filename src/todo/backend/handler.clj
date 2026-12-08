
(ns todo.backend.handler
  "Define os handlers das requisicoes HTTP."
  (:require [todo.backend.db :as db]
            [clojure.string :as str]))

;; Handler da rota GET /api/hello
(defn hello-handler [_request]
  {:status 200
   :body "Hello, World!"})

;; Handler para listar todas as tarefas
;; GET /api/todos
(defn list-todos-handler [_request]
  {:status 200
   :body {:todos (db/get-all-todos)}})

;; Handler para cadastrar uma nova tarefa
;; POST /api/todos
(defn create-todo-handler [request]
  (let [todo-data (:body request)
        title (:title todo-data)]

    (if (and title (not (str/blank? title)))

      (let [new-todo (db/create-todo todo-data)]
        {:status 201
         :body new-todo})

      {:status 400
       :body {:error "O titulo (title) e obrigatorio"}})))
