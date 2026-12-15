package no.elhub.flex.api.model.dto.generated.models

import kotlin.String
import kotlin.collections.Map
import kotlinx.serialization.SerialName

public enum class SpgpaApplicationDetailsMfrrSectionRampingCapability(
  public val `value`: String,
) {
  @SerialName("always")
  ALWAYS("always"),
  @SerialName("partial")
  PARTIAL("partial"),
  @SerialName("never")
  NEVER("never"),
  ;

  override fun toString(): String = value

  public companion object {
    private val mapping: Map<String, SpgpaApplicationDetailsMfrrSectionRampingCapability> =
        entries.associateBy(SpgpaApplicationDetailsMfrrSectionRampingCapability::value)

    public fun fromValue(`value`: String): SpgpaApplicationDetailsMfrrSectionRampingCapability? =
        mapping[value]
  }
}
