package sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition.epd;

import sx.projects.pgumo.swagger.portal.targeting.bean.EpdTargetingFacts;

import javax.inject.Singleton;

@Singleton
public class AuthorizationConditionEvaluator extends BaseEpdTargetingFactsConditionEvaluator {
    public static final String CODE = "authorization";

    @Override
    public String conditionCode() {
        return CODE;
    }

    @Override
    protected Boolean actualValue(EpdTargetingFacts facts) {
        return facts.authorized;
    }
}
