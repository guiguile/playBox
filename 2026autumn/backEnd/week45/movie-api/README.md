# Movie API — Week 5

This is a refactor of the supplied Express/PostgreSQL project, not a new database.
Keep the existing movies table (id, title, director, release_year).

## Run locally

1. Save your existing .env and Git history. Before replacing the old source, test the old API and commit it using:
   git add . && git commit -m "Working backend before modularization"
   Ensure .env is ignored before staging.
2. Copy the new source into your existing project (do not overwrite your real .env).
   The old root db.js is replaced by config/db.js; test.http is superseded by requests.http.
3. Run npm install, then npm start (or npm run dev).
4. With PostgreSQL running, execute requests.http in order in VS Code REST Client.
   The named POST request supplies the ID for later operations. Only the disposable test movie is deleted.
5. Verify the expected status codes and response bodies; commit your verified changes.
   The PDF asks for an intermediate commit ("Modularize Movie API") before Joi.
   If reproducing the exercise incrementally, make that checkpoint after Exercise 5, then add Joi and commit again.

## Responsibilities

- app.js: Express setup, database health, router mounting, error handlers and startup.
- config/db.js: loads environment variables and exports the PostgreSQL pool.
- routes/movies.js: maps methods and paths to middleware and controllers.
- middleware/validateMovieId.js: checks the ID and saves it in res.locals.
- validation/movieValidation.js: describes valid input for POST/PUT and PATCH.
- middleware/validateMovie.js: runs the supplied schema and normalizes req.body.
- controllers/movieController.js: handles HTTP status codes, JSON and Location.
- models/movieModel.js: implements CRUD SQL, returning JavaScript data only.
- middleware/notFoundHandler.js and errorHandler.js: consistent fallback responses.

The public endpoints and database mapping are preserved. The original active GET-all query did not implement filters, so no new filter behavior is introduced. POST adds Location as requested. Invalid IDs and invalid payloads now produce 400. The year must be a JSON number, not a quoted number. Authentication is intentionally not implemented.

## Test status

Source syntax checks passed, as did 11 Joi schema checks and 8 ID middleware checks. Live database
regression tests and the original-project Git checkpoints require your existing
PostgreSQL database, credentials and Git working tree. Do not claim those tests
or checkpoints have been completed until you run them.
