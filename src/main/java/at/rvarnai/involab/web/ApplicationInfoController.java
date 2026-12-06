package at.rvarnai.involab.web;

import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationInfoController {

    private final BuildProperties buildProperties;

    public ApplicationInfoController(BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    @GetMapping("/api/application-info")
    public ApplicationInfoResponse getApplicationInfo() {
        return new ApplicationInfoResponse(
                buildProperties.getVersion(),
                buildProperties.get("description"));
    }
}
