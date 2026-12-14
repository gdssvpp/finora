package com.finora.card;

import java.util.List;
import java.util.UUID;
import org.springframework.data.repository.CrudRepository;

public interface PersonalCardRepository extends CrudRepository<PersonalCard, UUID> {

    List<PersonalCard> findByOwnerUserIdAndStatusNotOrderByCreatedAtAsc(UUID ownerUserId, PersonalCardStatus status);
}