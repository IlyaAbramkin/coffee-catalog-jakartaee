package coffee.catalog.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ext.WriterInterceptor;
import jakarta.ws.rs.ext.WriterInterceptorContext;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@Provider
public class XmlStylesheetInterceptor implements WriterInterceptor {
    @Context
    private HttpServletRequest request;

    @Override
    public void aroundWriteTo(WriterInterceptorContext context) throws IOException {
        MediaType mediaType = context.getMediaType();
        if (mediaType == null || !"xml".equals(mediaType.getSubtype())) {
            context.proceed();
            return;
        }

        OutputStream response = context.getOutputStream();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        context.setOutputStream(buffer);
        try {
            context.proceed();
        } finally {
            context.setOutputStream(response);
        }

        if (buffer.size() == 0) {
            return;
        }

        String xml = buffer.toString(StandardCharsets.UTF_8);
        int declarationEnd = xml.startsWith("<?xml ") ? xml.indexOf("?>") + 2 : 0;
        String stylesheet = request.getContextPath().replace("&", "%26") + "/catalog.xsl";
        String instruction = "<?xml-stylesheet type=\"text/xsl\" href=\"" + stylesheet + "\"?>\n";
        String declaration = declarationEnd == 0 ? "" : xml.substring(0, declarationEnd) + "\n";
        String body = declaration + instruction + xml.substring(declarationEnd);

        context.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);
        response.write(body.getBytes(StandardCharsets.UTF_8));
    }
}
