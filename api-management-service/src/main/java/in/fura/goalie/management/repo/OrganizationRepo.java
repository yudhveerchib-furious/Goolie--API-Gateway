package in.fura.goalie.management.repo;

import in.fura.goalie.management.entity.Organisation;
import in.fura.goalie.management.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrganizationRepo extends JpaRepository<Organisation, Long> {


    boolean existsByNameIgnoreCase(String name);

    boolean existsBySlugIgnoreCase(String slug);

    List<Organisation> findAllByStatusNot(OrganizationStatus organizationStatus);


    Optional<Organisation> findByIdAndStatusNot(Long id, OrganizationStatus organizationStatus);
}
