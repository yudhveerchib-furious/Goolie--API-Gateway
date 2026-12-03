package in.fura.goalie.management.DTO.requestDto;

import in.fura.goalie.management.entity.OrganizationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrganizationStatusRequest {


    @NotNull
    private OrganizationStatus status;

}
