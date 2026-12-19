package ru.on8off.reloadable.resource.spring.reloadable_value_annotation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import ru.on8off.reloadable.resource.spring.ReloadableResourceConfiguration;
import ru.on8off.reloadable.resource.spring.ReloadableResourceManager;

import java.util.List;
import java.util.concurrent.TimeUnit;


@Slf4j
@TestConfiguration
@SpringBootApplication
class ReloadableValueTestConfiguration {
    @Bean
    public ReloadableResourceManager reloadableManager(@Autowired List<ReloadableResourceConfiguration<?>> configurations){
        return new ReloadableResourceManager(configurations);
    }

    @Bean
    public ReloadableResourceConfiguration<Long> reloadableResourceConfiguration1(ReloadableValueTestDataLoader beanByInterfaceTestDataLoader){
        ReloadableResourceConfiguration<Long> resourceConfig =  ReloadableResourceConfiguration.<Long>builder()
                .resourceId("reloadable_value_on_filed")
                .dataLoader(beanByInterfaceTestDataLoader)
                .period(50, TimeUnit.MILLISECONDS)
                .build();
        log.info("----- created resourceConfig={}", resourceConfig);
        return resourceConfig;
    }

    @Bean
    public ReloadableResourceConfiguration<Long> reloadableResourceConfiguration2(ReloadableValueTestDataLoader beanByInterfaceTestDataLoader){
        ReloadableResourceConfiguration<Long> resourceConfig =  ReloadableResourceConfiguration.<Long>builder()
                .resourceId("reloadable_value_on_method_one_param")
                .dataLoader(beanByInterfaceTestDataLoader)
                .period(50, TimeUnit.MILLISECONDS)
                .build();
        log.info("----- created resourceConfig={}", resourceConfig);
        return resourceConfig;
    }

    @Bean
    public ReloadableResourceConfiguration<Long> reloadableResourceConfiguration3(ReloadableValueTestDataLoader beanByInterfaceTestDataLoader){
        ReloadableResourceConfiguration<Long> resourceConfig =  ReloadableResourceConfiguration.<Long>builder()
                .resourceId("reloadable_value_on_method_two_params")
                .dataLoader(beanByInterfaceTestDataLoader)
                .period(50, TimeUnit.MILLISECONDS)
                .build();
        log.info("----- created resourceConfig={}", resourceConfig);
        return resourceConfig;
    }

    @Bean
    public ReloadableResourceConfiguration<Long> reloadableResourceConfiguration4(ReloadableValueTestDataLoader beanByInterfaceTestDataLoader){
        ReloadableResourceConfiguration<Long> resourceConfig =  ReloadableResourceConfiguration.<Long>builder()
                .resourceId("reloadable_value_on_method_tree_params")
                .dataLoader(beanByInterfaceTestDataLoader)
                .period(50, TimeUnit.MILLISECONDS)
                .build();
        log.info("----- created resourceConfig={}", resourceConfig);
        return resourceConfig;
    }

}
