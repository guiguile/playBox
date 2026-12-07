import bcrypt from "bcrypt";
import Joi from "joi";
import jwt from "jsonwebtoken";

import { createUser, findUserByEmail } from "../models/userModel.js";

const BCRYPT_ROUNDS = 10;

const emailSchema = Joi.string().trim().lowercase().email().max(255).required();
const passwordSchema = Joi.string().max(72, "utf8").strict().required();

const registerSchema = Joi.object({
    email: emailSchema,
    password: passwordSchema.min(8),
}).required();

const loginSchema = Joi.object({
    email: emailSchema,
    password: passwordSchema,
}).required();

export async function register(req, res) {
    const { error, value } = registerSchema.validate(req.body);

    if (error) {
        return res.status(400).json({ message: error.details[0].message });
    }

    const { email, password } = value;
    const passwordHash = await bcrypt.hash(password, BCRYPT_ROUNDS);

    try {
        const user = await createUser(email, passwordHash);
        return res.status(201).json(user);
    } catch (error) {
        if (error.code === "23505") {
            return res.status(409).json({ message: "Email is already registered" });
        }

        throw error;
    }
}

export async function login(req, res) {
    const { error, value } = loginSchema.validate(req.body);

    if (error) {
        return res.status(400).json({ message: error.details[0].message });
    }

    const { email, password } = value;
    const user = await findUserByEmail(email);

    if (!user || !(await bcrypt.compare(password, user.password_hash))) {
        return res.status(401).json({ message: "Invalid email or password" });
    }

    const secret = process.env.JWT_SECRET;

    if (!secret) {
        throw new Error("JWT_SECRET is missing from the server configuration");
    }

    const token = jwt.sign(
        { userId: user.id, role: user.role },
        secret,
        { algorithm: "HS256", expiresIn: "1h" }
    );

    return res.status(200).json({ token });
}