package in.fura.goalie.management.DTO.responseDto;

import in.fura.goalie.management.entity.Organisation;
import in.fura.goalie.management.entity.OrganizationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class OraganisationResponse {
    private Long id;
    private String name;
    private String slug;
    private OrganizationStatus  organizationStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updateAt;

    public static OraganisationResponse from(Organisation organisation) {
        return new OraganisationResponse(
                organisation.getId(),organisation.getName(),
                organisation.getSlug(),organisation.getStatus(),
                organisation.getCreatedAt(),organisation.getUpdatedAt()
        );
    }

}
