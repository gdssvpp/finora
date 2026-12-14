package com.finora.household;

import com.finora.identity.UserPlan;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanCatalogRepository extends JpaRepository<PlanCatalog, UserPlan> {

    Optional<PlanCatalog> findByCode(UserPlan code);
}