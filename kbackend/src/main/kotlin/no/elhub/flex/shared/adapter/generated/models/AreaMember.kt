package no.elhub.flex.shared.adapter.generated.models

import java.util.UUID
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class AreaMember(
  @Contextual
  @SerialName("area_mrid")
  public val areaMrid: UUID,
  @Contextual
  @SerialName("substation_cluster_mrid")
  public val substationClusterMrid: UUID,
  @Contextual
  @SerialName("line_mrid")
  public val lineMrid: UUID? = null,
)
