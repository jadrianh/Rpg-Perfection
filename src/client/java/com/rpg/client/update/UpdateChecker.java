package com.rpg.client.update;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rpg.RpgPerfection;
import com.rpg.client.mixin.ScreenInvoker;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;

public final class UpdateChecker {
    private static final URI VERSION_URI = URI.create(
        "https://raw.githubusercontent.com/jadrianh/Rpg-Perfection/main/version.json"
    );
    private static final Identifier VERSION_CHANNEL = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "version_check"
    );
    private static final int ALERT_MIN_WIDTH = 120;
    private static final int ALERT_MAX_WIDTH = 240;
    private static final int ALERT_PADDING = 8;
    private static final Map<TitleScreen, Button> ALERT_BUTTONS = new WeakHashMap<>();
    private static boolean toastShown;

    private static volatile boolean updateAvailable;
    private static volatile String remoteVersion = "";
    private static volatile String downloadUrl = "";
    private static volatile String changelog = "";

    private UpdateChecker() {
    }

    public static void initialize() {
        registerLoginVersionResponse();
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen titleScreen) {
                addUpdateAlert(client, titleScreen);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (updateAvailable && !toastShown && client.gui.screen() instanceof TitleScreen titleScreen) {
                addUpdateAlert(client, titleScreen);
            }
        });
        checkForUpdates();
    }

    private static void registerLoginVersionResponse() {
        ClientLoginNetworking.registerGlobalReceiver(VERSION_CHANNEL, (client, listener, buf, callbacksConsumer) -> {
            FriendlyByteBuf response = new FriendlyByteBuf(Unpooled.buffer());
            response.writeUtf(getInstalledVersion());
            return CompletableFuture.completedFuture(response);
        });
    }

    private static void checkForUpdates() {
        Optional<String> installedVersion = FabricLoader.getInstance()
            .getModContainer(RpgPerfection.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString());
        if (installedVersion.isEmpty()) {
            return;
        }

        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
        HttpRequest request = HttpRequest.newBuilder(VERSION_URI)
            .timeout(Duration.ofSeconds(5))
            .GET()
            .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
            .thenApply(response -> {
                if (response.statusCode() != 200) {
                    return null;
                }

                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                String latest = getJsonString(json, "latest");
                String url = getJsonString(json, "download_url");
                String changes = getJsonString(json, "changelog");
                if (latest.isBlank() || url.isBlank() || changes.isBlank()) {
                    return null;
                }
                return new RemoteVersion(latest, url, changes);
            })
            .thenAccept(version -> {
                if (version == null || !isNewerVersion(version.version(), installedVersion.get())) {
                    return;
                }

                remoteVersion = version.version();
                downloadUrl = version.downloadUrl();
                changelog = version.changelog();
                updateAvailable = true;
                RpgPerfection.LOGGER.info(
                    "Actualización detectada: instalada v{}, remota v{}.",
                    installedVersion.get(),
                    remoteVersion
                );
                Minecraft.getInstance().execute(UpdateChecker::addAlertToCurrentTitleScreen);
            })
            .exceptionally(error -> {
                RpgPerfection.LOGGER.warn("No se pudo comprobar si hay actualizaciones.", error);
                return null;
            });
    }

    private static boolean isNewerVersion(String remote, String installed) {
        try {
            SemanticVersion remoteVersion = SemanticVersion.parse(remote);
            SemanticVersion installedVersion = SemanticVersion.parse(installed);
            if (remoteVersion.hasWildcard() || installedVersion.hasWildcard()) {
                RpgPerfection.LOGGER.warn(
                    "No se pueden comparar versiones con comodines (instalada v{}, remota v{}); se omite el aviso.",
                    installed,
                    remote
                );
                return false;
            }
            Version remoteComparable = remoteVersion;
            Version installedComparable = installedVersion;
            return remoteComparable.compareTo(installedComparable) > 0;
        } catch (VersionParsingException exception) {
            RpgPerfection.LOGGER.warn(
                "No se pudieron comparar las versiones del mod (instalada v{}, remota v{}); se omite el aviso.",
                installed,
                remote,
                exception
            );
            return false;
        }
    }

    private static String getJsonString(JsonObject json, String key) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive() || !json.getAsJsonPrimitive(key).isString()) {
            return "";
        }
        return json.get(key).getAsString();
    }

    private static void addAlertToCurrentTitleScreen() {
        Minecraft client = Minecraft.getInstance();
        if (updateAvailable && client.gui.screen() instanceof TitleScreen titleScreen) {
            addUpdateAlert(client, titleScreen);
        }
    }

    private static void addUpdateAlert(Minecraft client, TitleScreen screen) {
        if (!updateAvailable) {
            return;
        }

        Button currentAlert = ALERT_BUTTONS.get(screen);
        if (currentAlert != null && Screens.getWidgets(screen).contains(currentAlert)) {
            return;
        }

        Component title = Component.literal("Actualizaci\u00f3n v" + remoteVersion + " disponible");
        Component alertLabel = Component.literal("Actualizaci\u00f3n v" + remoteVersion + " (clic)");
        int titleWidth = client.font.width(alertLabel) + ALERT_PADDING * 2;
        String shortChangelog = changelog.isBlank() ? "" : client.font.plainSubstrByWidth(changelog, ALERT_MAX_WIDTH - ALERT_PADDING * 2);
        int changeWidth = shortChangelog.isBlank() ? 0 : client.font.width(shortChangelog) + ALERT_PADDING * 2;
        int width = Math.max(ALERT_MIN_WIDTH, Math.min(ALERT_MAX_WIDTH, Math.max(titleWidth, changeWidth)));
        width = Math.min(width, screen.width - 16);
        int height = shortChangelog.isBlank() ? 14 : 26;
        int x = screen.width - width - 8;
        int y = getAlertY(screen, height);
        UpdateAlertButton alert = new UpdateAlertButton(client, x, y, width, height, alertLabel);
        alert.setTooltip(Tooltip.create(Component.literal("Clic para descargar." + (changelog.isBlank() ? "" : " " + changelog))));
        ((ScreenInvoker) screen).invokeAddRenderableWidget(alert);
        ALERT_BUTTONS.put(screen, alert);

        if (!toastShown) {
            SystemToast.add(
                client.gui.toastManager(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                title,
                Component.literal(changelog)
            );
            toastShown = true;
        }
    }

    private static void renderAlert(Minecraft client, UpdateAlertButton alert, GuiGraphicsExtractor extractor) {
        int x = alert.getX();
        int y = alert.getY();
        int width = alert.getWidth();
        int height = alert.getHeight();
        int background = alert.isHovered() ? 0xF04A3214 : 0xF0241B12;
        int border = alert.isHovered() ? 0xFFFFC857 : 0xFFD58A24;
        extractor.fill(x, y, x + width, y + height, background);
        extractor.outline(x, y, x + width, y + height, border);
        extractor.text(client.font, Component.literal("Actualización v" + remoteVersion + " (clic)"),
            x + 6, y + 3, 0xFFFFD36A);

        if (height > 14 && !changelog.isBlank()) {
            String visibleChangelog = client.font.plainSubstrByWidth(changelog, width - 12);
            if (visibleChangelog.length() < changelog.length()) {
                visibleChangelog = client.font.plainSubstrByWidth(changelog, width - 18) + "...";
            }
            extractor.text(client.font, visibleChangelog, x + 6, y + 16, 0xFFE4E0D9);
        }
    }

    private static int getAlertY(TitleScreen screen, int height) {
        return Math.max(12, screen.height / 2 - height - 14);
    }

    private static final class UpdateAlertButton extends Button {
        private final Minecraft client;

        private UpdateAlertButton(
            Minecraft client,
            int x,
            int y,
            int width,
            int height,
            Component title
        ) {
            super(x, y, width, height, title, button -> openDownload(), DEFAULT_NARRATION);
            this.client = client;
        }

        @Override
        protected void extractContents(
            GuiGraphicsExtractor extractor,
            int mouseX,
            int mouseY,
            float delta
        ) {
            renderAlert(client, this, extractor);
        }
    }

    private static void openDownload() {
        try {
            URI uri = URI.create(downloadUrl);
            if ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) {
                Minecraft client = Minecraft.getInstance();
                ConfirmLinkScreen.confirmLinkNow(client.gui.screen(), uri, true);
            }
        } catch (IllegalArgumentException exception) {
            RpgPerfection.LOGGER.error("El enlace de descarga recibido no es válido.", exception);
        }
    }

    private static String getInstalledVersion() {
        return FabricLoader.getInstance()
            .getModContainer(RpgPerfection.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("desconocida");
    }

    private record RemoteVersion(String version, String downloadUrl, String changelog) {
    }
}
