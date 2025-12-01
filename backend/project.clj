(defproject backend "0.1.0-SNAPSHOT"
  :description "Fintech Micro-Exchange - Backend Clojure"
  :dependencies [[org.clojure/clojure "1.12.0"]
                 [http-kit "2.8.0"]
                 [compojure "1.7.1"]
                 [ring/ring-defaults "0.5.0"]
                 [ring-cors/ring-cors "0.1.13"]
                 [cheshire "5.13.0"]
                 [cc.qbits/alia "3.1.11"]
                 [cc.qbits/hayt "3.1.0"] 
                 [org.apache.kafka/kafka-clients "3.8.0"]
                 [org.apache.kafka/kafka-streams "3.8.0"]
                 [org.clojure/tools.logging "1.3.0"]
                 [ch.qos.logback/logback-classic "1.5.6"]]
  :main ^:skip-aot micro-exchange.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
