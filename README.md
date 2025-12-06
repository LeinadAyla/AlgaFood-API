# 🍽️ Algafood API

API para gerenciamento de pedidos, restaurantes e usuários, com suporte a eventos de domínio e envio de e-mails transacionais.

---

## 🚀 Perfis de Ambiente

Este projeto utiliza **Spring Profiles** para separar configurações de ambiente:

### 🔹 Test (`application-test.properties`)
- Banco: H2 em memória
- JPA: `ddl-auto=create-drop`
- SMTP: Mailtrap (fake)
- Objetivo: rodar testes automatizados sem risco de enviar e-mails reais

Rodar testes:
```bash
./mvnw test -Dspring.profiles.active=test
