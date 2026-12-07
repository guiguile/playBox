import { Router } from "express";
import { getMovies, getMovieById, addMovie, replaceMovie, updateMovie, deleteMovie } from "../controllers/movieController.js";
import validateMovieId from "../middleware/validateMovieId.js";
import validateMovie from "../middleware/validateMovie.js";
import { movieCreateSchema, movieUpdateSchema } from "../validation/movieValidation.js";
import authenticate from "../middleware/authenticate.js";
import authorize from "../middleware/authorize.js";

const router = Router();

router.get("/", getMovies);
router.get("/:id", validateMovieId, getMovieById);
router.post("/", validateMovie(movieCreateSchema), addMovie);
router.put("/:id", validateMovieId, validateMovie(movieCreateSchema), replaceMovie);
router.patch("/:id", validateMovieId, validateMovie(movieUpdateSchema), updateMovie);
router.delete("/:id", authenticate, authorize("admin"),validateMovieId, deleteMovie);

export default router;
