package in.fura.goalie.management.controller;


import in.fura.goalie.management.DTO.requestDto.TenantOrganisationRequest;
import in.fura.goalie.management.DTO.responseDto.OraganisationResponse;
import in.fura.goalie.management.service.OrganisationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/tenant/organization")
public class TenantOrganisationController {
    private final OrganisationService organisationService;

    public TenantOrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    //1.get its own org
    @GetMapping
    public ResponseEntity<OraganisationResponse> getOwnOrganisation() {
        return ResponseEntity.ok(organisationService.getOwnOrganisation());
    }

    //2.
    @PutMapping
    public ResponseEntity<OraganisationResponse> updateOwnOrganisation(
            @Valid @RequestBody TenantOrganisationRequest request
    ) {
        return ResponseEntity.ok(organisationService.updateOwnOrganization(request));
    }


}
