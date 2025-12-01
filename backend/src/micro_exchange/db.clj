;; backend/src/micro_exchange/db.clj
(ns micro-exchange.db
  (:require [qbits.alia :as alia]))

(def cluster (alia/cluster {:contact-points ["127.0.0.1"] :port 9042}))
(def session (alia/connect cluster))

(defn init! []
  (println "=== INICIANDO CONFIGURAÇÃO DO CASSANDRA ===")
  ;; Keyspace (sem IF NOT EXISTS pra garantir que use o correto)
  (try (alia/execute session "CREATE KEYSPACE exchange WITH replication = {'class':'SimpleStrategy','replication_factor':1};")
       (println "Keyspace exchange criado")
       (catch Exception _ (println "Keyspace exchange já existia")))
  (alia/execute session "USE exchange;")

  ;; Tabela com clustering order DESC
  (alia/execute session
                "CREATE TABLE IF NOT EXISTS conversions (
       id uuid,
       ts timestamp,
       from_cur text,
       to_cur text,
       amount decimal,
       result decimal,
       rate decimal,
       fee decimal,
       PRIMARY KEY (id, ts)
     ) WITH CLUSTERING ORDER BY (ts DESC);")
  (println "Tabela conversions pronta!"))

(defn execute [q & [params]]
  (alia/execute session q params))