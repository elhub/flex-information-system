package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import no.elhub.flex.ApiResponse
import no.elhub.flex.ApiSpec
import no.elhub.flex.HIDDEN_BY_RLS
import no.elhub.flex.api.model.dto.generated.models.ServiceProviderProductApplicationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupGridPrequalificationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationCreateRequest
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationHistoryResponse
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationResponse
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupStatus
import no.elhub.flex.testutil.SeedScope
import no.elhub.flex.testutil.SeededActor
import no.elhub.flex.testutil.TestPartyRole
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import no.elhub.flex.token
import java.math.BigDecimal
import java.time.Instant

private val jan1 = Instant.parse("2024-01-01T08:00:00Z")
private val expiresIn2029 = Instant.parse("2029-01-01T08:00:00Z")
private val expiresIn2030 = Instant.parse("2030-01-01T08:00:00Z")

private const val PATH = "/service_providing_group_product_application"

private fun createRequest(group: Long, systemOperator: Long, productTypes: List<Long>) = ServiceProvidingGroupProductApplicationCreateRequest(
    serviceProvidingGroupId = group,
    procuringSystemOperatorId = systemOperator,
    productTypeIds = productTypes,
    maximumActivePowerUp = BigDecimal("1.0"),
    maximumActivePowerDown = BigDecimal("1.0"),
)

private fun updateRequest(status: ServiceProvidingGroupProductApplicationStatus) = buildJsonObject { put("status", status.value) }

private fun prequalificationExpiry(expiresAt: Instant?) = buildJsonObject { put("prequalification_expires_at", expiresAt?.toString()) }

private fun ApiResponse.prequalificationExpiresAt() = body<ServiceProvidingGroupProductApplicationResponse>().prequalificationExpiresAt?.toString()

/** Seeds an application of a new group to the procuring system operator [systemOperator], with the times that its [status] needs. */
private fun seedApplicationOf(
    systemOperator: SeededActor,
    status: ServiceProvidingGroupProductApplicationStatus,
    prequalificationExpiresAt: Instant? = null,
): Long = seed(Triggers.OFF) {
    insertServiceProvidingGroupProductApplicationWithQualification(
        insertParty(TestPartyRole.SP),
        systemOperator.partyId!!,
        status,
        completeAt = jan1,
        prequalifiedAt = if (status == ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED) jan1 else null,
        verifiedAt = if (status == ServiceProvidingGroupProductApplicationStatus.VERIFIED) jan1 else null,
        prequalificationExpiresAt = prequalificationExpiresAt,
    )
}

private fun productTypes(vararg ids: Long) = buildJsonObject { putJsonArray("product_type_ids") { ids.forEach { add(it) } } }

/**
 * Seeds what a service provider needs to apply for the [productType] with the system operator [systemOperator]: the product type is
 * active for the operator, and the operator has qualified the provider for it. Seed it with [Triggers.OFF], as a
 * qualification has a process of its own.
 */
private fun SeedScope.insertQualifiedServiceProviderProductApplication(serviceProvider: Long, systemOperator: Long, productType: Long) {
    insertSystemOperatorProductType(systemOperator, productType)
    insertServiceProviderProductApplication(serviceProvider, systemOperator, listOf(productType), ServiceProviderProductApplicationStatus.QUALIFIED)
}

/**
 * Seeds an application of a group of the service provider [serviceProvider] to the system operator [systemOperator], with the qualification that it
 * needs. The triggers check the qualification each time the application is changed, not only when it is created. Seed it
 * with [Triggers.OFF], as the status of a new application is requested, and an active group needs members.
 */
@Suppress("LongParameterList")
private fun SeedScope.insertServiceProvidingGroupProductApplicationWithQualification(
    serviceProvider: Long,
    systemOperator: Long,
    status: ServiceProvidingGroupProductApplicationStatus = ServiceProvidingGroupProductApplicationStatus.REQUESTED,
    completeAt: Instant? = null,
    prequalifiedAt: Instant? = null,
    verifiedAt: Instant? = null,
    group: Long = insertServiceProvidingGroup(serviceProvider),
    prequalificationExpiresAt: Instant? = null,
): Long {
    val productType = insertProductType()
    insertQualifiedServiceProviderProductApplication(serviceProvider, systemOperator, productType)
    return insertServiceProvidingGroupProductApplication(
        group,
        systemOperator,
        listOf(productType),
        status,
        completeAt,
        prequalifiedAt,
        verifiedAt,
        prequalificationExpiresAt,
    )
}

class ServiceProvidingGroupProductApplicationApiTest :
    ApiSpec({
        beforeEach {
            truncate(
                "flex.service_providing_group",
                "flex.service_providing_group_product_application_history",
                "flex.service_provider_product_application",
                "flex.product_type",
                "flex.party",
                "flex.entity",
            )
        }

        context("a FISO") {
            // RLS: SPGPA-FISO001
            test("can list the applications of all groups") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val applications = seed(Triggers.OFF) {
                    val productType = insertProductType()
                    List(2) {
                        insertServiceProvidingGroupProductApplication(
                            insertServiceProvidingGroup(insertParty(TestPartyRole.SP, "SP $it")),
                            insertParty(TestPartyRole.SO, "SO $it"),
                            listOf(productType),
                        )
                    }
                }

                val response = api.get(PATH, fiso.token())

                response.status shouldBe HttpStatusCode.OK
                response.body<List<ServiceProvidingGroupProductApplicationResponse>>().map { it.id } shouldContainExactlyInAnyOrder applications
            }

            test("can update an application") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val application = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        insertParty(TestPartyRole.SP),
                        insertParty(TestPartyRole.SO),
                    )
                }

                val response = api.patch(
                    "$PATH/$application",
                    fiso.token(),
                    buildJsonObject {
                        put("status", ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION.value)
                        put("complete_at", jan1.toString())
                    },
                )

                response.status shouldBe HttpStatusCode.OK
                response.body<ServiceProvidingGroupProductApplicationResponse>().status shouldBe ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION
            }

            test("can change the time the prequalification expires") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val application = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        insertParty(TestPartyRole.SP),
                        insertParty(TestPartyRole.SO),
                        ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED,
                        completeAt = jan1,
                        prequalifiedAt = jan1,
                        prequalificationExpiresAt = expiresIn2029,
                    )
                }

                val response = api.patch("$PATH/$application", fiso.token(), prequalificationExpiry(expiresIn2030))

                response.status shouldBe HttpStatusCode.OK
                response.prequalificationExpiresAt() shouldBe expiresIn2030.toString()
            }

            test("archives the previous time the prequalification expires when it is changed") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val application = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        insertParty(TestPartyRole.SP),
                        insertParty(TestPartyRole.SO),
                        ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED,
                        completeAt = jan1,
                        prequalifiedAt = jan1,
                        prequalificationExpiresAt = expiresIn2029,
                    )
                }
                api.patch("$PATH/$application", fiso.token(), prequalificationExpiry(expiresIn2030)).status shouldBe HttpStatusCode.OK

                val history = api.get("${PATH}_history", fiso.token(), "replaced_at" to "not.is.null")

                history.status shouldBe HttpStatusCode.OK
                history.body<List<ServiceProvidingGroupProductApplicationHistoryResponse>>().map { it.prequalificationExpiresAt?.toString() } shouldBe
                    listOf(expiresIn2029.toString())
            }

            test("cannot create an application") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val sp = seed { insertParty(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp, status = ServiceProvidingGroupStatus.ACTIVE) }
                val productType = seed(Triggers.OFF) { insertProductType().also { insertQualifiedServiceProviderProductApplication(sp, so, it) } }

                api.post(PATH, fiso.token(), createRequest(group, so, listOf(productType))).status shouldBe HttpStatusCode.Forbidden
            }

            // The timestamps must follow the status: prequalified_at is set for prequalified and not for rejected, verified_at is set
            // for verified and not for rejected, and complete_at is set once the processing of the application has started.
            context("changing the status") {
                // SPGPA-VAL004
                test("to prequalified needs the time of the prequalification") {
                    val fiso = seed { insertActor(TestPartyRole.FISO) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            insertParty(TestPartyRole.SP),
                            insertParty(TestPartyRole.SO),
                            ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION,
                            completeAt = jan1,
                        )
                    }
                    val prequalified = ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED.value

                    api.patch("$PATH/$application", fiso.token(), buildJsonObject { put("status", prequalified) }).status shouldBe HttpStatusCode.InternalServerError
                    api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("status", prequalified)
                            put("prequalified_at", jan1.toString())
                            put("prequalification_expires_at", expiresIn2029.toString())
                        }
                    ).status shouldBe HttpStatusCode.OK
                }

                // SPGPA-VAL005
                test("to verified needs the time of the verification") {
                    val fiso = seed { insertActor(TestPartyRole.FISO) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            insertParty(TestPartyRole.SP),
                            insertParty(TestPartyRole.SO),
                            ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED,
                            completeAt = jan1,
                            prequalifiedAt = jan1,
                            prequalificationExpiresAt = expiresIn2029,
                        )
                    }
                    val verified = ServiceProvidingGroupProductApplicationStatus.VERIFIED.value

                    api.patch("$PATH/$application", fiso.token(), buildJsonObject { put("status", verified) }).status shouldBe HttpStatusCode.InternalServerError
                    api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("status", verified)
                            put("verified_at", jan1.toString())
                        }
                    ).status shouldBe HttpStatusCode.OK
                }

                // SPGPA-VAL006
                test("to rejected needs the times of the prequalification and the verification to be cleared") {
                    val fiso = seed { insertActor(TestPartyRole.FISO) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            insertParty(TestPartyRole.SP),
                            insertParty(TestPartyRole.SO),
                            ServiceProvidingGroupProductApplicationStatus.VERIFIED,
                            completeAt = jan1,
                            prequalifiedAt = jan1,
                            verifiedAt = jan1,
                        )
                    }
                    val rejected = ServiceProvidingGroupProductApplicationStatus.REJECTED.value

                    api.patch("$PATH/$application", fiso.token(), buildJsonObject { put("status", rejected) }).status shouldBe HttpStatusCode.InternalServerError
                    api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("status", rejected)
                            put("prequalified_at", JsonNull)
                        }
                    ).status shouldBe HttpStatusCode.InternalServerError
                    api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("status", rejected)
                            put("verified_at", JsonNull)
                        }
                    ).status shouldBe HttpStatusCode.InternalServerError
                    api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("status", rejected)
                            put("prequalified_at", JsonNull)
                            put("verified_at", JsonNull)
                        }
                    ).status shouldBe HttpStatusCode.OK
                }

                // SPGPA-VAL011
                test("to prequalification needs the time the application was completed") {
                    val fiso = seed { insertActor(TestPartyRole.FISO) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            insertParty(TestPartyRole.SP),
                            insertParty(TestPartyRole.SO),
                        )
                    }
                    val prequalification = ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION.value

                    api.patch("$PATH/$application", fiso.token(), buildJsonObject { put("status", prequalification) }).status shouldBe
                        HttpStatusCode.InternalServerError
                    val response = api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("status", prequalification)
                            put("complete_at", jan1.toString())
                        }
                    )
                    response.status shouldBe HttpStatusCode.OK
                    response.body<ServiceProvidingGroupProductApplicationResponse>().completeAt!!.toString() shouldBe "2024-01-01T08:00:00Z"
                }
            }

            // SPGPA-VAL007
            // SPGPA-VAL008
            // These product types need a ramping capability and a ramping description.
            for (businessId in listOf("manual_frequency_restoration", "manual_frequency_restoration_disturbance")) {
                test("cannot have $businessId without a ramping capability and a ramping description") {
                    val fiso = seed { insertActor(TestPartyRole.FISO) }
                    val sp = seed { insertParty(TestPartyRole.SP) }
                    val so = seed { insertParty(TestPartyRole.SO) }
                    val productType = seed(Triggers.OFF) {
                        insertProductType(businessId = businessId).also { insertQualifiedServiceProviderProductApplication(sp, so, it) }
                    }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplication(
                            insertServiceProvidingGroup(sp, status = ServiceProvidingGroupStatus.ACTIVE),
                            so,
                            listOf(productType),
                        )
                    }

                    api.patch("$PATH/$application", fiso.token(), buildJsonObject { put("ramping_capability", "always") }).status shouldBe
                        HttpStatusCode.InternalServerError
                    api.patch("$PATH/$application", fiso.token(), buildJsonObject { put("ramping_description", "Ramps in 5 minutes") }).status shouldBe
                        HttpStatusCode.InternalServerError
                    api.patch(
                        "$PATH/$application",
                        fiso.token(),
                        buildJsonObject {
                            put("ramping_capability", "always")
                            put("ramping_description", "Ramps in 5 minutes")
                        }
                    ).status shouldBe HttpStatusCode.OK
                }
            }

            // SPGPA-VAL009
            test("cannot remove all the product types of an application") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val application = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        insertParty(TestPartyRole.SP),
                        insertParty(TestPartyRole.SO),
                    )
                }

                api.patch("$PATH/$application", fiso.token(), productTypes()).status shouldBe
                    HttpStatusCode.InternalServerError
            }
        }

        context("a service provider") {
            // RLS: SPGPA-SP001
            test("sees the applications of its groups, and no others") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val productType = seed { insertProductType() }
                val own = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplication(insertServiceProvidingGroup(sp.partyId!!), so, listOf(productType))
                }
                val other = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplication(insertServiceProvidingGroup(insertParty(TestPartyRole.SP, "Other SP")), so, listOf(productType))
                }

                val list = api.get(PATH, sp.token())
                list.status shouldBe HttpStatusCode.OK
                list.body<List<ServiceProvidingGroupProductApplicationResponse>>().map { it.id } shouldBe listOf(own)
                api.get("$PATH/$own", sp.token()).status shouldBe HttpStatusCode.OK
                api.get("$PATH/$other", sp.token()).status shouldBe HIDDEN_BY_RLS
            }

            // RLS: SPGPA-SP001
            test("can apply for its group, and the application is requested") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }
                val productType = seed(Triggers.OFF) { insertProductType().also { insertQualifiedServiceProviderProductApplication(sp.partyId!!, so, it) } }

                val response = api.post(PATH, sp.token(), createRequest(group, so, listOf(productType)))

                response.status shouldBe HttpStatusCode.Created
                response.body<ServiceProvidingGroupProductApplicationResponse>().status shouldBe ServiceProvidingGroupProductApplicationStatus.REQUESTED
            }

            // The policy SPGPA-SP001 would deny this too, but the trigger that checks the qualification runs first. It reads the
            // qualifications as the caller, who cannot see those of the owner of the group, so the application is rejected as not qualified.
            test("cannot apply for the group of another service provider") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val other = seed { insertParty(TestPartyRole.SP, "Other SP") }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(other, status = ServiceProvidingGroupStatus.ACTIVE) }
                val productType = seed(Triggers.OFF) { insertProductType().also { insertQualifiedServiceProviderProductApplication(other, so, it) } }

                api.post(PATH, sp.token(), createRequest(group, so, listOf(productType))).status shouldBe HttpStatusCode.BadRequest
            }

            // SPGPA-VAL001
            test("cannot apply for a group that is not active") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed { insertServiceProvidingGroup(sp.partyId!!) }
                val productType = seed(Triggers.OFF) { insertProductType().also { insertQualifiedServiceProviderProductApplication(sp.partyId!!, so, it) } }

                api.post(PATH, sp.token(), createRequest(group, so, listOf(productType))).status shouldBe HttpStatusCode.BadRequest
            }

            // SPGPA-VAL002
            test("cannot apply for a product type that is not active for the system operator") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }
                val productType = seed(Triggers.OFF) {
                    insertProductType().also {
                        insertSystemOperatorProductType(so, it, status = "inactive")
                        insertServiceProviderProductApplication(sp.partyId!!, so, listOf(it), ServiceProviderProductApplicationStatus.QUALIFIED)
                    }
                }

                api.post(PATH, sp.token(), createRequest(group, so, listOf(productType))).status shouldBe HttpStatusCode.BadRequest
            }

            // SPGPA-VAL003
            test("cannot apply for a product type that the system operator has not qualified it for") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }
                val productType = seed(Triggers.OFF) {
                    insertProductType().also {
                        insertSystemOperatorProductType(so, it)
                        insertServiceProviderProductApplication(sp.partyId!!, so, listOf(it), ServiceProviderProductApplicationStatus.NOT_QUALIFIED)
                    }
                }

                api.post(PATH, sp.token(), createRequest(group, so, listOf(productType))).status shouldBe HttpStatusCode.BadRequest
            }

            // SPGPA-VAL009
            test("cannot apply for no product types") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }

                api.post(PATH, sp.token(), createRequest(group, so, emptyList())).status shouldBe HttpStatusCode.InternalServerError
            }

            // SPGPA-VAL010
            // The group has an application to the system operator for product type A. Another application of the group to the same system
            // operator cannot include A, whether it is created or changed.
            context("with an application for product type A of a group to a system operator") {
                test("can apply for product type B to the same system operator, but not for A") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val so = seed { insertParty(TestPartyRole.SO) }
                    val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }
                    val (a, b) = seed(Triggers.OFF) { List(2) { insertProductType().also { type -> insertQualifiedServiceProviderProductApplication(sp.partyId!!, so, type) } } }
                    seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(group, so, listOf(a)) }

                    api.post(PATH, sp.token(), createRequest(group, so, listOf(a))).status shouldBe HttpStatusCode.BadRequest
                    api.post(PATH, sp.token(), createRequest(group, so, listOf(b))).status shouldBe HttpStatusCode.Created
                }

                test("can apply for A to another system operator, and with another group to the same system operator") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val so = seed { insertParty(TestPartyRole.SO) }
                    val otherSo = seed { insertParty(TestPartyRole.SO, "Other SO") }
                    val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }
                    val otherGroup = seed(Triggers.OFF) {
                        insertServiceProvidingGroup(sp.partyId!!, "Other SPG", status = ServiceProvidingGroupStatus.ACTIVE)
                    }
                    val a = seed(Triggers.OFF) {
                        insertProductType().also {
                            insertQualifiedServiceProviderProductApplication(sp.partyId!!, so, it)
                            insertQualifiedServiceProviderProductApplication(sp.partyId!!, otherSo, it)
                        }
                    }
                    seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(group, so, listOf(a)) }

                    api.post(PATH, sp.token(), createRequest(group, otherSo, listOf(a))).status shouldBe HttpStatusCode.Created
                    api.post(PATH, sp.token(), createRequest(otherGroup, so, listOf(a))).status shouldBe HttpStatusCode.Created
                }

                test("cannot update an application to include a product type that another application of the group already has") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val so = seed { insertParty(TestPartyRole.SO) }
                    val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp.partyId!!, status = ServiceProvidingGroupStatus.ACTIVE) }
                    // FCR-N and FCR-D are the only product types that can be combined
                    val (a, b) = seed(Triggers.OFF) {
                        listOf("automatic_frequency_containment_normal", "automatic_frequency_containment_disturbance").map {
                            insertProductType(businessId = it, productGroup = "automatic_frequency_containment")
                                .also { type -> insertQualifiedServiceProviderProductApplication(sp.partyId!!, so, type) }
                        }
                    }
                    val applicationForA = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(group, so, listOf(a)) }
                    val applicationForB = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(group, so, listOf(b)) }
                    val bothTypes = productTypes(a, b).plus(
                        "application_details" to Json.parseToJsonElement(
                            """{"automatic_frequency_containment": {
                                "service_provider_contact_information": {"name": "Kari", "email": "kari@example.org"},
                                "technical_contact_information": {"name": "Ola", "organisation": "Example AS", "email": "ola@example.org"},
                                "limited_energy_reservoir": false, "variable_production_consumption": true,
                                "planned_prequalification_test_date": "2026-12-01",
                                "automatic_frequency_containment_normal": {"maximum_active_power_up": 1, "maximum_active_power_down": 1},
                                "automatic_frequency_containment_disturbance": {"maximum_active_power_up": 1, "maximum_active_power_down": 0}}}""",
                        ),
                    )

                    api.patch("$PATH/$applicationForB", sp.token(), JsonObject(bothTypes))
                        .status shouldBe HttpStatusCode.InternalServerError
                    api.patch("$PATH/$applicationForB", sp.token(), productTypes(b))
                        .status shouldBe HttpStatusCode.OK
                    api.patch("$PATH/$applicationForA", sp.token(), productTypes(a))
                        .status shouldBe HttpStatusCode.OK
                }
            }

            // RLS: SPGPA-SP001
            test("cannot update the application of another service provider") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val application = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        insertParty(TestPartyRole.SP, "Other SP"),
                        insertParty(TestPartyRole.SO),
                    )
                }

                api.patch("$PATH/$application", sp.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.INACTIVE)).status shouldBe HttpStatusCode.NotFound
            }

            test("can read the time the prequalification expires, but not set it") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val application = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        sp.partyId!!,
                        insertParty(TestPartyRole.SO),
                        ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED,
                        completeAt = jan1,
                        prequalifiedAt = jan1,
                        prequalificationExpiresAt = expiresIn2029,
                    )
                }

                val list = api.get(PATH, sp.token())
                list.status shouldBe HttpStatusCode.OK
                list.body<List<ServiceProvidingGroupProductApplicationResponse>>().single { it.id == application }
                    .prequalificationExpiresAt?.toString() shouldBe expiresIn2029.toString()
                api.patch("$PATH/$application", sp.token(), prequalificationExpiry(expiresIn2030)).status shouldBe HttpStatusCode.Forbidden
            }

            // RLS: SPGPA-SP002
            // The service provider can change a requested application, take it back by making it inactive, and request it again
            // when it has been rejected or made inactive. It cannot do anything else with the status.
            context("updating its application") {
                test("can change it while it is requested") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            sp.partyId!!,
                            insertParty(TestPartyRole.SO),
                        )
                    }

                    val response = api.patch("$PATH/$application", sp.token(), buildJsonObject { put("additional_information", "More information") })

                    response.status shouldBe HttpStatusCode.OK
                    response.body<ServiceProvidingGroupProductApplicationResponse>().additionalInformation shouldBe "More information"
                }

                test("can make it inactive while it is requested, and request it again") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            sp.partyId!!,
                            insertParty(TestPartyRole.SO),
                        )
                    }

                    val inactive = api.patch("$PATH/$application", sp.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.INACTIVE))
                    inactive.status shouldBe HttpStatusCode.OK
                    inactive.body<ServiceProvidingGroupProductApplicationResponse>().status shouldBe ServiceProvidingGroupProductApplicationStatus.INACTIVE
                    val requested = api.patch("$PATH/$application", sp.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.REQUESTED))
                    requested.status shouldBe HttpStatusCode.OK
                    requested.body<ServiceProvidingGroupProductApplicationResponse>().status shouldBe ServiceProvidingGroupProductApplicationStatus.REQUESTED
                }

                test("can request it again after it has been rejected") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            sp.partyId!!,
                            insertParty(TestPartyRole.SO),
                            ServiceProvidingGroupProductApplicationStatus.REJECTED,
                        )
                    }

                    api.patch("$PATH/$application", sp.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.REQUESTED)).status shouldBe
                        HttpStatusCode.OK
                }

                test("cannot set any other status") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    // the application is complete, so that only the status can make the update fail
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(sp.partyId!!, insertParty(TestPartyRole.SO), completeAt = jan1)
                    }

                    for (status in listOf(ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION, ServiceProvidingGroupProductApplicationStatus.REJECTED)) {
                        api.patch("$PATH/$application", sp.token(), updateRequest(status)).status shouldBe HttpStatusCode.InternalServerError
                    }
                }

                test("cannot change it, or make it inactive, once the system operator has started to process it") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            sp.partyId!!,
                            insertParty(TestPartyRole.SO),
                            ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION,
                            completeAt = jan1,
                        )
                    }

                    api.patch("$PATH/$application", sp.token(), buildJsonObject { put("additional_information", "More information") }).status shouldBe
                        HttpStatusCode.InternalServerError
                    api.patch("$PATH/$application", sp.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.INACTIVE)).status shouldBe
                        HttpStatusCode.InternalServerError
                }

                test("cannot change it while it is inactive, without requesting it again") {
                    val sp = seed { insertActor(TestPartyRole.SP) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            sp.partyId!!,
                            insertParty(TestPartyRole.SO),
                            ServiceProvidingGroupProductApplicationStatus.INACTIVE,
                        )
                    }

                    api.patch("$PATH/$application", sp.token(), buildJsonObject { put("additional_information", "More information") }).status shouldBe
                        HttpStatusCode.InternalServerError
                    api.patch("$PATH/$application", sp.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.INACTIVE)).status shouldBe
                        HttpStatusCode.InternalServerError
                }

                test("is not restricted for a FISO or a system operator, which can make an inactive application inactive again") {
                    val fiso = seed { insertActor(TestPartyRole.FISO) }
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seed(Triggers.OFF) {
                        insertServiceProvidingGroupProductApplicationWithQualification(
                            insertParty(TestPartyRole.SP),
                            so.partyId!!,
                            ServiceProvidingGroupProductApplicationStatus.INACTIVE,
                        )
                    }

                    api.patch("$PATH/$application", fiso.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.INACTIVE)).status shouldBe
                        HttpStatusCode.OK
                    api.patch("$PATH/$application", so.token(), updateRequest(ServiceProvidingGroupProductApplicationStatus.INACTIVE)).status shouldBe
                        HttpStatusCode.OK
                }
            }
        }

        context("a system operator") {
            // RLS: SPGPA-SO001
            // The system operator is the procuring system operator of one application of group A. It sees that application and the other
            // applications of group A, also those to other system operators, and no applications of group B.
            test("sees its applications and the applications of the same groups, and no others") {
                val so = seed { insertActor(TestPartyRole.SO) }
                val otherSo = seed { insertParty(TestPartyRole.SO, "Other SO") }
                val groupA = seed { insertServiceProvidingGroup(insertParty(TestPartyRole.SP), "SPG A") }
                val groupB = seed { insertServiceProvidingGroup(insertParty(TestPartyRole.SP, "Other SP"), "SPG B") }
                val productType = seed { insertProductType() }
                val own = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(groupA, so.partyId!!, listOf(productType)) }
                val sameGroup = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(groupA, otherSo, listOf(productType)) }
                val otherGroup = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(groupB, otherSo, listOf(productType)) }

                val list = api.get(PATH, so.token())
                list.status shouldBe HttpStatusCode.OK
                list.body<List<ServiceProvidingGroupProductApplicationResponse>>().map { it.id } shouldContainExactlyInAnyOrder listOf(own, sameGroup)
                api.get("$PATH/$otherGroup", so.token()).status shouldBe HIDDEN_BY_RLS
            }

            // RLS: SPGPA-SO003
            // The system operator is the impacted system operator of group A, and the procuring system operator of none of its
            // applications. It sees the applications of group A as long as its grid prequalification is not inactive.
            test("sees the applications of a group it has a grid prequalification for, unless it is inactive") {
                val so = seed { insertActor(TestPartyRole.SO) }
                val otherSo = seed { insertParty(TestPartyRole.SO, "Other SO") }
                val groupA = seed { insertServiceProvidingGroup(insertParty(TestPartyRole.SP), "SPG A") }
                val groupB = seed { insertServiceProvidingGroup(insertParty(TestPartyRole.SP, "Other SP"), "SPG B") }
                val groupC = seed { insertServiceProvidingGroup(insertParty(TestPartyRole.SP, "Third SP"), "SPG C") }
                val productType = seed { insertProductType() }
                val applicationA = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(groupA, otherSo, listOf(productType)) }
                val applicationB = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(groupB, otherSo, listOf(productType)) }
                // the group of the application is prequalified by another system operator
                seed(Triggers.OFF) { insertServiceProvidingGroupProductApplication(groupC, otherSo, listOf(productType)) }
                seed { insertGridPrequalification(groupC, otherSo) }
                // the status of a new grid prequalification must be requested, which Triggers.OFF skips the check of
                seed(Triggers.OFF) {
                    insertGridPrequalification(groupA, so.partyId!!)
                    insertGridPrequalification(groupB, so.partyId!!, ServiceProvidingGroupGridPrequalificationStatus.INACTIVE)
                }

                val list = api.get(PATH, so.token())

                list.status shouldBe HttpStatusCode.OK
                list.body<List<ServiceProvidingGroupProductApplicationResponse>>().map { it.id } shouldBe listOf(applicationA)
                api.get("$PATH/$applicationB", so.token()).status shouldBe HIDDEN_BY_RLS
            }

            // RLS: SPGPA-SO002
            test("can update an application it is the procuring system operator of, and not the others it sees") {
                val so = seed { insertActor(TestPartyRole.SO) }
                val otherSo = seed { insertParty(TestPartyRole.SO, "Other SO") }
                val sp = seed { insertParty(TestPartyRole.SP) }
                val group = seed { insertServiceProvidingGroup(sp) }
                val own = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplicationWithQualification(sp, so.partyId!!, group = group) }
                val sameGroup = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplicationWithQualification(sp, otherSo, group = group) }
                val update = buildJsonObject {
                    put("status", ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION.value)
                    put("complete_at", jan1.toString())
                }

                api.patch("$PATH/$sameGroup", so.token(), update).status shouldBe HttpStatusCode.NotFound
                api.patch("$PATH/$own", so.token(), update).status shouldBe HttpStatusCode.OK
            }

            // RLS: SPGPA-SO002
            test("can set the time the prequalification expires of an application it is the procuring system operator of, and not of the others it sees") {
                val so = seed { insertActor(TestPartyRole.SO) }
                val otherSo = seed { insertParty(TestPartyRole.SO, "Other SO") }
                val sp = seed { insertParty(TestPartyRole.SP) }
                val group = seed { insertServiceProvidingGroup(sp) }
                val own = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        sp,
                        so.partyId!!,
                        ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED,
                        completeAt = jan1,
                        prequalifiedAt = jan1,
                        group = group,
                        prequalificationExpiresAt = expiresIn2029,
                    )
                }
                val sameGroup = seed(Triggers.OFF) {
                    insertServiceProvidingGroupProductApplicationWithQualification(
                        sp,
                        otherSo,
                        ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED,
                        completeAt = jan1,
                        prequalifiedAt = jan1,
                        group = group,
                        prequalificationExpiresAt = expiresIn2029,
                    )
                }

                api.patch("$PATH/$sameGroup", so.token(), prequalificationExpiry(expiresIn2030)).status shouldBe HIDDEN_BY_RLS
                val response = api.patch("$PATH/$own", so.token(), prequalificationExpiry(expiresIn2030))
                response.status shouldBe HttpStatusCode.OK
                response.body<ServiceProvidingGroupProductApplicationResponse>().prequalificationExpiresAt?.toString() shouldBe expiresIn2030.toString()
            }

            // The time the prequalification expires is set when the application is marked prequalified, and it is never removed
            // automatically. The procuring system operator must remove it when rejecting the application, like the time of the prequalification.
            context("the time the prequalification expires") {
                // SPGPA-VAL004
                test("must be set when the application is marked prequalified") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION)

                    api.patch(
                        "$PATH/$application",
                        so.token(),
                        buildJsonObject {
                            put("status", ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED.value)
                            put("prequalified_at", jan1.toString())
                        }
                    ).status shouldBe HttpStatusCode.BadRequest
                }

                // SPGPA-VAL004
                test("is stored when the application is marked prequalified") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION)

                    val response = api.patch(
                        "$PATH/$application",
                        so.token(),
                        buildJsonObject {
                            put("status", ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED.value)
                            put("prequalified_at", jan1.toString())
                            put("prequalification_expires_at", expiresIn2029.toString())
                        }
                    )

                    response.status shouldBe HttpStatusCode.OK
                    response.prequalificationExpiresAt() shouldBe expiresIn2029.toString()
                }

                // SPGPA-VAL004
                test("can be set before the application is marked prequalified") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION, expiresIn2029)

                    val response = api.patch(
                        "$PATH/$application",
                        so.token(),
                        buildJsonObject {
                            put("status", ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED.value)
                            put("prequalified_at", jan1.toString())
                        }
                    )

                    response.status shouldBe HttpStatusCode.OK
                    response.prequalificationExpiresAt() shouldBe expiresIn2029.toString()
                }

                // SPGPA-VAL004
                test("cannot be removed from a prequalified application") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED, expiresIn2029)

                    api.patch("$PATH/$application", so.token(), prequalificationExpiry(null)).status shouldBe HttpStatusCode.BadRequest
                }

                for (status in listOf(
                    ServiceProvidingGroupProductApplicationStatus.REQUESTED,
                    ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION,
                    ServiceProvidingGroupProductApplicationStatus.TEMPORARY_QUALIFIED,
                    ServiceProvidingGroupProductApplicationStatus.VERIFIED,
                    ServiceProvidingGroupProductApplicationStatus.INACTIVE,
                )) {
                    test("is kept when a prequalified application changes status to ${status.value}") {
                        val so = seed { insertActor(TestPartyRole.SO) }
                        val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED, expiresIn2029)

                        val response = api.patch(
                            "$PATH/$application",
                            so.token(),
                            buildJsonObject {
                                put("status", status.value)
                                if (status == ServiceProvidingGroupProductApplicationStatus.VERIFIED) put("verified_at", jan1.toString())
                            }
                        )

                        response.status shouldBe HttpStatusCode.OK
                        response.prequalificationExpiresAt() shouldBe expiresIn2029.toString()
                    }
                }

                test("is kept when another field of the application is changed") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED, expiresIn2029)

                    val response = api.patch("$PATH/$application", so.token(), buildJsonObject { put("complete_at", jan1.plusSeconds(60).toString()) })

                    response.status shouldBe HttpStatusCode.OK
                    response.prequalificationExpiresAt() shouldBe expiresIn2029.toString()
                }

                // SPGPA-VAL006
                test("must be removed when the application is rejected") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED, expiresIn2029)

                    // the time of the prequalification is removed, so the expiry is the only thing in the way
                    api.patch(
                        "$PATH/$application",
                        so.token(),
                        buildJsonObject {
                            put("status", ServiceProvidingGroupProductApplicationStatus.REJECTED.value)
                            put("prequalified_at", JsonNull)
                        }
                    ).status shouldBe HttpStatusCode.BadRequest
                }

                // SPGPA-VAL006
                test("can be removed together with the rejection of the application") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.PREQUALIFIED, expiresIn2029)

                    val response = api.patch(
                        "$PATH/$application",
                        so.token(),
                        buildJsonObject {
                            put("status", ServiceProvidingGroupProductApplicationStatus.REJECTED.value)
                            put("prequalified_at", JsonNull)
                            put("prequalification_expires_at", JsonNull)
                        }
                    )

                    response.status shouldBe HttpStatusCode.OK
                    response.body<ServiceProvidingGroupProductApplicationResponse>().status shouldBe ServiceProvidingGroupProductApplicationStatus.REJECTED
                    response.prequalificationExpiresAt() shouldBe null
                }

                // SPGPA-VAL006
                test("cannot be set on a rejected application") {
                    val so = seed { insertActor(TestPartyRole.SO) }
                    val application = seedApplicationOf(so, ServiceProvidingGroupProductApplicationStatus.REJECTED)

                    api.patch("$PATH/$application", so.token(), prequalificationExpiry(expiresIn2029)).status shouldBe HttpStatusCode.BadRequest
                }

                for (status in listOf(
                    ServiceProvidingGroupProductApplicationStatus.REQUESTED,
                    ServiceProvidingGroupProductApplicationStatus.PREQUALIFICATION,
                    ServiceProvidingGroupProductApplicationStatus.TEMPORARY_QUALIFIED,
                    ServiceProvidingGroupProductApplicationStatus.VERIFIED,
                    ServiceProvidingGroupProductApplicationStatus.INACTIVE,
                )) {
                    test("can be set when the status is ${status.value}") {
                        val so = seed { insertActor(TestPartyRole.SO) }
                        val application = seedApplicationOf(so, status)

                        val response = api.patch("$PATH/$application", so.token(), prequalificationExpiry(expiresIn2029))

                        response.status shouldBe HttpStatusCode.OK
                        response.prequalificationExpiresAt() shouldBe expiresIn2029.toString()
                    }
                }
            }

            test("cannot create an application") {
                val so = seed { insertActor(TestPartyRole.SO) }
                val sp = seed { insertParty(TestPartyRole.SP) }
                val group = seed(Triggers.OFF) { insertServiceProvidingGroup(sp, status = ServiceProvidingGroupStatus.ACTIVE) }
                val productType = seed(Triggers.OFF) { insertProductType().also { insertQualifiedServiceProviderProductApplication(sp, so.partyId!!, it) } }

                api.post(PATH, so.token(), createRequest(group, so.partyId!!, listOf(productType))).status shouldBe HttpStatusCode.Forbidden
            }
        }

        // RLS: SPGPA-COM001
        // The archived revisions of an application are read by the parties that can read the application.
        context("the archived revisions of an application") {
            test("are read by a FISO, the service provider of the group and the procuring system operator, and not by others") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertActor(TestPartyRole.SO) }
                val otherSp = seed { insertActor(TestPartyRole.SP, "Other SP") }
                val otherSo = seed { insertActor(TestPartyRole.SO, "Other SO") }
                val application = seed(Triggers.OFF) { insertServiceProvidingGroupProductApplicationWithQualification(sp.partyId!!, so.partyId!!) }
                // the outsiders have an application of their own, which is not enough to read the revisions of this one
                seed(Triggers.OFF) { insertServiceProvidingGroupProductApplicationWithQualification(otherSp.partyId!!, otherSo.partyId!!) }
                seed { changeServiceProvidingGroupProductApplicationInformation(application, "Changed") }

                for (reader in listOf(fiso, sp, so)) {
                    val history = api.get("${PATH}_history", reader.token(), "replaced_at" to "not.is.null")
                    history.status shouldBe HttpStatusCode.OK
                    history.body<List<ServiceProvidingGroupProductApplicationHistoryResponse>>().map { it.serviceProvidingGroupProductApplicationId } shouldBe
                        listOf(application)
                }
                for (outsider in listOf(otherSp, otherSo)) {
                    api.get("${PATH}_history", outsider.token(), "replaced_at" to "not.is.null")
                        .body<List<ServiceProvidingGroupProductApplicationHistoryResponse>>() shouldBe emptyList()
                }
            }
        }

        // These roles have no grant on the applications.
        for (role in TestPartyRole.rolesWithDataGrants - setOf(TestPartyRole.FISO, TestPartyRole.SO, TestPartyRole.SP)) {
            test("${role.type} cannot list the applications") {
                val actor = seed { insertActor(role) }

                api.get(PATH, actor.token()).status shouldBe HttpStatusCode.Forbidden
            }
        }

        // The organisation inherits flex_common, but the view has no grant for its role.
        test("an organisation cannot list the applications") {
            val org = seed { insertActor(TestPartyRole.ORG) }

            api.get(PATH, org.token()).status shouldBe HttpStatusCode.Forbidden
        }
    })
