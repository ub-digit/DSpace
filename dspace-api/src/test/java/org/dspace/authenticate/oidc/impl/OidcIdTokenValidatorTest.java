/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.authenticate.oidc.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.dspace.app.client.DSpaceHttpClientFactory;
import org.dspace.app.client.DSpaceProxyRoutePlanner;
import org.dspace.authenticate.oidc.OidcClientException;
import org.dspace.services.ConfigurationService;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

/** Tests OIDC ID-token signature and claims validation. */
public class OidcIdTokenValidatorTest {
    private static final String ISSUER = "https://idp.example.org";
    private static final String CLIENT = "dspace";
    private static RSAKey key;
    private static ImmutableJWKSet<SecurityContext> keys;

    @BeforeClass
    public static void generateKey() throws Exception {
        key = new RSAKeyGenerator(2048).generate();
        keys = new ImmutableJWKSet<>(new JWKSet(key.toPublicJWK()));
    }

    private JWTClaimsSet.Builder claims() {
        return new JWTClaimsSet.Builder().issuer(ISSUER).audience(CLIENT).subject("user-1")
            .issueTime(new Date()).expirationTime(Date.from(Instant.now().plusSeconds(300)))
            .claim("email", "reader@example.org");
    }

    private String sign(JWTClaimsSet.Builder claims, RSAKey signingKey) throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims.build());
        jwt.sign(new RSASSASigner(signingKey));
        return jwt.serialize();
    }

    @Test
    public void readsSignedClaims() throws Exception {
        assertEquals("reader@example.org",
            OidcIdTokenValidator.validate(sign(claims(), key), ISSUER, CLIENT, keys).get("email"));
    }

    @Test
    public void requestsSigningKeysThroughTheConfiguredProxy() throws Exception {
        try (MockWebServer proxy = new MockWebServer();
             MockedStatic<DSpaceHttpClientFactory> factoryLookup = mockStatic(DSpaceHttpClientFactory.class)) {
            proxy.enqueue(new MockResponse().setResponseCode(403));
            proxy.start();
            ConfigurationService config = mock(ConfigurationService.class);
            when(config.getProperty("authentication-oidc.id-token.issuer")).thenReturn(ISSUER);
            when(config.getProperty("authentication-oidc.client-id")).thenReturn(CLIENT);
            when(config.getProperty("authentication-oidc.id-token.jwks-uri")).thenReturn("https://127.0.0.1:1/keys");
            when(config.getProperty("http.proxy.host")).thenReturn(proxy.getHostName());
            when(config.getProperty("http.proxy.port")).thenReturn(Integer.toString(proxy.getPort()));
            DSpaceHttpClientFactory factory = new DSpaceHttpClientFactory();
            factory.setProxyRoutePlanner(new DSpaceProxyRoutePlanner(config));
            factoryLookup.when(DSpaceHttpClientFactory::getInstance).thenReturn(factory);

            OidcClientImpl client = new OidcClientImpl();
            ReflectionTestUtils.setField(client, "configurationService", config);
            String token = sign(claims(), key);
            assertThrows(OidcClientException.class, () -> client.getIdTokenClaims(token));
            RecordedRequest request = proxy.takeRequest(2, TimeUnit.SECONDS);
            assertNotNull(request);
            assertEquals("CONNECT 127.0.0.1:1 HTTP/1.1", request.getRequestLine());
        }
    }

    @Test
    public void rejectsUnknownSigningKey() throws Exception {
        String token = sign(claims(), new RSAKeyGenerator(2048).generate());
        assertThrows(BadJOSEException.class, () -> OidcIdTokenValidator.validate(token, ISSUER, CLIENT, keys));
    }

    @Test
    public void rejectsInvalidIdentityClaims() throws Exception {
        for (JWTClaimsSet.Builder invalid : List.of(claims().issuer("another-issuer"), claims().audience("other"),
                claims().subject(null), claims().claim("azp", "other"), claims().claim("email_verified", false),
                claims().expirationTime(Date.from(Instant.now().minusSeconds(300))),
                claims().issueTime(Date.from(Instant.now().plusSeconds(300))))) {
            String token = sign(invalid, key);
            assertThrows(BadJOSEException.class, () -> OidcIdTokenValidator.validate(token, ISSUER, CLIENT, keys));
        }
    }
}
