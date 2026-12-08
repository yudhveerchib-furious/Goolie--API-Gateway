package in.fura.goalie.management.DTO.requestDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TenantOrganisationRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

}
