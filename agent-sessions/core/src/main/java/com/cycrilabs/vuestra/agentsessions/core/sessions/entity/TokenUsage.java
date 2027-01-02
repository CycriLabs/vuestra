package com.cycrilabs.vuestra.agentsessions.core.sessions.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class TokenUsage {
    @Column(name = "input_tokens")
    private Long input;
    @Column(name = "output_tokens")
    private Long output;
    @Column(name = "cache_read_tokens")
    private Long cacheRead;
    @Column(name = "cache_write_tokens")
    private Long cacheWrite;

    /**
     * Whether any of the numbers is known; 0 is a number.
     */
    public boolean hasNumber() {
        return input != null || output != null || cacheRead != null || cacheWrite != null;
    }
}
