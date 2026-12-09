
(ns todo.backend.handler
  (:require [todo.backend.db :as db]
            [clojure.string :as str]))

;; GET /api/hello
(defn hello-handler [_request]
  {:status 200
   :body "Hello, World!"})

;; GET /api/todos
(defn list-todos-handler [_request]
  {:status 200
   :body {:todos (db/get-all-todos)}})

;; POST /api/todos
(defn create-todo-handler [request]
  (let [todo-data (:body request)
        title (:title todo-data)]
    (if (and (string? title)
             (not (str/blank? title)))
      {:status 201
       :body (db/create-todo
              (assoc todo-data :title (str/trim title)))}
      {:status 400
       :body {:error "O titulo (title) e obrigatorio"}})))

;; Converte o ID da URL para numero
(defn parse-id [request]
  (try
    (Integer/parseInt
     (get-in request [:path-params :id]))
    (catch Exception _
      nil)))

;; POST /api/todos/:id/toggle
(defn toggle-todo-handler [request]
  (if-let [id (parse-id request)]
    (if-let [todo (db/toggle-todo! id)]
      {:status 200
       :body todo}
      {:status 404
       :body {:error "Tarefa nao encontrada"}})
    {:status 400
     :body {:error "ID invalido"}}))

;; DELETE /api/todos/:id
(defn delete-todo-handler [request]
  (if-let [id (parse-id request)]
    (if-let [todo (db/delete-todo! id)]
      {:status 200
       :body todo}
      {:status 404
       :body {:error "Tarefa nao encontrada"}})
    {:status 400
     :body {:error "ID invalido"}}))
