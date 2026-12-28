package com.nova.banking.auth.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.nova.banking.auth.controller.AuthController;
import com.nova.banking.auth.dto.RegisterRequest;
import com.nova.banking.auth.service.AuthServiceImpl;

class SecurityConfigTest {

	private AnnotationConfigWebApplicationContext context;
	private MockMvc mvc;
	private AuthServiceImpl authService;

	@BeforeEach
	void setUp() {
		context = new AnnotationConfigWebApplicationContext();
		context.setServletContext(new MockServletContext());
		context.register(TestConfiguration.class);
		context.refresh();
		authService = context.getBean(AuthServiceImpl.class);
		mvc = MockMvcBuilders.webAppContextSetup(context)
				.addFilters(context.getBean(FilterChainProxy.class)).build();
	}

	@AfterEach
	void tearDown() {
		context.close();
	}

	@Test
	void registrationIsPublicAndDoesNotRequireCsrfToken() throws Exception {
		when(authService.register(any(RegisterRequest.class))).thenReturn(42L);

		mvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Test Customer","email":"customer@example.com","password":"test-password"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.userId").value(42));

		verify(authService).register(new RegisterRequest("Test Customer", "customer@example.com", "test-password"));
	}

	@Test
	void protectedEndpointRejectsAnonymousRequests() throws Exception {
		mvc.perform(get("/api/auth/sessions")).andExpect(status().isForbidden());
		verifyNoInteractions(authService);
	}

	@Configuration(proxyBeanMethods = false)
	@EnableWebMvc
	@Import({SecurityConfig.class, AuthController.class})
	static class TestConfiguration {
		@Bean
		AuthServiceImpl authService() {
			return mock(AuthServiceImpl.class);
		}
	}
}