package upcareer.app.templates.classes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import upcareer.app.templates.interfaces.Template;

@Service
public class TemplateFactory {

    private final FirstTemplate firstTemplate;
    // If you have other templates like SecondTemplate, inject them here too.

    // Use constructor injection to receive the Spring-managed beans
    @Autowired
    public TemplateFactory(FirstTemplate firstTemplate) {
        this.firstTemplate = firstTemplate;
    }

    // The method is no longer static
    public Template getInstance(String templateName) {
        switch (templateName) {
            case "cvTemplate":
                return this.firstTemplate; // Return the fully initialized bean
            // case "cvTemplate2":
            //     return this.secondTemplate;
            default:
                // It's better to throw an exception for an unknown template
                throw new IllegalArgumentException("Unknown template name: " + templateName);
        }
    }
}