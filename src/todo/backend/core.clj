
(ns todo.backend.core
  (:require [ring.adapter.jetty :as jetty]
            [reitit.ring :as ring]
            [todo.backend.handler :as handler])
  (:gen-class))

;; Define as rotas da aplicacao
(def app-routes
  (ring/router
   [["/api/hello"
     {:get {:handler handler/hello-handler}}]]))

;; Configura a aplicacao Ring
(def app
  (ring/ring-handler
   app-routes
   (ring/create-default-handler)))

;; Inicia o servidor Jetty
(defn start-server [port]
  (println (str "Servidor iniciado na porta " port))
  (jetty/run-jetty #'app
                   {:port port
                    :join? false}))

;; Funcao principal
(defn -main [& args]
  (let [port (Integer/parseInt
              (or (first args) "3000"))]
    (start-server port)))
