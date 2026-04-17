package sx.projects.pgumo.swagger.portal.targeting.fabric.provider;

import org.jvnet.hk2.annotations.Contract;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingFacts;

@Contract
public interface TargetingFactsProvider {
    Class<? extends TargetingFacts> factsClass();

    TargetingFacts buildFacts();
}
