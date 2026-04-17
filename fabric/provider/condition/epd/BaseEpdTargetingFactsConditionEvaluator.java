package sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition.epd;

import sx.projects.pgumo.swagger.portal.targeting.bean.EpdTargetingFacts;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingFacts;
import sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition.TargetingConditionEvaluator;

abstract class BaseEpdTargetingFactsConditionEvaluator implements TargetingConditionEvaluator {
    @Override
    public Class<? extends TargetingFacts> factsClass() {
        return EpdTargetingFacts.class;
    }

    @Override
    public Boolean actualValue(TargetingFacts facts) {
        if (!(facts instanceof EpdTargetingFacts)) {
            throw new IllegalArgumentException("EpdTargetingFacts expected for condition " + conditionCode());
        }
        return actualValue((EpdTargetingFacts) facts);
    }

    protected abstract Boolean actualValue(EpdTargetingFacts facts);
}
