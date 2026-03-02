# Book Search & Discovery Platform

A full-featured book search and discovery platform with Elasticsearch-powered search, Google Books/Open Library integration, user accounts, reviews, recommendations, social features, and an admin dashboard.

## Architecture

```
┌──────────────┐     ┌──────────────┐     ┌──────────────────┐
│   Angular    │────▶│  Spring Boot │────▶│   PostgreSQL     │
│   Frontend   │     │   Backend    │────▶│   Elasticsearch  │
│   (Port 4200)│     │  (Port 8080) │────▶│   RabbitMQ       │
└──────────────┘     └──────────────┘     └──────────────────┘
                           │
                     ┌─────┴─────┐
                     │ External  │
                     │   APIs    │
                     ├───────────┤
                     │Google Books│
                     │Open Library│
                     └───────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | Angular 17 + Angular Material |
| Backend | Java 17 + Spring Boot 3 |
| Database | PostgreSQL 15 |
| Search | Elasticsearch 8.x |
| Auth | Spring Security + JWT |
| Messaging | RabbitMQ + WebSockets (STOMP) |
| Book Data | Google Books API + Open Library API |
| Recommendations | Content-based + collaborative filtering |
| Infrastructure | Docker Compose |

## Prerequisites

- Docker & Docker Compose
- Java 17+ (for local backend development)
- Node.js 18+ (for local frontend development)
- (Optional) Google Books API key — see [Getting a Google Books API Key](#getting-a-google-books-api-key) below

## Getting a Google Books API Key

The platform works without an API key (using Open Library as fallback), but a Google Books API key enables richer book data and higher rate limits.

1. Go to the [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project (or select an existing one)
3. Navigate to **APIs & Services > Library**
4. Search for **Books API** and click **Enable**
5. Go to **APIs & Services > Credentials**
6. Click **Create Credentials > API Key**
7. Copy the generated key
8. (Recommended) Click **Edit API key** to restrict it:
   - Under **API restrictions**, select **Restrict key** and choose **Books API**
   - Under **Application restrictions**, you can limit by IP address for server-side use
9. Add the key to your `.env` file:
   ```
   GOOGLE_BOOKS_API_KEY=your-key-here
   ```

> **Note:** The Google Books API provides 1,000 free requests per day. For higher limits, enable billing on your Google Cloud project.

## Quick Start

1. **Clone and configure:**
   ```bash
   cp .env.example .env
   # Edit .env with your settings (optional: add GOOGLE_BOOKS_API_KEY)
   ```

2. **Start all services:**
   ```bash
   docker-compose up -d
   ```

3. **Access the application:**
   - Frontend: http://localhost:4200
   - Backend API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - RabbitMQ Management: http://localhost:15672
   - Elasticsearch: http://localhost:9200

## Local Development

For local development without Docker for the application services:

1. **Start infrastructure services:**
   ```bash
   docker-compose up -d postgres elasticsearch rabbitmq
   ```

2. **Run the backend:**
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

3. **Run the frontend:**
   ```bash
   cd frontend
   npm install
   npx ng serve
   ```

## Project Structure

```
BookSearchPlatform/
├── docker-compose.yml          # All services
├── docker-compose.dev.yml      # Dev overrides
├── .env.example                # Environment template
├── backend/                    # Spring Boot application
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/bsp/booksearch/
│       ├── config/             # Security, CORS, WebSocket, RabbitMQ
│       ├── domain/entity/      # JPA entities
│       ├── domain/enums/       # Enums (Role, ReadingStatus, VoteType)
│       ├── dto/                # Request/Response DTOs
│       ├── repository/         # JPA + Elasticsearch repositories
│       ├── service/            # Business logic
│       ├── controller/         # REST controllers
│       ├── security/           # JWT filter & utilities
│       ├── client/             # Google Books & Open Library API clients
│       ├── search/             # Elasticsearch document & search service
│       ├── messaging/          # RabbitMQ producers & consumers
│       └── exception/          # Global exception handler
├── frontend/                   # Angular 17 application
│   ├── Dockerfile
│   └── src/app/
│       ├── core/               # Services, interceptors, guards, models
│       ├── shared/             # Shared components (book-card, star-rating, spinner)
│       ├── features/
│       │   ├── search/         # Search page with facets & autocomplete
│       │   ├── book-detail/    # Book detail page with reviews
│       │   ├── auth/           # Login & registration
│       │   ├── profile/        # User profile with reading lists
│       │   ├── reviews/        # Review list & form components
│       │   ├── collections/    # Custom collections management
│       │   ├── authors/        # Author detail page
│       │   ├── notifications/  # Notification center
│       │   └── admin/          # Admin dashboard
│       └── layout/             # Header with search bar & footer
└── docker/
    ├── nginx/nginx.conf        # Reverse proxy
    ├── postgres/init.sql       # DB schema & seed data
    └── elasticsearch/          # ES configuration
```

## API Endpoints

### Books & Search
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books/search` | Search with filters (genre, year, rating, language) |
| GET | `/api/books/{id}` | Get book by ID |
| GET | `/api/books/google/{id}` | Get/fetch book by Google Books ID |
| GET | `/api/books/autocomplete?prefix=` | Autocomplete suggestions |
| GET | `/api/books/{id}/recommendations` | Content-based & collaborative recommendations |
| GET | `/api/books/trending` | Trending books (last 30 days) |
| POST | `/api/books/sync?query=` | Sync books from external APIs |

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Refresh JWT token |

### Users & Profiles
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/me` | Get current user |
| GET | `/api/users/{id}/profile` | Get user profile |
| PUT | `/api/users/profile` | Update profile |

### Reading Lists
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reading-lists` | Get my reading lists |
| POST | `/api/reading-lists` | Create reading list |
| PUT | `/api/reading-lists/{id}` | Update reading list |
| DELETE | `/api/reading-lists/{id}` | Delete reading list |
| POST | `/api/reading-lists/{id}/books` | Add book to list |
| DELETE | `/api/reading-lists/{id}/books/{bookId}` | Remove book |
| PUT | `/api/reading-lists/items/{id}/status` | Update reading status |

### Reviews
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books/{id}/reviews` | Get book reviews (paginated, sortable) |
| POST | `/api/books/{id}/reviews` | Create review |
| PUT | `/api/reviews/{id}` | Update review |
| DELETE | `/api/reviews/{id}` | Delete review |
| POST | `/api/reviews/{id}/vote` | Upvote/downvote review |

### Collections
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/collections` | Get my collections |
| POST | `/api/collections` | Create collection |
| PUT | `/api/collections/{id}` | Update collection |
| DELETE | `/api/collections/{id}` | Delete collection |
| POST | `/api/collections/{id}/books/{bookId}` | Add book |
| DELETE | `/api/collections/{id}/books/{bookId}` | Remove book |

### Social & Notifications
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/{id}/follow` | Follow user |
| DELETE | `/api/users/{id}/follow` | Unfollow user |
| POST | `/api/authors/{id}/follow` | Follow author |
| DELETE | `/api/authors/{id}/follow` | Unfollow author |
| GET | `/api/feed` | Activity feed |
| GET | `/api/notifications` | Get notifications |
| GET | `/api/notifications/unread-count` | Unread count |
| PUT | `/api/notifications/{id}/read` | Mark as read |

### Admin (requires ADMIN role)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/analytics/overview` | Dashboard analytics |
| GET | `/api/admin/users` | List users (paginated) |
| PUT | `/api/admin/users/{id}/role` | Update user role |
| PUT | `/api/admin/users/{id}/ban` | Ban/unban user |
| DELETE | `/api/admin/reviews/{id}` | Delete any review |

## Implementation Phases

- [x] **Phase 1**: Infrastructure + Core Search + Book Details
- [x] **Phase 2**: Auth + User Features (reading lists, profiles)
- [x] **Phase 3**: Ratings & Reviews
- [x] **Phase 4**: Recommendations + Collections
- [x] **Phase 5**: Social + Notifications + Author Pages
- [x] **Phase 6**: Admin Dashboard
