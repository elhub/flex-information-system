package no.elhub.flex.auth.session

import arrow.core.Either
import arrow.core.left
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.RepositoryError

/** This service, but sessions cannot be deleted, as when the database fails at the wrong moment. Everything else works. */
fun SessionService.failingToRevoke(): SessionService =
    object : SessionService by this {
        override suspend fun revoke(token: SessionToken): Either<RepositoryError, Boolean> =
            DatabaseError("the database is down").left()
    }
