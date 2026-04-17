package sx.projects.pgumo.swagger.portal.targeting.fabric.provider;

import ru.mosreg.data.dto.profile.PersonProfile;
import sx.projects.pgumo.swagger.portal.realty.http.RealtyHttpClient;
import sx.projects.pgumo.swagger.portal.targeting.bean.EpdTargetingFacts;
import sx.projects.pgumo.swagger.portal.targeting.bean.TargetingFacts;
import sx.smev.core.CitizenCategory;
import sx.smev.lk.wrappers.LKSession;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class EpdTargetingFactsProvider implements TargetingFactsProvider {
    @Inject
    private RealtyHttpClient realtyHttpClient;

    @Override
    public Class<? extends TargetingFacts> factsClass() {
        return EpdTargetingFacts.class;
    }

    @Override
    public TargetingFacts buildFacts() {
        LKSession session = LKSession.getSession();
        boolean authorized = session != null && session.getAuthorizedAtkPersonId() != null;
        boolean authorizedFL = authorized && session.getCitizenCategory() == CitizenCategory.FL;
        if (!authorized) {
            return EpdTargetingFacts.unauthorized();
        }
        String personId = session.getAuthorizedAtkPersonId();
        PersonProfile personProfile = realtyHttpClient.getPersonProfile(personId, PersonProfile.Scope.REALTY_OBJECTS);
        return EpdTargetingFacts.fromProfile(true, authorizedFL, personProfile);
    }
}
