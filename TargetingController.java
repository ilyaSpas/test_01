package sx.projects.pgumo.swagger.portal.targeting;

import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sx.projects.pgumo.swagger.provider.auth.AuthorizedOnly;
import sx.projects.pgumo.swagger.utils.rest.RestResponseUtil;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/targeting")
public class TargetingController {
    private static final Logger log = LoggerFactory.getLogger(TargetingController.class);

    @Inject
    private TargetingService targetingService;

    @GET
    @Path("getTopics")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation
    @AuthorizedOnly
    public Response getTopics(@QueryParam("topicCode") String topicCode) {
        try {
            return RestResponseUtil.ok(RestResponseUtil.GSON_NON_NULL, targetingService.getTargetingTopics(topicCode));
        } catch (Exception e) {
            log.error("Targeting:getTopics:error: topicCode: {}", topicCode, e);
            return RestResponseUtil.error(
                Response.Status.BAD_REQUEST,
                RestResponseUtil.getErrMessageByMetaCode(RestResponseUtil.UNIVERSAL_PORTAL_ERROR)
            );
        }
    }

}
