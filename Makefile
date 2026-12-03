.PHONY: build test start clean

build:
	./gradlew build

test:
	./gradlew test

start:
	./gradlew bootRun --args='--spring.profiles.active=dev'

clean:
	./gradlew clean
