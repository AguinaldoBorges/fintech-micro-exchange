;; src/frontend/views.cljs – VERSÃO FINAL 100% FUNCIONAL
(ns frontend.views
  (:require [re-frame.core :as rf]
            [frontend.events :as events]
            [frontend.subs :as subs]))

(defn convert-form []
  (let [amount  (rf/subscribe [::subs/amount])
        loading (rf/subscribe [::subs/loading])]
    [:div {:class "max-w-2xl mx-auto mt-20 p-10 bg-white/10 backdrop-blur-xl rounded-3xl shadow-2xl border border-white/20"}
     [:h1 {:class "text-6xl font-bold text-center mb-4 bg-gradient-to-r from-green-400 to-cyan-400 bg-clip-text text-transparent"}
      "MicroExchange"]
     [:p {:class "text-center text-gray-300 mb-10 text-lg"}
      "BRL → USD com taxa real + 0.5% (spread)"]

     [:div {:class "flex gap-4"}
      [:input {:type "number"
               :placeholder "Valor em BRL"
               :value @amount
               :on-change #(rf/dispatch [:set-amount (-> % .-target .-value)])
               :class "flex-1 px-6 py-5 text-2xl bg-white/20 border border-white/30 rounded-2xl placeholder-gray-400 focus:outline-none focus:ring-4 focus:ring-green-500 transition"}]

      [:button {:on-click #(rf/dispatch [::events/convert])
                :disabled (or @loading (empty? @amount))
                :class "px-10 py-5 bg-gradient-to-r from-green-500 to-emerald-600 hover:from-green-600 hover:to-emerald-700 rounded-2xl font-bold text-xl disabled:opacity-50 transition shadow-lg"}
       (if @loading "Convertendo..." "Converter → USD")]]]))

(defn history-card [item]
  [:div {:class "bg-white/10 backdrop-blur-lg rounded-2xl p-6 border border-white/20 hover:bg-white/20 transition"}
   [:div {:class "flex justify-between items-center"}
    [:div
     [:p {:class "text-3xl font-bold"} (str "R$ " (.toFixed (:amount item) 2))]
     [:p {:class "text-gray-300"} (str (:from_cur item) " → " (:to_cur item))]]
    [:div {:class "text-right"}
     [:p {:class "text-4xl font-bold text-green-400"} (str "$ " (.toFixed (:result item) 2))]
     [:p {:class "text-sm text-gray-400"} (str "Taxa: " (.toFixed (:rate item) 4))]]]])

(defn main-panel []
  (let [history (rf/subscribe [::subs/history])]
    (let [sorted-history (sort-by :ts > @history)]   ;; ← ORDENA POR DATA DESC
      [:div {:class "min-h-screen bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900"}
       [convert-form]
       (if (seq sorted-history)
         [:div {:class "max-w-5xl mx-auto mt-16 px-6"}
          [:h2 {:class "text-4xl font-bold text-center mb-10 text-white"} "Últimas Conversões"]
          [:div {:class "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"}
           (for [item (take 12 sorted-history)]
             ^{:key (:id item)} [history-card item])]]
         [:div {:class "text-center mt-32"}
          [:p {:class "text-3xl text-gray-400"} "Nenhuma conversão ainda."]
          [:p {:class "text-xl text-gray-500 mt-4"} "Faça a primeira conversão acima!"]])])))