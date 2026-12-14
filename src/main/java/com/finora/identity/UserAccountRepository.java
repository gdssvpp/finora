package com.finora.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.CrudRepository;

public interface UserAccountRepository extends CrudRepository<UserAccount, UUID> {

    boolean existsByEmailNormalized(String emailNormalized);

    Optional<UserAccount> findByEmailNormalized(String emailNormalized);
}