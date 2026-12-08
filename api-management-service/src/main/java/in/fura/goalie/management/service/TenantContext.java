package in.fura.goalie.management.service;

import in.fura.goalie.management.Exception.ApiException;
import in.fura.goalie.management.entity.Organisation;
import in.fura.goalie.management.entity.OrganizationStatus;
import in.fura.goalie.management.repo.OrganizationRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {


    private final OrganizationRepo organizationRepo;

    public TenantContext(OrganizationRepo organizationRepo) {
        this.organizationRepo = organizationRepo;
    }


    public Organisation getOrganisation() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(!(authentication instanceof JwtAuthenticationToken)) {
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant Identity is missing");
        }

        Long organisationId = ((JwtAuthenticationToken) authentication).getToken()
                .getClaim("organizationId");

        if(organisationId==null){
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant Identity is missing");
        }

        Organisation organisation = organizationRepo.findById(organisationId)
                .orElseThrow(()-> new ApiException(HttpStatus.FORBIDDEN,"Tenant Identity is missing"));

        if(organisation.getStatus() != OrganizationStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant Identity is missing");
        }
        return organisation;
    }
}