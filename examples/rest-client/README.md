# Quarkus OpenAPI REST client example

This standalone Maven project has a Quarkus REST server and a client module.
The client module generates a MicroProfile REST client from the server's
OpenAPI YAML. It also contains a hand-written REST client for a separate mock
service.

Run the following commands from `examples/rest-client/` with Java 17.

## Run the server and regenerate the client

Start a local PostgreSQL instance on port 5432. The server defaults to the
database, user, and development password `postgres`.

```sh
docker run --rm --name rest-client-example-postgres -d \
  -p 127.0.0.1:5432:5432 -e POSTGRES_PASSWORD=postgres postgres:16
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

## Build and test

Run `./mvnw -B verify` to build both modules, or
`./mvnw -B package -pl server` to package only the server. Run the packaged
server with `java -jar server/target/quarkus-app/quarkus-run.jar`.

The client tests start a local HTTP fixture on an ephemeral port. They cover
the hand-written client's JSON mapping and missing-resource response without
calling the external mock. The hand-written client still defaults to the
public JSON Server endpoint outside tests. Override its URL with
`-Dquarkus.rest-client.my-json-server.url=<url>` when using another endpoint.

To build a container image, pass `-Dquarkus.container-image.build=true`.
To format the server sources, run `make get_google_java_format` followed by
`make fix_import_only` or `make reformat_java_files`.

This example was migrated from
[quarkus-rest-client-example at 75f1175d](https://github.com/yuokada/quarkus-rest-client-example/tree/75f1175dee9e3d58268d4594f6949ae3db57b01c).
