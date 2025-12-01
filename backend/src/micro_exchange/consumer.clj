;; backend/src/micro_exchange/consumer.clj
(ns micro-exchange.consumer
  (:require [cheshire.core :as json]
            [micro-exchange.db :as db])
  (:import [org.apache.kafka.clients.consumer KafkaConsumer]
           [java.time Duration]
           [java.util Properties]
           [java.math BigDecimal]))

(def consumer
  (KafkaConsumer.
   (doto (Properties.)
     (.put "bootstrap.servers" "localhost:9092")
     (.put "group.id" "exchange-group-final")
     (.put "auto.offset.reset" "earliest")
     (.put "enable.auto.commit" "false")
     (.put "key.deserializer" "org.apache.kafka.common.serialization.StringDeserializer")
     (.put "value.deserializer" "org.apache.kafka.common.serialization.StringDeserializer"))))

(.subscribe consumer ["convert-response"])

(defn start-consumer []
  (future
    (println "CONSUMER RODANDO FORTE - ESCUTANDO convert-response")
    (while true
      (let [records (.poll consumer (Duration/ofSeconds 5))]
        (when (seq records)
          (doseq [r records]
            (println "RECEBIDO DO KAFKA:" (.value r))
            (try
              (let [data (json/parse-string (.value r) true)]
                (db/execute "INSERT INTO conversions (id, ts, from_cur, to_cur, amount, result, rate, fee)
                             VALUES (now(), toTimestamp(now()), ?, ?, ?, ?, ?, ?)"
                            {:values [(:from data) (:to data)
                                      (BigDecimal. (str (:amount data)))
                                      (BigDecimal. (str (:result data)))
                                      (BigDecimal. (str (:final-rate data)))
                                      (BigDecimal. (str (:fee data)))]})
                (println "SALVO NO CASSANDRA!"))
              (catch Exception e
                (println "ERRO FDP:" (.getMessage e))
                (.printStackTrace e))))))
      (print "."))))