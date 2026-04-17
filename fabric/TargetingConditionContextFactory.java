package sx.projects.pgumo.swagger.portal.targeting.fabric;

import org.glassfish.jersey.internal.inject.InjectionManager;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingFacts;
import sx.projects.pgumo.swagger.portal.targeting.fabric.provider.TargetingFactsProvider;
import sx.projects.pgumo.swagger.portal.targeting.fabric.provider.condition.TargetingConditionEvaluator;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
public class TargetingConditionContextFactory {
    @Inject
    private InjectionManager injectionManager;

    private Map<String, TargetingConditionEvaluator> evaluatorByCode;
    private Map<Class<? extends TargetingFacts>, TargetingFactsProvider> factsProviderByClass;

    @PostConstruct
    void init() {
        List<TargetingConditionEvaluator> evaluators =
            injectionManager.getAllInstances(TargetingConditionEvaluator.class);
        Map<String, TargetingConditionEvaluator> byCode = new HashMap<>();
        evaluators.forEach(evaluator -> byCode.put(evaluator.conditionCode(), evaluator));
        evaluatorByCode = byCode;

        List<TargetingFactsProvider> factsProviders =
            injectionManager.getAllInstances(TargetingFactsProvider.class);
        Map<Class<? extends TargetingFacts>, TargetingFactsProvider> factsByClass = new HashMap<>();
        factsProviders.forEach(provider -> factsByClass.put(provider.factsClass(), provider));
        factsProviderByClass = factsByClass;
    }

    public Boolean resolveActualValue(
        String conditionCode,
        Map<Class<? extends TargetingFacts>, TargetingFacts> factsByClass
    ) {
        if (conditionCode == null || conditionCode.isEmpty()) {
            return null;
        }
        TargetingConditionEvaluator evaluator = evaluatorByCode.get(conditionCode);
        if (evaluator == null) {
            return null;
        }
        Class<? extends TargetingFacts> factsClass = evaluator.factsClass();
        TargetingFactsProvider factsProvider = factsProviderByClass.get(factsClass);
        if (factsProvider == null) {
            throw new IllegalStateException("Facts provider not found for class: " + factsClass.getName());
        }
        TargetingFacts facts = factsByClass.computeIfAbsent(factsClass, key -> factsProvider.buildFacts());
        return evaluator.actualValue(facts);
    }
}
