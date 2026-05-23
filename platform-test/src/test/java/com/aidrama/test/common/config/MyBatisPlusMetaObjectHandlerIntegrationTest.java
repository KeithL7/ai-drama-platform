package com.aidrama.test.common.config;

import com.aidrama.common.config.MyBatisPlusMetaObjectHandler;
import com.aidrama.test.TestApplication;
import com.aidrama.test.common.config.integration.TestEntity;
import com.aidrama.test.common.config.integration.TestEntityMapper;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@SpringBootTest(classes = TestApplication.class)
class MyBatisPlusMetaObjectHandlerIntegrationTest {

    @Autowired
    private MyBatisPlusMetaObjectHandler handler;

    @Autowired
    private TestEntityMapper mapper;

    @Test
    void insertFillShouldPopulateCreatedAtAndUpdatedAt() {
        TestEntity entity = new TestEntity();
        MetaObject mo = SystemMetaObject.forObject(entity);

        handler.insertFill(mo);

        assertThat(entity.getCreatedAt())
                .as("insertFill should set createdAt")
                .isNotNull();
        assertThat(entity.getUpdatedAt())
                .as("insertFill should set updatedAt")
                .isNotNull();
        assertThat(entity.getCreatedAt())
                .as("createdAt and updatedAt should be same on insert")
                .isEqualTo(entity.getUpdatedAt());
    }

    @Test
    void insertFillShouldPreserveExistingCreatedAt() {
        LocalDateTime existing = LocalDateTime.of(2025, 1, 1, 12, 0);
        TestEntity entity = new TestEntity();
        entity.setCreatedAt(existing);
        MetaObject mo = SystemMetaObject.forObject(entity);

        handler.insertFill(mo);

        assertThat(entity.getCreatedAt())
                .as("strictInsertFill must not overwrite existing value")
                .isEqualTo(existing);
        assertThat(entity.getUpdatedAt())
                .as("updatedAt is still filled because it starts null")
                .isNotNull();
    }

    @Test
    void updateFillShouldSetUpdatedAtWhenNull() {
        TestEntity entity = new TestEntity();
        MetaObject mo = SystemMetaObject.forObject(entity);

        handler.updateFill(mo);

        assertThat(entity.getUpdatedAt())
                .as("updateFill should set updatedAt when null")
                .isNotNull();
    }

    @Test
    void updateFillShouldNotOverwriteExistingNonNullValue() {
        LocalDateTime existing = LocalDateTime.of(2024, 6, 1, 8, 0);
        TestEntity entity = new TestEntity();
        entity.setUpdatedAt(existing);
        MetaObject mo = SystemMetaObject.forObject(entity);

        handler.updateFill(mo);

        // MyBatis-Plus 3.5.5 strictUpdateFill respects existing non-null values
        assertThat(entity.getUpdatedAt())
                .as("strictUpdateFill should preserve existing non-null updatedAt")
                .isEqualTo(existing);
    }

    @Test
    void entityCanBePersistedAndRetrievedWithFilledTimestamps() {
        TestEntity entity = new TestEntity();
        MetaObject mo = SystemMetaObject.forObject(entity);
        handler.insertFill(mo);

        mapper.insert(entity);
        assertThat(entity.getId()).isNotNull();

        TestEntity fetched = mapper.selectById(entity.getId());
        assertThat(fetched).isNotNull();

        // H2 rounds TIMESTAMP to microsecond precision; allow 1μs tolerance
        assertThat(fetched.getCreatedAt())
                .isCloseTo(entity.getCreatedAt(), within(1_000_000, ChronoUnit.NANOS));
        assertThat(fetched.getUpdatedAt())
                .isCloseTo(entity.getUpdatedAt(), within(1_000_000, ChronoUnit.NANOS));
    }

    @Test
    void filledEntityShouldPersistTimestampWithinTolerance() {
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        TestEntity entity = new TestEntity();
        MetaObject mo = SystemMetaObject.forObject(entity);

        handler.insertFill(mo);

        // populated timestamps should be near "now"
        assertThat(entity.getCreatedAt())
                .isCloseTo(before, within(5, ChronoUnit.SECONDS));
        assertThat(entity.getUpdatedAt())
                .isCloseTo(before, within(5, ChronoUnit.SECONDS));
    }
}
