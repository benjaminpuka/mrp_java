# Development Protocol (Summary)

- **Architecture**: Plain Java `HttpServer` with simple Router and Handler classes. Services hold business logic. DAOs use raw JDBC. JSON with Jackson. Passwords hashed SHA-256 (demo).
- **Auth**: In-memory bearer tokens (`username-mrpToken`). All endpoints except `/register` and `/login` require `Authorization: Bearer`.
- **Persistence**: PostgreSQL schema: `users`, `media`, `ratings`, `favorites`. `avg_score` maintained after rating updates.
- **Testing**: 20+ JUnit tests target utility, parsing, and service parameter handling without DB I/O.
- **Known Limitations**: Likes per rating aren't tracked per user (spec says 1 like per user; this demo increments counter only). Leaderboard endpoint returns empty list placeholder to keep compile-time simple (can be implemented via DAO/View).