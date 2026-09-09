# Mindful Moments API

i want to create
# MindTrack API Specification & Frontend Integration Guide



This document provides a complete specification of all backend REST API endpoints available in the **MindTrack** application, designed to assist AI models and frontend developers in integrating the API with the frontend interface (`mindtrack-ui`).



---



## Table of Contents

1. [General Configuration & Authentication](#1-general-configuration--authentication)

2. [User & Authentication Endpoints (`/user`)](#2-user--authentication-endpoints-user)

3. [Journal Entries (`/journal-entries`)](#3-journal-entries-journal-entries)

4. [Analytics & Insights (`/analytics`)](#4-analytics--insights-analytics)

5. [Habit Tracking (`/habits`)](#5-habit-tracking-habits)

6. [Goal Tracking (`/goals`)](#6-goal-tracking-goals)

7. [AI Weekly Coach (`/weekly-coach`)](#7-ai-weekly-coach-weekly-coach)

8. [System & Utility (`/test`)](#8-system--utility-test)

9. [Data Transfer Objects (DTO) Schema Index](#9-data-transfer-objects-dto-schema-index)



---



## 1. General Configuration & Authentication



* **Base URL**: `http://localhost:8080`

* **Authentication Scheme**: HTTP Bearer Authentication (JWT)

* **Auth Header Format**:

  ```http

  Authorization: Bearer <JWT_TOKEN>

  ```

* **Content Type**: `application/json` (unless specified otherwise)



---



## 2. User & Authentication Endpoints (`/user`)



### 2.1 Register User

* **Method**: `POST`

* **Endpoint**: `/user`

* **Auth Required**: No

* **Description**: Registers a new user account in the system.

* **Request Body** (`UserRequest`):

  ```json

{

"userName": "johndoe",

"password": "Password123!"

}

  ```

* **Success Response** (`200 OK`):

  ```json

"New User Created: UserResponse[userName=johndoe]"

  ```



---



### 2.2 Login User

* **Method**: `POST`

* **Endpoint**: `/user/login`

* **Auth Required**: No

* **Description**: Authenticates existing user credentials and returns a JWT bearer token.

* **Request Body** (`UserRequest`):

  ```json

{

"userName": "johndoe",

"password": "Password123!"

}

  ```

* **Success Response** (`200 OK`): Returns plain text JWT token string.

  ```text

  eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huZG9lIiwiaWF0IjoxNzI1Nzc1MDAwLCJleHAiOjE3MjU4NjE0MDB9...

  ```

* **Error Response** (`401 Unauthorized`):

  ```json

"Invalid username or password"

  ```



---



### 2.3 Get All Users

* **Method**: `GET`

* **Endpoint**: `/user`

* **Auth Required**: Yes

* **Description**: Retrieves a list of all registered users (Internal / Admin use).

* **Success Response** (`200 OK`): List of user objects.



---



## 3. Journal Entries (`/journal-entries`)



### 3.1 Get User Journal Entries

* **Method**: `GET`

* **Endpoint**: `/journal-entries`

* **Auth Required**: Yes

* **Description**: Fetches all journal entries for the authenticated user along with their associated AI sentiment analysis.

* **Success Response** (`200 OK`): Array of `JournalEntryResponse`

  ```json

[

{

"id": "c56a4180-65aa-42ec-a945-5fd21dec0538",

"content": "Today was productive. Finished my task ahead of deadline and went for a run.",

"createdAt": "2026-09-08T10:15:30Z",

"updatedAt": "2026-09-08T10:15:30Z",

"user": {

"userName": "johndoe"

  },

"analysisStatus": "COMPLETED",

"aiResponse": {

"primaryEmotion": "Accomplished",

"sentimentScore": 9,

"energyLevel": 8,

"summary": "User completed tasks early and engaged in physical exercise.",

"positiveAspects": "High efficiency and healthy physical habit.",

"areasOfConcern": "None noted.",

"suggestion": "Maintain this work-rest balance.",

"activities": ["Coding", "Running"],

"goals": [

      {

"title": "Maintain daily exercise",

"category": "HEALTH",

"targetDate": "2026-09-30"

      }

    ]

  }

}

]

  ```



---



### 3.2 Create Journal Entry

* **Method**: `POST`

* **Endpoint**: `/journal-entries`

* **Auth Required**: Yes

* **Description**: Submits a new journal entry for the authenticated user and triggers asynchronous AI emotion and goal analysis.

* **Request Body** (`JournalEntryRequest`):

  ```json

{

"content": "Feeling a bit stressed about upcoming presentation, but prepared well."

}

  ```

* **Success Response** (`200 OK`): Created `JournalEntryResponse` object.



---



### 3.3 Get Single Journal Entry

* **Method**: `GET`

* **Endpoint**: `/journal-entries/{id}`

* **Auth Required**: Yes

* **Path Parameter**: `id` (UUID) - Journal entry unique identifier.

* **Description**: Retrieves details for a specific journal entry by ID.

* **Success Response** (`200 OK`): `JournalEntryResponse` object.



---



### 3.4 Delete Journal Entry

* **Method**: `DELETE`

* **Endpoint**: `/journal-entries/{id}`

* **Auth Required**: Yes

* **Path Parameter**: `id` (UUID) - Journal entry unique identifier.

* **Description**: Deletes the specified journal entry.

* **Success Response** (`204 No Content`): Empty response body.



---



## 4. Analytics & Insights (`/analytics`)



### 4.1 Get Analytics Overview

* **Method**: `GET`

* **Endpoint**: `/analytics/overview`

* **Auth Required**: Yes

* **Description**: Computes high-level user statistics for the dashboard card views.

* **Success Response** (`200 OK`) (`AnalyticsOverviewResponse`):

  ```json

{

"totalEntries": 28,

"averageSentiment": 7.4,

"averageEnergy": 6.9,

"mostCommonEmotion": "Focused",

"currentStreak": 6

}

  ```

* **Error Response** (`401 Unauthorized`): If token is missing or invalid.



---



### 4.2 Get Emotion Timeline

* **Method**: `GET`

* **Endpoint**: `/analytics/emotions`

* **Auth Required**: Yes

* **Description**: Provides emotional sentiment tracking over time for line/area chart visualizations.

* **Success Response** (`200 OK`): Array of `EmotionTimeline`

  ```json

[

{

"date": "2026-09-07T00:00:00Z",

"emotion": "Calm",

"sentimentScore": 7

},

{

"date": "2026-09-08T00:00:00Z",

"emotion": "Motivated",

"sentimentScore": 9

}

]

  ```



---



## 5. Habit Tracking (`/habits`)



### 5.1 Get All Habits

* **Method**: `GET`

* **Endpoint**: `/habits`

* **Auth Required**: Yes

* **Description**: Fetches all extracted user habits along with consistency percentages and streaks.

* **Success Response** (`200 OK`): Array of `HabitResponse`

  ```json

[

{

"habit": "Morning Jogging",

"totalOccurrences": 15,

"daysPerformed": 14,

"consistency": 93.3,

"currentStreak": 5

},

{

"habit": "Meditation",

"totalOccurrences": 10,

"daysPerformed": 8,

"consistency": 80.0,

"currentStreak": 2

}

]

  ```



---



### 5.2 Get Specific Habit Details

* **Method**: `GET`

* **Endpoint**: `/habits/{habit}`

* **Auth Required**: Yes

* **Path Parameter**: `habit` (String) - Habit identifier/name (e.g., `Meditation`).

* **Description**: Retrieves stats for a specific habit.

* **Success Response** (`200 OK`): `HabitResponse` object.



---



## 6. Goal Tracking (`/goals`)



### 6.1 Get Goals

* **Method**: `GET`

* **Endpoint**: `/goals`

* **Auth Required**: Yes

* **Description**: Returns all user goals identified automatically by AI analysis or saved manually.

* **Success Response** (`200 OK`): Array of `GoalResponse`

  ```json

[

{

"id": "e7b1a2c3-4567-89ab-cdef-0123456789ab",

"title": "Complete React Frontend for MindTrack",

"category": "CAREER",

"deadline": "2026-09-20",

"status": "IN_PROGRESS",

"progress": 75

}

]

  ```


The application should have:
- A clean, modern, calm design
- Responsive desktop and mobile layouts
- Sidebar navigation on desktop
- Bottom navigation or compact navigation on mobile
- Loading states
- Error states
- Empty states
- Journal analysis status: PENDING, PROCESSING, COMPLETED, FAILED
- Emotion charts
- Goal progress cards
- Activity statistics
- Recent journal entries
- A prominent button to write a journal

Use realistic UI structure, but keep all backend integration ready for my Spring Boot REST APIs.

---



## 7. AI Weekly Coach (`/weekly-coach`)



### 7.1 Get Weekly AI Coaching Analysis

* **Method**: `GET`

* **Endpoint**: `/weekly-coach/analysis`

* **Auth Required**: Yes

* **Description**: Generates an AI synthesized weekly feedback report summarizing emotional health, progress, and recommendations based on journal entries from the past 7 days.

* **Success Response** (`200 OK`): Plain text / Markdown content string containing coaching feedback.



---



## 8. System & Utility (`/test`)



### 8.1 Redis Cache Health Check

* **Method**: `GET`

* **Endpoint**: `/test/redis`

* **Auth Required**: No

* **Description**: Tests Redis connectivity by writing and reading a sample key.

* **Success Response** (`200 OK`): `"hello"`



---



## 9. Data Transfer Objects (DTO) Schema Index



### Enums

* `AnalysisStatus`: `PENDING`, `PROCESSING`, `COMPLETED`, `FAILED`

* `GoalCategory`: `HEALTH`, `CAREER`, `PERSONAL`, `FINANCE`, `RELATIONSHIPS`, `OTHER`

* `GoalStatus`: `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`



### Request Schemas

* **`UserRequest`**: `{ userName: String, password: String }`

* **`JournalEntryRequest`**: `{ content: String }` (Non-blank)



### Response Schemas

* **`UserResponse`**: `{ userName: String }`

* **`JournalEntryResponse`**: `{ id: UUID, content: String, createdAt: Instant, updatedAt: Instant, user: UserResponse, analysisStatus: AnalysisStatus, aiResponse: AiAnalysisResponse }`

* **`AiAnalysisResponse`**: `{ primaryEmotion: String, sentimentScore: Integer, energyLevel: Integer, summary: String, positiveAspects: String, areasOfConcern: String, suggestion: String, activities: List<String>, goals: List<GoalExtraction> }`

* **`AnalyticsOverviewResponse`**: `{ totalEntries: long, averageSentiment: Double, averageEnergy: Double, mostCommonEmotion: String, currentStreak: long }`

* **`EmotionTimeline`**: `{ date: Instant, emotion: String, sentimentScore: Integer }`

* **`HabitResponse`**: `{ habit: String, totalOccurrences: long, daysPerformed: long, consistency: double, currentStreak: long }`

* **`GoalResponse`**: `{ id: UUID, title: String, category: GoalCategory, deadline: LocalDate, status: GoalStatus, progress: Integer }`

This project was built with [Lovable](https://lovable.dev).

**Live app**: https://emotion-insights-hub.lovable.app

## Build with Lovable

Continue developing this project in the [Lovable editor](https://lovable.dev/projects/2d76d805-12d3-4527-9203-c03f28760d1b).

- **Ship faster**: describe what you want to build and Lovable handles the code.
- **Stay in sync**: every change made in Lovable is committed straight to this repository.
- **Full ownership**: this code is yours. Push to `main` on GitHub and your changes sync back into Lovable, ready for your next prompt.

## Development

Prefer working locally? You need Node.js and npm — [install with nvm](https://github.com/nvm-sh/nvm#installing-and-updating).

```sh
git clone <this-repository-url>
cd <repository-name>
npm i
npm run dev
```
