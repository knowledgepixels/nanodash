package com.knowledgepixels.nanodash.export;

import com.knowledgepixels.nanodash.export.DocumentModel.HtmlBlock;
import com.knowledgepixels.nanodash.export.DocumentModel.Paragraph;
import com.knowledgepixels.nanodash.export.DocumentModel.Section;
import com.sun.net.httpserver.HttpServer;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfWriterTest {

    @Test
    @DisplayName("should render a small model to a PDF")
    void rendersPdf() {
        DocumentModel doc = new DocumentModel("Test Title", "https://example.org/x",
                List.of(new Section("Section", "desc", List.of(Paragraph.of("Hello PDF")))));

        byte[] pdf = PdfWriter.write(doc);

        assertTrue(pdf.length > 100);
        String magic = new String(pdf, 0, 5, StandardCharsets.US_ASCII);
        assertTrue(magic.startsWith("%PDF-"), "should start with PDF magic bytes but got: " + magic);
    }

    @Test
    @DisplayName("should render emoji as glyphs via the fallback font, not as '#'")
    void rendersEmojiWithoutReplacementCharacter() throws Exception {
        DocumentModel doc = new DocumentModel("Test", null,
                List.of(new Section("📦 Maintained resources", null, List.of(Paragraph.of("News 📢 here")))));

        byte[] pdf = PdfWriter.write(doc);

        try (PDDocument document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);
            assertFalse(text.contains("#"), "missing-glyph '#' replacement in: " + text);
            assertTrue(text.contains("📦 Maintained resources"), "emoji heading missing in: " + text);
        }
    }

    @Test
    @DisplayName("should fall back to plain text when embedded HTML is ill-formed")
    void fallsBackOnBrokenHtml() {
        // Unclosed tag breaks the strict XHTML parse; the writer must retry with the fallback
        HtmlBlock broken = new HtmlBlock("<p>unclosed <b>tag", "unclosed tag");
        DocumentModel doc = new DocumentModel("Test", null,
                List.of(new Section("S", null, List.of(broken))));

        byte[] pdf = PdfWriter.write(doc);

        assertTrue(pdf.length > 100);
        assertTrue(new String(pdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }

    @Test
    @DisplayName("should not fetch the images that embedded HTML points to")
    void doesNotFetchRemoteImages() throws Exception {
        // The HTML of a view comes from nanopublications, so the address of an image in it is
        // the author's choice, and the renderer would request it from inside the server's network.
        AtomicInteger requests = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            requests.incrementAndGet();
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();
        try {
            String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/pixel.png";
            HtmlBlock block = new HtmlBlock("<p>text <img src=\"" + url + "\" /></p>", "text");
            DocumentModel doc = new DocumentModel("Test", null, List.of(new Section("S", null, List.of(block))));

            byte[] pdf = PdfWriter.write(doc);

            assertTrue(new String(pdf, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
            assertEquals(0, requests.get(), "the renderer requested the image");
        } finally {
            server.stop(0);
        }
    }

    @Test
    @DisplayName("should still render an image given as a data: URI")
    void rendersDataUriImages() throws Exception {
        // A 1x1 transparent PNG.
        String png = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
        HtmlBlock block = new HtmlBlock("<p><img src=\"data:image/png;base64," + png + "\" /></p>", "");
        DocumentModel doc = new DocumentModel("Test", null, List.of(new Section("S", null, List.of(block))));

        byte[] pdf = PdfWriter.write(doc);

        try (PDDocument document = Loader.loadPDF(pdf)) {
            boolean hasImage = false;
            for (COSName name : document.getPage(0).getResources().getXObjectNames()) {
                hasImage |= document.getPage(0).getResources().isImageXObject(name);
            }
            assertTrue(hasImage, "the data: image is missing from the PDF");
        }
    }

}
