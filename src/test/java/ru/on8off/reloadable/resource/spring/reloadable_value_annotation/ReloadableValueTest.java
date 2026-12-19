package ru.on8off.reloadable.resource.spring.reloadable_value_annotation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ReloadableValueTest {
    @Autowired
    private ReloadableValueTestOnFiledBean reloadableValueTestOnFiledBean;
    @Autowired
    private ReloadableValueTestOnMethodOneParamBean reloadableValueTestOnMethodOneParamBean;
    @Autowired
    private ReloadableValueTestOnMethodTwoParamsBean reloadableValueTestOnMethodTwoParamsBean;
    @Autowired
    private ReloadableValueTestDataLoader reloadableValueTestDataLoader;
    @Autowired
    private ReloadableValueTestOnMethodThreeParamsBean reloadableValueTestOnMethodThreeParamsBean;

    @Test
    @DirtiesContext
    public void testAnnotatedInterface() throws InterruptedException {
        assertNotNull(reloadableValueTestOnFiledBean);
        assertEquals(0, reloadableValueTestOnFiledBean.getNumber());
        assertNotNull(reloadableValueTestOnMethodOneParamBean);
        assertEquals(0, reloadableValueTestOnMethodOneParamBean.getNumber());
        assertNotNull(reloadableValueTestOnMethodTwoParamsBean);
        assertEquals(0, reloadableValueTestOnMethodTwoParamsBean.getNumber());
        assertNotNull(reloadableValueTestOnMethodThreeParamsBean);
        assertEquals(0, reloadableValueTestOnMethodThreeParamsBean.getNumber());

        Thread.sleep(100);
        reloadableValueTestDataLoader.incrementAndGet();
        Thread.sleep(100);
        reloadableValueTestDataLoader.incrementAndGet();
        Thread.sleep(100);
        reloadableValueTestDataLoader.incrementAndGet();
        Thread.sleep(100);

        assertNotNull(reloadableValueTestOnFiledBean);
        assertEquals(3, reloadableValueTestOnFiledBean.getNumber());
        assertNotNull(reloadableValueTestOnMethodOneParamBean);
        assertEquals(3, reloadableValueTestOnMethodOneParamBean.getNumber());
        assertNotNull(reloadableValueTestOnMethodTwoParamsBean);
        assertEquals(5, reloadableValueTestOnMethodTwoParamsBean.getNumber());
        assertNotNull(reloadableValueTestOnMethodThreeParamsBean);
        assertEquals(6, reloadableValueTestOnMethodThreeParamsBean.getNumber());
    }

}