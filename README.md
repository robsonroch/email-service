# 📧 Email Service API

Serviço REST para envio de e-mails utilizando **JavaMailSender** com configurações armazenadas no **AWS Secrets Manager** (simulado com LocalStack para ambiente local).

---

## 📋 Funcionalidades

A API oferece os seguintes endpoints para envio de e-mails:

- **/emails/confirmacao** – Envia e-mail de confirmação padrão.
- **/emails/confirmacao-personalizada** – Envia e-mail de confirmação com texto HTML personalizado.
- **/emails/com-anexo** – Envia e-mail com anexo.
- **/emails/com-copia** – Envia e-mail com cópia (CC).
- **/emails/confirmacao-html** – Envia e-mail de confirmação com corpo HTML dinâmico.

A especificação completa está disponível em [`openapi.yaml`](openapi.yaml).

---

## 🛠️ Tecnologias Utilizadas

- **Java 17**
- **Spring Boot**
- **JavaMailSender**
- **AWS Secrets Manager** (via LocalStack)
- **Docker Compose** (para LocalStack)
- **OpenAPI 3.0** (Swagger)

---

## ⚙️ Configuração do Ambiente

### 1️⃣ Pré-requisitos

- **Java 17** (ou superior)
- **Maven 3.8+**
- **Docker e Docker Compose**
- **AWS CLI** configurado (opcional, para teste de secrets)

---

### 2️⃣ Subindo o LocalStack

O LocalStack é utilizado para simular o **Secrets Manager** localmente.

```bash
docker-compose -f docker-compose-localstack.yml -p localstack up -d
```

> Isso iniciará o LocalStack na porta **4566** com o serviço `secretsmanager` habilitado.

---

### 3️⃣ Criando o Secret no LocalStack

O secret armazenará as credenciais SMTP necessárias para o envio de e-mails.

```bash
aws --endpoint-url=http://localhost:4566 secretsmanager create-secret \
  --name smtp-credentials \
  --secret-string '{
    "host": "smtp.gmail.com",
    "port": 587,
    "username": "seu-email@gmail.com",
    "password": "sua-senha-app"
  }'
```

> **Atenção:** Se estiver usando Gmail, utilize **senha de aplicativo** e não sua senha pessoal.

---

### 4️⃣ Recuperando o Secret para Testes

```bash
aws --endpoint-url=http://localhost:4566 secretsmanager get-secret-value \
  --secret-id smtp-credentials
```

---

## 🚀 Executando a Aplicação

### Rodando localmente
```bash
mvn spring-boot:run
```

### Build do projeto
```bash
mvn clean package
```

### Rodando o JAR gerado
```bash
java -jar target/email-service.jar
```

---

## 📄 Uso da API

Após iniciar a aplicação, a API estará disponível em:
```
http://localhost:8080
```

A documentação Swagger estará disponível em:
```
http://localhost:8081/mail-service/swagger-ui/index.html#/
```

---

## 🔒 Configuração do JavaMailSender

A classe [`MailSenderConfig.java`](src/main/java/br/com/robson/mail_deliverer/config/MailSenderConfig.java) lê os valores do **Secrets Manager** e configura automaticamente o `JavaMailSender`:

```java
sender.setHost(smtp.getHost());
sender.setPort(smtp.getPort());
sender.setUsername(smtp.getUsername());
sender.setPassword(smtp.getPassword());
```

---

## 🧪 Testando com cURL

Exemplo de envio de e-mail de confirmação:

```bash
curl -X POST "http://localhost:8080/emails/confirmacao?destino=usuario@teste.com&nomeUsuario=Joao&sistemaOrigem=MeuSistema"
```

---

## 📜 Licença

Este projeto é licenciado sob a [MIT License](LICENSE).
