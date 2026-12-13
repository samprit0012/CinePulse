package com.cinepulse.web.api;

import com.cinepulse.web.api.ApiDtos.AccountStatusRequest;
import com.cinepulse.web.api.ApiDtos.AdminAccountView;
import com.cinepulse.web.api.ApiDtos.AdminMovieView;
import com.cinepulse.web.api.ApiDtos.MovieRequest;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.AccountRole;
import com.cinepulse.web.repository.AccountRepository;
import com.cinepulse.web.repository.MovieRepository;
import com.cinepulse.web.service.MovieService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AccountRepository accounts;
    private final MovieRepository movies;
    private final MovieService movieService;

    public AdminController(AccountRepository accounts, MovieRepository movies, MovieService movieService) {
        this.accounts = accounts;
        this.movies = movies;
        this.movieService = movieService;
    }

    @GetMapping("/stats")
    Map<String, Long> stats() {
        return Map.of(
                "users", accounts.countByRole(AccountRole.USER),
                "activeUsers", accounts.countByRoleAndEnabledTrue(AccountRole.USER),
                "movies", movies.countByActiveTrue(),
                "premiumMovies", movies.countByActiveTrueAndPremiumTrue());
    }

    @GetMapping("/users")
    List<AdminAccountView> users() {
        return accounts.findAllByRoleOrderByCreatedAtDesc(AccountRole.USER).stream()
                .map(AuthController::toAdminView)
                .toList();
    }

    @PatchMapping("/users/{id}/status")
    @Transactional
    AdminAccountView updateUserStatus(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody AccountStatusRequest request) {
        Account actor = AuthController.accountFor(authentication);
        Account target = accounts.findById(id)
                .filter(account -> account.getRole() == AccountRole.USER)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User account not found."));
        if (actor.getId().equals(target.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot disable your own account.");
        }
        target.setEnabled(request.enabled());
        return AuthController.toAdminView(target);
    }

    @GetMapping("/movies")
    List<AdminMovieView> movies() {
        return movieService.listForAdmin();
    }

    @PostMapping("/movies")
    AdminMovieView createMovie(@Valid @RequestBody MovieRequest request) {
        return movieService.create(request);
    }

    @PutMapping("/movies/{id}")
    AdminMovieView updateMovie(@PathVariable String id, @Valid @RequestBody MovieRequest request) {
        return movieService.update(id, request);
    }

    @DeleteMapping("/movies/{id}")
    Map<String, String> deleteMovie(@PathVariable String id) {
        movieService.delete(id);
        return Map.of("message", "Movie removed.");
    }
}
