package com.futuredyme.ServiceLayers.V2.Services.Tenancy;

import com.futuredyme.Dto.*;
import com.futuredyme.Dto.mapping.TenancyMapper;
import com.futuredyme.Entities.Auth.RefreshToken;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Public.Tenancy;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import com.futuredyme.ServiceLayers.Flyway.FlywayConfig;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import com.futuredyme.ServiceLayers.Repositories.RefreshTokenRepository;
import com.futuredyme.ServiceLayers.Repositories.TenancyRepository;
import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import com.futuredyme.ServiceLayers.Utils.jwt.JwtUtil;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init.InitJsonTemplatePathwayHelper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class TenancyService {

    public static final String TRUNCATE_QUERY_TEMPLATE = """
            DO $$
            DECLARE
                table_name RECORD;
            BEGIN
                FOR table_name IN
                    SELECT tablename FROM pg_tables WHERE schemaname = '%s'
                LOOP
                    IF table_name.tablename = 'flyway_schema_history' THEN
                        RAISE NOTICE 'Skipping table: %%', table_name.tablename;
                        CONTINUE;
                    END IF;
                    RAISE NOTICE 'Processing table: %%', table_name.tablename;
                    EXECUTE format('TRUNCATE TABLE %%I.%%I CASCADE', '%s', table_name.tablename);
                END LOOP;
            END $$;
            """;
    // Define the regex pattern
    private static final Pattern SCHEMA_NAME_PATTERN = Pattern.compile("^org_[A-Za-z0-9_]*$");
    private static final String DATA_MIGRATIONS = System.getenv("MIGRATIONS");

    private final FlywayConfig flywayConfig;
    private final InitJsonTemplateRepository initJsonTemplateRepository;
    private final InitJsonTemplatePathwayHelper initJsonTemplatePathwayHelper;


    // Method to validate schema name
    public boolean isValidDataSchemaName(String schemaName) {
        Matcher matcher = SCHEMA_NAME_PATTERN.matcher(schemaName);
        return matcher.matches();
    }

    @PersistenceContext
    private final EntityManager entityManager;

    public static final String DATA_SCHEMA_PREFIX = "org_";
    private final TenancyRepository tenancyRepository;
    private final TenancyMapper tenancyMapper;
    private final RefreshTokenRepository refreshTokenRepository;


    public TenancyService(EntityManager entityManager,
                          TenancyRepository tenancyRepository, FlywayConfig flywayConfig,
                          TenancyMapper tenancyMapper, InitJsonTemplateRepository initJsonTemplateRepository,
                          RefreshTokenRepository refreshTokenRepository, InitJsonTemplatePathwayHelper initJsonTemplatePathwayHelper) {

        this.entityManager = entityManager;

        this.tenancyRepository = tenancyRepository;
        this.flywayConfig = flywayConfig;
        this.tenancyMapper = tenancyMapper;
        this.initJsonTemplateRepository = initJsonTemplateRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.initJsonTemplatePathwayHelper = initJsonTemplatePathwayHelper;
    }

    public Boolean checkSchemaNameAvailable(String schemaName) {
        if (!isValidDataSchemaName(schemaName)) {
            return false;
        }

        String sql = "SELECT schema_name FROM information_schema.schemata WHERE schema_name = :schemaName";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("schemaName", schemaName);

        List<?> result = query.getResultList();

        return result.isEmpty();
    }

    @Transactional
    public TenancyDto createSchema(SchemaRequestDto schemaName) {
        if (isValidDataSchemaName(schemaName.schemaName())) {
            String sql = "CREATE SCHEMA " + schemaName.schemaName();

            Query query = entityManager.createNativeQuery(sql);

            query.executeUpdate();

            Tenancy tenancy = new Tenancy();
            tenancy.setActive(true);
            tenancy.setEmail(schemaName.email());
            tenancy.setSchemaName(schemaName.schemaName());

            Tenancy tenancySaved = tenancyRepository.saveAndFlush(tenancy);

            return MapperProvider.getMapper(TenancyMapper.class).toDto(tenancySaved);

        } else {
            throw new IllegalArgumentException("Schema name invalid");
        }

    }

    @Async
    public CompletableFuture<Boolean> resetSession() {
        log.info("Resetting session");
//        entityManager.createNativeQuery("DISCARD ALL");
        // Execute DISCARD ALL using JDBC
        entityManager.unwrap(Session.class).doWork(connection -> {
            try (Statement statement = connection.createStatement()) {
                statement.execute("DISCARD ALL");
            }
        });

        entityManager.clear();

        entityManager.getEntityManagerFactory().getCache().evictAll();

        entityManager.unwrap(Session.class).getSessionFactory().getCache().evictAllRegions();
        log.info("Caches evicted");
        return CompletableFuture.completedFuture(true);
    }

    @Transactional
    @Async
    public CompletableFuture<Boolean> performFlywayOperations(FlywayOperationRequest operationRequest) {

        FlywayOperation beginWith = operationRequest.beginWith();
        FlywayOperation finishWith = operationRequest.finishWith();
        if (beginWith.ordinal() > finishWith.ordinal()) throw new IllegalArgumentException("Operations not in order");
        List<Runnable> operations = new ArrayList<>();
        Flyway flyway = flywayConfig.flyway(DATA_MIGRATIONS);

        operations.add(flyway::baseline);
        operations.add(flyway::clean);
        operations.add(flyway::migrate);

        for (int i = beginWith.ordinal(); i <= finishWith.ordinal(); i++) {
            operations.get(i).run();
        }

        return CompletableFuture.completedFuture(true);
    }

    public TenancyDto getTenancy(String email) {
        return tenancyRepository.findByActiveTrueAndEmail(email).map(tenancyMapper::toDto).orElse(TenancyDto.builder().email(email).build());
    }

    @Async
    public CompletableFuture<Boolean> truncateAllTables() {
        String schemaName = SchemaContextHolder.getSchema(); // Set the schema name dynamically

        SessionFactory sessionFactory = entityManager.unwrap(Session.class).getSessionFactory();
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.createNativeQuery(String.format(TRUNCATE_QUERY_TEMPLATE, schemaName, schemaName), Object.class)
                        .executeUpdate();
                transaction.commit();
            } catch (Exception e) {
                log.error(e.getMessage());
                transaction.rollback();
                throw e;
            }
        }
        return CompletableFuture.completedFuture(true);
    }

    @Transactional
    public void setTenancyBaseline(@Nullable String name) {
        InitJsonTemplate byName = name != null ? initJsonTemplateRepository.findByName(name) : null;
        tenancyRepository.findBySchemaName(SchemaContextHolder.getSchema()).forEach(tenancy -> tenancy.setInitJsonTemplateBaseline(byName));
    }


    private SchemaAccessTokenDto createSchemaAccessJwt(TenancyDto tenancyDto) {
        if (tenancyDto.schemaName() == null) {
            return new SchemaAccessTokenDto(null, null);
        }
        String schemaAccessJwt = JwtUtil.createSchemaAccessJwt(tenancyDto);

        String refreshToken = this.createAndSaveRootRefreshToken(tenancyDto);

        return new SchemaAccessTokenDto(schemaAccessJwt, refreshToken);
    }

    private void saveRootRefreshToken(String refreshToken, TenancyDto tenancyDto) {
        RefreshToken token = RefreshToken.Factory.withRawTokenAndEmail(refreshToken, tenancyDto.email());
        refreshTokenRepository.saveAndFlush(token);
    }

    private String createAndSaveRootRefreshToken(TenancyDto tenancyDto) {
        String refreshJwt = JwtUtil.createSchemaRefreshJwt(tenancyDto);
        saveRootRefreshToken(refreshJwt, tenancyDto);
        return refreshJwt;
    }

    @Transactional
    public SchemaAccessTokenDto createSchemaAccessJwt(String email) {
        return createSchemaAccessJwt(getTenancy(email));
    }

    @Transactional
    public SchemaAccessTokenDto redeemRefreshToken(String refreshToken) {
        JwtUtil.checkRefreshIsNotExpired(refreshToken);

        String hashedToken = JwtUtil.hashToken(refreshToken);
        RefreshToken refreshTokenEntity = getRefreshToken(hashedToken);

        TenancyDto tenancyDto = getTenancyDto(refreshTokenEntity);

        String nextAccessToken = JwtUtil.createSchemaAccessJwt(tenancyDto);
        String nextRefresh = rotateRefreshToken(refreshTokenEntity, tenancyDto);

        return new SchemaAccessTokenDto(nextAccessToken, nextRefresh);
    }

    private TenancyDto getTenancyDto(RefreshToken refreshTokenEntity) {
        String userId = refreshTokenEntity.getUserId();
        return getTenancy(userId);
    }

    private @NotNull RefreshToken getRefreshToken(String hashedToken) {
        RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(hashedToken).orElseThrow(() -> new NoSuchElementException("Token not found in database"));
        if (refreshTokenEntity.getRevoked()) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        return refreshTokenEntity;
    }

    private String rotateRefreshToken(RefreshToken parentToken, TenancyDto tenancyDto) {
        String refreshJwt = JwtUtil.createSchemaRefreshJwt(tenancyDto);
        RefreshToken nextTokenEntity = RefreshToken.Factory.withParentToken(refreshJwt, parentToken);
        refreshTokenRepository.saveAndFlush(nextTokenEntity);
        return refreshJwt;
    }

    public TemplateProgress getTemplateProgress() {
        String schema = SchemaContextHolder.getSchema();
        List<Tenancy> bySchemaName = tenancyRepository.findBySchemaName(schema);
        Tenancy tenancy = bySchemaName.get(0);
        Long currentTemplateId = tenancy.getBaselineId();
        Long targetTemplateId = tenancy.getTargetId();
        List<String> completedTemplates = new ArrayList<>();
        List<String> queuedTemplates = new ArrayList<>();
        if (targetTemplateId != null) {
            List<InitJsonTemplateDto> topologicallySortedPathway = initJsonTemplatePathwayHelper.getTopologicallySortedPathway(targetTemplateId);
            boolean nextQueued = currentTemplateId == null;
            for (InitJsonTemplateDto initJsonTemplateDto : topologicallySortedPathway) {
                String name = initJsonTemplateDto.name();
                if (!nextQueued) {
                    completedTemplates.add(name);
                } else {
                    queuedTemplates.add(name);
                }
                nextQueued = nextQueued || initJsonTemplateDto.id().equals(currentTemplateId);
            }
        }
        return new TemplateProgress(completedTemplates, queuedTemplates);
    }

    @Transactional
    public void setTenancyTargetTemplate(InitJsonTemplateDto initJsonTemplateDto) {
        InitJsonTemplate initJsonTemplate = initJsonTemplateRepository.findById(initJsonTemplateDto.id()).orElseThrow(NoSuchElementException::new);
        tenancyRepository.findBySchemaName(SchemaContextHolder.getSchema())
                .forEach(tenancy -> tenancy.setTargetInitJsonTemplate(initJsonTemplate));
    }
}
