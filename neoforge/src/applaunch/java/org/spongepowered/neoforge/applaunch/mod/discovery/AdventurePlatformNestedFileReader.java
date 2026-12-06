package org.spongepowered.neoforge.applaunch.mod.discovery;

import net.neoforged.fml.jarcontents.JarContents;
import net.neoforged.fml.loading.moddiscovery.readers.JarModsDotTomlModFileReader;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IModFileReader;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;

/**
 * We force adventure API and related jars to be in the game layer, so we can mixin into.
 */
public class AdventurePlatformNestedFileReader implements IModFileReader {
    @Override
    public @Nullable IModFile read(JarContents jar, final ModFileDiscoveryAttributes attributes) {
        if (attributes.parent() != null && attributes.parent().getId().equals("adventure_platform_neoforge")) {
            /*
             * adventure-platform-mod-shared was already on the GAME layer and provides the same services.
             * So we must disable adventure-platform-neoforge-services to avoid conflicts.
             */
            if (jar.getPrimaryPath().getFileName().toString().startsWith("net.kyori.adventure-platform-neoforge-services-")) {
                try {
                    jar = JarContents.ofFilteredPaths(Collections.singletonList(new JarContents.FilteredPath(jar.getPrimaryPath(), path -> !path.startsWith("META-INF/services"))));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }

            return IModFile.create(jar, JarModsDotTomlModFileReader::manifestParser, IModFile.Type.GAMELIBRARY, attributes);
        }
        return null;
    }
}
