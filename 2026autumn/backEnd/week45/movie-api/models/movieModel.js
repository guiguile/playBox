import pool from "../config/db.js";

// The database column release_year is exposed as year in the public API.
const columns = "id, title, director, release_year AS year";

export async function findAll() {
  const result = await pool.query(`SELECT ${columns} FROM movies ORDER BY id`);
  return result.rows;
}

export async function findById(id) {
  const result = await pool.query(`SELECT ${columns} FROM movies WHERE id = $1`, [id]);
  return result.rows[0];
}

export async function create({ title, director, year }) {
  const result = await pool.query(
    `INSERT INTO movies (title, director, release_year)
     VALUES ($1, $2, $3) RETURNING ${columns}`,
    [title, director, year]
  );
  return result.rows[0];
}

export async function replace(id, { title, director, year }) {
  const result = await pool.query(
    `UPDATE movies SET title = $1, director = $2, release_year = $3
     WHERE id = $4 RETURNING ${columns}`,
    [title, director, year, id]
  );
  return result.rows[0];
}

export async function update(id, updates) {
  // Only fixed, known column names can enter the SQL statement.
  const allowedFields = { title: "title", director: "director", year: "release_year" };
  const setClauses = [];
  const values = [];

  for (const [field, column] of Object.entries(allowedFields)) {
    if (updates[field] !== undefined) {
      values.push(updates[field]);
      setClauses.push(`${column} = $${values.length}`);
    }
  }

  values.push(id);
  const result = await pool.query(
    `UPDATE movies SET ${setClauses.join(", ")}
     WHERE id = $${values.length} RETURNING ${columns}`,
    values
  );
  return result.rows[0];
}

export async function remove(id) {
  const result = await pool.query("DELETE FROM movies WHERE id = $1 RETURNING id", [id]);
  return result.rows[0];
}
