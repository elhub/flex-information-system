package no.elhub.flex.api.productapplication

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.left
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.createBigintArray
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.shared.db.querySingle

/** Reads what the validation of a product application needs, with the rights of the caller. */
open class ProductApplicationRepository {
    /** The product types with the given ids. Ids that do not exist are left out. */
    context(principal: FlexPrincipal)
    open suspend fun productTypes(ids: List<Long>): Either<RepositoryError, List<ProductTypeRef>> =
        flexTransaction { conn ->
            Either.catch {
                conn.prepareNamed(
                    "SELECT id, business_id, product_group FROM api.product_type WHERE id = ANY(:ids)",
                    mapOf("ids" to conn.createBigintArray(ids)),
                ).query { rs -> ProductTypeRef(rs.getLong("id"), rs.getString("business_id"), rs.getString("product_group")) }
            }.mapLeft { e -> DatabaseError("Failed to read product types: ${e.message}") }
        }

    /** The application as in the API, or [NotFoundError] if it does not exist or the caller cannot see it. */
    context(principal: FlexPrincipal)
    open suspend fun application(id: Long): Either<RepositoryError, JsonObject> =
        flexTransaction { conn ->
            Either.catch {
                conn.prepareNamed(
                    "SELECT to_jsonb(a)::text AS application FROM api.service_providing_group_product_application AS a WHERE id = :id",
                    mapOf("id" to id),
                ).querySingle { rs -> Json.parseToJsonElement(rs.getString("application")) as JsonObject }
            }.mapLeft<RepositoryError> { e -> DatabaseError("Failed to read product application id=$id: ${e.message}") }
                .flatMap { row ->
                    if (row == null) NotFoundError("product application not found: id=$id").left() else Either.Right(row)
                }
        }
}
