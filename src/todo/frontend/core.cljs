
(ns todo.frontend.core
  (:require [reagent.core :as r]
            [reagent.dom.client :as rdom]
            [clojure.string :as str]
            [cljs.core.async :refer [go]]
            [cljs.core.async.interop :refer-macros [<p!]]))

;; Estado reativo da aplicacao
(defonce app-state
  (r/atom {:next-id 1
           :input-text ""
           :todos []
           :loading false
           :error nil}))

;; URL base da API do backend
(def api-url "http://localhost:3000/api")

;; Faz uma requisicao HTTP e converte JSON em Clojure
(defn fetch-json [url options]
  (-> (js/fetch url (clj->js options))
      (.then
       (fn [response]
         (when-not (.-ok response)
           (throw
            (js/Error.
             (str "HTTP error: " (.-status response)))))
         (.json response)))
      (.then
       #(js->clj % :keywordize-keys true))))

;; Busca as tarefas cadastradas na API
(defn get-todos []
  (swap! app-state assoc :loading true :error nil)
  (go
    (try
      (let [response
            (<p! (fetch-json
                  (str api-url "/todos")
                  {:method "GET"}))]
        (swap! app-state assoc
               :todos (:todos response)
               :loading false))
      (catch js/Error e
        (swap! app-state assoc
               :error (.-message e)
               :loading false)))))

;; Adiciona uma tarefa localmente
;; Sera substituida pela API na proxima etapa
(defn adicionar-todo-local []
  (swap! app-state
         (fn [estado-atual]
           (let [novo-titulo (:input-text estado-atual)
                 novo-id (:next-id estado-atual)]
             (if (str/blank? novo-titulo)
               estado-atual
               (assoc estado-atual
                      :next-id (inc novo-id)
                      :input-text ""
                      :todos
                      (conj (:todos estado-atual)
                            {:id novo-id
                             :title novo-titulo})))))))

;; Formulario de cadastro
(defn todo-form []
  [:div.todo-input
   [:input
    {:type "text"
     :placeholder "O que precisa ser feito?"
     :value (:input-text @app-state)
     :on-change
     #(swap! app-state assoc
             :input-text
             (-> % .-target .-value))}]

   [:button
    {:on-click adicionar-todo-local}
    "Adicionar (Local)"]])

;; Lista de tarefas
(defn todo-list []
  [:ul.todo-list
   (for [todo (:todos @app-state)]
     ^{:key (:id todo)}
     [:li.todo-item
      (:title todo)])])

;; Componente principal
(defn app []
  [:div.todo-app
   [:h1 "Todo App (Somente Frontend)"]

   [:p
    "Nesta etapa, estamos conectando a interface a API."]

   [todo-form]
   [todo-list]])

;; Inicializa a interface
(defn ^:export init []
  (println "Frontend inicializado...")
  (let [root
        (rdom/create-root
         (js/document.getElementById "app"))]
    (.render root (r/as-element [app])))

  ;; Busca as tarefas ao abrir a pagina
  (get-todos))
