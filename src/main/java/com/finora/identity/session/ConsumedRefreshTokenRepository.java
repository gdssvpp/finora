package com.finora.identity.session;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface ConsumedRefreshTokenRepository extends CrudRepository<ConsumedRefreshToken, String> {

    Optional<ConsumedRefreshToken> findByTokenHash(String tokenHash);
}