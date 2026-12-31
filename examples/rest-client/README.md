# Quarkus OpenAPI REST client example

This standalone Maven reactor builds two Quarkus applications. Each module
can also be built on its own from the reactor with `-pl`.

| Project | Responsibility |
| --- | --- |
| `pom.xml` | Lists the modules and manages shared versions and build settings |
| `server` | Serves sample baseball teams and players over HTTP and publishes its OpenAPI document |
| `client` | Generates a MicroProfile REST client from the checked-in OpenAPI YAML and calls it from the `teams` command |

The applications share an HTTP contract. The `client` POM has no dependency
on the `server` JAR, so generating and testing the client requires neither a
server build nor a running server.

Run the following commands from `examples/rest-client/`. The example targets
Java 17, and the repository's [mise.toml](../../mise.toml) selects Temurin 17.

## Build and test

```sh
./mvnw test
./mvnw -B verify
```

The server uses in-memory sample data. The server tests exercise the HTTP API
and OpenAPI endpoint, and the client tests start a local HTTP fixture. Both
test suites use ephemeral ports and require no database, Docker, or external
mock service.

## Run the server and client

```sh
./mvnw quarkus:dev -pl server
```

With the server running on port 8888, build and run the client from a second
terminal. The command calls `GET /api/v1/teams` and prints the teams as JSON.

```sh
./mvnw -B package -pl client
java -jar client/target/quarkus-app/quarkus-run.jar
```

The package step creates two JAR files. To launch the CLI, use the Quarkus
launcher at `client/target/quarkus-app/quarkus-run.jar` and keep its
`quarkus-app/` directory intact. The Maven artifact
`client/target/client-1.0-SNAPSHOT.jar` contains the module's classes. Running
it directly with `java -jar` produces the `no main manifest attribute` error.

To check the launcher without starting the server, run:

```sh
java -jar client/target/quarkus-app/quarkus-run.jar --help
```

To use a different server, set
`-Dquarkus.rest-client.bms-api.url=http://localhost:9999` before `-jar`.

## Update the OpenAPI contract

When changing the server API, regenerate the checked-in OpenAPI files and
check that the client still builds and passes its tests.

```sh
make update_openapi
./mvnw -B quarkus:generate-code -pl client
./mvnw -B test -pl client
```

Server builds write the generated YAML and JSON to `server/target/openapi/`.
`make update_openapi` copies those files to `server/openapi-definition/` for
review and commit. The client generator reads only the checked-in YAML and
writes Java sources under `client/target/generated-sources/open-api/`. The
`listTeams` operation ID gives the generated method a stable name.

To fetch just the YAML from a running server, use `make download_openapi_yaml`.
Set `OPENAPI_URL` when calling Make if the document is served at another URL.

## Run the packaged server

```sh
./mvnw -B package -pl server
java -jar server/target/quarkus-app/quarkus-run.jar
```

On Java 24 or later, the Maven build applies the JVM option needed by JBoss
Threads to tests and dev mode. When starting the packaged server directly
with those JDKs, add `--add-opens=java.base/java.lang=ALL-UNNAMED` before `-jar`.

The separate hand-written client defaults to the public JSON Server endpoint
outside tests. Override its URL with
`-Dquarkus.rest-client.my-json-server.url=<url>` when using another endpoint.

To build a container image, pass `-Dquarkus.container-image.build=true`.
To format the server sources, run `make get_google_java_format` followed by
`make fix_import_only` or `make reformat_java_files`.

This example was migrated from
[quarkus-rest-client-example at 75f1175d](https://github.com/yuokada/quarkus-rest-client-example/tree/75f1175dee9e3d58268d4594f6949ae3db57b01c).
