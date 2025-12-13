# Техническая документация системы "Антиплагиат"

## 1. Стек технологий

Проект реализован с использованием современного стека Java/Kotlin экосистемы, обеспечивающего производительность, надежность и удобство разработки.

- **Язык программирования:** Kotlin 1.9 (на платформе Java 21).
    
- **Фреймворк:** Spring Boot
    
- **Микросервисная обвязка:** Spring Cloud Gateway (маршрутизация).
    
- **Сборка проекта:** Gradle (Kotlin DSL).
    
- **База данных:** PostgreSQL 15.
    
- **ORM:** Spring Data JPA (Hibernate).
    
- **API Документация:** SpringDoc OpenAPI (Swagger UI).
    
- **Контейнеризация:** Docker, Docker Compose.
    
- **HTTP Клиент:** Spring `RestClient` (синхронное взаимодействие).

## 2. Архитектура системы

Система построена на принципах **микросервисной архитектуры** с использованием паттерна **Гексагональная архитектура (Ports and Adapters)** внутри сервисов. Это обеспечивает слабую связность компонентов и высокую тестируемость бизнес-логики.

### 2.1. Компоненты системы

|**Сервис**|**Порт**|**Описание**|
|---|---|---|
|**API Gateway**|`8080`|Единая точка входа. Маршрутизирует запросы и агрегирует документацию.|
|**File Storage**|`8082`|Отвечает за физическое сохранение файлов и управление их метаданными.|
|**File Analysis**|`8081`|Отвечает за логику проверки на плагиат и хранение отчетов.|
|**PostgreSQL**|`5432`|Реляционная СУБД для хранения метаданных файлов и отчетов.|

### 2.2. Clean Architecture

В проекте четко разделены слои: **Domain (Бизнес-логика)**, **Application (Use Cases)** и **Infrastructure (Адаптеры)**. Бизнес-логика не зависит от фреймворков и баз данных, общаясь с внешним миром только через интерфейсы (Порты).

Пример из сервиса `file-analysis`:

#### 1. Порт (Interface):

Интерфейс, определяющий потребность бизнес-логики в получении данных, но не знающий, откуда они берутся (БД, API и т.д.).

```kotlin
interface SubmissionProviderPort {
    fun fetchSubmission(submissionId: Long): SubmissionContent
}
```

#### 2. Доменная логика (Use Case):

Класс реализует конкретный бизнес-сценарий. Он использует порт, не зная о его реализации.

```kotlin
class AnalyzeSubmissionUseCase(
    private val submissionProvider: SubmissionProviderPort,
    private val reportRepository: ReportRepositoryPort
) {
    fun execute(submissionId: Long): PlagiarismReport {
        val submission = submissionProvider.fetchSubmission(submissionId)
        val hash = calculateHash(submission.content)
    }
}
```

#### 3. Адаптер (Infrastructure):

Реализация порта. В данном случае — адаптер, идущий в соседний микросервис по HTTP.

```kotlin
class StorageClientAdapter(
    @Value("\${service.storage-url}") private val storageUrl: String
) : SubmissionProviderPort {
    
    override fun fetchSubmission(submissionId: Long): SubmissionContent {
        val bytes = restClient.get()
            .uri("$storageUrl/files/$submissionId/upload")
        return SubmissionContent(..., content = bytes)
    }
}
```

## 3. Пользовательские сценарии и взаимодействие

### Сценарий 1: Загрузка и проверка работы
### Последовательность вызовов:

#### 1. **Client** -> **API Gateway** (`POST /files`):
 
 Запрос перенаправляется на `file-storage` сервис на основе конфигурации `application.yml` (predicates: `Path=/files/**`).

#### 2. **API Gateway** -> **File Storage Service** (`UploadSubmissionUseCase`):

- Файл сохраняется на диск через `LocalFileSystemAdapter`.
    
- Метаданные сохраняются в БД через `JpaSubmissionRepository`.
    
- **Важный момент:** Сервис хранилища инициирует проверку, вызывая порт уведомления.

#### 3. **File Storage** -> **File Analysis Service** (`POST /analysis`):

Вызов происходит через `HttpAnalysisAdapter`. Передается только ID загруженного файла.

#### 4. **File Analysis Service** (Обратная связь):

Получив ID, сервис анализа должен "забрать" данные. Он делает **два обратных вызова** к сервису хранения (Back-channel communication):

- `GET /files/{id}/info` — для получения имени студента и задания.
    
- `GET /files/{id}/upload` — для скачивания байтов файла.

#### 5. **File Analysis Service** (Логика проверки):

- Вычисляется SHA-256 хеш.
    
- Ищется совпадение в базе данных:

#### 6. Результат:

- Отчет сохраняется в БД сервиса анализа.
    
- Ответ возвращается по цепочке обратно клиенту.


### Сценарий 2: Получение отчетов преподавателем

Преподаватель запрашивает список проверок для конкретной лабораторной работы.

- **Client** -> **API Gateway** (`GET /analysis/reports/{assignment}`).
    
- **API Gateway** -> **File Analysis Service**.
    
- **Service** выполняет UseCase `GetAssignmentReportsUseCase`.
    
- **Database**: Выполняется SQL запрос через JPA репозиторий:
    
- Данные маппятся из Entities в DTO (`ReportResponseDto`) и возвращаются клиенту.


## 4. Обработка ошибок 

В системе реализована обработка ситуаций, когда один из микросервисов недоступен.

**Пример:** Если при загрузке файла `File Storage Service` не может связаться с `File Analysis Service` (например, сервис анализа упал), система не падает с ошибкой 500, а возвращает статус **202 Accepted**.

Код обработки (`file-storage/infrastructure/GlobalExceptionHandler.kt`):

```kotlin
@ExceptionHandler(AnalysisServiceUnavailableException::class)
fun handleAnalysisError(e: AnalysisServiceUnavailableException) = ResponseEntity
    .status(HttpStatus.ACCEPTED)
    .body(ErrorResponse(202, "Analysis Delayed", 
          "File saved, but analysis service unavailable: ${e.message}"))
```

## 5. API Endpoints (Swagger)

Благодаря интеграции `springdoc-openapi`, API Gateway агрегирует документацию всех микросервисов.

- **Swagger UI доступен по адресу:** `http://localhost:8080/webjars/swagger-ui/index.html`

- **Swagger UI отдельно для микросервиса `file-storage` доступен по адресу:** `http://localhost:8082/swagger-ui/index.html`

- **Swagger UI отдельно для микросервиса `file-analysis` доступен по адресу:** `http://localhost:8081/swagger-ui/index.html`


**Ключевые эндпоинты:**

- `POST /files` — Загрузка файла (Multipart).
    
- `GET /files/{id}/info` — Метаданные файла.
    
- `GET /files/{id}/upload` — Скачивание файла.
    
- `POST /analysis` — Принудительный запуск анализа.
    
- `GET /analysis/reports/{assignment}` — Получение всех отчетов по заданию.

Некоторые эндпоинты не должны быть открыты для пользователя, но тогда будет сложно протестить свагер и продемонстрировать полную работоспособность проекта. Чтобы не усложнять проект на данном этапе я оставил все эндпоинты доступными.

Загрузка больших файлов не предусмотрена.

## 6. Облако слов

В Reports сохраняются url на облако слов, которые может посмотреть учитель по запросу `/analysis/reports/{assignment}`.  Если файл не поддается подобной обработке, то облако слов пустое.



