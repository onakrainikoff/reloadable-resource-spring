package ru.on8off.reloadable.resource.spring.reloadable_value_annotation;

import org.springframework.stereotype.Service;
import ru.on8off.reloadable.resource.spring.ReloadableBean;
import ru.on8off.reloadable.resource.spring.ReloadableValue;

@Service
@ReloadableBean(resourceId = "reloadable_value_on_filed")
public class ReloadableValueTestOnFiledBean {
    @ReloadableValue
    private Long number;

    public Long getNumber() {
        return number;
    }
}
