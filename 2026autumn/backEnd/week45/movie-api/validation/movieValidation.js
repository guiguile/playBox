import Joi from "joi";

const fields = {
  title: Joi.string().trim().min(1).max(255),
  director: Joi.string().trim().min(1).max(255),
  // Strict numbers reject numeric strings, while strings can still be trimmed.
  year: Joi.number().strict().integer().min(1888).max(new Date().getFullYear() + 5)
};

export const movieCreateSchema = Joi.object({
  title: fields.title.required(),
  director: fields.director.required(),
  year: fields.year.required()
}).unknown(false).required();

export const movieUpdateSchema = Joi.object(fields).min(1).unknown(false).required();
