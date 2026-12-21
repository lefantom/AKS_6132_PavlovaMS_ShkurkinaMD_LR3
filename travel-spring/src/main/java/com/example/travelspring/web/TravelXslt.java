package com.example.travelspring.web;

import javax.xml.XMLConstants;
import javax.xml.transform.*;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;

public class TravelXslt {

    private final Templates templates;

    public TravelXslt() throws Exception {

        TransformerFactory factory =
                TransformerFactory.newInstance();

        factory.setFeature(
                XMLConstants.FEATURE_SECURE_PROCESSING, true);

        factory.setAttribute(
                XMLConstants.ACCESS_EXTERNAL_DTD, "");

        factory.setAttribute(
                XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

        try (InputStream xsl = getClass()
                .getResourceAsStream("/static/xsl/travel.xsl")) {

            templates = factory.newTemplates(
                    new StreamSource(xsl));
        }
    }

    public static String addStylesheet(
            String xml, String contextPath) {

        String instruction =
                "<?xml-stylesheet type=\"text/xsl\" href=\""
                        + contextPath
                        + "/xsl/travel.xsl\"?>";

        if (xml.startsWith("<?xml ")) {

            int end = xml.indexOf("?>") + 2;

            return xml.substring(0, end)
                    + "\n" + instruction
                    + "\n" + xml.substring(end);
        }

        return instruction + "\n" + xml;
    }

    public String toHtml(String xml, String contextPath)
            throws TransformerException {

        Transformer transformer = templates.newTransformer();

        transformer.setParameter("viewSuffix", "&view=html");
        transformer.setParameter("contextPath", contextPath);

        StringWriter html = new StringWriter();

        transformer.transform(
                new StreamSource(new StringReader(xml)),
                new StreamResult(html));

        return html.toString();
    }
}