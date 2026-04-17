package sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition.epd;

import sx.projects.pgumo.swagger.portal.targeting.bean.EpdTargetingFacts;

import javax.inject.Singleton;

@Singleton
public class RealtyMkdMoPersonalAccountConditionEvaluator extends BaseEpdTargetingFactsConditionEvaluator {
    public static final String CODE = "realty_mkd_mo_personal_account";

    @Override
    public String conditionCode() {
        return CODE;
    }

    @Override
    protected Boolean actualValue(EpdTargetingFacts facts) {
        return facts.realtyMkdMoPersonalAccount;
    }
}
