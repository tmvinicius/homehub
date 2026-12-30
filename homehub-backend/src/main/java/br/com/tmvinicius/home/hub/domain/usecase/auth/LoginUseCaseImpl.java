package br.com.tmvinicius.home.hub.domain.usecase.auth;

import br.com.tmvinicius.home.hub.domain.exception.auth.TooManyLoginAttemptsException;
import br.com.tmvinicius.home.hub.domain.exception.user.InvalidUserLoginException;
import br.com.tmvinicius.home.hub.domain.model.auth.LoginResult;
import br.com.tmvinicius.home.hub.domain.model.auth.RefreshToken;
import br.com.tmvinicius.home.hub.domain.model.user.Email;
import br.com.tmvinicius.home.hub.domain.model.user.Password;
import br.com.tmvinicius.home.hub.domain.model.user.User;
import br.com.tmvinicius.home.hub.domain.port.in.auth.LoginUseCase;
import br.com.tmvinicius.home.hub.domain.port.in.auth.RefreshTokenUseCase;
import br.com.tmvinicius.home.hub.domain.port.out.auth.LoginAttemptLimiter;
import br.com.tmvinicius.home.hub.domain.port.out.auth.PasswordEncoder;
import br.com.tmvinicius.home.hub.domain.port.out.auth.TokenProvider;
import br.com.tmvinicius.home.hub.domain.port.out.user.UserRepository;

import java.util.Optional;

public class LoginUseCaseImpl implements LoginUseCase {

    private final UserRepository userRepository;
    private final TokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LoginAttemptLimiter loginAttemptLimiter;

    public LoginUseCaseImpl(UserRepository userRepository, TokenProvider tokenProvider,
                            PasswordEncoder passwordEncoder, RefreshTokenUseCase refreshTokenUseCase,
                            LoginAttemptLimiter loginAttemptLimiter) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.loginAttemptLimiter = loginAttemptLimiter;
    }

    @Override
    public LoginResult userLogin(Email email, Password password) {

        if (loginAttemptLimiter.isBlocked(email)) {
            throw new TooManyLoginAttemptsException("Muitas tentativas. Tente novamente mais tarde.");
        }

        Optional<User> found = userRepository.findByEmail(email);

        if(found.isEmpty()){
            passwordEncoder.verifyAgainstDummy(password);
            loginAttemptLimiter.registerFailure(email);
            throw new InvalidUserLoginException("Credenciais invalidas!");
        }

        User user = found.get();

        if(!passwordEncoder.verify(password,user.getPassword())){
            loginAttemptLimiter.registerFailure(email);
            throw new InvalidUserLoginException("Credenciais invalidas!");
        }

        user.validateUser();
        loginAttemptLimiter.reset(email);

        String accessToken = tokenProvider.generate(user);

        RefreshToken refreshToken = refreshTokenUseCase.createRefreshToken(user.getId());

        return new LoginResult(accessToken, refreshToken.getToken());

    }
}
