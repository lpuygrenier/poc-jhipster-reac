package fr.el.pocjhipsterreact.util;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheException;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class PdfUtils {

    private static final Logger log = LoggerFactory.getLogger(PdfUtils.class);

    private final DefaultMustacheFactory mustacheFactory = new DefaultMustacheFactory();

    public File generatePdf(String templatePath, Map<String, Object> data) throws IOException, MustacheException, Exception {
        log.debug("Generating PDF from template: {}", templatePath);

        // Load template from resources
        ClassPathResource resource = new ClassPathResource(templatePath);
        if (!resource.exists()) {
            throw new FileNotFoundException("Template not found: " + templatePath);
        }

        String templateContent;
        try (
            InputStream inputStream = resource.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))
        ) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            templateContent = sb.toString();
        }

        // Compile and execute Mustache template
        Mustache mustache = mustacheFactory.compile(new StringReader(templateContent), "template");
        StringWriter writer = new StringWriter();
        mustache.execute(writer, data);
        String htmlContent = writer.toString();

        log.debug("HTML content generated, length: {}", htmlContent.length());

        // Create temporary file for PDF
        Path tempFile = Files.createTempFile("pdf-", ".pdf");
        File pdfFile = tempFile.toFile();

        // Convert HTML to PDF
        try (OutputStream os = Files.newOutputStream(tempFile)) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(htmlContent, resource.getURL().toString());
            builder.toStream(os);
            builder.run();
        }

        log.debug("PDF generated at: {}", pdfFile.getAbsolutePath());
        return pdfFile;
    }
}
