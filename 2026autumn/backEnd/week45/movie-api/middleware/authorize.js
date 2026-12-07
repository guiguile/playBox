export default function authorize(requiredRole) {
    return function checkRole(req, res, next) {
        if (req.user?.role !== requiredRole) {
            return res.status(403).json({ message: "Insufficient permissions" });
        }

        return next();
    };
}