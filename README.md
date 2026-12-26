# Document Vault Lab

A hands-on Spring Security project for exploring authentication, authorization,
sessions, JWTs, refresh tokens, and Google sign-in. This is a learning lab, not
a production-ready identity system.

## What it does

- Signs users in with a local username and password or with Google using
  Spring Security OAuth2 Login and OpenID Connect (OIDC).
- Identifies Google accounts by their issuer and subject, then associates them
  with a local user. Google authenticates the user; the application decides
  the user's local role and document permissions.
- Issues an RSA-signed access JWT and uses a rotating refresh token stored as
  a hash in PostgreSQL. The browser receives the refresh token in an
  `HttpOnly` cookie.
- Filters document lists by owner and checks ownership when a document is
  requested by ID. Documents are currently in-memory examples, not database
  entities.

Google's OIDC ID token identifies the user to the application. It is separate
from the application's own access JWT, which the frontend sends to the API.

## Tech stack

Java 25, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL, Flyway,
Maven, and a small vanilla JavaScript frontend. A Docker Compose-based dev
container provides Java and PostgreSQL.

## Getting started

1. Open the repository in its dev container, or provide Java 25 and PostgreSQL
   18 yourself. The dev container starts PostgreSQL with the local-only
   database `document_vault` and user/password `demo`/`demo`.
2. In Google Cloud, configure an OAuth web client with this authorized redirect
   URI: `http://localhost:8080/login/oauth2/code/google`.
3. From the `document-vault-lab` directory, copy `.env.example` to `.env` and
   fill in `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`. Spring imports this
   local file at startup; environment variables can also provide the values.
   Never commit `.env` or real credentials.
4. Generate a local RSA key pair from the same directory:

   ```sh
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out src/main/resources/private.pem
   openssl pkey -in src/main/resources/private.pem -pubout -out src/main/resources/public.pem
   chmod 600 src/main/resources/private.pem
   ```

   Keep the private key secret. The PEM files are excluded from Git.
5. Start the backend from `document-vault-lab`:

   ```sh
   bash ./mvnw spring-boot:run
   ```

   The configured database host `postgresql` works inside the dev container.
   For a backend running on the host, override `SPRING_DATASOURCE_URL`, for
   example with `jdbc:postgresql://localhost:5432/document_vault`.
6. From the repository root, serve the frontend:

   ```sh
   python3 -m http.server 3000 --directory frontend
   ```

   Open `http://localhost:3000`. For local password login, Flyway creates the
   demo user `admin` with password `1234` and role `ADMIN`. This account is
   strictly for local learning.

## Authentication flows

**Password login:** `POST /login` authenticates the credentials and returns an
access JWT in the response body and a refresh token in a cookie.

**Google login:** the browser navigates to `/oauth2/authorization/google`.
After Google authenticates the user, the backend looks up or creates the local
identity, sets the refresh cookie, and redirects to the frontend. On page load,
the frontend obtains a CSRF token and calls `/auth/refresh` to receive an
access JWT.

The frontend keeps the access JWT in memory. It sends it as a bearer token when
requesting documents. If a request returns `401`, the frontend attempts one
refresh and retries; a `403` does not trigger a refresh.

## API overview

| Endpoint | Purpose |
| --- | --- |
| `GET /csrf` | Obtain a session-associated CSRF token. |
| `POST /login` | Authenticate local credentials and issue tokens. |
| `GET /oauth2/authorization/google` | Start Google sign-in in the browser. |
| `POST /auth/refresh` | Validate and rotate the refresh token; return a new access JWT. |
| `POST /auth/logout` | Revoke the refresh token and invalidate the session. |
| `GET /documents` | List documents owned by the authenticated user. |
| `GET /documents/{id}` | Return a document only if it belongs to that user. |

Refresh and logout require a CSRF token and the refresh cookie. A revoked or
expired refresh token cannot be reused. Logging out does not invalidate an
already issued access JWT: it remains valid until it expires.

## Lab limitations

- New Google users are currently created as `ADMIN`, and all protected routes
  require that role. This is only a testing shortcut, not a safe default.
- Access JWTs expire after one minute for testing. The decoder checks their
  signature, expiry, issuer, audience, and roles.
- The refresh cookie is `HttpOnly`, `SameSite=Lax`, scoped to `/auth`, and has
  `Secure=false` for local HTTP. Use HTTPS and secure cookies before exposing
  the application.
- Google email verification, account-linking and error-handling flows need
  further work. Never link accounts automatically based only on email.
- Documents currently belong to the in-memory example users `Ana`, `Bruno`,
  and `admin`; a new Google user has no example documents by default.
- The refresh token and CSRF session cookie are separate. OAuth login and CSRF
  also use server-side session state; a JWT does not make every part of this
  application stateless.

The original learning roadmap is in
[`Guía de Java Backend a sistemas grandes - revisada.md`](Gu%C3%ADa%20de%20Java%20Backend%20a%20sistemas%20grandes%20-%20revisada.md).
