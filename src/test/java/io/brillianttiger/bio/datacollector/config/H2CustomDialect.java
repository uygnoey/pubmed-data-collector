package io.brillianttiger.bio.datacollector.config;

import org.hibernate.dialect.H2Dialect;
import org.hibernate.dialect.identity.H2IdentityColumnSupport;
import org.hibernate.dialect.identity.IdentityColumnSupport;

/**
 * H2 Custom Dialect for Testing
 * KR: RETURNING 절을 비활성화한 H2 Dialect
 * EN: H2 Dialect with RETURNING clause disabled
 */
public class H2CustomDialect extends H2Dialect {

    @Override
    public IdentityColumnSupport getIdentityColumnSupport() {
        return new H2IdentityColumnSupport() {
            @Override
            public boolean supportsInsertSelectIdentity() {
                return false;
            }
        };
    }

    @Override
    public boolean supportsInsertReturning() {
        return false;
    }

    @Override
    public boolean supportsInsertReturningGeneratedKeys() {
        return false;
    }
}
