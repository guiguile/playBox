export default function validateMovieId(req, res, next) {
  const id = Number(req.params.id);
  if (!/^\d+$/.test(req.params.id) || !Number.isSafeInteger(id) || id <= 0 || id > 2147483647) {
    return res.status(400).json({
      error: { code: "INVALID_MOVIE_ID", message: "Movie ID must be a positive integer in PostgreSQL integer range" }
    });
  }
  res.locals.movieId = id;
  next();
}
