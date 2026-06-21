package com.cycrilabs.vuestra.nexus.core.infrastructure.cache.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "caches",
        indexes = @Index(name = "pid_index", columnList = "checksum", unique = true))
@NamedQuery(name = CacheItem.FIND_BY_CHECKSUM,
        query = "SELECT c FROM CacheItem c WHERE c.checksum = :" + CacheItem.COLUMN_CHECKSUM)
public class CacheItem extends BaseEntity {
    public static final String FIND_BY_CHECKSUM = "CacheItem.findByChecksum";

    public static final String COLUMN_CHECKSUM = "checksum";

    private String checksum;
    @Lob
    private byte[] data;
}
