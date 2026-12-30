package world.betterserver.server.controller.auth;


import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import world.betterserver.server.model.dto.request.auth.*;
import world.betterserver.server.model.dto.response.auth.CurrentUserResponse;
import world.betterserver.server.model.dto.response.auth.LoginResponse;
import world.betterserver.server.model.dto.response.auth.UserSummary;
import world.betterserver.server.model.entity.user.Permission;
import world.betterserver.server.model.entity.user.User;
import world.betterserver.server.model.entity.user.UserRepository;
import world.betterserver.server.service.discord.OAuth.DiscordOAuthService;
import world.betterserver.server.service.discord.ticket.DiscordTicketService;
import world.betterserver.server.service.google.GoogleAuthenticationService;
import world.betterserver.server.service.jwt.JwtService;
import world.betterserver.server.service.nofitication.NotificationServiceImpl;
import world.betterserver.server.service.profilePicture.ProfilePictureService;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthControllerTemplate {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final NotificationServiceImpl notifier;
    private final ProfilePictureService profilePictureService;
    private final DiscordOAuthService discordOAuthService;
    private final DiscordTicketService discordTicketService;
    private final GoogleAuthenticationService googleAuthenticationService;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    @Value("${jwt.cookie.secure:true}")
    private boolean cookieSecure;

    @Value("${client.vite.url}")
    private String viteURL;

    @Override
    public ResponseEntity<?> checkAuth() {
        //an unauthorised user won't make it this far
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> register(@Valid RegisterRequest request, MultipartFile profilePicture) {

        //make sure the user has a valid discord ticket
        if (!this.discordTicketService.isValid(request.discordTicket())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Discord verification is missing or has expired. Please verify with Discord again.");
        }

        //make sure the username does not already exist
        if (this.userRepository.existsByUsername(request.username())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username already taken");
        }

        //create the account
        try {
            String filename = this.profilePictureService.store(request.username(), profilePicture);
            String passwordHash = this.encoder.encode(request.password());
            User user = new User(request.username(), passwordHash, filename);
            this.userRepository.save(user);

            this.notifier.notifyDiscord("A new user account was created with username '" + user.getUsername() + "'.");
            return ResponseEntity.ok().build();
        }
        catch (IOException e) {
            System.err.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to save profile picture");
        }
    }

    @Override
    public ResponseEntity<LoginResponse> login(AccountRequest request) {
        try {
            Authentication auth = this.authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
            return this.generateTokenFromAuth(auth);
        }
        catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
    }

    @Override
    public ResponseEntity<CurrentUserResponse> getCurrentUser(Authentication auth) {
        Set<Permission> permissions = auth.getAuthorities().stream()
                .map(a -> Permission.valueOf(a.getAuthority()))
                .collect(Collectors.toSet());
        return ResponseEntity.ok(new CurrentUserResponse(auth.getName(), permissions));
    }

    @Override
    public ResponseEntity<String> discordCallback(String code) {
        boolean verified;
        String ticket = null;

        try {
            String accessToken = this.discordOAuthService.exchangeCodeForAccessToken(code);
            verified = this.discordOAuthService.isGuildMember(accessToken);
            if (verified) ticket = this.discordTicketService.issueTicket();
        }
        catch (Exception e) {
            System.err.println("Discord verification failed: " + e.getMessage());
            verified = false;
        }

        //tiny page that reports the result back to the popup's opener, then closes itself
        String html = """
                <!DOCTYPE html>
                <html>
                <body>
                <script>
                  if (window.opener) {
                    window.opener.postMessage(
                      { source: "betterServerDiscordAuth", success: %s, ticket: %s },
                      "%s"
                    );
                  }
                  window.close();
                </script>
                <p>%s You can close this window.</p>
                </body>
                </html>
                """.formatted(
                verified,
                verified ? "\"" + ticket + "\"" : "null",
                this.viteURL,
                verified ? "Discord membership verified!" : "Could not verify your Discord membership."
        );
        return ResponseEntity.ok().body(html);
    }

    @Override
    public ResponseEntity<?> googleLogin(@NonNull GoogleLoginRequest request) {

        //see if this is an existing user
        boolean existingUser = this.googleAuthenticationService.isExistingGoogleUser(request);
        User user;
        if (!existingUser) {

            //user is new, need to create a new user

            //can only create new users if they are verified with discord
            if (!this.discordTicketService.isValid(request.discordTicket())) {
                return ResponseEntity.badRequest().body("Discord authentication is required");
            }

            //create our user
            try {
                user = this.googleAuthenticationService.createNewGoogleUser(request.idToken());
            }
            catch (RuntimeException e) {
                System.err.println(e.getMessage());
                return ResponseEntity.badRequest().build();
            }
        }
        else {
            String email = this.googleAuthenticationService.extractEmailFromToken(request.idToken());
            user = this.userRepository.findByUsername(email).orElseThrow(
                    () -> new UsernameNotFoundException("Could not find user with name: " + email)
            );
        }

        //we have our user, get them logged in
        try {
            Authentication auth = this.authenticationManager.authenticate(
                    new PreAuthenticatedAuthenticationToken(
                            user,
                            null
                    )
            );
            return this.generateTokenFromAuth(auth);
        }
        catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
    }

    @Override
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("authToken", "")
                .httpOnly(true)
                .secure(this.cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)  //browser will delete the cookie
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    @Override
    public ResponseEntity<?> changePassword(String username, ChangePasswordRequest request) {
        User user = this.userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException("No user found for name: " + username)
        );

        //verify old password is correct
        if (this.encoder.matches(request.oldPassword(), user.getPasswordHash())) {

            //update password
            user.setPasswordHash(this.encoder.encode(request.newPassword()));
            this.userRepository.save(user);
            return ResponseEntity.ok().build();
        }
        else {

            //incorrect old password
            return ResponseEntity.badRequest().body("Old password was incorrect");
        }
    }

    @Override
    public ResponseEntity<?> updateProfilePicture(String username, MultipartFile file) {
        User user = this.userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException("No user found for name: " + username)
        );
        try {
            this.profilePictureService.delete(user.getProfilePictureFileName());
            user.setProfilePictureFileName(this.profilePictureService.store(username, file));
            this.userRepository.save(user);
            return ResponseEntity.ok().build();
        }
        catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        catch (IOException e) {
            System.err.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to save profile picture");
        }
    }

    @Override
    public ResponseEntity<?> getProfilePicture(String username) {
        User user = this.userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException("No user found for name: " + username)
        );
        if (user.getProfilePictureFileName() == null) return ResponseEntity.notFound().build();

        try {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                    .body(this.profilePictureService.load(user.getProfilePictureFileName()));
        }
        catch (MalformedURLException e) {
            System.err.println(e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @Override
    public List<UserSummary> getAllUsers() {
        return this.userRepository.findAll().stream()
                .map(usr -> new UserSummary(usr.getUsername(), usr.getPermission()))
                .sorted(
                        Comparator.comparing(UserSummary::maxPermissionLevel)
                                .reversed() //highest permission level first
                                .thenComparing(UserSummary::username)   //alphabetically as secondary sort
                )
                .toList();
    }

    @Override
    public ResponseEntity<?> changePermissionLevel(String username, ChangePermissionRequest request) {
        User user = this.userRepository.findByUsername(username).orElseThrow(
                () -> new UsernameNotFoundException("No user found for name: " + username)
        );
        Permission oldPermission = user.getPermission();
        Permission newPermission = request.newPermission();
        user.setPermission(newPermission);

        //save & notify discord
        this.userRepository.save(user);
        this.notifier.notifyDiscord("The permissions of user '"
                + username
                + "' were changed from '"
                + oldPermission
                + "' to '"
                + newPermission
                + "'."
        );
        return ResponseEntity.ok().build();
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteAccount(String username) {

        //we already know the user is a dev, and they are not deleting their own account
        long deletedCount = this.userRepository.deleteByUsername(username);
        if (deletedCount == 0) {
            return ResponseEntity.badRequest().body("Could not find an account with name: " + username);
        }
        else return ResponseEntity.ok().build();
    }

    @NonNull
    private ResponseEntity<LoginResponse> generateTokenFromAuth(@NonNull Authentication auth) {
        String token = this.jwtService.generateToken(auth.getName());

        ResponseCookie cookie = ResponseCookie.from("authToken", token)
                .httpOnly(true)
                .secure(this.cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(this.expirationMs / 1000)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new LoginResponse(token));
    }
}
