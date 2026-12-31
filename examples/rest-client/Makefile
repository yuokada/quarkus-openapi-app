SRC_DIR := server/src/main/java
JAVA_FILES := $(shell find $(SRC_DIR) -name '*.java')
GJF_VERSION := 1.22.0

get_google_java_format:
	wget -O google-java-format-all-deps.jar https://github.com/google/google-java-format/releases/download/v$(GJF_VERSION)/google-java-format-$(GJF_VERSION)-all-deps.jar

fix_import_only:
	find . -name  \*.java |xargs -L 1 java -jar google-java-format-all-deps.jar --replace --fix-imports-only

reformat_java_files:
	ls -1 ${JAVA_FILES} | xargs -L 1 java -jar google-java-format-all-deps.jar --replace --offset 4 --length 4

# OpenAPI
OPENAPI_URL ?= http://localhost:8888/q/openapi?format=yaml
OPENAPI_DIR := server/openapi-definition
OPENAPI_FILE := $(OPENAPI_DIR)/openapi.yaml
GENERATED_OPENAPI_DIR := server/target/openapi

.PHONY: update_openapi download_openapi_yaml
update_openapi:
	./mvnw -B -pl server package
	cp "$(GENERATED_OPENAPI_DIR)/openapi.yaml" "$(GENERATED_OPENAPI_DIR)/openapi.json" "$(OPENAPI_DIR)/"

download_openapi_yaml:
	@set -eu; \
	tmp=$$(mktemp "$(OPENAPI_FILE).XXXXXX"); \
	trap 'rm -f "$$tmp"' EXIT; \
	curl -fsS --output "$$tmp" "$(OPENAPI_URL)"; \
	mv "$$tmp" "$(OPENAPI_FILE)"
