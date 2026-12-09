package com.knowledgepixels.nanodash.page;

import com.knowledgepixels.nanodash.NanodashPreferences;
import com.knowledgepixels.nanodash.ServiceMode;
import com.knowledgepixels.nanodash.component.TitleBar;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.request.mapper.parameter.PageParameters;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tells visitors what happens to their personal data on this instance.
 * <p>
 * Nanodash is run by whoever deploys it, so this page describes what the software does —
 * the ORCID login, the signing key kept server-side, and above all that publishing is
 * permanent and public — and names the operator only where the deployment has configured
 * one with {@code NANODASH_PRIVACY_OPERATOR}. An instance that would rather point at a
 * policy of its own can set {@code NANODASH_PRIVACY_URL} instead, in which case the footer
 * links there and this page is never reached.
 */
public class PrivacyPage extends NanodashPage {

    /**
     * The mount path for this page.
     */
    public static final String MOUNT_PATH = "/privacy";

    @Override
    public String getMountPath() {
        return MOUNT_PATH;
    }

    /**
     * Constructor for PrivacyPage.
     *
     * @param parameters the page parameters
     */
    public PrivacyPage(final PageParameters parameters) {
        super(parameters);

        add(new TitleBar("titlebar", this));
        add(new Label("pagetitle", "Privacy" + titleSuffix()));

        NanodashPreferences prefs = NanodashPreferences.get();

        String operator = prefs.getPrivacyOperator();
        add(new Label("operator", operator).setVisible(operator != null));
        add(new WebMarkupContainer("no-operator").setVisible(operator == null));

        // The protected option is offered only where the main registry is a local instance
        // (ServiceMode.isRegistryLocal(), see docs/protected-nanopublications.md). Elsewhere
        // naming it would be worse than silence: it softens the warning above with a way out
        // that this instance does not give the reader.
        add(new WebMarkupContainer("protected").setVisible(ServiceMode.isRegistryLocal()));

        // Only an instance that actually runs analytics should say that it does.
        String umamiUrl = prefs.getUmamiScriptUrl();
        String umamiId = prefs.getUmamiWebsiteId();
        boolean analytics = umamiUrl != null && !umamiUrl.isBlank() && umamiId != null && !umamiId.isBlank();
        add(new WebMarkupContainer("analytics").setVisible(analytics));

        // Map views are the one place where a reader's browser is sent to a third party
        // without them asking for it, so the page names that party — and says nothing
        // where the instance loads no tiles, or serves them itself.
        String tileHost = tileHost(prefs.getMapTileUrl());
        WebMarkupContainer mapTiles = new WebMarkupContainer("map-tiles");
        mapTiles.add(new Label("map-tile-host", tileHost));
        add(mapTiles.setVisible(tileHost != null));
    }

    private static final Pattern TILE_HOST = Pattern.compile("^https?://(?:\\{s\\}\\.)?([^/:{}]+)");

    /**
     * The server a tile URL template points at, as a reader would recognise it: the host
     * name, without the subdomain placeholder some tile servers are addressed through.
     *
     * @param tileUrl the tile URL template, or null if no tiles are loaded
     * @return the host name, or null if there is none to name: no tiles, or a template
     * relative to this site
     */
    static String tileHost(String tileUrl) {
        if (tileUrl == null) return null;
        Matcher m = TILE_HOST.matcher(tileUrl.trim());
        return m.find() ? m.group(1) : null;
    }

}
