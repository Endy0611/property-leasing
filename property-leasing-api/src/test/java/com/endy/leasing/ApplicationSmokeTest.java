package com.endy.leasing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class ApplicationSmokeTest extends AbstractIntegrationTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void contextLoadsAndBtreeGistIsInstalled() {
        Integer count = jdbc.queryForObject("select count(*) from pg_extension where extname = 'btree_gist'", Integer.class);
        assertThat(count).isEqualTo(1);
    }
}
