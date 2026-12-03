package in.fura.goalie.management.controller;


import in.fura.goalie.management.DTO.requestDto.OrganisationRequest;
import in.fura.goalie.management.DTO.requestDto.OrganizationStatusRequest;
import in.fura.goalie.management.DTO.requestDto.TenantAdminRequest;
import in.fura.goalie.management.DTO.responseDto.OraganisationResponse;
import in.fura.goalie.management.DTO.responseDto.TenantAdminResponse;
import in.fura.goalie.management.entity.Organisation;
import in.fura.goalie.management.service.OrganisationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganisationController {
    OrganisationService organisationService;

    public PlatformOrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    //CRUD ON ORGANIZATIONS & TENANT ADMIN
    @PostMapping
    public ResponseEntity<OraganisationResponse> create(
            @Valid @RequestBody OrganisationRequest request
            ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organisationService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<OraganisationResponse>> findAll() {
        return ResponseEntity.ok(organisationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OraganisationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(organisationService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OraganisationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody OrganisationRequest request) {

        return ResponseEntity.ok(organisationService.update(id, request));
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<OraganisationResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationStatusRequest request) {

        return ResponseEntity.ok(organisationService.changeStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organisationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // CRUD --> Tenant Admins
    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(
            @PathVariable Long organizationId,
            @Valid @RequestBody TenantAdminRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(organisationService.createTenantAdmin(organizationId, request));
    }

    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(
            @PathVariable Long organizationId) {

        return ResponseEntity.ok(organisationService.getTenantAdmin(organizationId));
    }

    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(
            @PathVariable Long organizationId,
            @Valid @RequestBody TenantAdminRequest request) {

        return ResponseEntity.ok(
                organisationService.updateTenantAdmin(organizationId, request));
    }

    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void> deleteTenantAdmin(
            @PathVariable Long organizationId) {

        organisationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();
    }
}
