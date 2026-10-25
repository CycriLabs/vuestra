package com.cycrilabs.vuestra.accounting.core.securityicons.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Icon of a security read from an icon provider; a security has at most one, which is replaced
 * when it is refreshed. Without {@link #content}, the provider had no icon for the security.
 */
@Getter
@Setter
@Entity
@Table(name = "security_icons", uniqueConstraints = @UniqueConstraint(
        name = "uk_security_icons_security", columnNames = "security_id"))
@NamedQuery(name = SecurityIcon.FIND_BY_SECURITY,
        query = "SELECT i FROM SecurityIcon i WHERE i.security.id = :securityId")
@NamedQuery(name = SecurityIcon.FIND_AVAILABILITY_BY_SECURITIES, query = """
        SELECT i.security.id, CASE WHEN i.mediaType IS NULL THEN FALSE ELSE TRUE END
        FROM SecurityIcon i
        WHERE i.security.id IN :securityIds""")
@NamedQuery(name = SecurityIcon.DELETE_BY_SECURITY,
        query = "DELETE FROM SecurityIcon i WHERE i.security = :security")
public class SecurityIcon extends BaseEntity {
    public static final String FIND_BY_SECURITY = "SecurityIcon.findBySecurity";
    public static final String FIND_AVAILABILITY_BY_SECURITIES =
            "SecurityIcon.findAvailabilityBySecurities";
    public static final String DELETE_BY_SECURITY = "SecurityIcon.deleteBySecurity";

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_security_icons_security"))
    private Security security;
    /**
     * Id of the provider the icon was read from.
     */
    @NotNull
    private String provider;
    /**
     * Media type of the {@link #content}, e.g. {@code image/png}; {@code null} without icon.
     */
    private String mediaType;
    /**
     * The image; {@code null} if the provider has no icon for the security.
     */
    private byte[] content;
    @NotNull
    private Instant retrievedAt;
}
