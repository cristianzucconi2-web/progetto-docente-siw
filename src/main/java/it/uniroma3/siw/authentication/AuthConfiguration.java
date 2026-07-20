package it.uniroma3.siw.authentication;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static it.uniroma3.siw.model.Credentials.ADMIN_ROLE;
import static it.uniroma3.siw.model.Credentials.DEFAULT_ROLE;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class AuthConfiguration {

	@Autowired
	private DataSource dataSource;

	// Configura il meccanismo di autenticazione usando il database
	@Autowired
	public void configureGlobal(
			org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder auth)
			throws Exception {
		auth.jdbcAuthentication().dataSource(dataSource)
				.authoritiesByUsernameQuery("SELECT username, role from credentials WHERE username=?")
				.usersByUsernameQuery("SELECT username, password, 1 as enabled FROM credentials WHERE username=?");
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	protected SecurityFilterChain configure(final HttpSecurity httpSecurity) throws Exception {
		httpSecurity.csrf(withDefaults()).cors(cors -> cors.disable()).authorizeHttpRequests(requests -> requests
				.requestMatchers("/css/**", "/images/**", "/js/**").permitAll()
				// Funzionalità pubbliche accessibili a tutti
				// Permetti la GET per vedere la pagina e la POST per inviare il form
				.requestMatchers("/", "/index", "/login", "/register", "/logout", "/tornei", "/tornei/**",
		                 "/torneo/**", "/squadra/**", "/squadre", "/partita/**", "/partite",
		                 "/giocatori", "/giocatore/**", "/api/**").permitAll() // <--- AGGIUNTE QUI
				.requestMatchers(HttpMethod.POST, "/login", "/register").permitAll()

				// Funzionalità riservate all'amministratore
				.requestMatchers("/admin/**").hasAuthority(ADMIN_ROLE)

				// Funzionalità per utenti registrati (es. commenti)
				.requestMatchers(HttpMethod.POST, "/commento/**","/partita/*/commento").hasAnyAuthority(ADMIN_ROLE, DEFAULT_ROLE)
				
				.requestMatchers("/commento/modifica/**").hasAnyAuthority(ADMIN_ROLE, DEFAULT_ROLE)
				

				// Tutte le altre pagine richiedono autenticazione [
				.anyRequest().authenticated())
				.formLogin(login -> login.loginPage("/login").permitAll().defaultSuccessUrl("/success", true)
						.failureUrl("/login?error=true"))
				.logout(logout -> logout.logoutUrl("/logout") // Spring Security gestisce automaticamente il matcher
																// internamente
						.logoutSuccessUrl("/").invalidateHttpSession(true).deleteCookies("JSESSIONID")
						.clearAuthentication(true).permitAll())
				.exceptionHandling(
						exception -> exception.accessDeniedHandler((request, response, accessDeniedException) -> {
							response.sendRedirect("/login");
						}));
		return httpSecurity.build();
	}
}