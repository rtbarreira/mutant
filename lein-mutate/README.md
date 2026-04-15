# lein-mutate

A Leiningen plugin to run mutation analysis on your Clojure projects.

## Usage

Put the `lein-mutate` artifact into the `:plugins` vector of either your `:user`
profile or your project.clj. Make sure your test suite is green. Then run:

    $ lein mutate

### Filtering mutations

To run mutation testing on a single function instead of the entire codebase:

    $ lein mutate my-function-name

To mutate only functions in a specific namespace:

    $ lein mutate my.namespace

To mutate a specific function in a specific namespace:

    $ lein mutate my.namespace my-function-name
    $ lein mutate my.namespace/my-function-name

This is useful for:
- Faster feedback during development
- Focusing on a specific piece of code
- Debugging test coverage for a particular function

## License

    Copyright 2016 

    Licensed under the Apache License, Version 2.0 (the "License"); you may
    not use this file except in compliance with the License. You may obtain
    a copy of the License at https://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
