package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Contact details of a technical contact person.
 */
@Serializable
public data class TechnicalContactInformation(
  @SerialName("name")
  @get:NotNull
  @get:Size(
    min = 1,
    max = 256,
  )
  public val name: String,
  @SerialName("organisation")
  @get:NotNull
  @get:Size(
    min = 1,
    max = 256,
  )
  public val organisation: String,
  @SerialName("email")
  @get:NotNull
  @get:Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+${'$'}")
  @get:Size(max = 320)
  public val email: String,
)
