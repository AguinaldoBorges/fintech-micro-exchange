(ns frontend.core
  (:require
   [re-frame.core :as rf]
   [reagent.dom :as rdom]        ;; ← ESSA LINHA AQUI É A SALVAÇÃO
   [frontend.views :as views]))

;; O +10x espera exatamente essa função chamada "main-panel"
(defn main-panel []
  [views/main-panel])

;; Init que o shadow-cljs chama
(defn ^:export init []
  (rf/dispatch-sync [:load-history])
  (rf/dispatch [:start-polling-history])   ;; ← COMEÇA O POLLING AUTOMÁTICO
  (rf/clear-subscription-cache!)
  (rdom/render [main-panel]
               (.getElementById js/document "app")))

;; Hot reload
(defn ^:dev/after-load start []
  (init))

(defn ^:dev/before-load stop []
  (js/console.log "stop"))
