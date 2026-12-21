package com.example.travelspring.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Component
public class XmlStylesheetFilter extends OncePerRequestFilter {

    private final TravelXslt xslt;

    public XmlStylesheetFilter() throws Exception {
        xslt = new TravelXslt();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return !request.getRequestURI().startsWith(
                request.getContextPath() + "/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingResponseWrapper wrapper =
                new ContentCachingResponseWrapper(response);

        filterChain.doFilter(request, wrapper);

        String contentType = wrapper.getContentType();

        if (wrapper.getContentSize() > 0
                && contentType != null) {

            MediaType mediaType =
                    MediaType.parseMediaType(contentType);

            if (MediaType.APPLICATION_XML.isCompatibleWith(mediaType)
                    || MediaType.TEXT_XML.isCompatibleWith(mediaType)) {

                Charset charset = mediaType.getCharset() == null
                        ? StandardCharsets.UTF_8
                        : mediaType.getCharset();

                String xml = new String(
                        wrapper.getContentAsByteArray(), charset);

                String result;

                if ("GET".equals(request.getMethod())
                        && "html".equals(request.getParameter("view"))
                        && wrapper.getStatus() >= 200
                        && wrapper.getStatus() < 300) {

                    try {
                        result = xslt.toHtml(
                                xml, request.getContextPath());

                    } catch (TransformerException e) {
                        throw new ServletException(e);
                    }

                    charset = StandardCharsets.UTF_8;
                    wrapper.setContentType("text/html;charset=UTF-8");

                } else {
                    result = TravelXslt.addStylesheet(
                            xml, request.getContextPath());
                }

                byte[] bytes = result.getBytes(charset);

                wrapper.resetBuffer();
                wrapper.setContentLength(bytes.length);
                wrapper.getOutputStream().write(bytes);
            }
        }

        wrapper.copyBodyToResponse();
    }
}