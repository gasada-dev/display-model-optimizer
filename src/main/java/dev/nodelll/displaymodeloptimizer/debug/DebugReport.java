package dev.nodelll.displaymodeloptimizer.debug;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.nodelll.displaymodeloptimizer.GeometryCacheLifecycle;
import dev.nodelll.displaymodeloptimizer.OptimizerSettings;
import dev.nodelll.displaymodeloptimizer.ProjectLinks;
import dev.nodelll.displaymodeloptimizer.SettingsValues;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import net.fabricmc.loader.api.FabricLoader;

public final class DebugReport {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
    private static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss").withZone(ZoneOffset.UTC);
    private static Path lastExport;

    private DebugReport() {}

    public record Environment(String minecraft, String dmo, String fabricLoader, String fabricRendererApi,
                              String entityCulling, String sodium, String iris, String java) {}

    private record Report(int schemaVersion, String exportedAtUtc, Environment environment, boolean dmoActive,
                          boolean disabledAfterVerification, boolean frapiCacheActive, SettingsValues settings,
                          DebugMetrics.Snapshot sample) {}

    public static final Environment ENVIRONMENT = new Environment(version("minecraft"), version(ProjectLinks.MOD_ID),
            version("fabricloader"), version("fabric-renderer-api-v1"), version("entityculling"),
            version("sodium"), version("iris"), System.getProperty("java.version"));

    public static boolean frapiCacheActive() {
        var settings = OptimizerSettings.current();
        return GeometryCacheLifecycle.frapiHookApplied() && OptimizerSettings.isEnabled()
                && settings.cacheBlockDisplayGeometry() && settings.modelCacheLimit() > 0;
    }

    public static Path lastExport() { return lastExport; }

    public static Path export(boolean inWorld) throws IOException {
        Instant now = Instant.now();
        SettingsValues settings = OptimizerSettings.current();
        Report report = new Report(1, now.toString(), ENVIRONMENT, OptimizerSettings.isEnabled(),
                OptimizerSettings.isDisabledForSession(), frapiCacheActive(), settings,
                inWorld && settings.debugHud() ? DebugMetrics.latest() : null);
        Path dir = FabricLoader.getInstance().getGameDir().resolve("debug").resolve("display-model-optimizer");
        lastExport = write(dir, now, report);
        return lastExport;
    }

    private static Path write(Path dir, Instant now, Report report) throws IOException {
        Files.createDirectories(dir);
        Path file = Files.createTempFile(dir, "dmo-debug-" + FILE_DATE.format(now) + "-", ".json");
        try {
            Files.writeString(file, JSON.toJson(report));
            return file.toAbsolutePath();
        } catch (IOException | RuntimeException error) {
            try { Files.deleteIfExists(file); }
            catch (IOException cleanupError) { error.addSuppressed(cleanupError); }
            throw error;
        }
    }

    private static String version(String id) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse(null);
    }
}
