import * as movieModel from "../models/movieModel.js";

function movieNotFound(res) {
  return res.status(404).json({
    error: { code: "MOVIE_NOT_FOUND", message: "Movie not found" }
  });
}

export async function getMovies(req, res) {
  res.json(await movieModel.findAll());
}

export async function getMovieById(req, res) {
  const movie = await movieModel.findById(res.locals.movieId);
  if (!movie) return movieNotFound(res);
  res.json(movie);
}

export async function addMovie(req, res) {
  const movie = await movieModel.create(req.body);
  res.location(`/movies/${movie.id}`).status(201).json(movie);
}

export async function replaceMovie(req, res) {
  const movie = await movieModel.replace(res.locals.movieId, req.body);
  if (!movie) return movieNotFound(res);
  res.json(movie);
}

export async function updateMovie(req, res) {
  const movie = await movieModel.update(res.locals.movieId, req.body);
  if (!movie) return movieNotFound(res);
  res.json(movie);
}

export async function deleteMovie(req, res) {
  const movie = await movieModel.remove(res.locals.movieId);
  if (!movie) return movieNotFound(res);
  res.status(204).send();
}
