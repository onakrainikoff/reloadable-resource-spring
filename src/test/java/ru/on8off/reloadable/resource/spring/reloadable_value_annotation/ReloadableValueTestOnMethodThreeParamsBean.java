package ru.on8off.reloadable.resource.spring.reloadable_value_annotation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.on8off.reloadable.resource.spring.ReloadableBean;
import ru.on8off.reloadable.resource.spring.ReloadableValue;

@Slf4j
@Service
@ReloadableBean(resourceId = "reloadable_value_on_method_tree_params")
public class ReloadableValueTestOnMethodThreeParamsBean {
    private Long number;

    public Long getNumber() {
        return number;
    }

    @ReloadableValue
    public void setNumber(Long newNumber, Long oldNumber, ReloadableValueTestOnMethodThreeParamsBean oldBean) {
        // log.info("----- called setNumber: newNumber={}, oldNumber={}, oldBean={} this.hashCode={}", newNumber, oldNumber, oldBean, this.hashCode());
        if (oldBean != null) {
            this.number = newNumber + oldBean.number;
        } else {
            this.number = newNumber;
        }
    }
}
