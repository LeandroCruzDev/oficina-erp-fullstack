package com.oficinaparente.erpapi.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemoDatabaseResetService {

    private static final Logger log = LoggerFactory.getLogger(DemoDatabaseResetService.class);

    private final JdbcTemplate jdbcTemplate;
    private final CacheManager cacheManager;

    public DemoDatabaseResetService(JdbcTemplate jdbcTemplate, CacheManager cacheManager) {
        this.jdbcTemplate = jdbcTemplate;
        this.cacheManager = cacheManager;
    }

    // Executa a cada 30 minutos (1.800.000 ms)
    @Scheduled(fixedRate = 1800000, initialDelay = 1800000)
    @Transactional
    public void limparDadosDemonstracao() {
        log.info("Limpando dados de demonstração do banco oficina_erp_db e cache Redis...");

        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");
        jdbcTemplate.execute("TRUNCATE TABLE itens_servico");
        jdbcTemplate.execute("TRUNCATE TABLE ordens_servico");
        jdbcTemplate.execute("TRUNCATE TABLE veiculos");
        jdbcTemplate.execute("TRUNCATE TABLE clientes");
        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");

        for (String cacheName : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        }

        log.info("Limpeza concluída. IDs e tabelas zerados.");
    }
}