# 🛡️ Microservicio PokemonTest - Springboot & Apache Camel

Proyecto para evaluación de curso de springboot.

El desarrollo sigue los principios de la **Arquitectura Hexagonal (Ports & Adapters)**, utilizando **Apache Camel** como motor de integración y orquestación.

## 🚀 Características Principales

* **Arquitectura Hexagonal:** Separación entre Dominio, Aplicación e Infraestructura.
* **Integración con Apache Camel:** Uso de rutas dinámicas (`toD`), manejo de excepciones (`onException`) y procesadores de transformación.
* **Manejo de Errores Resiliente:** Control centralizado en (`GlobalExceptionHandler`).
* **Documentación API:** Integración con Swagger UI / OpenAPI.
* **Testing:** Pruebas unitarias cubriendo Controladores, Casos de Uso y Adaptadores.

## 🛠️ Tecnologías Utilizadas

* **Java 17**
* **Spring Boot 3.2.5**
* **Apache Camel 4.5.0** (Spring Boot Starter)
* **Maven** (Gestión de dependencias)
* **Lombok** (Reducción de boilerplate)
* **SpringDoc OpenAPI** (Swagger)
* **JUnit 5 & Mockito** (Testing)
---

## 🏛️ Arquitectura del Proyecto

El código está organizado bajo el paquete `cl.alex.springboot.msvc.pokemontest` siguiendo este diseño:

```text
src/main/java/cl/alex/springboot/msvc/pokemontest
├── domain                 # NÚCLEO (Agnóstico al Framework)
│   ├── model              # Entidades (PokemonDTO)
│   ├── port               # Interfaces (Puertos de Entrada/Salida)
│   └── exception          # Excepciones de Negocio
├── application            # LÓGICA
│   └── usecase            # Implementación de los casos de uso
└── infrastructure         # ADAPTADORES (Tecnología)
    ├── in/rest            # Controlador REST y Manejador de Errores
    └── out/camel          # Implementación de Camel (Rutas y Adaptador)
```

## ⚙️ Instalación y Ejecución

Prerrequisitos

JDK 17 o superior instalado.

Conexión a internet (para descargar dependencias y consultar PokeAPI).

Pasos

1. Clonar el repositorio:
```text
git clone [https://github.com/alexbasualtog-sudo/pokemontest.git](https://github.com/alexbasualtog-sudo/pokemontest.git)
cd pokemontest
```
2. Compilar el proyecto:
```text
./mvnw clean install
cd pokemontest
```
3. Ejecutar la aplicación:
```text
./mvnw spring-boot:run
```
## 📖 Documentación de la API (Swagger)

Una vez iniciada la aplicación, puedes acceder a la documentación en:
http://localhost:8080/swagger-ui.html

## Endpoints Disponibles

| Método | Endpoint | Descripción | Ejemplo |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/pokemon/type/{type}` | Filtra Pokémon por tipo elemental. | `/api/v1/pokemon/type/fire` |
| `GET` | `/api/v1/pokemon/defense` | Filtra por defensa base mínima. | `/api/v1/pokemon/defense?min=80` |
| `GET` | `/api/v1/pokemon/weight` | Filtra por rango de peso. | `/api/v1/pokemon/weight?min=10&max=100` |
| `GET` | `/api/v1/pokemon/exp` | Filtra por experiencia base mínima. | `/api/v1/pokemon/exp?min=200` |

## 📖 Documentación de la API (Swagger)
Para ejecutar los tests:
```text
./mvnw test
```
## 🛡️ Manejo de Errores (Ejemplos)

Ejemplo 1: Recurso no encontrado (404) Request: GET /api/v1/pokemon/type/unknown-type

```text
{
  "timestamp": "2025-12-02T18:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Recurso no encontrado en PokeAPI",
  "path": "/api/v1/pokemon/type/unknown-type"
}
```
Ejemplo 2: Validación de Parámetros (400) Request: GET /api/v1/pokemon/defense?min=-5
```text
{
  "timestamp": "2025-12-02T18:05:00",
  "status": 400,
  "error": "Invalid Argument",
  "message": "La defensa mínima no puede ser negativa.",
  "path": "/api/v1/pokemon/defense"
}
```
Ejemplo 3: Error de Tipo de Dato (400) Request: GET /api/v1/pokemon/exp?min=abc
```text
{
  "timestamp": "2025-12-02T18:10:00",
  "status": 400,
  "error": "Type Mismatch",
  "message": "El parámetro 'min' debe ser de tipo 'int'. El valor 'abc' no es válido.",
  "path": "/api/v1/pokemon/exp"
}
```
## 👤 Autor
Alex Basualto

GitHub: @alexbasualtog-sudo





