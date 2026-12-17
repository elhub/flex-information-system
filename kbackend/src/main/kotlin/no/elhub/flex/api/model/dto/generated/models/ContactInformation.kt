package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Contact details of a person. At least one of the fields must be given.
 */
@Serializable
public data class ContactInformation(
  @SerialName("name")
  @get:Size(
    min = 1,
    max = 256,
  )
  public val name: String? = null,
  @SerialName("organization")
  @get:Size(
    min = 1,
    max = 256,
  )
  public val organization: String? = null,
  @SerialName("email")
  @get:Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+${'$'}")
  @get:Size(max = 320)
  public val email: String? = null,
  /**
   * Phone number without spaces. Norwegian numbers can be given with or without +47, other numbers
   * must start with + and the country code.
   */
  @SerialName("phone_number")
  @get:Pattern(regexp = "^((\\+47)?(0\\d{4}|[2-9]\\d{7})|\\+(?!47)[1-9]\\d{2,14})${'$'}")
  public val phoneNumber: String? = null,
)
