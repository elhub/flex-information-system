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
private fun emailNotifications(enabled: Boolean) = """{"email_notifications": $enabled}"""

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

                val response = api.request(HttpMethod.Patch, "$PATH/${setting.id}", fiso.token(), emailNotifications(false))

                response.status.isSuccess() shouldBe false
                api.settingOf(membership, fiso.token())!!.emailNotifications shouldBe true
            }
        }

        // RLS: PTYMS-COM001
        context("a party of any role") {
            for (role in TestPartyRole.rolesWithDataGrants) {
                test("${role.type} can read and update the setting of its own membership of the party") {
                    val actor = seed { insertActor(role, member = false) }
                    val membership = seed { insertPartyMembership(actor.partyId!!, actor.entityId) }
                    val setting = api.settingOf(membership, actor.token())!!
                    setting.emailNotifications shouldBe true

                    val disabled = api.request(HttpMethod.Patch, "$PATH/${setting.id}", actor.token(), emailNotifications(false))
                    disabled.status shouldBe HttpStatusCode.OK
                    disabled.body<PartyMembershipSettingResponse>().emailNotifications shouldBe false
                    api.get("$PATH/${setting.id}", actor.token()).body<PartyMembershipSettingResponse>()
                        .emailNotifications shouldBe false

                    val enabled = api.request(HttpMethod.Patch, "$PATH/${setting.id}", actor.token(), emailNotifications(true))
                    enabled.status shouldBe HttpStatusCode.OK
                    enabled.body<PartyMembershipSettingResponse>().emailNotifications shouldBe true
                }
            }

            for (role in TestPartyRole.withoutRla) {
                test("${role.type} sees only the setting of its own membership of the party it acts for") {
                    val actor = seed { insertActor(role, member = false) }
                    val own = seed { insertPartyMembership(actor.partyId!!, actor.entityId) }
                    seed { insertPartyMembership(insertServiceProvider("Other party"), actor.entityId) }
                    seed { insertPartyMembership(actor.partyId!!, insertPersonEntity("Colleague")) }
                    seed { insertPartyMembership(insertServiceProvider("Foreign party"), insertPersonEntity("Foreigner")) }

                    val visible = api.get(PATH, actor.token()).body<List<PartyMembershipSettingResponse>>()

                    visible.map { it.partyMembershipId } shouldBe listOf(own)
                }
            }

            test("cannot update the setting of a colleague in the same party") {
                val actor = seed { insertActor(TestPartyRole.SP) }
                val colleague = seed { insertPartyMembership(actor.partyId!!, insertPersonEntity("Colleague")) }
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val setting = api.settingOf(colleague, fiso.token())!!

                val response = api.request(HttpMethod.Patch, "$PATH/${setting.id}", actor.token(), emailNotifications(false))

                response.status.isSuccess() shouldBe false
                api.settingOf(colleague, fiso.token())!!.emailNotifications shouldBe true
            }

            test("cannot update the party membership that the setting belongs to") {
                val actor = seed { insertActor(TestPartyRole.SP, member = false) }
                val membership = seed { insertPartyMembership(actor.partyId!!, actor.entityId) }
                val other = seed { insertPartyMembership(actor.partyId!!, insertPersonEntity("Colleague")) }
                val setting = api.settingOf(membership, actor.token())!!

                val response = api.request(
                    HttpMethod.Patch,
                    "$PATH/${setting.id}",
                    actor.token(),
                    """{"party_membership_id": $other}""",
                )

                response.status.isSuccess() shouldBe false
                api.settingOf(membership, actor.token())!!.id shouldBe setting.id
            }

            test("cannot create or delete settings") {
                val actor = seed { insertActor(TestPartyRole.SP, member = false) }
                val membership = seed { insertPartyMembership(actor.partyId!!, actor.entityId) }
                val setting = api.settingOf(membership, actor.token())!!

                api.request(
                    HttpMethod.Post,
                    PATH,
                    actor.token(),
                    """{"party_membership_id": $membership, "email_notifications": false}""",
                ).status.isSuccess() shouldBe false
                api.request(HttpMethod.Delete, "$PATH/${setting.id}", actor.token(), "{}").status.isSuccess() shouldBe false
                api.settingOf(membership, actor.token())!!.id shouldBe setting.id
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
                setting.emailNotifications shouldBe true

                api.delete("/party_membership/$membershipId", fiso.token()).status shouldBe HttpStatusCode.NoContent
                api.get(PATH, fiso.token(), "id" to "eq.${setting.id}")
                    .body<List<PartyMembershipSettingResponse>>() shouldBe emptyList()
            }

            test("exist once per membership of the same entity in different parties, and are independent") {
                val actor = seed { insertActor(TestPartyRole.SP, member = false) }
                val first = seed { insertPartyMembership(actor.partyId!!, actor.entityId) }
                val second = seed { insertPartyMembership(insertServiceProvider("Second party"), actor.entityId) }
                val fiso = seed { insertActor(TestPartyRole.FISO) }
                val firstSetting = api.settingOf(first, fiso.token())!!

                api.request(HttpMethod.Patch, "$PATH/${firstSetting.id}", actor.token(), emailNotifications(false))
                    .status shouldBe HttpStatusCode.OK

                api.settingOf(first, fiso.token())!!.emailNotifications shouldBe false
                api.settingOf(second, fiso.token())!!.emailNotifications shouldBe true
                api.get(PATH, fiso.token(), "party_membership_id" to "in.($first,$second)")
                    .body<List<PartyMembershipSettingResponse>>().map { it.partyMembershipId } shouldContainExactlyInAnyOrder
                    listOf(first, second)
            }
        }

        test("an organisation cannot list settings, because the view has no grant for its role") {
            val org = seed { insertActor(TestPartyRole.ORG) }

            api.get(PATH, org.token()).status shouldBe HttpStatusCode.Forbidden
        }

        test("an entity that has not assumed a party cannot list settings") {
            val entity = seed { insertEntityActor() }

            api.get(PATH, entity.token()).status shouldBe HttpStatusCode.Forbidden
        }

        test("an anonymous caller cannot list settings") {
            api.get(PATH, token = null).status shouldBe HttpStatusCode.Unauthorized
        }
    })
