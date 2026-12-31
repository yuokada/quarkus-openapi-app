# Quarkus OpenAPI REST client example

This standalone Maven project has a Quarkus REST server and a client module.
The client module generates a MicroProfile REST client from the server's
OpenAPI YAML. It also contains a hand-written REST client for a separate mock
service.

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

## Run the server and regenerate the client

```sh
./mvnw quarkus:dev -pl server
```

With the server running on port 8888, use a second terminal to fetch the schema
and generate the client.

```sh
curl -fsS http://localhost:8888/q/openapi
make download_openapi_yaml
./mvnw quarkus:generate-code -pl client
./mvnw -B test -pl client
```

The generator reads `server/openapi-definition/openapi.yaml` and writes Java
sources under `client/target/generated-sources/open-api/`. The generated
client uses the server on port 8888 by default. Set `OPENAPI_URL` when calling
Make if the schema is served from another URL.

## Run the packaged server

```sh
./mvnw -B package -pl server
java -jar server/target/quarkus-app/quarkus-run.jar
```

On Java 24 or later, the Maven build applies the JVM option needed by JBoss
Threads to tests and dev mode. When starting the packaged server directly
with those JDKs, add `--add-opens=java.base/java.lang=ALL-UNNAMED` before `-jar`.

The hand-written client defaults to the public JSON Server endpoint outside
tests. Override its URL with
`-Dquarkus.rest-client.my-json-server.url=<url>` when using another endpoint.

To build a container image, pass `-Dquarkus.container-image.build=true`.
To format the server sources, run `make get_google_java_format` followed by
`make fix_import_only` or `make reformat_java_files`.

This example was migrated from
[quarkus-rest-client-example at 75f1175d](https://github.com/yuokada/quarkus-rest-client-example/tree/75f1175dee9e3d58268d4594f6949ae3db57b01c).
