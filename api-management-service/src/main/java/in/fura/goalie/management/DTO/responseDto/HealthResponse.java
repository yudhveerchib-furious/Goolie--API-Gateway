package in.fura.goalie.management.DTO.responseDto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class HealthResponse {

    private String serviceStatus;

    private String dbStatus;

    private LocalDateTime timeStamp;

}
