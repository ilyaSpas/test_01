package sx.projects.pgumo.swagger.portal.targeting;

import sx.datastore.SXObj;
import sx.datastore.db.utils.SqlEnum;
import sx.datastore.params.SXObjListParams;
import sx.helpers.DateConverter;
import sx.projects.pgumo.TargetingBanners;
import sx.projects.pgumo.beans.TargetingTopic;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingBannerConstructorInfoPageView;
import sx.projects.pgumo.swagger.portal.targeting.fabric.TargetingConditionContextFactory;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingFacts;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingPrioritizationConditionsView;
import sx.projects.pgumo.swagger.portal.targeting.bean.Topic;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
public class TargetingService {

    @Inject
    private TargetingConditionContextFactory conditionContextFactory;


    public List<Topic> getTargetingTopics(String topicId) throws Exception {

        List<SXObj> topics = loadActiveTopics(topicId);
        if (topics.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> topicIds = topics.stream()
            .map(obj -> obj.getIntegerAttr(TargetingTopic.Attribute.OUID))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        if (topicIds.isEmpty()) {
            return toResponse(topics, Collections.emptyMap());
        }

        List<SXObj> banners = loadPublishedBanners(topicIds);
        if (banners.isEmpty()) {
            return toResponse(topics, Collections.emptyMap());
        }

        List<SXObj> noVariabilityBanners = banners.stream()
            .filter(obj -> !Boolean.TRUE.equals(obj.getBoolAttr(TargetingBanners.Attributes.VARIABILITY)))
            .collect(Collectors.toList());
        List<SXObj> variabilityBanners = banners.stream()
            .filter(obj -> Boolean.TRUE.equals(obj.getBoolAttr(TargetingBanners.Attributes.VARIABILITY)))
            .collect(Collectors.toList());

        Map<String, List<String>> urlsByTopicCode = new LinkedHashMap<>();
        Map<Class<? extends TargetingFacts>, TargetingFacts> factsByClass = new HashMap<>();
        appendUrlsForNoVariability(noVariabilityBanners, urlsByTopicCode);
        appendUrlsForVariabilityByTopic(topics, variabilityBanners, urlsByTopicCode, factsByClass);

        return toResponse(topics, urlsByTopicCode);
    }

    private List<SXObj> loadActiveTopics(String topicId) throws Exception {
        SXObjListParams params = new SXObjListParams(TargetingTopic.CLASS)
            .addSelectedAttr(
                TargetingTopic.Attribute.OUID,
                TargetingTopic.Attribute.TOPIC_CODE,
                TargetingTopic.Attribute.IS_PUBLISH,
                TargetingTopic.Attribute.START_DATE,
                TargetingTopic.Attribute.END_DATE
            );
        if (topicId != null) {
            params.addCondition(TargetingTopic.Attribute.TOPIC_CODE, topicId);
        }
        return params.getListOfSXObj().stream()
            .filter(obj -> Boolean.TRUE.equals(obj.getBoolAttr(TargetingTopic.Attribute.IS_PUBLISH)))
            .filter(this::isInActiveDateRange)
            .collect(Collectors.toList());
    }

    private boolean isInActiveDateRange(SXObj topic) {
        Date startDate = topic.getDateAttr(TargetingTopic.Attribute.START_DATE);
        Date endDate = topic.getDateAttr(TargetingTopic.Attribute.END_DATE);
        LocalDate now = LocalDate.now();
        return startDate != null
            && endDate != null
            && !now.isBefore(DateConverter.toLocalDate(startDate))
            && !now.isAfter(DateConverter.toLocalDate(endDate));
    }

    private List<SXObj> loadPublishedBanners(List<Integer> topicIds) throws Exception {
        return new SXObjListParams(TargetingBanners.CLASS_NAME)
            .addSelectedAttr(
                TargetingBanners.Attributes.OUID,
                TargetingBanners.Attributes.TOPIC_CODE,
                TargetingBanners.Attributes.IS_PUBLISH,
                TargetingBanners.Attributes.VARIABILITY,
                TargetingBanners.Attributes.BANNER
            )
            .addCondition(TargetingBanners.Attributes.TOPIC_CODE, topicIds, SqlEnum.IN)
            .addCondition(TargetingBanners.Attributes.IS_PUBLISH, Boolean.TRUE)
            .getListOfSXObj();
    }

    private void appendUrlsForNoVariability(List<SXObj> noVariabilityBanners, Map<String, List<String>> urlsByTopicCode) throws Exception {
        if (noVariabilityBanners.isEmpty()) {
            return;
        }
        List<Integer> constructorIds = noVariabilityBanners.stream()
            .map(obj -> obj.getIntegerAttr(TargetingBanners.Attributes.BANNER))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        appendUrlsByBannerIds(constructorIds, urlsByTopicCode);
    }

    private void appendUrlsForVariability(
        List<SXObj> variabilityBanners,
        Map<String, List<String>> urlsByTopicCode,
        Map<Class<? extends TargetingFacts>, TargetingFacts> factsByClass
    ) throws Exception {
        if (variabilityBanners.isEmpty()) {
            return;
        }
        List<Integer> bannerIds = variabilityBanners.stream()
            .map(obj -> obj.getIntegerAttr(TargetingBanners.Attributes.OUID))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        if (bannerIds.isEmpty()) {
            return;
        }

        List<SXObj> conditionRows = new SXObjListParams(TargetingPrioritizationConditionsView.CLASS_NAME)
            .addSelectedAttr(
                TargetingPrioritizationConditionsView.Attributes.BANNER_ID,
                TargetingPrioritizationConditionsView.Attributes.PRIORITIZATION_ID,
                TargetingPrioritizationConditionsView.Attributes.PRIORITY,
                TargetingPrioritizationConditionsView.Attributes.PRIORITIZATION_BANNER_ID,
                TargetingPrioritizationConditionsView.Attributes.CONDITION_TYPE_CODE,
                TargetingPrioritizationConditionsView.Attributes.CONDITION_VALUE
            )
            .addCondition(TargetingPrioritizationConditionsView.Attributes.BANNER_ID, bannerIds, SqlEnum.IN)
            .getListOfSXObj();

        Map<Integer, List<SXObj>> byPrioritization = new HashMap<>();
        for (SXObj obj : conditionRows) {
            if (obj == null) {
                continue;
            }
            Integer prioritizationId = obj.getIntegerAttr(TargetingPrioritizationConditionsView.Attributes.PRIORITIZATION_ID);
            if (prioritizationId == null) {
                continue;
            }
            byPrioritization.computeIfAbsent(prioritizationId, k -> new ArrayList<>()).add(obj);
        }

        List<List<SXObj>> matched = new ArrayList<>();
        for (List<SXObj> conditions : byPrioritization.values()) {
            if (matchesAllConditions(conditions, factsByClass)) {
                matched.add(conditions);
            }
        }
        if (matched.isEmpty()) {
            return;
        }

        List<List<SXObj>> selected = selectMatchedByPriority(matched);
        List<Integer> selectedBannerIds = selected.stream()
            .map(cond -> cond.get(0).getIntegerAttr(TargetingPrioritizationConditionsView.Attributes.PRIORITIZATION_BANNER_ID))
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        appendUrlsByBannerIds(selectedBannerIds, urlsByTopicCode);
    }

    private void appendUrlsForVariabilityByTopic(
        List<SXObj> topics,
        List<SXObj> variabilityBanners,
        Map<String, List<String>> urlsByTopicCode,
        Map<Class<? extends TargetingFacts>, TargetingFacts> factsByClass
    ) throws Exception {
        if (variabilityBanners.isEmpty() || topics.isEmpty()) {
            return;
        }
        Map<Integer, List<SXObj>> bannersByTopicId = variabilityBanners.stream()
            .filter(Objects::nonNull)
            .map(banner -> new AbstractMap.SimpleEntry<>(
                Integer.parseInt(Objects.requireNonNull(banner.getLinkAttr(TargetingBanners.Attributes.TOPIC_CODE)).getShortLink()),
                banner
            ))
            .filter(entry -> entry.getKey() != null)
            .collect(Collectors.groupingBy(
                Map.Entry::getKey,
                Collectors.mapping(Map.Entry::getValue, Collectors.toList())
            ));

        for (SXObj topic : topics) {
            Integer topicDbId = topic.getIntegerAttr(TargetingTopic.Attribute.OUID);
            if (topicDbId == null) {
                continue;
            }
            List<SXObj> topicVariabilityBanners = bannersByTopicId.getOrDefault(topicDbId, Collections.emptyList());
            if (topicVariabilityBanners.isEmpty()) {
                continue;
            }
            appendUrlsForVariability(topicVariabilityBanners, urlsByTopicCode, factsByClass);
        }
    }

    private boolean matchesAllConditions(
        List<SXObj> conditions,
        Map<Class<? extends TargetingFacts>, TargetingFacts> factsByClass
    ) {
        return conditions.stream().allMatch(condition -> {
            String code = condition.getStringAttr(TargetingPrioritizationConditionsView.Attributes.CONDITION_TYPE_CODE);
            Boolean expected = condition.getBoolAttr(TargetingPrioritizationConditionsView.Attributes.CONDITION_VALUE);
            return checkCondition(code, expected, factsByClass);
        });
    }

    private List<List<SXObj>> selectMatchedByPriority(List<List<SXObj>> matched) {
        long distinctPriorities = matched.stream()
            .map(cond -> cond.get(0).getIntegerAttr(TargetingPrioritizationConditionsView.Attributes.PRIORITY))
            .distinct()
            .count();
        if (distinctPriorities <= 1) {
            return matched;
        }
        Integer minPriority = matched.stream()
            .map(cond -> cond.get(0).getIntegerAttr(TargetingPrioritizationConditionsView.Attributes.PRIORITY))
            .filter(Objects::nonNull)
            .min(Integer::compareTo)
            .orElse(null);
        return matched.stream()
            .filter(cond -> Objects.equals(
                cond.get(0).getIntegerAttr(TargetingPrioritizationConditionsView.Attributes.PRIORITY),
                minPriority
            ))
            .collect(Collectors.toList());
    }

    private void appendUrlsByBannerIds(List<Integer> bannerIds, Map<String, List<String>> urlsByTopicCode) throws Exception {
        if (bannerIds.isEmpty()) {
            return;
        }
        List<SXObj> viewRows = new SXObjListParams(TargetingBannerConstructorInfoPageView.CLASS_NAME)
            .addSelectedAttr(
                TargetingBannerConstructorInfoPageView.Attributes.BANNER_ID,
                TargetingBannerConstructorInfoPageView.Attributes.TOPIC_CODE,
                TargetingBannerConstructorInfoPageView.Attributes.URL
            )
            .addCondition(TargetingBannerConstructorInfoPageView.Attributes.BANNER_ID, bannerIds, SqlEnum.IN)
            .getListOfSXObj();
        for (SXObj row : viewRows) {
            if (row == null) {
                continue;
            }
            String topicCode = row.getStringAttr(TargetingBannerConstructorInfoPageView.Attributes.TOPIC_CODE);
            String url = row.getStringAttr(TargetingBannerConstructorInfoPageView.Attributes.URL);
            if (topicCode == null || url == null) {
                continue;
            }
            urlsByTopicCode.computeIfAbsent(topicCode, key -> new ArrayList<>()).add(url);
        }
    }

    private List<Topic> toResponse(List<SXObj> topics, Map<String, List<String>> urlsByTopicCode) {
        return topics.stream()
            .map(obj -> {
                Integer id = obj.getIntegerAttr(TargetingTopic.Attribute.OUID);
                String code = obj.getStringAttr(TargetingTopic.Attribute.TOPIC_CODE);
                List<String> urls = urlsByTopicCode.getOrDefault(code, Collections.emptyList());
                return new Topic(id, code, urls);
            })
            .collect(Collectors.toList());
    }

    private boolean checkCondition(
        String code,
        Boolean expected,
        Map<Class<? extends TargetingFacts>, TargetingFacts> factsByClass
    ) {
        if (code == null || expected == null) {
            return false;
        }
        Boolean actual = conditionContextFactory.resolveActualValue(code, factsByClass);
        return actual != null && Objects.equals(actual, expected);
    }

}
