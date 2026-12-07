/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.authenticate.oidc.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.time.Instant;
import java.util.Date;
import java.util.List;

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
import org.junit.BeforeClass;
import org.junit.Test;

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
