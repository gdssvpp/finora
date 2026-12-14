package com.finora.identity.session;

import org.springframework.data.repository.CrudRepository;

public interface LoginFailureCounterRepository extends CrudRepository<LoginFailureCounter, String> {}