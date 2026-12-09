package no.elhub.flex.api.partymembershipsetting

import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import no.elhub.flex.ApiClient
import no.elhub.flex.ApiSpec
import no.elhub.flex.api.model.dto.generated.models.AuthScope
import no.elhub.flex.api.model.dto.generated.models.PartyMembershipCreateRequest
import no.elhub.flex.api.model.dto.generated.models.PartyMembershipResponse
import no.elhub.flex.api.model.dto.generated.models.PartyMembershipSettingResponse
import no.elhub.flex.testutil.TestPartyRole
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import no.elhub.flex.token

private const val PATH = "/party_membership_setting"

/** The update requests are written as JSON, since the generated request class leaves out the default value `true`. */
private fun emailNotificationsEnabled(enabled: Boolean) = """{"email_notifications_enabled": $enabled}"""

private suspend fun ApiClient.settingOf(membershipId: Long, token: String): PartyMembershipSettingResponse? =
    get(PATH, token, "party_membership_id" to "eq.$membershipId")
        .body<List<PartyMembershipSettingResponse>>()
        .singleOrNull()

class PartyMembershipSettingApiTest :
    ApiSpec({
        beforeEach { truncate("flex.party", "flex.entity") }

        // RLS: PTYMS-FISO001
        context("a FISO") {
            test("can list and read the settings of all party memberships") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val sp = seed { insertServiceProvider() }
                val membership = seed { insertPartyMembership(sp, insertPersonEntity("Other member")) }

                val list = api.get(PATH, fiso.token())
                list.status shouldBe HttpStatusCode.OK
                val settings = list.body<List<PartyMembershipSettingResponse>>()
                settings.map { it.partyMembershipId } shouldContain membership

                val setting = settings.first { it.partyMembershipId == membership }
                val read = api.get("$PATH/${setting.id}", fiso.token())
                read.status shouldBe HttpStatusCode.OK
                read.body<PartyMembershipSettingResponse>() shouldBe setting
            }

            test("cannot update the setting of another entity") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val sp = seed { insertServiceProvider() }
                val membership = seed { insertPartyMembership(sp, insertPersonEntity("Other member")) }
                val setting = api.settingOf(membership, fiso.token())!!

                val response = api.request(HttpMethod.Patch, "$PATH/${setting.id}", fiso.token(), emailNotificationsEnabled(false))

                response.status.isSuccess() shouldBe false
                api.settingOf(membership, fiso.token())!!.emailNotificationsEnabled shouldBe true
            }
        }

        // RLS: PTYMS-ENT001
        context("an entity that has not assumed a party") {
            test("can read and update the settings of its own party memberships, independently per party") {
                val entity = seed { insertEntityActor() }
                val first = seed { insertPartyMembership(insertServiceProvider("First party"), entity.entityId) }
                val second = seed { insertPartyMembership(insertServiceProvider("Second party"), entity.entityId) }
                val firstSetting = api.settingOf(first, entity.token())!!
                firstSetting.emailNotificationsEnabled shouldBe true

                val disabled = api.request(HttpMethod.Patch, "$PATH/${firstSetting.id}", entity.token(), emailNotificationsEnabled(false))
                disabled.status shouldBe HttpStatusCode.OK
                disabled.body<PartyMembershipSettingResponse>().emailNotificationsEnabled shouldBe false

                api.settingOf(first, entity.token())!!.emailNotificationsEnabled shouldBe false
                api.settingOf(second, entity.token())!!.emailNotificationsEnabled shouldBe true

                val enabled = api.request(HttpMethod.Patch, "$PATH/${firstSetting.id}", entity.token(), emailNotificationsEnabled(true))
                enabled.status shouldBe HttpStatusCode.OK
                enabled.body<PartyMembershipSettingResponse>().emailNotificationsEnabled shouldBe true
            }

            test("sees the settings of all its memberships, also in organisation parties, and no others") {
                val entity = seed { insertEntityActor() }
                val serviceProvider = seed { insertPartyMembership(insertServiceProvider("SP"), entity.entityId) }
                val organisation = seed {
                    val owner = insertOrganisationEntity("Organisation owner")
                    insertPartyMembership(insertParty(owner, "Org party", "organisation", "flex_organisation"), entity.entityId)
                }
                seed { insertPartyMembership(insertServiceProvider("Foreign party"), insertPersonEntity("Foreigner")) }

                val visible = api.get(PATH, entity.token()).body<List<PartyMembershipSettingResponse>>()

                visible.map { it.partyMembershipId } shouldContainExactlyInAnyOrder listOf(serviceProvider, organisation)
            }

            test("can read the settings embedded in its memberships") {
                val entity = seed { insertEntityActor() }
                val membership = seed { insertPartyMembership(insertServiceProvider("SP"), entity.entityId) }

                val response = api.get("/party_membership", entity.token(), "id" to "eq.$membership", "embed" to "setting")

                response.status shouldBe HttpStatusCode.OK
                response.body<List<PartyMembershipResponse>>().single().setting!!.emailNotificationsEnabled shouldBe true
            }

            test("cannot update the setting of another entity") {
                val entity = seed { insertEntityActor() }
                val other = seed { insertPartyMembership(insertServiceProvider("SP"), insertPersonEntity("Other")) }
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val setting = api.settingOf(other, fiso.token())!!

                val response = api.request(HttpMethod.Patch, "$PATH/${setting.id}", entity.token(), emailNotificationsEnabled(false))

                response.status.isSuccess() shouldBe false
                api.settingOf(other, fiso.token())!!.emailNotificationsEnabled shouldBe true
            }

            test("cannot update the party membership that the setting belongs to") {
                val entity = seed { insertEntityActor() }
                val sp = seed { insertServiceProvider("SP") }
                val membership = seed { insertPartyMembership(sp, entity.entityId) }
                val other = seed { insertPartyMembership(sp, insertPersonEntity("Colleague")) }
                val setting = api.settingOf(membership, entity.token())!!

                val response = api.request(
                    HttpMethod.Patch,
                    "$PATH/${setting.id}",
                    entity.token(),
                    """{"party_membership_id": $other}""",
                )

                response.status.isSuccess() shouldBe false
                api.settingOf(membership, entity.token())!!.id shouldBe setting.id
            }

            test("cannot create or delete settings") {
                val entity = seed { insertEntityActor() }
                val membership = seed { insertPartyMembership(insertServiceProvider("SP"), entity.entityId) }
                val setting = api.settingOf(membership, entity.token())!!

                api.request(
                    HttpMethod.Post,
                    PATH,
                    entity.token(),
                    """{"party_membership_id": $membership, "email_notifications_enabled": false}""",
                ).status.isSuccess() shouldBe false
                api.request(HttpMethod.Delete, "$PATH/${setting.id}", entity.token(), "{}").status.isSuccess() shouldBe false
                api.settingOf(membership, entity.token())!!.id shouldBe setting.id
            }

            test("can be an entity client, which may update the settings of its entity") {
                val (actor, membership) = seed {
                    val entityId = insertPersonEntity("Client owner")
                    val client = insertEntityClient(entityId)
                    insertEntityActor(entityId, client.id) to insertPartyMembership(insertServiceProvider("SP"), entityId)
                }
                val setting = api.settingOf(membership, actor.token())!!

                api.request(HttpMethod.Patch, "$PATH/${setting.id}", actor.token(), emailNotificationsEnabled(false))
                    .status shouldBe HttpStatusCode.OK
                api.settingOf(membership, actor.token())!!.emailNotificationsEnabled shouldBe false
            }
        }

        context("a party of any role other than the FISO") {
            for (role in TestPartyRole.entries - TestPartyRole.FISO) {
                test("${role.type} cannot list settings, also not its own, once it has assumed a party") {
                    val actor = seed { insertActor(role) }

                    api.get(PATH, actor.token()).status shouldBe HttpStatusCode.Forbidden
                }
            }
        }

        context("the settings of a party membership") {
            test("are created with the membership, with email notifications enabled, and deleted with it") {
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val sp = seed { insertServiceProvider() }
                val entity = seed { insertPersonEntity("New member") }

                val created = api.post(
                    "/party_membership",
                    fiso.token(),
                    PartyMembershipCreateRequest(partyId = sp, entityId = entity, scopes = listOf(AuthScope.MANAGE_AUTH)),
                )
                created.status shouldBe HttpStatusCode.Created
                val membershipId = created.body<PartyMembershipResponse>().id!!

                val setting = api.settingOf(membershipId, fiso.token())!!
                setting.emailNotificationsEnabled shouldBe true

                api.delete("/party_membership/$membershipId", fiso.token()).status shouldBe HttpStatusCode.NoContent
                api.get(PATH, fiso.token(), "id" to "eq.${setting.id}")
                    .body<List<PartyMembershipSettingResponse>>() shouldBe emptyList()
            }
        }

        test("an anonymous caller cannot list settings") {
            api.get(PATH, token = null).status shouldBe HttpStatusCode.Unauthorized
        }
    })
