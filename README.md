# Task Manager (Менеджер задач)

[![Проверка Хекслета](https://github.com/artmper/java-project-99/actions/workflows/hexlet-check.yml/badge.svg)](https://github.com/artmper/java-project-99/actions/workflows/hexlet-check.yml)

Менеджер задач на Java и Spring Boot. В нём можно создать задачу, назначить исполнителя, выбрать статус и добавить метки. Список задач можно фильтровать по названию, исполнителю, статусу и метке.

## Локальный запуск

Понадобится JDK 21. Для сборки интерфейса нужны Node.js и npm.

```bash
git clone https://github.com/artmper/java-project-99.git
cd java-project-99
```

Если в проекте ещё нет файла `src/main/resources/static/index.html`, соберите интерфейс из корня проекта:

```bash
npm i @hexlet/java-task-manager-frontend
npx build-frontend
```

Запустите приложение с профилем `dev`:

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

Откройте [localhost:8080](http://localhost:8080/). Для первого входа используйте почту `hexlet@example.com` и пароль `qwerty`. Локально данные хранятся в H2 и очищаются при перезапуске приложения.


## Использование

- Демо деплой на Render: 
  https://java-project-99-v9ph.onrender.com/

## Тесты

```bash
./gradlew test
```

## О Хекслете

Проект выполнен в рамках курса [«Java-разработчик» на Хекслете](https://ru.hexlet.io/programs/java). Хекслет — школа программирования с практическими заданиями, поддержкой наставников и учебными проектами.
