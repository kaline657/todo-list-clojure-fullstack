
(ns todo.backend.handler
  "Este namespace define as funcoes de resposta HTTP.")

(defn hello-handler
  "Retorna uma resposta simples para testar o servidor."
  [_request]
  {:status 200
   :body "Hello, World!"})
