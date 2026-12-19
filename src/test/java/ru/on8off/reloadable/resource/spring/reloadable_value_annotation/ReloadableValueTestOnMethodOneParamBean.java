package ru.on8off.reloadable.resource.spring.reloadable_value_annotation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.on8off.reloadable.resource.spring.ReloadableBean;
import ru.on8off.reloadable.resource.spring.ReloadableValue;

@Slf4j
@Service
@ReloadableBean(resourceId = "reloadable_value_on_method_one_param")
public class ReloadableValueTestOnMethodOneParamBean {
    private Long number;

    public Long getNumber() {
        return number;
    }

    @ReloadableValue
    public void setNumber(Long newNumber) {
        // log.info("----- called setNumber: newNumber={}, this.hashCode={}", newNumber, this.hashCode());
        this.number = newNumber;
    }
}
