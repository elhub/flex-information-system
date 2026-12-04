package no.elhub.flex.api.model.dto.generated.models

import kotlin.String
import kotlin.collections.Map
import kotlinx.serialization.SerialName

/**
 * The type of the business identifier.
 */
public enum class ServiceProvidingGroupBusinessIdType(
  public val `value`: String,
) {
  @SerialName("nno_ro")
  NNO_RO("nno_ro"),
  ;

  override fun toString(): String = value

  public companion object {
    private val mapping: Map<String, ServiceProvidingGroupBusinessIdType> =
        entries.associateBy(ServiceProvidingGroupBusinessIdType::value)

    public fun fromValue(`value`: String): ServiceProvidingGroupBusinessIdType? = mapping[value]
  }
}
