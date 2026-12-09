
(ns todo.frontend.core
  (:require [reagent.core :as r]
            [reagent.dom.client :as rdom]
            [clojure.string :as str]
            [cljs.core.async :refer [go]]
            [cljs.core.async.interop :refer-macros [<p!]]))

;; Estado reativo
(defonce app-state
  (r/atom {:input-text ""
           :todos []
           :loading false
           :error nil}))

;; Endereco da API
(def api-url "http://localhost:3000/api")

;; Requisicoes HTTP com JSON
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

;; GET - Listar tarefas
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

;; POST - Criar tarefa
(defn create-todo [todo-data]
  (swap! app-state assoc :loading true :error nil)
  (go
    (try
      (<p! (fetch-json
            (str api-url "/todos")
            {:method "POST"
             :headers {"Content-Type" "application/json"}
             :body (js/JSON.stringify
                    (clj->js todo-data))}))
      (get-todos)
      (catch js/Error e
        (swap! app-state assoc
               :error (.-message e)
               :loading false)))))

;; UPDATE - Concluir ou reabrir tarefa
(defn toggle-todo [id]
  (swap! app-state assoc :error nil)
  (go
    (try
      (<p! (fetch-json
            (str api-url "/todos/" id "/toggle")
            {:method "POST"}))
      (get-todos)
      (catch js/Error e
        (swap! app-state assoc
               :error (.-message e)
               :loading false)))))

;; DELETE - Excluir tarefa
(defn delete-todo [id]
  (swap! app-state assoc :error nil)
  (go
    (try
      (<p! (fetch-json
            (str api-url "/todos/" id)
            {:method "DELETE"}))
      (get-todos)
      (catch js/Error e
        (swap! app-state assoc
               :error (.-message e)
               :loading false)))))

;; Formulario para cadastrar tarefas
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
    {:disabled (:loading @app-state)
     :on-click
     (fn []
       (let [titulo
             (str/trim (:input-text @app-state))]
         (when-not (str/blank? titulo)
           (create-todo {:title titulo})
           (swap! app-state assoc :input-text ""))))}
    "Adicionar"]])

;; Lista com checkbox e botao excluir
(defn todo-list []
  [:ul.todo-list
   (for [todo (:todos @app-state)]
     ^{:key (:todos/id todo)}
     [:li.todo-item
      {:class (when (= 1 (:todos/completed todo))
                "completed")}

      [:input.todo-checkbox
       {:type "checkbox"
        :checked (= 1 (:todos/completed todo))
        :on-change
        #(toggle-todo (:todos/id todo))}]

      [:span.todo-title
       (:todos/title todo)]

      [:button.delete-btn
       {:on-click
        #(when (js/confirm "Excluir esta tarefa?")
           (delete-todo (:todos/id todo)))}
       "Excluir"]])])

;; Interface principal
(defn app []
  [:div.todo-app
   [:h1 "Todo List"]

   [:p.subtitle
    "Gerenciamento de tarefas com Clojure e SQLite"]

   [todo-form]

   (when (:loading @app-state)
     [:p.message "Carregando..."])

   (when-let [erro (:error @app-state)]
     [:p.error-message
      (str "Erro: " erro)])

   (if (empty? (:todos @app-state))
     (when-not (:loading @app-state)
       [:p.empty-message "Nenhuma tarefa cadastrada."])
     [todo-list])

   [:p.footer-text
    "ClojureScript + Reagent | API REST | SQLite"]])

;; Inicializacao do frontend
(defn ^:export init []
  (println "Frontend inicializado...")

  (let [root
        (rdom/create-root
         (js/document.getElementById "app"))]
    (.render root (r/as-element [app])))

  (get-todos))
