package br.com.tmvinicius.home.hub.domain.port.out.auth;

import br.com.tmvinicius.home.hub.domain.model.user.Email;

public interface LoginAttemptLimiter {

    boolean isBlocked(Email email);

    void registerFailure(Email email);

    void reset(Email email);

}
