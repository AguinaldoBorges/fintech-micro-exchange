(ns frontend.events
  (:require
   [re-frame.core :as rf]
   [day8.re-frame.http-fx]
   [ajax.core :as ajax]))

(rf/reg-event-db :set-amount (fn [db [_ v]] (assoc db :amount v)))
(rf/reg-event-db :set-loading (fn [db [_ v]] (assoc db :loading v)))

(rf/reg-event-fx
 ::convert
 (fn [{:keys [db]} _]
   (let [amount (js/parseFloat (get db :amount ""))]
     (when (and amount (pos? amount))
       {:db         (assoc db :loading true)
        :http-xhrio {:method :post
                     :uri "http://localhost:3000/convert"
                     :params {:amount amount
                              :from "BRL"
                              :to "USD"
                              :rate 0.185}
                     :format (ajax/json-request-format)
                     :response-format (ajax/json-response-format {:keywords? true})
                     :on-success [::convert-success]
                     :on-failure [::convert-failure]}}))))

(rf/reg-event-fx
 ::convert-success
 (fn [{:keys [db]} [_ response]]
   {:db       (-> db
                  (assoc :loading false)
                  (assoc :amount ""))
    :dispatch [:load-history]}))   ;; ← RECARREGA AUTOMATICAMENTE

(rf/reg-event-db
 ::convert-failure
 (fn [db [_ err]]
   (js/console.error "Erro:" err)
   (js/alert "Erro na conversão!")
   (assoc db :loading false)))

(rf/reg-event-fx
 :load-history
 (fn [_ _]
   {:http-xhrio {:method :get
                 :uri "http://localhost:3000/history"
                 :response-format (ajax/json-response-format {:keywords? true})
                 :on-success [:set-history]}}))

(rf/reg-event-db
 :set-history
 (fn [db [_ history]]
   (assoc db :history history)))

;; ADICIONA ISSO NO FINAL DO events.cljs
(rf/reg-event-fx
 :start-polling-history
 (fn [{:keys [db]} _]
   {:db db
    :dispatch-interval {:dispatch [:load-history]
                        :ms 2000}}))   ;; ← ATUALIZA A CADA 2 SEGUNDOS

(rf/reg-event-db
 :stop-polling-history
 (fn [db _]
   (when (:polling-interval db)
     (js/clearInterval (:polling-interval db)))
   (dissoc db :polling-interval)))

;; Adiciona o interval no dispatch-interval (re-frame tem isso nativo!)
(rf/reg-fx
 :dispatch-interval
 (fn [{:keys [dispatch ms]}]
   (let [interval-id (js/setInterval #(rf/dispatch dispatch) ms)]
     (rf/dispatch [:set-polling-interval interval-id]))))

(rf/reg-event-db
 :set-polling-interval
 (fn [db [_ interval-id]]
   (assoc db :polling-interval interval-id)))