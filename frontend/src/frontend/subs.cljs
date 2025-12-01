(ns frontend.subs
  (:require [re-frame.core :as rf]))

(rf/reg-sub ::amount (fn [db] (:amount db "")))
(rf/reg-sub ::loading (fn [db] (:loading db false)))
(rf/reg-sub ::history (fn [db] (:history db [])))