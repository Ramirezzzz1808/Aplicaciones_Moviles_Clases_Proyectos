
sealed class AppError {
  final String message;
  const AppError({required this.message});
}

class ValidationError extends AppError {
  const ValidationError({required super.message});
}

class ConflictError extends AppError {
  const ConflictError({required super.message});
}

class AuthenticationError extends AppError {
  const AuthenticationError({required super.message});
}
