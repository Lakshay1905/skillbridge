# SkillBridge

A peer-to-peer skill exchange platform. You teach what you know and learn what you want from others.

## How it works

1. Register and add the skills you **offer** and the skills you **want**.
2. **Discover** shows people who can teach you something and also want something you teach.
3. Send an **exchange request**. The other person accepts or rejects it.
4. Once accepted, both set **learning goals** and schedule **sessions** with meeting links.
5. Track **progress**, mark the exchange complete and **review** each other.

There is also a **Q&A board** to ask questions, answer, upvote and accept an answer.

## Tech stack

| Part     | Used                                             |
| -------- | ------------------------------------------------ |
| Frontend | Vue 3, TypeScript, PrimeVue, Tailwind CSS, Pinia |
| Backend  | Java 25, Spring Boot 4.2.1, Spring Data JPA      |
| Security | Spring Security, JWT, BCrypt password hashing    |
| Database | MySQL                                            |

## Structure

```
skillbridge-web/   Vue app: pages, components, stores, API calls
skillbridge-api/   Spring Boot app: controller -> service -> repository -> entity
```

A request goes from the page to the store, then the API, controller, service, repository and database.

## Matching

A match must work both ways. The score is the average of two percentages:

- how many of your wanted skills they offer
- how many of their wanted skills you offer

Example: they cover 2 of your 2 wants (100%) and you cover 1 of their 2 (50%), so the match is **75%**.

## Database design

12 tables. Every table has an `id` primary key.

| Table                   | What it stores                                             | Links to                                      |
| ----------------------- | ---------------------------------------------------------- | --------------------------------------------- |
| `users`                 | Name, unique email, password hash, bio, city               |                                               |
| `skills`                | Skill catalog: unique name, category                       |                                               |
| `user_skills`           | A user's skill, marked OFFERED or WANTED, with proficiency | user, skill                                   |
| `exchange_requests`     | Message and status: pending, accepted, rejected            | sender, receiver, offered skill, wanted skill |
| `exchanges`             | An accepted request: status and dates                      | request (one-to-one)                          |
| `learning_goals`        | Title, target date, pending or done                        | exchange, user (owner)                        |
| `learning_sessions`     | Topic, time, duration, meeting link, status                | exchange, skill (optional)                    |
| `reviews`               | Rating from 1 to 5 and feedback                            | exchange, reviewer, reviewee                  |
| `questions`             | A Q&A question                                             | author, skill                                 |
| `answers`               | An answer, possibly the accepted one                       | question, author                              |
| `answer_votes`          | One upvote                                                 | answer, user                                  |
| `password_reset_tokens` | Hashed one-time token with expiry                          | user                                          |

Relationships:

```mermaid
erDiagram
    users ||--o{ user_skills : has
    skills ||--o{ user_skills : "listed in"
    users ||--o{ exchange_requests : "sends and receives"
    skills ||--o{ exchange_requests : "offered and wanted"
    exchange_requests ||--o| exchanges : "becomes"
    exchanges ||--o{ learning_goals : has
    exchanges ||--o{ learning_sessions : has
    exchanges ||--o{ reviews : has
    users ||--o{ questions : asks
    skills ||--o{ questions : "is about"
    questions ||--o{ answers : has
    users ||--o{ answers : writes
    answers ||--o{ answer_votes : gets
    users ||--o{ answer_votes : casts
```

Design choices:

- **Users and skills are many-to-many** through `user_skills`, which also records OFFERED or WANTED.
- **An exchange does not repeat its two users.** They come from its request (sender and receiver).
- **Unique rules stop duplicates:** the same skill twice under one type, two exchanges from one request, two reviews by one person for an exchange, or two votes on an answer.
- **Average rating and progress are calculated** from reviews and goals, not stored, so they cannot go out of date.

## Run it

You need Java 25 or newer, Node.js and MySQL.

1. Create the database:
   ```sql
   CREATE DATABASE skillbridge;
   ```
2. In `skillbridge-api/src/main/resources`, set up `application.properties`. Set your MySQL password and a JWT secret.
3. Start the backend:
   ```bash
   cd skillbridge-api
   ./mvnw spring-boot:run
   ```
4. In a second terminal, start the frontend:
   ```bash
   cd skillbridge-web
   npm install
   npm run dev
   ```
5. Open http://localhost:5173
