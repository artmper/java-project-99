.PHONY: build test start clean setup

build:
	./gradlew build

test:
	./gradlew test

start:
	./gradlew bootRun --args='--spring.profiles.active=dev'

clean:
	./gradlew clean
setup:
	./gradlew assemble -x sentryUploadSourceBundleJava