# Система Управления Библиотекой

Консольное приложение для управления книгами.

Технологический стек:
- Java 17
- Spring Boot 3.2
- Gradle 
- Tarantool (По требованиям система должна была работать с данными в оперативной памяти для минимальных задержек и высокой пропускной способности. В качестве решения был выбран Tarantool, так как он сочетает скорость и надежность хранение данных)

## Цель Проекта

Приложение предоставляет простой CLI для:
- добавления книг
- удаления книг
- просмотра списка книг с сортировкой
- поиска книг по названию или автору
- просмотра статистики библиотеки

## Архитектура По Слоям

1. CLI-слой
- Читает ввод пользователя из консоли и выводит результат.
- Точка входа: app/src/main/java/org/example/MainApplication.java

2. Слой команд
- Преобразует текст команды пользователя в исполняемое действие.
- Диспетчер: app/src/main/java/org/example/command/CommandDispatcher.java
- Команды: ADD, REMOVE, LIST, FIND, STATS, EXIT

3. Сервисный слой
- Содержит бизнес-правила и валидацию.
- Интерфейс: app/src/main/java/org/example/service/BookService.java
- Реализация: app/src/main/java/org/example/service/BookServiceImpl.java

4. Слой репозиториев
- Отвечает за доступ к данным в Tarantool.
- Логика CRUD, поиска и статистики разделена по интерфейсам репозиториев.

5. Инфраструктурный слой
- Подключение к Tarantool и инициализация space/indexes.
- Конфигурация: app/src/main/java/org/example/config/TarantoolConfig.java

## Команды CLI

1. ADD
Формат:
ADD <title>;<author>;<year>

Пример:
ADD The Hobbit;J.R.R. Tolkien;1937

2. REMOVE
Формат:
REMOVE <id>

Пример:
REMOVE 7

3. LIST
Формат:
LIST [sort]
Где sort: title, author, year

Примеры:
LIST
LIST title
LIST author
LIST year

4. FIND
Формат:
FIND <query>

Пример:
FIND Tolkien

5. STATS
Формат:
STATS

6. EXIT
Формат:
EXIT

7. HELP
Введите HELP в консоли, чтобы увидеть справку по командам.

## Сборка И Запуск

Выполняйте команды из корня репозитория:

1. Запуск тестов
Windows:
.\gradlew.bat test

Linux/Mac:
./gradlew test

2. Запуск приложения
Windows:
.\gradlew.bat run

Linux/Mac:
./gradlew run

3. Сборка артефактов
Windows:
.\gradlew.bat build

Linux/Mac:
./gradlew build

## Тестирование

В проекте есть:
- unit-тесты
- integration-тесты
- e2e-тесты командного потока (command -> service)

Запуск всех тестов:
Windows: .\gradlew.bat test
Linux/Mac: ./gradlew test
