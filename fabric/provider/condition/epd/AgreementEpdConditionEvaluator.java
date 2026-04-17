package sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition.epd;

import sx.projects.pgumo.swagger.portal.targeting.bean.EpdTargetingFacts;

import javax.inject.Singleton;

@Singleton
public class AgreementEpdConditionEvaluator extends BaseEpdTargetingFactsConditionEvaluator {
    public static final String CODE = "agreement_EPD";

    @Override
    public String conditionCode() {
        return CODE;
    }

    @Override
    protected Boolean actualValue(EpdTargetingFacts facts) {
        return facts.agreementEpd;
    }
}
