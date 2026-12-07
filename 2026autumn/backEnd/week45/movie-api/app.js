import express from "express";
import morgan from "morgan";
import pool from "./config/db.js";
import movieRouter from "./routes/movies.js";
import notFoundHandler from "./middleware/notFoundHandler.js";
import errorHandler from "./middleware/errorHandler.js";
import authRouter from "./routes/auth.js";

const app = express();
const PORT = 3000;

app.use(express.json());
app.use(morgan("dev"));
app.use("/auth", authRouter);

app.get("/", (req, res) => {
  res.send("Hello from my new Express server! It is using Nodemon");
});

app.get("/health/database", async (req, res) => {
  const result = await pool.query("SELECT NOW() AS database_time");
  res.json({ status: "ok", databaseTime: result.rows[0].database_time });
});

// All movie endpoints are registered through one router.
app.use("/movies", movieRouter);

// Fallback and error middleware must come after the routes.
app.use(notFoundHandler);
app.use(errorHandler);

async function startServer() {
  try {
    const result = await pool.query("SELECT NOW() AS database_time");
    console.log("Connected:", result.rows[0].database_time);
    app.listen(PORT, () => console.log(`Server at http://localhost:${PORT}`));
  } catch (error) {
    console.error("Database connection failed:", error.message);
    process.exit(1);
  }
}

startServer();