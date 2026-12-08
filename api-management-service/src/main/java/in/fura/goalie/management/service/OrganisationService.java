package in.fura.goalie.management.service;

import in.fura.goalie.management.DTO.requestDto.OrganisationRequest;
import in.fura.goalie.management.DTO.requestDto.OrganizationStatusRequest;
import in.fura.goalie.management.DTO.requestDto.TenantAdminRequest;
import in.fura.goalie.management.DTO.requestDto.TenantOrganisationRequest;
import in.fura.goalie.management.DTO.responseDto.OraganisationResponse;
import in.fura.goalie.management.DTO.responseDto.TenantAdminResponse;
import in.fura.goalie.management.Exception.ApiException;
import in.fura.goalie.management.entity.ManagementUser;
import in.fura.goalie.management.entity.Organisation;
import in.fura.goalie.management.entity.OrganizationStatus;
import in.fura.goalie.management.entity.Role;
import in.fura.goalie.management.event.GatewayConfigurationEventService;
import in.fura.goalie.management.repo.ManagementUserRepo;
import in.fura.goalie.management.repo.OrganizationRepo;
import in.fura.goalie.management.repo.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrganisationService {

    private final OrganizationRepo organizationRepo;
    private final ManagementUserRepo managementUserRepo;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantContext tenantContext;
    private final AuditService auditService;
    private GatewayConfigurationEventService configurationEventService;

    public OrganisationService(OrganizationRepo organizationRepo,
                               ManagementUserRepo managementUserRepo,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder,
                               TenantContext tenantContext,
                               AuditService auditService) {
        this.organizationRepo = organizationRepo;
        this.managementUserRepo = managementUserRepo;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tenantContext = tenantContext;
        this.auditService = auditService;
        this.configurationEventService = configurationEventService;
    }


    @Transactional
    public OraganisationResponse create(@Valid OrganisationRequest request) {
        long startedAt = System.nanoTime();

        checkUnique(request.getName(), request.getSlug(), null);

        Organisation organization = new Organisation();
        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        organizationRepo.save(organization);

        auditService.record(organization, "CREATE_ORGANIZATION", "ORGANIZATION",
                organization.getId().toString(), startedAt,
                "Organization created in PENDING status");

        return OraganisationResponse.from(organization);
    }


    private void checkUnique(String name, String slug, Long currentId) {

        if (organizationRepo.existsByNameIgnoreCase(name)) {
            Organisation current = currentId == null ?
                    null : organizationRepo.findById(currentId).orElse(null);

            if (current == null || !current.getName().equalsIgnoreCase(name)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
            }
        }

        if (organizationRepo.existsBySlugIgnoreCase(slug)) {
            Organisation current = currentId == null ?
                    null : organizationRepo.findById(currentId).orElse(null);

            if (current == null || !current.getSlug().equalsIgnoreCase(slug)) {
                throw new ApiException(HttpStatus.CONFLICT, "Organization slug already exists");
            }
        }
    }

    @Transactional(readOnly = true)
    public List<OraganisationResponse> findAll() {
        List<OraganisationResponse> responses = new ArrayList<>();

        for (Organisation org : organizationRepo.findAllByStatusNot(OrganizationStatus.DELETED)) {
            responses.add(OraganisationResponse.from(org));
        }

        return responses;
    }


    @Transactional(readOnly = true)
    public OraganisationResponse findById(Long id) {
        return OraganisationResponse.from(getOrganization(id));
    }

    @Transactional
    public OraganisationResponse update(Long id, OrganisationRequest request) {
        long startedAt = System.nanoTime();

        Organisation organization = getOrganization(id);

        checkUnique(request.getName(), request.getSlug(), id);

        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization, "UPDATE_ORGANIZATION",
                "ORGANIZATION", id.toString(), startedAt,
                "Organization name and slug updated");

        configurationEventService.publish("ORGANIZATION_UPDATED",
                organization.getId(), null, null);

        return OraganisationResponse.from(organization);
    }

    private Organisation getOrganization(Long id) {
        return organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));
    }

    @Transactional
    public OraganisationResponse changeStatus(Long id, OrganizationStatusRequest request) {

        long startedAt = System.nanoTime();
        Organisation organization = getOrganization(id);

        if (request.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Use DELETE to soft-delete an organization");
        }

        organization.setStatus(request.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization, "CHANGE_ORGANIZATION_STATUS",
                "ORGANIZATION", id.toString(), startedAt,
                "Status changed to " + request.getStatus());
        configurationEventService.publish("ORGANIZATION_" + request.getStatus(),
                organization.getId(), null, null);

        return OraganisationResponse.from(organization);
    }

    @Transactional
    public void delete(Long id) {
        long startedAt = System.nanoTime();

        Organisation organization = getOrganization(id);

        organization.setStatus(OrganizationStatus.DELETED);
        organization.setDeletedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization, "DELETE_ORGANIZATION",
                "ORGANIZATION", id.toString(), startedAt,
                "Organization soft-deleted");

        configurationEventService.publish("ORGANIZATION_DELETED",
                organization.getId(), null, null);
    }

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();

        Organisation organization = getOrganization(organizationId);

        if (managementUserRepo.findByOrganisation_Id(organizationId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This organization already has a tenant administrator");
        }

        if (managementUserRepo.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "TENANT_ADMIN role is missing"));

        ManagementUser user = new ManagementUser();
        user.setOrganisation(organization);
        user.setRole(role);
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        managementUserRepo.save(user);

        auditService.record(organization, "CREATE_TENANT_ADMIN",
                "MANAGEMENT_USER", user.getId().toString(),
                startedAt, "Tenant administrator created");

        return TenantAdminResponse.from(user);
    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        return TenantAdminResponse.from(getTenantAdminEntity(organizationId));
    }

    private ManagementUser getTenantAdminEntity(Long organizationId) {
        getOrganization(organizationId);

        return managementUserRepo.findByOrganisation_Id(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant administrator not found"));
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest request) {
        long startedAt = System.nanoTime();

        ManagementUser user = getTenantAdminEntity(organizationId);

        if (!user.getUsername().equals(request.getUsername())
                && managementUserRepo.existsByUsername(request.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        user.setUpdatedAt(LocalDateTime.now());

        auditService.record(user.getOrganisation(), "UPDATE_TENANT_ADMIN",
                "MANAGEMENT_USER", user.getId().toString(),
                startedAt, "Tenant administrator updated");

        return TenantAdminResponse.from(user);
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();

        ManagementUser user = getTenantAdminEntity(organizationId);

        auditService.record(user.getOrganisation(), "DELETE_TENANT_ADMIN",
                "MANAGEMENT_USER", user.getId().toString(),
                startedAt, "Tenant administrator deleted");

        managementUserRepo.delete(user);
    }

    @Transactional
    public OraganisationResponse getOwnOrganisation() {
        return OraganisationResponse.from(tenantContext.getOrganisation());
    }


    @Transactional
    public OraganisationResponse updateOwnOrganization(TenantOrganisationRequest request) {
        long startedAt = System.nanoTime();

        Organisation organization = tenantContext.getOrganisation();

        if (!organization.getName().equalsIgnoreCase(request.getName())
                && organizationRepo.existsByNameIgnoreCase(request.getName())) {
            throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
        }

        organization.setName(request.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization, "UPDATE_OWN_ORGANIZATION",
                "ORGANIZATION", organization.getId().toString(), startedAt,
                "Tenant updated its organization name");

        return OraganisationResponse.from(organization);
    }
}