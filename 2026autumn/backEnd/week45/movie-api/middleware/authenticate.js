import jwt from "jsonwebtoken";

export default function authenticate(req, res, next) {
    const authorization = req.get("Authorization") ?? "";
    const match = /^Bearer\s+(\S+)$/i.exec(authorization);

    if (!match) {
        res.set("WWW-Authenticate", "Bearer");
        return res.status(401).json({ message: "Bearer token required" });
    }

    const secret = process.env.JWT_SECRET;

    if (!secret) {
        return next(new Error("JWT_SECRET is missing from the server configuration"));
    }

    try {
        const { userId, role } = jwt.verify(match[1], secret, {
            algorithms: ["HS256"],
        });

        req.user = { userId, role };
    } catch (error) {
        res.set("WWW-Authenticate", 'Bearer error="invalid_token"');
        return res.status(401).json({ message: "Invalid or expired token" });
    }

    return next();
}