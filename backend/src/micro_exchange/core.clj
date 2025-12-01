;; backend/src/micro_exchange/core.clj – VERSÃO FINAL 100% FUNCIONAL
(ns micro-exchange.core
  (:require [org.httpkit.server :as server]
            [compojure.core :refer [defroutes POST GET]]
            [ring.middleware.defaults :refer [wrap-defaults api-defaults]]
            [ring.middleware.cors :refer [wrap-cors]]        ;; ← CORS
            [cheshire.core :as json]
            [micro-exchange.db :as db]
            [micro-exchange.consumer :as consumer])
  (:import [org.apache.kafka.clients.producer KafkaProducer ProducerRecord]
           [java.util Properties UUID]
           [org.apache.kafka.streams KafkaStreams StreamsBuilder]
           [org.apache.kafka.streams.kstream ValueMapper]
           [org.apache.kafka.common.serialization Serdes])
  (:gen-class))

;; Inicializa o Cassandra
(db/init!)

;; Producer Kafka
(def producer
  (KafkaProducer.
   (doto (Properties.)
     (.put "bootstrap.servers" "localhost:9092")
     (.put "key.serializer" "org.apache.kafka.common.serialization.StringSerializer")
     (.put "value.serializer" "org.apache.kafka.common.serialization.StringSerializer")
     (.put "acks" "all"))))

;; Kafka Streams – calcula taxa + 0.5% spread
(def builder (StreamsBuilder.))

(def stream (-> builder (.stream "convert-request")))

(def processed-stream
  (-> stream
      (.mapValues (reify ValueMapper
                    (apply [_ v]
                      (let [data (json/parse-string v true)
                            rate (+ (:rate data) (* (:rate data) 0.005))   ; +0.5%
                            result (* (:amount data) rate)
                            fee (* (:amount data) 0.005)]
                        (json/generate-string
                         (assoc data :final-rate rate :result result :fee fee))))))))

(.to processed-stream "convert-response")

(def streams
  (KafkaStreams. (.build builder)
                 (doto (Properties.)
                   (.put "application.id" "micro-exchange-app-final-2025")
                   (.put "bootstrap.servers" "localhost:9092")
                   (.put "default.key.serde" "org.apache.kafka.common.serialization.Serdes$StringSerde")
                   (.put "default.value.serde" "org.apache.kafka.common.serialization.Serdes$StringSerde"))))

;; Rotas
(defroutes app
  (POST "/convert" req
    (let [body (json/parse-string (slurp (:body req)) true)
          id   (str (UUID/randomUUID))]
      (.send producer (ProducerRecord. "convert-request" id (json/generate-string body)))
      (.flush producer)
      (println "ENVIADO → KAFKA:" body)
      {:status 202
       :headers {"Content-Type" "application/json"}
       :body (json/generate-string {:id id :status "processado"})}))

  (GET "/history" []
    {:status 200
     :headers {"Content-Type" "application/json"}
     :body (json/generate-string (db/execute "SELECT * FROM conversions LIMIT 100;"))})

  (GET "/" []
    {:status 200
     :body "<h1>MicroExchange rodando 100%!</h1>
            <p>Use o frontend em <a href='http://localhost:8280'>localhost:8280</a></p>"}))

;; Handler com defaults
(def handler (wrap-defaults app api-defaults))

;; CORS – libera frontend em localhost:8280
(def cors-handler
  (wrap-cors handler
             :access-control-allow-origin [#"http://localhost:8280" #"http://127.0.0.1:8280"]
             :access-control-allow-methods [:get :post :put :delete]
             :access-control-allow-headers ["Content-Type"]))

;; Main
(defn -main [& args]
  (println "Iniciando Kafka Streams...")
  (.start streams)
  (println "Iniciando consumer...")
  (future (consumer/start-consumer))
  (println "API rodando → http://localhost:3000")
  (println "Frontend → http://localhost:8280")
  (println "CORS liberado para localhost:8280")
  (server/run-server cors-handler {:port 3000}))