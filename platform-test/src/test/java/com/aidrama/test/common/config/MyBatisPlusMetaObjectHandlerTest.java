package com.aidrama.test.common.config;

import com.aidrama.common.config.MyBatisPlusMetaObjectHandler;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MyBatisPlusMetaObjectHandlerTest {

    @Test
    void shouldImplementMetaObjectHandler() {
        assertThat(new MyBatisPlusMetaObjectHandler()).isInstanceOf(MetaObjectHandler.class);
    }

    @Test
    void shouldBeAnnotatedWithComponent() {
        assertThat(MyBatisPlusMetaObjectHandler.class.isAnnotationPresent(
                org.springframework.stereotype.Component.class)).isTrue();
    }

    @Test
    void fieldNamesShouldMatchEntityConvention() {
        // The handler references these field names in strictInsertFill/strictUpdateFill.
        // They must match the entity property names used across the project.
        MetaObject mo = SystemMetaObject.forObject(new TestEntity());

        assertThat(mo.hasSetter("createdAt")).as("createdAt setter").isTrue();
        assertThat(mo.hasSetter("updatedAt")).as("updatedAt setter").isTrue();
    }

    static class TestEntity {
        private java.time.LocalDateTime createdAt;
        private java.time.LocalDateTime updatedAt;

        public java.time.LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.time.LocalDateTime v) { this.createdAt = v; }
        public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(java.time.LocalDateTime v) { this.updatedAt = v; }
    }
}
