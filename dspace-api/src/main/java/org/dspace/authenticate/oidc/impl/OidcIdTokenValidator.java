/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.authenticate.oidc.impl;

import java.text.ParseException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.BadJWTException;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.apache.commons.lang3.StringUtils;

/** Validates the ID token received from the configured OIDC token endpoint. */
final class OidcIdTokenValidator {
    private OidcIdTokenValidator() {
    }

    static Map<String, Object> validate(String token, String issuer, String clientId, JWKSource<SecurityContext> keys)
        throws BadJOSEException, JOSEException, ParseException {
        if (StringUtils.isAnyBlank(token, issuer, clientId)) {
            throw new BadJWTException("Missing ID token or OIDC provider configuration");
        }
        DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
        processor.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, keys));
        JWTClaimsSet expected = new JWTClaimsSet.Builder().issuer(issuer).build();
        processor.setJWTClaimsSetVerifier(new DefaultJWTClaimsVerifier<>(expected, Set.of("sub", "aud", "exp", "iat")));
        JWTClaimsSet claims = processor.process(token, null);
        if (!List.of(clientId).equals(claims.getAudience()) || StringUtils.isBlank(claims.getSubject())
                || claims.getIssueTime().toInstant().isAfter(Instant.now().plusSeconds(60))
                || (claims.getClaim("azp") != null && !clientId.equals(claims.getClaim("azp")))) {
            throw new BadJWTException("Invalid ID token identity claims");
        }
        if (claims.getClaim("email_verified") != null && !Boolean.TRUE.equals(claims.getClaim("email_verified"))) {
            throw new BadJWTException("The provider has marked the email as unverified");
        }
        return claims.getClaims();
    }
}
