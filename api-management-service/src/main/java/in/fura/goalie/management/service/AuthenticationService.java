package in.fura.goalie.management.service;

import in.fura.goalie.management.DTO.requestDto.LoginRequest;
import in.fura.goalie.management.DTO.responseDto.LoginResponse;
import in.fura.goalie.management.Exception.ApiException;
import in.fura.goalie.management.entity.ManagementUser;
import in.fura.goalie.management.entity.OrganizationStatus;
import in.fura.goalie.management.repo.ManagementUserRepo;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;


@Service
public class AuthenticationService {

     private final ManagementUserRepo managementUserRepo;
     private final PasswordEncoder passwordEncoder;
     private final JwtEncoder jwtEncoder;
     private final long expirationSeconds;

     public AuthenticationService(ManagementUserRepo managementUserRepo,
                                  PasswordEncoder passwordEncoder,
                                  JwtEncoder jwtEncoder,
                                  @Value("${security.jwt.expiration-seconds}") long expirationSeconds ) {
         this.managementUserRepo = managementUserRepo;
         this.passwordEncoder = passwordEncoder;
         this.jwtEncoder = jwtEncoder;
         this.expirationSeconds = expirationSeconds;
     }

     @Transactional(readOnly = true)
     public LoginResponse login(@Valid LoginRequest request) {
         System.out.println(passwordEncoder.encode("platform123"));
         System.out.println("========== LOGIN METHOD CALLED ==========");
         System.out.println("NEW PASSWORD HASH: " +
                 passwordEncoder.encode("platform123"));
         ManagementUser managementUser = managementUserRepo.findByUsername(request.getUsername())
                 .orElseThrow(()-> invalidCredentials());
         System.out.println("User found: " + managementUser.getUsername());
         System.out.println("User enabled: " + managementUser.isEnabled());

         System.out.println("Password matches: " +
                 passwordEncoder.matches(
                         request.getPassword(),
                         managementUser.getPasswordHash()
                 )
         );
         if(!managementUser.isEnabled() || !passwordEncoder.matches(request.getPassword(), managementUser.getPasswordHash())) {
             throw invalidCredentials();
         }

         if(managementUser.getOrganisation() != null && managementUser.getOrganisation().getStatus() != OrganizationStatus.ACTIVE){
             throw new ApiException(HttpStatus.FORBIDDEN,"Organisation status is not ACTIVE");
         }

         Instant issuedAt = Instant.now();
         String role = managementUser.getRole().getName();
         Long organizationId = managementUser.getOrganisation()==null ? null: managementUser.getOrganisation().getId();

         JwtClaimsSet.Builder claims =
                 JwtClaimsSet.builder()
                         .issuer("goalie-api-management")
                         .issuedAt(issuedAt)
                         .expiresAt(issuedAt.plusSeconds(expirationSeconds))
                         .subject(managementUser.getUsername())
                         .claim("role",role);

         if(organizationId!=null){
             claims.claim("organizationId",organizationId);
         }

         JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
         String token = jwtEncoder.encode(
                 JwtEncoderParameters.from(header, claims.build())
         ).getTokenValue();


         return new LoginResponse(token, "Bearer",expirationSeconds,role,organizationId);



     }

     private RuntimeException invalidCredentials() {
         return new ApiException(HttpStatus.UNAUTHORIZED,"Invalid username or password");
     }
}
