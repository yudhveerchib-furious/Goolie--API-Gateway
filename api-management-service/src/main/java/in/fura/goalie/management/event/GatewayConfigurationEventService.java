package in.fura.goalie.management.event;


import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class GatewayConfigurationEventService {

    private final ApplicationEventPublisher eventPublisher;

    public GatewayConfigurationEventService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publish(String changeType,Long organisationId,String routeId,Long configurationVersion) {
        eventPublisher.publishEvent(new GatewayConfigurationChangeEvent(
                UUID.randomUUID().toString(), "GATEWAY_CONFIGURATION_CHANGED", changeType,
                organisationId, routeId, configurationVersion, LocalDateTime.now()));
    }
}
