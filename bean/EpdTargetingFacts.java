package sx.projects.pgumo.swagger.portal.targeting.bean;

import ru.mosreg.data.dto.profile.PersonData;
import ru.mosreg.data.dto.profile.PersonProfile;
import ru.mosreg.data.dto.profile.realtyobject.Account;
import ru.mosreg.data.dto.profile.realtyobject.LinkedAccount;
import ru.mosreg.data.dto.profile.realtyobject.RealtyObject;
import ru.mosreg.data.dto.profile.realtyobject.RealtyObjectAddress;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class EpdTargetingFacts implements TargetingFacts {
    public final boolean authorized;
    public final boolean authorizedFL;
    public final boolean agreementRosreestr;
    public final boolean agreementMosOblGaz;
    public final boolean agreementMosOblEirc;
    public final boolean realtyMkdMo;
    public final boolean realtyMkdMoPersonalAccount;
    public final boolean agreementEpd;

    private EpdTargetingFacts(
        boolean authorized,
        boolean authorizedFL,
        boolean agreementRosreestr,
        boolean agreementMosOblGaz,
        boolean agreementMosOblEirc,
        boolean realtyMkdMo,
        boolean realtyMkdMoPersonalAccount,
        boolean agreementEpd
    ) {
        this.authorized = authorized;
        this.authorizedFL = authorizedFL;
        this.agreementRosreestr = agreementRosreestr;
        this.agreementMosOblGaz = agreementMosOblGaz;
        this.agreementMosOblEirc = agreementMosOblEirc;
        this.realtyMkdMo = realtyMkdMo;
        this.realtyMkdMoPersonalAccount = realtyMkdMoPersonalAccount;
        this.agreementEpd = agreementEpd;
    }

    public static EpdTargetingFacts unauthorized() {
        return new EpdTargetingFacts(false, false, false, false, false, false, false, false);
    }

    public static EpdTargetingFacts fromProfile(boolean authorized, boolean authorizedFL, PersonProfile profile) {
        Set<RealtyObject> realtyObjects = Optional.ofNullable(profile)
            .map(PersonProfile::realtyObjects)
            .orElse(Collections.emptySet());

        PersonData.DataAgreement agreement = Optional.ofNullable(profile)
            .map(PersonProfile::person)
            .map(PersonData::dataAgreement)
            .orElse(null);

        boolean agreementRosreestr = Optional.ofNullable(agreement).map(PersonData.DataAgreement::rosreestr).orElse(false);
        boolean agreementMosOblGaz = Optional.ofNullable(agreement).map(PersonData.DataAgreement::mosoblgaz).orElse(false);
        boolean agreementMosOblEirc = false;
        boolean realtyMkdMo = realtyObjects.stream().anyMatch(EpdTargetingFacts::isMkdMoRealtyObject);

        List<Account.Eirc> eircAccounts = realtyObjects.stream()
            .flatMap(obj -> Optional.of(obj.linkedAccounts()).orElse(Collections.emptyList()).stream())
            .map(LinkedAccount::account)
            .filter(account -> account instanceof Account.Eirc)
            .map(account -> (Account.Eirc) account)
            .collect(Collectors.toList());

        boolean realtyMkdMoPersonalAccount = !eircAccounts.isEmpty();
        boolean agreementEpd = !eircAccounts.isEmpty() && eircAccounts.stream()
            .allMatch(account -> {
                if (!(account.agreements() instanceof Account.Eirc.EircAgreement)) {
                    return false;
                }
                Account.Eirc.EircAgreement agreementEirc = (Account.Eirc.EircAgreement) account.agreements();
                return Boolean.TRUE.equals(agreementEirc.epd());
            });

        return new EpdTargetingFacts(
            authorized,
            authorizedFL,
            agreementRosreestr,
            agreementMosOblGaz,
            agreementMosOblEirc,
            realtyMkdMo,
            realtyMkdMoPersonalAccount,
            agreementEpd
        );
    }

    private static boolean isMkdMoRealtyObject(RealtyObject obj) {
        if (obj == null || obj.type() != RealtyObject.Type.SPACE) {
            return false;
        }
        String cadastralNumber = Optional.of(obj.propertyAddress())
            .map(RealtyObjectAddress::cadastralNumber)
            .orElse(null);
        if (cadastralNumber == null || !cadastralNumber.startsWith("50")) {
            return false;
        }
        RealtyObject.ConfirmedRight right = obj.confirmedRight();
        return right == RealtyObject.ConfirmedRight.SOCIAL || right == RealtyObject.ConfirmedRight.ROSREESTR;
    }
}
