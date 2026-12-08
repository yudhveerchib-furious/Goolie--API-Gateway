package in.fura.goalie.management.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
@Getter
@AllArgsConstructor
public class GatewayConfigurationChangeEvent {
    //eventId, event-type

    private String eventId;
    private String eventType;
    private String changeType;
    private Long organisationId;
    private String routeId;
    private Long configurationVersion;
    private LocalDateTime occurredAt;

}