package no.elhub.flex.shared.db

import arrow.core.Either

sealed class RepositoryError(val message: String)

data class NotFoundError(val detail: String) : RepositoryError(detail)
data class NoMatchError(val detail: String) : RepositoryError(detail)
data class DatabaseError(val detail: String) : RepositoryError(detail)
data class LockTimeoutError(val detail: String) : RepositoryError(detail)
data class ValidationError(val detail: String) : RepositoryError(detail)

/** Turns [NotFoundError] into `null`, for lookups where finding nothing is an expected outcome. */
fun <T> Either<RepositoryError, T>.orNullIfNotFound(): Either<RepositoryError, T?> =
    when (this) {
        is Either.Right -> Either.Right(value)
        is Either.Left -> if (value is NotFoundError) Either.Right(null) else this
    }
