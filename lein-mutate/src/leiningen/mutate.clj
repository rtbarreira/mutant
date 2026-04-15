(ns leiningen.mutate
  (:require [leiningen.core.eval :as eval]
            [leiningen.core.project :as project]))

(def ^:private mutant-artifact
  '[mutant "0.3.0"])

#_(require 'clojure.pprint)

(defn- parse-args
  "Parse CLI arguments. Supports:
     lein mutate
     lein mutate fn-name
     lein mutate ns-name fn-name
     lein mutate ns-name/fn-name"
  [args]
  (case (count args)
    0 [nil nil]
    1 (let [arg (first args)]
        (if-let [[_ ns-part fn-part] (re-matches #"(.+)/([^/]+)" arg)]
          [fn-part ns-part]
          [arg nil]))
    [(second args) (first args)]))

(defn mutate
  "Run a mutation analysis on your project.
   
   Usage:
     lein mutate                              - mutates all functions
     lein mutate my-fn                        - mutates only the specified function
     lein mutate my.namespace                 - mutates all functions in namespace
     lein mutate my.namespace my-fn           - mutates function in namespace
     lein mutate my.namespace/my-fn           - mutates function in namespace"
  [project & args]
  (let [mutant-profile {:dependencies [mutant-artifact]}
        project (->> [:leiningen/test :test mutant-profile]
                     (project/merge-profiles project))
        [fn-name ns-name] (parse-args args)]
    (->> (list
          '(->> (:test-paths project)
                (mapcat #(find/find-namespaces-in-dir (java.io.File. %)))
                (run! require))
          (list 'letfn ['(survivor? [prev curr]
                           (not= (-> prev :survivors first)
                                 (-> curr :survivors first)))
                        '(report [prev curr]
                           (print (if (survivor? prev curr) \x \.))
                           (flush)
                           curr)
                        '(final-report [result]
                           (print "\n\n")
                           (mutant/pprint result)
                           (flush))]
                '(binding [*out* *err*]
                   (->> (mutant/run (first (:source-paths project))
                                    (first (:test-paths project))
                                    clojure-test/test-fn
                                    *mutant-fn-name*
                                    *mutant-ns-name*)
                        (reduce report {:survivors () :total 0})
                        final-report))
                '(shutdown-agents)))
         (list* 'let ['project (list 'quote (select-keys project [:test-paths
                                                                   :source-paths]))
                      '*mutant-fn-name* fn-name
                      '*mutant-ns-name* ns-name])
         (list 'do
               '(require '[mutant.core :as mutant]
                         '[mutant.helpers.clojure-test :as clojure-test]
                         '[clojure.java.shell :refer [sh]]
                         '[clojure.tools.namespace.find :as find]))
         #_clojure.pprint/pprint
         (eval/eval-in-project project))))
