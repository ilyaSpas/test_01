package sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition;

import org.jvnet.hk2.annotations.Contract;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingFacts;

@Contract
public interface TargetingConditionEvaluator {
    String conditionCode();
    Class<? extends TargetingFacts> factsClass();
    Boolean actualValue(TargetingFacts facts);
}
