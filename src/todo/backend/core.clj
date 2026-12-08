
(ns todo.backend.core
  (:require [ring.adapter.jetty :as jetty]
            [reitit.ring :as ring]
            [ring.middleware.json :refer
             [wrap-json-response wrap-json-body]]
            [ring.middleware.params :refer
             [wrap-params]]
            [ring.middleware.keyword-params :refer
             [wrap-keyword-params]]
            [todo.backend.handler :as handler])
  (:gen-class))

;; Define as rotas da API REST
(def app-routes
  (ring/router
   [["/api"
     ["/hello"
      {:get {:handler handler/hello-handler}}]

     ["/todos"
      {:get {:handler handler/list-todos-handler}
       :post {:handler handler/create-todo-handler}}]]]))

;; Configura a aplicacao e os middlewares
(def app
  (ring/ring-handler
   app-routes
   (ring/create-default-handler)
   {:middleware
    [wrap-json-response
     [wrap-json-body {:keywords? true}]
     wrap-params
     wrap-keyword-params]}))

;; Inicia o servidor Jetty
(defn start-server [port]
  (println (str "Servidor iniciado na porta " port))
  (jetty/run-jetty #'app
                   {:port port
                    :join? true}))

;; Funcao principal
(defn -main [& args]
  (let [port (Integer/parseInt
              (or (first args) "3000"))]
    (start-server port)))
