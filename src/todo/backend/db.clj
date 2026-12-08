
(ns todo.backend.db
  "Gerencia as tarefas armazenadas em memoria.")

;; Armazena as tarefas em um mapa
(def todos-db (atom {}))

;; Controla o identificador das tarefas
(def next-id (atom 1))

;; Retorna todas as tarefas cadastradas
(defn get-all-todos []
  (vec (vals @todos-db)))

;; Cadastra uma nova tarefa
(defn create-todo [todo-data]
  (let [id @next-id
        new-todo (assoc todo-data
                        :id id
                        :completed false
                        :created-at (str (java.time.Instant/now)))]

    (swap! todos-db assoc id new-todo)
    (swap! next-id inc)

    new-todo))
