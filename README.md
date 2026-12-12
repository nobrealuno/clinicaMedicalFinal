# Sistema de Gerenciamento de Clínica Médica (`clinicaMedicaFinal`)

Projeto final desenvolvido para a disciplina de **Programação Web II** (IFTO — Prof. Fagno Alves Fonseca), com foco em arquitetura MVC, persistência relacional, autenticação/autorização por perfis e regras de negócio clínicas.

---

## Tecnologias Utilizadas

- **Java 17** & **Maven**
- **Spring Boot 3** (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation)
- **Thymeleaf** + `thymeleaf-extras-springsecurity6`
- **Bootstrap 5.3** & **Bootstrap Icons**
- **H2 Database** (banco em memória com console web habilitado)

---

## Arquitetura do Projeto

```text
br.edu.ifto.clinicaMedicaFinal
├── config/       # Configuração de segurança (SecurityConfig) e carga inicial (DataInitializer)
├── controller/   # Controladores Web MVC e validação de formulários
├── model/        # Entidades JPA, Enums e anotações Bean Validation
├── repository/   # Interfaces Spring Data JPA com Query Methods
├── security/     # Implementação de UserDetailsService para autenticação
└── service/      # Regras de negócio transacionais (@Transactional)