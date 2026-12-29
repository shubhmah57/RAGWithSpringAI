# RAG With Spring AI

A Spring Boot application that answers questions about sample orders using retrieval-augmented generation (RAG). Order data is stored in PostgreSQL, converted into documents and indexed in Qdrant, then retrieved as context for an OpenRouter chat model.

## Features

- Loads sample order records into PostgreSQL at startup.
- Converts each order into a searchable document and stores its embedding in Qdrant.
- Retrieves the three most similar documents for each question and supplies them to the chat model.
- Maintains chat memory using the `username` request header as the conversation ID.

## Requirements

- Java 21
- Docker with Docker Compose
- An OpenRouter API key

## Run locally

Set `OPEN_ROUTER_KEY` in your environment, then start the application:

```powershell
$env:OPEN_ROUTER_KEY = "your-openrouter-api-key"
.\mvnw.cmd spring-boot:run
```

Spring Boot's Docker Compose integration starts PostgreSQL and Qdrant using `compose.yaml`. PostgreSQL is initialized with the `orders` table and sample records from `schema.sql` and `data.sql`.

## Ask a question

Send a GET request to `/rag/connect` with a `prompt` query parameter and a `username` header:

```bash
curl -G "http://localhost:8080/rag/connect" \
  --data-urlencode "prompt=What is the product name ordered by Jordan Lee?" \
  -H "username: demo-user"
```

For the sample data, the answer is **USB-C Laptop Dock**.

## Example

The screenshot shows the sample orders in PostgreSQL and a Postman request to the RAG endpoint. The question asks which product Jordan Lee ordered, and the application responds with **USB-C Laptop Dock** using the retrieved order record.

![PostgreSQL sample orders and a successful RAG query in Postman](docs/images/rag-query-demo.png)

## Development assistance

GitHub Copilot was used to assist with checking the project into GitHub and resolving code issues during development.
