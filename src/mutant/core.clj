(ns mutant.core
  (:require [mutant.internals :as mi]
            [jansi-clj [core :as jansi] auto]
            [clj-diffmatchpatch :as dmp]))

(defn run
  "Run mutation testing on the source directory.
   Optional parameters:
     fn-name  - filters mutations to a specific function
     ns-name  - filters mutations to a specific namespace"
  ([source-directory test-directory test-fn]
   (run source-directory test-directory test-fn nil nil))
  ([source-directory test-directory test-fn fn-name]
   (run source-directory test-directory test-fn fn-name nil))
  ([source-directory test-directory test-fn fn-name ns-name]
   (let [dep-graph (mi/dependency-graph [source-directory test-directory])
         target-ns (when ns-name (symbol ns-name))]
     (->> (mi/namespaces source-directory)
          (filter (fn [[_ ns]] (or (nil? target-ns) (= ns target-ns))))
          (mapcat (fn [[file ns]]
                    (mi/run-ns ns
                               (mi/filter-forms-by-fn-name (mi/forms file) fn-name)
                               dep-graph
                               test-fn)))
          (reductions (fn [{:keys [total survivors]} {:keys [survivor]}]
                        {:survivors (if survivor
                                      (cons survivor survivors)
                                      survivors)
                         :total (inc total)})
                      {:survivors ()
                       :total 0})
          (rest)))))

(defn pprint [{:keys [survivors total]}]
  (printf "%s out of %s mutants\n\n"
          (if (seq survivors)
            (jansi/red (count survivors) " survivors")
            "No survivors")
          total)
  (doseq [{:keys [mutant original ns]} survivors]
    (printf "(ns %s)\n" ns)
    (doseq [[op chunk] (dmp/wdiff original mutant)]
      (print (case op
               :equal  chunk
               :insert (jansi/green "{+" chunk "+}")
               :delete (jansi/red   "[-" chunk "-]"))))
    (print "\n\n")))
