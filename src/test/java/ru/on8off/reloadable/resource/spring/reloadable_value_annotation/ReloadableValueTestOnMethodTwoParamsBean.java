package ru.on8off.reloadable.resource.spring.reloadable_value_annotation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.on8off.reloadable.resource.spring.ReloadableBean;
import ru.on8off.reloadable.resource.spring.ReloadableValue;

@Slf4j
@Service
@ReloadableBean(resourceId = "reloadable_value_on_method_two_params")
public class ReloadableValueTestOnMethodTwoParamsBean {
    private Long number;

    public Long getNumber() {
        return number;
    }

    @ReloadableValue
    public void setNumber(Long newNumber, Long oldNumber) {
        // log.info("----- called setNumber: newNumber={}, oldNumber={}, this.hashCode={}", newNumber, oldNumber, this.hashCode());
        if (oldNumber != null) {
            this.number = newNumber + oldNumber;
        } else {
            this.number = newNumber;
        }
    }
}
