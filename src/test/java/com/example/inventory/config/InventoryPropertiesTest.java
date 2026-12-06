package com.example.inventory.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryPropertiesTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesConfiguration.class);

    @Test
    void defaultValueFollowsTheApplicationName() {
        runner.withPropertyValues("spring.application.name=warehouse-api")
                .run(context -> {
                    InventoryProperties properties = context.getBean(InventoryProperties.class);
                    assertThat(properties.importSource()).isEqualTo("warehouse-api");
                    assertThat(properties.maxBatchSize()).isEqualTo(500);
                });
    }

    @Test
    void placeholderFallbackAppliesWhenThePropertyIsMissing() {
        runner.run(context -> assertThat(context.getBean(InventoryProperties.class).importSource())
                .isEqualTo("inventory-service"));
    }

    @Test
    void explicitValueOverridesTheDefault() {
        runner.withPropertyValues(
                        "spring.application.name=warehouse-api",
                        "inventory.import-source=erp-nightly")
                .run(context -> assertThat(context.getBean(InventoryProperties.class).importSource())
                        .isEqualTo("erp-nightly"));
    }

    @Test
    void outOfRangeBatchSizeFailsStartup() {
        runner.withPropertyValues("inventory.max-batch-size=0")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void unresolvablePlaceholderWithoutFallbackIsBoundLiterally() {
        new ApplicationContextRunner()
                .withUserConfiguration(UnresolvableConfiguration.class)
                .run(context -> assertThat(context.getBean(UnresolvableProperties.class).owner())
                        .isEqualTo("${team.owner}"));
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(InventoryProperties.class)
    static class PropertiesConfiguration {
    }

    @ConfigurationProperties("unresolvable")
    record UnresolvableProperties(@DefaultValue("${team.owner}") String owner) {
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(UnresolvableProperties.class)
    static class UnresolvableConfiguration {
    }
}
