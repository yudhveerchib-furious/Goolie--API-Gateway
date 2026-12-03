package in.fura.goalie.management.repo;

import in.fura.goalie.management.entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ManagementUserRepo extends JpaRepository<ManagementUser, Long> {

    Optional<ManagementUser> findByUsername(String username);

    Optional<ManagementUser> findByOrganisation_Id(Long organizationId);
    boolean existsByUsername(String username);

}
